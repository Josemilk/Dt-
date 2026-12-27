package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.util.Log
import com.example.data.local.AppDatabase
import com.example.data.local.AppNotificationEntity
import com.example.data.local.BusinessEntity
import com.example.data.local.FollowedBusinessEntity
import com.example.data.local.JobAlertSubscriptionEntity
import com.example.data.local.JobOfferEntity
import com.example.data.local.PendingSyncOperationEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ProductReviewEntity
import com.example.data.local.SavedHistoryItemEntity
import com.example.data.local.StoreRatingHistoryEntity
import com.example.data.local.UserProfileEntity
import com.example.data.mqtt.BusinessPayload
import com.example.data.mqtt.JobOfferPayload
import com.example.data.mqtt.MqttConnectionState
import com.example.data.mqtt.MqttIncomingListener
import com.example.data.mqtt.MqttTlsManager
import com.example.data.mqtt.ProductInteractionPayload
import com.example.data.mqtt.ProductPayload
import com.example.notifications.LocalPushNotifier
import com.example.util.ImageStorageHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.UUID

class CubaConectaRepository(
    private val context: Context,
    private val db: AppDatabase,
    private val mqttManager: MqttTlsManager,
    private val pushNotifier: LocalPushNotifier,
    private val appScope: CoroutineScope
) : MqttIncomingListener {

    private val businessDao = db.businessDao()
    private val jobOfferDao = db.jobOfferDao()
    private val productDao = db.productDao()
    private val reviewDao = db.productReviewDao()
    private val ratingHistoryDao = db.storeRatingHistoryDao()
    private val userProfileDao = db.userProfileDao()
    private val alertSubDao = db.jobAlertSubscriptionDao()
    private val savedHistoryDao = db.savedHistoryDao()
    private val notificationDao = db.notificationDao()
    private val followedBusinessDao = db.followedBusinessDao()
    private val pendingSyncDao = db.pendingSyncDao()
    private val syncMutex = Mutex()

    val mqttState: StateFlow<MqttConnectionState> = mqttManager.connectionState

    init {
        mqttManager.setIncomingListener(this)
        mqttManager.setOnConnectedCallback {
            appScope.launch(Dispatchers.IO) {
                flushPendingSyncQueue()
            }
        }
        registerNetworkCallback()
        appScope.launch(Dispatchers.IO) {
            purgeExpiredBusinessDeletions()
            val own = businessDao.getOwnBusiness()
            mqttManager.updateOwnBusinessId(own?.id)
            val user = userProfileDao.getUserProfile()
            mqttManager.updateUserProvince(user?.province)
            val followedIds = followedBusinessDao.getFollowedBusinessIds()
            mqttManager.setFollowedBusinessIds(followedIds)
            mqttManager.connectIfNeeded()
            flushPendingSyncQueue()
        }
        startPendingSyncRetryLoop()
    }

    private fun registerNetworkCallback() {
        try {
            val cm = context.getSystemService(ConnectivityManager::class.java) ?: return
            cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    appScope.launch(Dispatchers.IO) {
                        mqttManager.connectIfNeeded()
                        delay(600)
                        flushPendingSyncQueue()
                    }
                }
            })
        } catch (e: Exception) {
            Log.w(TAG, "NetworkCallback unavailable: ${e.message}")
        }
    }

    private fun startPendingSyncRetryLoop() {
        appScope.launch(Dispatchers.IO) {
            while (isActive) {
                delay(SYNC_RETRY_INTERVAL_MS)
                try {
                    val pending = pendingSyncDao.getPendingOperations()
                    if (pending.isNotEmpty()) {
                        if (!mqttManager.isConnected()) {
                            mqttManager.connectIfNeeded()
                        } else {
                            flushPendingSyncQueue()
                        }
                    }
                } catch (e: Exception) {
                    Log.w(TAG, "Pending sync retry loop error: ${e.message}")
                }
            }
        }
    }

    fun reconnectMqtt() {
        mqttManager.connectIfNeeded()
        appScope.launch(Dispatchers.IO) {
            flushPendingSyncQueue()
        }
    }

    suspend fun refreshMarketplaceData() {
        purgeExpiredBusinessDeletions()
        val user = userProfileDao.getUserProfile()
        mqttManager.updateUserProvince(user?.province)
        val followedIds = followedBusinessDao.getFollowedBusinessIds()
        mqttManager.setFollowedBusinessIds(followedIds)
        mqttManager.refreshSubscriptions()
        flushPendingSyncQueue()
    }

    suspend fun ensureDemoCatalogSeeded(province: String) {
        DemoCatalogSeeder.ensureSeededForProvince(context, db, province)
    }

    fun observePendingSyncCount(): Flow<Int> = pendingSyncDao.observePendingCount()
    fun observePendingBusinessSyncCount(): Flow<Int> = pendingSyncDao.observePendingBusinessCount()
    fun observePendingOperations(): Flow<List<PendingSyncOperationEntity>> =
        pendingSyncDao.observePendingOperations()

    suspend fun getPendingSyncOperations(): List<PendingSyncOperationEntity> =
        withContext(Dispatchers.IO) { pendingSyncDao.getPendingOperations() }

    suspend fun flushPendingSyncQueue(): Int = withContext(Dispatchers.IO) {
        syncMutex.withLock {
            if (!mqttManager.isConnected()) return@withLock 0
            var flushed = 0
            val pending = pendingSyncDao.getPendingOperations()
            for (op in pending) {
                if (!mqttManager.isConnected()) break
                val ok = mqttManager.publishNow(op.topic, op.payloadJson, op.retained)
                if (ok) {
                    pendingSyncDao.deleteByKey(op.dedupeKey)
                    flushed++
                } else {
                    pendingSyncDao.recordFailure(op.dedupeKey, "Sin conexión al servidor puente")
                    break
                }
            }
            flushed
        }
    }

    private suspend fun enqueueBusinessProfileSync(
        business: BusinessEntity,
        imageBase64: String?,
        isDeletedOverride: Boolean = business.isDeleted
    ): Boolean {
        val payload = business.toPayload(
            imageBase64 = imageBase64,
            isDeletedOverride = isDeletedOverride
        )
        val json = mqttManager.encodeBusinessPayload(payload)
        val now = System.currentTimeMillis()
        pendingSyncDao.enqueue(
            PendingSyncOperationEntity(
                dedupeKey = "${ENTITY_BUSINESS_PROFILE}:${business.id}",
                entityType = ENTITY_BUSINESS_PROFILE,
                entityId = business.id,
                province = business.province,
                topic = MqttTlsManager.businessProfileTopic(business.id),
                payloadJson = json,
                retained = true,
                createdAt = now
            )
        )
        if (business.province.isNotBlank()) {
            pendingSyncDao.enqueue(
                PendingSyncOperationEntity(
                    dedupeKey = "${ENTITY_BUSINESS_PROFILE_PROV}:${business.id}",
                    entityType = ENTITY_BUSINESS_PROFILE_PROV,
                    entityId = business.id,
                    province = business.province,
                    topic = MqttTlsManager.provinceBusinessProfileTopic(business.province, business.id),
                    payloadJson = json,
                    retained = true,
                    createdAt = now
                )
            )
        }
        if (!mqttManager.isConnected()) {
            mqttManager.connectIfNeeded()
            return true // queued offline
        }
        flushPendingSyncQueue()
        return pendingSyncDao.getPendingOperations().any { it.entityId == business.id }
    }

    private suspend fun enqueueJobOfferSync(offer: JobOfferEntity, province: String) {
        val json = mqttManager.encodeJobOfferPayload(offer.toPayload(province))
        pendingSyncDao.enqueue(
            PendingSyncOperationEntity(
                dedupeKey = "${ENTITY_JOB_OFFER}:${offer.id}",
                entityType = ENTITY_JOB_OFFER,
                entityId = offer.id,
                province = province,
                topic = MqttTlsManager.jobOfferTopic(offer.businessId, offer.id),
                payloadJson = json,
                retained = true,
                createdAt = System.currentTimeMillis()
            )
        )
        if (!mqttManager.isConnected()) {
            mqttManager.connectIfNeeded()
        } else {
            flushPendingSyncQueue()
        }
    }

    private suspend fun enqueueProductSync(payload: ProductPayload) {
        val json = mqttManager.encodeProductPayload(payload)
        pendingSyncDao.enqueue(
            PendingSyncOperationEntity(
                dedupeKey = "${ENTITY_PRODUCT}:${payload.id}",
                entityType = ENTITY_PRODUCT,
                entityId = payload.id,
                province = payload.province,
                topic = MqttTlsManager.productTopic(payload.businessId, payload.id),
                payloadJson = json,
                retained = true,
                createdAt = System.currentTimeMillis()
            )
        )
        if (!mqttManager.isConnected()) {
            mqttManager.connectIfNeeded()
        } else {
            flushPendingSyncQueue()
        }
    }

    private suspend fun enqueueInteractionSync(payload: ProductInteractionPayload) {
        val json = mqttManager.encodeInteractionPayload(payload)
        pendingSyncDao.enqueue(
            PendingSyncOperationEntity(
                dedupeKey = "${ENTITY_INTERACTION}:${payload.reviewId}",
                entityType = ENTITY_INTERACTION,
                entityId = payload.reviewId,
                province = "",
                topic = MqttTlsManager.interactionTopic(payload.businessId),
                payloadJson = json,
                retained = false,
                createdAt = System.currentTimeMillis()
            )
        )
        if (!mqttManager.isConnected()) {
            mqttManager.connectIfNeeded()
        } else {
            flushPendingSyncQueue()
        }
    }

    // Observations
    fun observeOwnBusiness(): Flow<BusinessEntity?> = businessDao.observeOwnBusiness()
    fun observeAllBusinesses(): Flow<List<BusinessEntity>> = businessDao.observeAllBusinesses()
    fun observeBusinessesByCategory(category: String): Flow<List<BusinessEntity>> =
        businessDao.observeBusinessesByCategory(category)

    fun observeActiveOffersForBusiness(businessId: String): Flow<List<JobOfferEntity>> =
        jobOfferDao.observeActiveOffersForBusiness(businessId)

    fun observeCancelledOffersForBusiness(businessId: String): Flow<List<JobOfferEntity>> =
        jobOfferDao.observeCancelledOffersForBusiness(businessId)

    fun observeAllActiveOffers(): Flow<List<JobOfferEntity>> = jobOfferDao.observeAllActiveOffers()

    fun observeProductsForBusiness(businessId: String): Flow<List<ProductEntity>> =
        productDao.observeProductsForBusiness(businessId)

    fun observeAllProducts(): Flow<List<ProductEntity>> = productDao.observeAllProducts()

    fun observeReviewsForBusiness(businessId: String): Flow<List<ProductReviewEntity>> =
        reviewDao.observeReviewsForBusiness(businessId)

    fun observeReviewsForProduct(productId: String): Flow<List<ProductReviewEntity>> =
        reviewDao.observeReviewsForProduct(productId)

    fun observeStoreRatingHistory(businessId: String): Flow<List<StoreRatingHistoryEntity>> =
        ratingHistoryDao.observeHistoryForBusiness(businessId)

    fun observeUserProfile(): Flow<UserProfileEntity?> = userProfileDao.observeUserProfile()
    fun observeJobAlertSubscriptions(): Flow<List<JobAlertSubscriptionEntity>> =
        alertSubDao.observeSubscriptions()

    fun observeSavedHistory(): Flow<List<SavedHistoryItemEntity>> = savedHistoryDao.observeSavedItems()

    fun observeNotifications(ecosystem: String): Flow<List<AppNotificationEntity>> =
        notificationDao.observeNotifications(ecosystem)

    fun observeUnreadCount(ecosystem: String): Flow<Int> =
        notificationDao.observeUnreadCount(ecosystem)

    fun observeFollowedBusinesses(): Flow<List<FollowedBusinessEntity>> =
        followedBusinessDao.observeFollowedBusinesses()

    fun observeFollowedBusinessIds(): Flow<List<String>> =
        followedBusinessDao.observeFollowedBusinessIds()

    // --- Business Ecosystem Actions ---

    suspend fun saveOwnBusiness(
        name: String,
        province: String,
        municipality: String,
        address: String,
        latitude: Double?,
        longitude: Double?,
        phone: String,
        category: String,
        description: String,
        imagePath: String?
    ): BusinessEntity = withContext(Dispatchers.IO) {
        val existing = businessDao.getOwnBusiness()
        val id = existing?.id ?: UUID.randomUUID().toString()
        val link = existing?.connectionLink?.takeIf { it.isNotBlank() }
            ?: buildConnectionLink(id)
        val entity = BusinessEntity(
            id = id,
            isOwnBusiness = true,
            name = name.trim(),
            province = province,
            municipality = municipality,
            address = address.trim(),
            latitude = latitude,
            longitude = longitude,
            phone = phone.trim(),
            category = category,
            description = description.trim(),
            imagePath = imagePath,
            connectionLink = link,
            updatedAt = System.currentTimeMillis(),
            deletionScheduledAt = existing?.deletionScheduledAt,
            isDeleted = false
        )
        businessDao.upsertBusiness(entity)
        mqttManager.updateOwnBusinessId(entity.id)

        // Keep existing own offers & products in sync with updated business info
        val ownOffers = jobOfferDao.observeActiveOffersForBusiness(id).first()
        ownOffers.forEach { offer ->
            val updatedOffer = offer.copy(
                businessName = entity.name,
                businessCategory = entity.category,
                address = "${entity.address}, ${entity.municipality}, ${entity.province}",
                latitude = entity.latitude,
                longitude = entity.longitude,
                phone = entity.phone
            )
            jobOfferDao.upsertOffer(updatedOffer)
            enqueueJobOfferSync(updatedOffer, entity.province)
        }

        val ownProducts = productDao.observeProductsForBusiness(id).first()
        ownProducts.forEach { product ->
            val updatedProduct = product.copy(
                businessName = entity.name,
                businessAddress = "${entity.address}, ${entity.municipality}, ${entity.province}",
                businessLatitude = entity.latitude,
                businessLongitude = entity.longitude,
                businessPhone = entity.phone,
                updatedAt = System.currentTimeMillis()
            )
            productDao.upsertProduct(updatedProduct)
            publishProductWithThumbnails(updatedProduct, entity.province)
        }

        val thumb = ImageStorageHelper.encodeThumbnailBase64(entity.imagePath)
        enqueueBusinessProfileSync(entity, imageBase64 = thumb)
        entity
    }

    suspend fun scheduleOwnBusinessDeletion(
        nowMs: Long = System.currentTimeMillis()
    ): Long? = withContext(Dispatchers.IO) {
        val own = businessDao.getOwnBusiness() ?: return@withContext null
        val scheduledAt = own.deletionScheduledAt ?: (nowMs + ACCOUNT_DELETION_GRACE_MS)
        val updated = own.copy(
            deletionScheduledAt = scheduledAt,
            updatedAt = nowMs
        )
        businessDao.upsertBusiness(updated)

        notificationDao.insertNotification(
            AppNotificationEntity(
                id = ACCOUNT_DELETION_NOTIF_ID,
                ecosystem = ECOSYSTEM_BUSINESS,
                title = "Eliminación de cuenta programada",
                message = ACCOUNT_DELETION_MESSAGE,
                businessName = updated.name,
                offerTitle = "",
                address = "",
                latitude = null,
                longitude = null,
                phone = "",
                referenceId = ACCOUNT_DELETION_REF,
                isRead = false,
                createdAt = nowMs
            )
        )
        pushNotifier.showPushNotification(
            "Eliminación de cuenta programada",
            ACCOUNT_DELETION_MESSAGE
        )

        val thumb = ImageStorageHelper.encodeThumbnailBase64(updated.imagePath)
        enqueueBusinessProfileSync(updated, imageBase64 = thumb)
        scheduledAt
    }

    suspend fun restoreOwnBusinessAccount(
        nowMs: Long = System.currentTimeMillis()
    ): Boolean = withContext(Dispatchers.IO) {
        val own = businessDao.getOwnBusiness() ?: return@withContext false
        if (own.deletionScheduledAt != null && nowMs >= own.deletionScheduledAt) {
            purgeExpiredBusinessDeletions(nowMs)
            return@withContext false
        }
        val restored = own.copy(
            deletionScheduledAt = null,
            isDeleted = false,
            updatedAt = nowMs
        )
        businessDao.upsertBusiness(restored)
        notificationDao.deleteNotificationById(ACCOUNT_DELETION_NOTIF_ID)
        val thumb = ImageStorageHelper.encodeThumbnailBase64(restored.imagePath)
        enqueueBusinessProfileSync(restored, imageBase64 = thumb)
        true
    }

    suspend fun purgeExpiredBusinessDeletions(
        nowMs: Long = System.currentTimeMillis()
    ): Int = withContext(Dispatchers.IO) {
        val expired = businessDao.getExpiredScheduledBusinesses(nowMs)
        expired.forEach { biz ->
            if (biz.isOwnBusiness) {
                enqueueBusinessProfileSync(biz, imageBase64 = null, isDeletedOverride = true)
                mqttManager.updateOwnBusinessId(null)
                notificationDao.clearNotifications(ECOSYSTEM_BUSINESS)
            }
            deleteBusinessDataLocally(biz.id)
        }
        expired.size
    }

    private suspend fun deleteBusinessDataLocally(businessId: String) {
        jobOfferDao.deleteOffersForBusiness(businessId)
        productDao.deleteProductsForBusiness(businessId)
        reviewDao.clearCommentsForBusiness(businessId)
        ratingHistoryDao.clearHistoryForBusiness(businessId)
        followedBusinessDao.unfollowBusiness(businessId)
        alertSubDao.deleteSubscriptionForBusiness(businessId)
        savedHistoryDao.deleteItemsForBusiness(businessId)
        businessDao.deleteBusinessById(businessId)
    }

    suspend fun deleteUserAccount() = withContext(Dispatchers.IO) {
        userProfileDao.deleteUserProfile()
        alertSubDao.clearAll()
        savedHistoryDao.clearAll()
        followedBusinessDao.clearAll()
        notificationDao.clearNotifications(ECOSYSTEM_USER)
        mqttManager.setFollowedBusinessIds(emptyList())
        mqttManager.updateUserProvince(null)
    }

    suspend fun publishOrUpdateJobOffer(
        offerId: String? = null,
        title: String,
        description: String
    ) = withContext(Dispatchers.IO) {
        val biz = businessDao.getOwnBusiness() ?: return@withContext
        val existing = offerId?.let { jobOfferDao.getOfferById(it) }
        val isNew = existing == null
        val fullAddress = listOf(biz.address, biz.municipality, biz.province)
            .filter { it.isNotBlank() }
            .joinToString(", ")

        val offer = JobOfferEntity(
            id = existing?.id ?: UUID.randomUUID().toString(),
            businessId = biz.id,
            businessName = biz.name,
            businessCategory = biz.category,
            title = title.trim(),
            description = description.trim(),
            address = fullAddress,
            latitude = biz.latitude,
            longitude = biz.longitude,
            phone = biz.phone,
            createdAt = existing?.createdAt ?: System.currentTimeMillis(),
            isCancelled = false,
            cancelledAt = null
        )
        jobOfferDao.upsertOffer(offer)
        enqueueJobOfferSync(offer, biz.province)

        if (isNew) {
            triggerUserJobAlertIfSubscribed(offer, biz.province)
        }
    }

    suspend fun cancelJobOffer(offerId: String) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        jobOfferDao.cancelOffer(offerId, now)
        val offer = jobOfferDao.getOfferById(offerId) ?: return@withContext
        val province = businessDao.getBusinessById(offer.businessId)?.province.orEmpty()
        enqueueJobOfferSync(offer, province)
    }

    suspend fun clearBusinessHistory() = withContext(Dispatchers.IO) {
        val biz = businessDao.getOwnBusiness() ?: return@withContext
        jobOfferDao.clearCancelledOffers(biz.id)
    }

    suspend fun publishOrUpdateProduct(
        productId: String? = null,
        title: String,
        description: String,
        priceText: String,
        category: String,
        otherCategoryDetail: String,
        measureUnit: String,
        measureValue: String,
        imagePaths: List<String>
    ) = withContext(Dispatchers.IO) {
        val biz = businessDao.getOwnBusiness() ?: return@withContext
        val existing = productId?.let { productDao.getProductById(it) }
        val now = System.currentTimeMillis()
        val fullAddress = listOf(biz.address, biz.municipality, biz.province)
            .filter { it.isNotBlank() }
            .joinToString(", ")

        val product = ProductEntity(
            id = existing?.id ?: UUID.randomUUID().toString(),
            businessId = biz.id,
            businessName = biz.name,
            businessAddress = fullAddress,
            businessLatitude = biz.latitude,
            businessLongitude = biz.longitude,
            businessPhone = biz.phone,
            title = title.trim(),
            description = description.trim(),
            priceText = priceText.trim(),
            category = category,
            otherCategoryDetail = if (category == "Otros") otherCategoryDetail.trim() else "",
            measureUnit = measureUnit,
            measureValue = measureValue.trim(),
            imagePathsJoined = imagePaths.joinToString(IMAGE_DELIMITER),
            ratingSum = existing?.ratingSum ?: 0,
            ratingCount = existing?.ratingCount ?: 0,
            averageRating = existing?.averageRating ?: 0f,
            isDeleted = false,
            createdAt = existing?.createdAt ?: now,
            updatedAt = now
        )
        productDao.upsertProduct(product)
        publishProductWithThumbnails(product, biz.province)
    }

    suspend fun deleteProduct(productId: String) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        productDao.softDeleteProduct(productId, now)
        val product = productDao.getProductById(productId) ?: return@withContext
        val province = businessDao.getBusinessById(product.businessId)?.province.orEmpty()
        enqueueProductSync(
            ProductPayload(
                id = product.id,
                businessId = product.businessId,
                businessName = product.businessName,
                businessAddress = product.businessAddress,
                businessLatitude = product.businessLatitude,
                businessLongitude = product.businessLongitude,
                businessPhone = product.businessPhone,
                title = product.title,
                description = product.description,
                priceText = product.priceText,
                category = product.category,
                otherCategoryDetail = product.otherCategoryDetail,
                measureUnit = product.measureUnit,
                measureValue = product.measureValue,
                imageBase64List = emptyList(),
                ratingSum = product.ratingSum,
                ratingCount = product.ratingCount,
                averageRating = product.averageRating,
                isDeleted = true,
                createdAt = product.createdAt,
                updatedAt = now,
                province = province
            )
        )
    }

    suspend fun clearProductCommentsKeepRating(productId: String) = withContext(Dispatchers.IO) {
        reviewDao.clearCommentsForProduct(productId)
    }

    // --- User Ecosystem Actions ---

    suspend fun saveUserProfile(
        name: String,
        province: String,
        municipality: String,
        phone: String,
        profession: String
    ) = withContext(Dispatchers.IO) {
        val existing = userProfileDao.getUserProfile()
        val profile = UserProfileEntity(
            id = "local_user",
            name = name.trim(),
            province = province,
            municipality = municipality,
            phone = phone.trim(),
            profession = profession.trim(),
            alertsEnabled = existing?.alertsEnabled ?: true,
            updatedAt = System.currentTimeMillis()
        )
        userProfileDao.upsertUserProfile(profile)
        mqttManager.updateUserProvince(province)
        appScope.launch(Dispatchers.IO) {
            mqttManager.refreshSubscriptions()
        }
    }

    suspend fun setJobAlertsEnabled(enabled: Boolean) = withContext(Dispatchers.IO) {
        userProfileDao.setAlertsEnabled(enabled)
    }

    suspend fun saveJobAlertSubscriptions(selectedBusinesses: List<BusinessEntity>) =
        withContext(Dispatchers.IO) {
            alertSubDao.clearAll()
            val subs = selectedBusinesses.map {
                JobAlertSubscriptionEntity(
                    businessId = it.id,
                    businessName = it.name,
                    subscribedAt = System.currentTimeMillis()
                )
            }
            if (subs.isNotEmpty()) {
                alertSubDao.upsertAll(subs)
            }
        }

    suspend fun submitProductReview(
        product: ProductEntity,
        rating: Int,
        comment: String
    ) = withContext(Dispatchers.IO) {
        val user = userProfileDao.getUserProfile()
        val author = user?.name?.takeIf { it.isNotBlank() } ?: "Cliente"
        val cleanComment = comment.trim()
        val reviewId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        val newSum = product.ratingSum + rating
        val newCount = product.ratingCount + 1
        val newAvg = newSum.toFloat() / newCount.toFloat()

        val updatedProduct = product.copy(
            ratingSum = newSum,
            ratingCount = newCount,
            averageRating = newAvg,
            updatedAt = now
        )
        productDao.upsertProduct(updatedProduct)

        reviewDao.insertReview(
            ProductReviewEntity(
                id = reviewId,
                productId = product.id,
                businessId = product.businessId,
                authorName = author,
                rating = rating,
                comment = cleanComment,
                createdAt = now
            )
        )

        recordStoreRatingSnapshot(product.businessId)

        // Publish over MQTT TLS bridge (or queue offline) to business phone
        enqueueInteractionSync(
            ProductInteractionPayload(
                reviewId = reviewId,
                productId = product.id,
                productTitle = product.title,
                businessId = product.businessId,
                authorName = author,
                rating = rating,
                comment = cleanComment,
                createdAt = now
            )
        )

        // If rating own business (or testing locally on same device), also notify Business ecosystem
        val ownBiz = businessDao.getOwnBusiness()
        if (ownBiz != null && ownBiz.id == product.businessId) {
            createBusinessReviewNotification(
                reviewId = reviewId,
                productId = product.id,
                productTitle = product.title,
                businessName = ownBiz.name,
                authorName = author,
                rating = rating,
                comment = cleanComment
            )
        }
    }

    suspend fun saveOfferToHistory(offer: JobOfferEntity) = withContext(Dispatchers.IO) {
        savedHistoryDao.saveItem(
            SavedHistoryItemEntity(
                id = "offer_${offer.id}",
                itemType = "OFFER",
                referenceId = offer.id,
                businessId = offer.businessId,
                businessName = offer.businessName,
                title = offer.title,
                subtitle = offer.description.ifBlank { offer.businessCategory },
                address = offer.address,
                latitude = offer.latitude,
                longitude = offer.longitude,
                phone = offer.phone,
                badgeText = "Oferta de empleo"
            )
        )
    }

    suspend fun saveProductToHistory(product: ProductEntity) = withContext(Dispatchers.IO) {
        val firstImage = product.imagePathsJoined
            .split(IMAGE_DELIMITER)
            .firstOrNull { it.isNotBlank() }
        val measure = if (product.measureValue.isNotBlank()) {
            "${product.measureValue} ${product.measureUnit}"
        } else ""
        savedHistoryDao.saveItem(
            SavedHistoryItemEntity(
                id = "product_${product.id}",
                itemType = "PRODUCT",
                referenceId = product.id,
                businessId = product.businessId,
                businessName = product.businessName,
                title = product.title,
                subtitle = listOf(product.priceText, measure, product.description)
                    .filter { it.isNotBlank() }
                    .joinToString(" • "),
                address = product.businessAddress,
                latitude = product.businessLatitude,
                longitude = product.businessLongitude,
                phone = product.businessPhone,
                badgeText = product.category,
                imagePath = firstImage
            )
        )
    }

    suspend fun deleteSavedHistoryItem(id: String) = withContext(Dispatchers.IO) {
        savedHistoryDao.deleteItem(id)
    }

    suspend fun clearUserSavedHistory() = withContext(Dispatchers.IO) {
        savedHistoryDao.clearAll()
    }

    suspend fun markNotificationRead(id: String) = withContext(Dispatchers.IO) {
        notificationDao.markAsRead(id)
    }

    suspend fun clearNotifications(ecosystem: String) = withContext(Dispatchers.IO) {
        notificationDao.clearNotifications(ecosystem)
    }

    suspend fun followBusiness(business: BusinessEntity) = withContext(Dispatchers.IO) {
        val link = business.connectionLink.ifBlank { buildConnectionLink(business.id) }
        followedBusinessDao.followBusiness(
            FollowedBusinessEntity(
                businessId = business.id,
                businessName = business.name,
                connectionLink = link,
                followedAt = System.currentTimeMillis()
            )
        )
        mqttManager.subscribeToBusinessLink(business.id, link)
    }

    suspend fun unfollowBusiness(businessId: String) = withContext(Dispatchers.IO) {
        followedBusinessDao.unfollowBusiness(businessId)
        val remaining = followedBusinessDao.getFollowedBusinessIds()
        mqttManager.setFollowedBusinessIds(remaining)
    }

    suspend fun followAllBusinesses(businesses: List<BusinessEntity>) = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val items = businesses.map { biz ->
            val link = biz.connectionLink.ifBlank { buildConnectionLink(biz.id) }
            FollowedBusinessEntity(
                businessId = biz.id,
                businessName = biz.name,
                connectionLink = link,
                followedAt = now
            )
        }
        if (items.isNotEmpty()) {
            followedBusinessDao.followAll(items)
            mqttManager.setFollowedBusinessIds(items.map { it.businessId })
        }
    }

    private fun buildConnectionLink(businessId: String): String =
        "dto://mqtts/broker.hivemq.com:8883/${MqttTlsManager.TOPIC_PREFIX}/businesses/$businessId"

    // --- MQTT Incoming Listeners ---

    override suspend fun onRemoteBusinessProfile(payload: BusinessPayload) {
        val own = businessDao.getOwnBusiness()
        if (own?.id == payload.id) return

        val now = System.currentTimeMillis()
        if (payload.isDeleted || (payload.deletionScheduledAt != null && payload.deletionScheduledAt <= now)) {
            deleteBusinessDataLocally(payload.id)
            return
        }

        val existing = businessDao.getBusinessById(payload.id)
        val userProvince = userProfileDao.getUserProfile()?.province
        if (!userProvince.isNullOrBlank() && !CubaGeography.sameProvince(payload.province, userProvince)) {
            return
        }

        val localImage = ImageStorageHelper.saveBase64Thumbnail(
            context,
            "biz_${payload.id}",
            payload.imageBase64
        ) ?: existing?.imagePath
        val link = payload.connectionLink.ifBlank { buildConnectionLink(payload.id) }

        businessDao.upsertBusiness(
            BusinessEntity(
                id = payload.id,
                isOwnBusiness = false,
                name = payload.name,
                province = payload.province,
                municipality = payload.municipality,
                address = payload.address,
                latitude = payload.latitude,
                longitude = payload.longitude,
                phone = payload.phone,
                category = payload.category,
                description = payload.description,
                imagePath = localImage,
                connectionLink = link,
                updatedAt = payload.updatedAt,
                deletionScheduledAt = payload.deletionScheduledAt,
                isDeleted = false
            )
        )
    }

    override suspend fun onRemoteJobOffer(payload: JobOfferPayload) {
        val own = businessDao.getOwnBusiness()
        if (own?.id == payload.businessId) return
        val biz = businessDao.getBusinessById(payload.businessId)
        if (biz != null && (biz.isDeleted || (biz.deletionScheduledAt != null && biz.deletionScheduledAt <= System.currentTimeMillis()))) {
            return
        }
        val userProvince = userProfileDao.getUserProfile()?.province
        val offerProvince = payload.province.ifBlank { biz?.province.orEmpty() }
        if (!userProvince.isNullOrBlank() && offerProvince.isNotBlank() &&
            !CubaGeography.sameProvince(offerProvince, userProvince)
        ) {
            return
        }

        val existing = jobOfferDao.getOfferById(payload.id)
        val entity = JobOfferEntity(
            id = payload.id,
            businessId = payload.businessId,
            businessName = payload.businessName,
            businessCategory = payload.businessCategory,
            title = payload.title,
            description = payload.description,
            address = payload.address,
            latitude = payload.latitude,
            longitude = payload.longitude,
            phone = payload.phone,
            createdAt = payload.createdAt,
            isCancelled = payload.isCancelled,
            cancelledAt = payload.cancelledAt
        )
        jobOfferDao.upsertOffer(entity)

        if (existing == null && !entity.isCancelled) {
            triggerUserJobAlertIfSubscribed(entity, offerProvince)
        }
    }

    override suspend fun onRemoteProduct(payload: ProductPayload) {
        val own = businessDao.getOwnBusiness()
        if (own?.id == payload.businessId) return
        val biz = businessDao.getBusinessById(payload.businessId)
        if (biz != null && (biz.isDeleted || (biz.deletionScheduledAt != null && biz.deletionScheduledAt <= System.currentTimeMillis()))) {
            return
        }
        val userProvince = userProfileDao.getUserProfile()?.province
        val prodProvince = payload.province.ifBlank { biz?.province.orEmpty() }
        if (!userProvince.isNullOrBlank() && prodProvince.isNotBlank() &&
            !CubaGeography.sameProvince(prodProvince, userProvince)
        ) {
            return
        }

        val existing = productDao.getProductById(payload.id)
        val savedPaths = payload.imageBase64List.mapIndexedNotNull { idx, b64 ->
            ImageStorageHelper.saveBase64Thumbnail(context, "prod_${payload.id}_$idx", b64)
        }
        val pathsJoined = if (savedPaths.isNotEmpty()) {
            savedPaths.joinToString(IMAGE_DELIMITER)
        } else {
            existing?.imagePathsJoined ?: ""
        }

        val entity = ProductEntity(
            id = payload.id,
            businessId = payload.businessId,
            businessName = payload.businessName,
            businessAddress = payload.businessAddress,
            businessLatitude = payload.businessLatitude,
            businessLongitude = payload.businessLongitude,
            businessPhone = payload.businessPhone,
            title = payload.title,
            description = payload.description,
            priceText = payload.priceText,
            category = payload.category,
            otherCategoryDetail = payload.otherCategoryDetail,
            measureUnit = payload.measureUnit,
            measureValue = payload.measureValue,
            imagePathsJoined = pathsJoined,
            ratingSum = maxOf(payload.ratingSum, existing?.ratingSum ?: 0),
            ratingCount = maxOf(payload.ratingCount, existing?.ratingCount ?: 0),
            averageRating = if (payload.ratingCount >= (existing?.ratingCount ?: 0)) {
                payload.averageRating
            } else {
                existing?.averageRating ?: payload.averageRating
            },
            isDeleted = payload.isDeleted,
            createdAt = payload.createdAt,
            updatedAt = payload.updatedAt
        )
        productDao.upsertProduct(entity)
    }

    override suspend fun onRemoteProductInteraction(payload: ProductInteractionPayload) {
        val own = businessDao.getOwnBusiness() ?: return
        if (own.id != payload.businessId) return

        val product = productDao.getProductById(payload.productId) ?: return
        val newSum = product.ratingSum + payload.rating
        val newCount = product.ratingCount + 1
        val newAvg = newSum.toFloat() / newCount.toFloat()

        val updated = product.copy(
            ratingSum = newSum,
            ratingCount = newCount,
            averageRating = newAvg,
            updatedAt = System.currentTimeMillis()
        )
        productDao.upsertProduct(updated)
        reviewDao.insertReview(
            ProductReviewEntity(
                id = payload.reviewId,
                productId = payload.productId,
                businessId = payload.businessId,
                authorName = payload.authorName,
                rating = payload.rating,
                comment = payload.comment,
                createdAt = payload.createdAt
            )
        )
        recordStoreRatingSnapshot(own.id)
        publishProductWithThumbnails(updated, own.province)

        createBusinessReviewNotification(
            reviewId = payload.reviewId,
            productId = payload.productId,
            productTitle = payload.productTitle,
            businessName = own.name,
            authorName = payload.authorName,
            rating = payload.rating,
            comment = payload.comment
        )
    }

    private suspend fun publishProductWithThumbnails(product: ProductEntity, province: String = "") {
        val thumbs = product.imagePathsJoined
            .split(IMAGE_DELIMITER)
            .filter { it.isNotBlank() }
            .take(3)
            .mapNotNull { ImageStorageHelper.encodeThumbnailBase64(it) }

        enqueueProductSync(
            ProductPayload(
                id = product.id,
                businessId = product.businessId,
                businessName = product.businessName,
                businessAddress = product.businessAddress,
                businessLatitude = product.businessLatitude,
                businessLongitude = product.businessLongitude,
                businessPhone = product.businessPhone,
                title = product.title,
                description = product.description,
                priceText = product.priceText,
                category = product.category,
                otherCategoryDetail = product.otherCategoryDetail,
                measureUnit = product.measureUnit,
                measureValue = product.measureValue,
                imageBase64List = thumbs,
                ratingSum = product.ratingSum,
                ratingCount = product.ratingCount,
                averageRating = product.averageRating,
                isDeleted = product.isDeleted,
                createdAt = product.createdAt,
                updatedAt = product.updatedAt,
                province = province
            )
        )
    }

    private suspend fun recordStoreRatingSnapshot(businessId: String) {
        val products = productDao.observeProductsForBusiness(businessId).first()
        val rated = products.filter { it.ratingCount > 0 }
        if (rated.isNotEmpty()) {
            val totalSum = rated.sumOf { it.ratingSum }
            val totalCount = rated.sumOf { it.ratingCount }
            val storeAvg = if (totalCount > 0) totalSum.toFloat() / totalCount.toFloat() else 0f
            ratingHistoryDao.insertSnapshot(
                StoreRatingHistoryEntity(
                    businessId = businessId,
                    averageRating = storeAvg,
                    recordedAt = System.currentTimeMillis()
                )
            )
        }
    }

    private suspend fun createBusinessReviewNotification(
        reviewId: String,
        productId: String,
        productTitle: String,
        businessName: String,
        authorName: String,
        rating: Int,
        comment: String
    ) {
        val stars = "★".repeat(rating.coerceIn(1, 5))
        val msg = if (comment.isNotBlank()) {
            "$authorName calificó \"$productTitle\" ($stars): \"$comment\""
        } else {
            "$authorName calificó \"$productTitle\" con $stars"
        }
        val title = "Nueva valoración en $productTitle"
        notificationDao.insertNotification(
            AppNotificationEntity(
                id = "rev_$reviewId",
                ecosystem = ECOSYSTEM_BUSINESS,
                title = title,
                message = msg,
                businessName = businessName,
                offerTitle = productTitle,
                address = "",
                latitude = null,
                longitude = null,
                phone = "",
                referenceId = productId,
                isRead = false,
                createdAt = System.currentTimeMillis()
            )
        )
        pushNotifier.showPushNotification(title, msg)
    }

    private suspend fun triggerUserJobAlertIfSubscribed(offer: JobOfferEntity, offerProvince: String = "") {
        val user = userProfileDao.getUserProfile() ?: return
        if (!user.alertsEnabled) return
        val resolvedProvince = offerProvince.ifBlank {
            businessDao.getBusinessById(offer.businessId)?.province.orEmpty()
        }
        if (resolvedProvince.isNotBlank() && !CubaGeography.sameProvince(resolvedProvince, user.province)) {
            return
        }
        val sub = alertSubDao.getSubscription(offer.businessId) ?: return

        val title = "Nueva oferta en ${sub.businessName}"
        val msg = "${offer.title} — ${offer.address}"
        notificationDao.insertNotification(
            AppNotificationEntity(
                id = "alert_${offer.id}",
                ecosystem = ECOSYSTEM_USER,
                title = title,
                message = msg,
                businessName = offer.businessName,
                offerTitle = offer.title,
                address = offer.address,
                latitude = offer.latitude,
                longitude = offer.longitude,
                phone = offer.phone,
                referenceId = offer.id,
                isRead = false,
                createdAt = System.currentTimeMillis()
            )
        )
        pushNotifier.showPushNotification(title, msg)
    }

    private fun JobOfferEntity.toPayload(province: String = "") = JobOfferPayload(
        id = id,
        businessId = businessId,
        businessName = businessName,
        businessCategory = businessCategory,
        title = title,
        description = description,
        address = address,
        latitude = latitude,
        longitude = longitude,
        phone = phone,
        createdAt = createdAt,
        isCancelled = isCancelled,
        cancelledAt = cancelledAt,
        province = province
    )

    private fun BusinessEntity.toPayload(
        imageBase64: String?,
        isDeletedOverride: Boolean = isDeleted
    ) = BusinessPayload(
        id = id,
        name = name,
        province = province,
        municipality = municipality,
        address = address,
        latitude = latitude,
        longitude = longitude,
        phone = phone,
        category = category,
        description = description,
        imageBase64 = imageBase64,
        connectionLink = connectionLink,
        updatedAt = updatedAt,
        deletionScheduledAt = deletionScheduledAt,
        isDeleted = isDeletedOverride
    )

    companion object {
        private const val TAG = "CubaConectaRepo"
        private const val SYNC_RETRY_INTERVAL_MS = 12_000L
        const val ENTITY_BUSINESS_PROFILE = "BUSINESS_PROFILE"
        const val ENTITY_BUSINESS_PROFILE_PROV = "BUSINESS_PROFILE_PROV"
        const val ENTITY_JOB_OFFER = "JOB_OFFER"
        const val ENTITY_PRODUCT = "PRODUCT"
        const val ENTITY_INTERACTION = "PRODUCT_INTERACTION"

        const val IMAGE_DELIMITER = "|||"
        const val ECOSYSTEM_BUSINESS = "BUSINESS"
        const val ECOSYSTEM_USER = "USER"
        const val ACCOUNT_DELETION_GRACE_DAYS = 15L
        const val ACCOUNT_DELETION_GRACE_MS = ACCOUNT_DELETION_GRACE_DAYS * 24L * 60L * 60L * 1000L
        const val ACCOUNT_DELETION_REF = "account_deletion_pending"
        const val ACCOUNT_DELETION_NOTIF_ID = "biz_account_deletion_warning"
        const val ACCOUNT_DELETION_MESSAGE =
            "Su cuenta será eliminada permanentemente dentro de 15 días. Si desea recuperar su cuenta, pulse recuperar."
    }
}
