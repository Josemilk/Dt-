package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.CubaConectaApp
import com.example.data.CubaConectaRepository
import com.example.data.CubaGeography
import com.example.data.local.AppNotificationEntity
import com.example.data.local.BusinessEntity
import com.example.data.local.FollowedBusinessEntity
import com.example.data.local.JobAlertSubscriptionEntity
import com.example.data.local.JobOfferEntity
import com.example.data.local.ProductEntity
import com.example.data.local.ProductReviewEntity
import com.example.data.local.SavedHistoryItemEntity
import com.example.data.local.StoreRatingHistoryEntity
import com.example.data.local.UserProfileEntity
import com.example.data.mqtt.MqttConnectionState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CubaConectaViewModel(application: Application) : AndroidViewModel(application) {

    private val repo: CubaConectaRepository = (application as CubaConectaApp).repository

    val mqttState: StateFlow<MqttConnectionState> = repo.mqttState

    val ownBusiness: StateFlow<BusinessEntity?> = repo.observeOwnBusiness()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allBusinesses: StateFlow<List<BusinessEntity>> = repo.observeAllBusinesses()
        .map { list ->
            val now = System.currentTimeMillis()
            list.filter { !it.isDeleted && (it.deletionScheduledAt == null || it.deletionScheduledAt > now) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ownActiveOffers: StateFlow<List<JobOfferEntity>> = ownBusiness
        .flatMapLatest { biz ->
            if (biz == null) flowOf(emptyList()) else repo.observeActiveOffersForBusiness(biz.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ownCancelledOffers: StateFlow<List<JobOfferEntity>> = ownBusiness
        .flatMapLatest { biz ->
            if (biz == null) flowOf(emptyList()) else repo.observeCancelledOffersForBusiness(biz.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ownProducts: StateFlow<List<ProductEntity>> = ownBusiness
        .flatMapLatest { biz ->
            if (biz == null) flowOf(emptyList()) else repo.observeProductsForBusiness(biz.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ownBusinessReviews: StateFlow<List<ProductReviewEntity>> = ownBusiness
        .flatMapLatest { biz ->
            if (biz == null) flowOf(emptyList()) else repo.observeReviewsForBusiness(biz.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ownStoreRatingHistory: StateFlow<List<StoreRatingHistoryEntity>> = ownBusiness
        .flatMapLatest { biz ->
            if (biz == null) flowOf(emptyList()) else repo.observeStoreRatingHistory(biz.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val businessNotifications: StateFlow<List<AppNotificationEntity>> =
        repo.observeNotifications(CubaConectaRepository.ECOSYSTEM_BUSINESS)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val businessUnreadCount: StateFlow<Int> =
        repo.observeUnreadCount(CubaConectaRepository.ECOSYSTEM_BUSINESS)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // User Ecosystem Flows
    val userProfile: StateFlow<UserProfileEntity?> = repo.observeUserProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val provinceBusinesses: StateFlow<List<BusinessEntity>> =
        combine(allBusinesses, userProfile) { businesses, profile ->
            val targetProvince = profile?.province
            if (targetProvince.isNullOrBlank()) {
                emptyList()
            } else {
                businesses.filter { CubaGeography.sameProvince(it.province, targetProvince) }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allActiveOffers: StateFlow<List<JobOfferEntity>> = repo.observeAllActiveOffers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val provinceActiveOffers: StateFlow<List<JobOfferEntity>> =
        combine(allActiveOffers, provinceBusinesses) { offers, businesses ->
            val ids = businesses.map { it.id }.toSet()
            offers.filter { it.businessId in ids }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProducts: StateFlow<List<ProductEntity>> = repo.observeAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val provinceProducts: StateFlow<List<ProductEntity>> =
        combine(allProducts, provinceBusinesses) { products, businesses ->
            val ids = businesses.map { it.id }.toSet()
            products.filter { it.businessId in ids }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pendingSyncCount: StateFlow<Int> = repo.observePendingSyncCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pendingBusinessSyncCount: StateFlow<Int> = repo.observePendingBusinessSyncCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val jobAlertSubscriptions: StateFlow<List<JobAlertSubscriptionEntity>> =
        repo.observeJobAlertSubscriptions()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userSavedHistory: StateFlow<List<SavedHistoryItemEntity>> = repo.observeSavedHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userNotifications: StateFlow<List<AppNotificationEntity>> =
        repo.observeNotifications(CubaConectaRepository.ECOSYSTEM_USER)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userUnreadCount: StateFlow<Int> =
        repo.observeUnreadCount(CubaConectaRepository.ECOSYSTEM_USER)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val followedBusinesses: StateFlow<List<FollowedBusinessEntity>> =
        repo.observeFollowedBusinesses()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val followedBusinessIds: StateFlow<List<String>> =
        repo.observeFollowedBusinessIds()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isRefreshingMarketplace = MutableStateFlow(false)
    val isRefreshingMarketplace: StateFlow<Boolean> = _isRefreshingMarketplace.asStateFlow()

    fun observeReviewsForProduct(productId: String): StateFlow<List<ProductReviewEntity>> =
        repo.observeReviewsForProduct(productId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun observeProductsForBusiness(businessId: String): StateFlow<List<ProductEntity>> =
        repo.observeProductsForBusiness(businessId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun observeActiveOffersForBusiness(businessId: String): StateFlow<List<JobOfferEntity>> =
        repo.observeActiveOffersForBusiness(businessId)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun reconnectMqtt() = repo.reconnectMqtt()

    fun syncPendingNow() {
        viewModelScope.launch {
            repo.reconnectMqtt()
            repo.flushPendingSyncQueue()
        }
    }

    fun ensureDemoCatalogSeeded(province: String) {
        viewModelScope.launch {
            repo.ensureDemoCatalogSeeded(province)
        }
    }

    fun saveOwnBusiness(
        name: String,
        province: String,
        municipality: String,
        address: String,
        latitude: Double?,
        longitude: Double?,
        phone: String,
        category: String,
        description: String,
        imagePath: String?,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repo.saveOwnBusiness(
                name = name,
                province = province,
                municipality = municipality,
                address = address,
                latitude = latitude,
                longitude = longitude,
                phone = phone,
                category = category,
                description = description,
                imagePath = imagePath
            )
            onSaved()
        }
    }

    fun publishOrUpdateJobOffer(
        offerId: String? = null,
        title: String,
        description: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repo.publishOrUpdateJobOffer(offerId, title, description)
            onDone()
        }
    }

    fun cancelJobOffer(offerId: String) {
        viewModelScope.launch {
            repo.cancelJobOffer(offerId)
        }
    }

    fun clearBusinessHistory() {
        viewModelScope.launch {
            repo.clearBusinessHistory()
        }
    }

    fun publishOrUpdateProduct(
        productId: String? = null,
        title: String,
        description: String,
        priceText: String,
        category: String,
        otherCategoryDetail: String,
        measureUnit: String,
        measureValue: String,
        imagePaths: List<String>,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repo.publishOrUpdateProduct(
                productId = productId,
                title = title,
                description = description,
                priceText = priceText,
                category = category,
                otherCategoryDetail = otherCategoryDetail,
                measureUnit = measureUnit,
                measureValue = measureValue,
                imagePaths = imagePaths
            )
            onDone()
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            repo.deleteProduct(productId)
        }
    }

    fun clearProductCommentsKeepRating(productId: String) {
        viewModelScope.launch {
            repo.clearProductCommentsKeepRating(productId)
        }
    }

    fun saveUserProfile(
        name: String,
        province: String,
        municipality: String,
        phone: String,
        profession: String,
        onSaved: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repo.saveUserProfile(name, province, municipality, phone, profession)
            onSaved()
        }
    }

    fun setJobAlertsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.setJobAlertsEnabled(enabled)
        }
    }

    fun saveJobAlertSubscriptions(selected: List<BusinessEntity>, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repo.saveJobAlertSubscriptions(selected)
            onSaved()
        }
    }

    fun submitProductReview(
        product: ProductEntity,
        rating: Int,
        comment: String,
        onSubmitted: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repo.submitProductReview(product, rating, comment)
            onSubmitted()
        }
    }

    fun saveOfferToHistory(offer: JobOfferEntity) {
        viewModelScope.launch {
            repo.saveOfferToHistory(offer)
        }
    }

    fun saveProductToHistory(product: ProductEntity) {
        viewModelScope.launch {
            repo.saveProductToHistory(product)
        }
    }

    fun deleteSavedHistoryItem(id: String) {
        viewModelScope.launch {
            repo.deleteSavedHistoryItem(id)
        }
    }

    fun clearUserSavedHistory() {
        viewModelScope.launch {
            repo.clearUserSavedHistory()
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repo.markNotificationRead(id)
        }
    }

    fun clearBusinessNotifications() {
        viewModelScope.launch {
            repo.clearNotifications(CubaConectaRepository.ECOSYSTEM_BUSINESS)
        }
    }

    fun clearUserNotifications() {
        viewModelScope.launch {
            repo.clearNotifications(CubaConectaRepository.ECOSYSTEM_USER)
        }
    }

    fun followBusiness(business: BusinessEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.followBusiness(business)
            onDone()
        }
    }

    fun unfollowBusiness(businessId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.unfollowBusiness(businessId)
            onDone()
        }
    }

    fun followAllBusinesses(businesses: List<BusinessEntity>, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repo.followAllBusinesses(businesses)
            onDone()
        }
    }

    fun refreshUserMarketplace(onSuccess: () -> Unit) {
        if (_isRefreshingMarketplace.value) return
        viewModelScope.launch {
            _isRefreshingMarketplace.value = true
            try {
                repo.refreshMarketplaceData()
            } finally {
                _isRefreshingMarketplace.value = false
                onSuccess()
            }
        }
    }

    fun checkExpiredAccountDeletions(onPurgedOwnBusiness: () -> Unit = {}) {
        viewModelScope.launch {
            val hadOwn = ownBusiness.value != null
            repo.purgeExpiredBusinessDeletions()
            if (hadOwn && ownBusiness.value == null) {
                onPurgedOwnBusiness()
            }
        }
    }

    fun scheduleOwnBusinessDeletion(onScheduled: () -> Unit = {}) {
        viewModelScope.launch {
            repo.scheduleOwnBusinessDeletion()
            onScheduled()
        }
    }

    fun restoreOwnBusinessAccount(onRestored: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            val ok = repo.restoreOwnBusinessAccount()
            onRestored(ok)
        }
    }

    fun deleteUserAccount(onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repo.deleteUserAccount()
            onDeleted()
        }
    }
}
