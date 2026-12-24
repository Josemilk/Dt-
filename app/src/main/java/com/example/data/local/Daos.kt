package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BusinessDao {
    @Query("SELECT * FROM businesses WHERE isOwnBusiness = 1 AND isDeleted = 0 LIMIT 1")
    fun observeOwnBusiness(): Flow<BusinessEntity?>

    @Query("SELECT * FROM businesses WHERE isOwnBusiness = 1 AND isDeleted = 0 LIMIT 1")
    suspend fun getOwnBusiness(): BusinessEntity?

    @Query("SELECT * FROM businesses WHERE isDeleted = 0 ORDER BY updatedAt DESC")
    fun observeAllBusinesses(): Flow<List<BusinessEntity>>

    @Query("SELECT * FROM businesses WHERE category = :category AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun observeBusinessesByCategory(category: String): Flow<List<BusinessEntity>>

    @Query("SELECT * FROM businesses WHERE id = :id LIMIT 1")
    suspend fun getBusinessById(id: String): BusinessEntity?

    @Query("SELECT * FROM businesses WHERE deletionScheduledAt IS NOT NULL AND deletionScheduledAt <= :nowMs")
    suspend fun getExpiredScheduledBusinesses(nowMs: Long): List<BusinessEntity>

    @Query("UPDATE businesses SET deletionScheduledAt = :scheduledAt WHERE id = :id")
    suspend fun updateDeletionSchedule(id: String, scheduledAt: Long?)

    @Query("DELETE FROM businesses WHERE id = :id")
    suspend fun deleteBusinessById(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBusiness(business: BusinessEntity)
}

@Dao
interface JobOfferDao {
    @Query("SELECT * FROM job_offers WHERE businessId = :businessId AND isCancelled = 0 ORDER BY createdAt DESC")
    fun observeActiveOffersForBusiness(businessId: String): Flow<List<JobOfferEntity>>

    @Query("SELECT * FROM job_offers WHERE businessId = :businessId AND isCancelled = 1 ORDER BY cancelledAt DESC")
    fun observeCancelledOffersForBusiness(businessId: String): Flow<List<JobOfferEntity>>

    @Query("SELECT * FROM job_offers WHERE isCancelled = 0 ORDER BY createdAt DESC")
    fun observeAllActiveOffers(): Flow<List<JobOfferEntity>>

    @Query("SELECT * FROM job_offers WHERE id = :id LIMIT 1")
    suspend fun getOfferById(id: String): JobOfferEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOffer(offer: JobOfferEntity)

    @Query("UPDATE job_offers SET isCancelled = 1, cancelledAt = :cancelledAt WHERE id = :offerId")
    suspend fun cancelOffer(offerId: String, cancelledAt: Long)

    @Query("DELETE FROM job_offers WHERE businessId = :businessId AND isCancelled = 1")
    suspend fun clearCancelledOffers(businessId: String)

    @Query("DELETE FROM job_offers WHERE businessId = :businessId")
    suspend fun deleteOffersForBusiness(businessId: String)
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products WHERE businessId = :businessId AND isDeleted = 0 ORDER BY updatedAt DESC")
    fun observeProductsForBusiness(businessId: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE isDeleted = 0 ORDER BY updatedAt DESC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: String): ProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: ProductEntity)

    @Query("UPDATE products SET isDeleted = 1, updatedAt = :updatedAt WHERE id = :productId")
    suspend fun softDeleteProduct(productId: String, updatedAt: Long)

    @Query("DELETE FROM products WHERE businessId = :businessId")
    suspend fun deleteProductsForBusiness(businessId: String)
}

@Dao
interface ProductReviewDao {
    @Query("SELECT * FROM product_reviews WHERE businessId = :businessId ORDER BY createdAt DESC")
    fun observeReviewsForBusiness(businessId: String): Flow<List<ProductReviewEntity>>

    @Query("SELECT * FROM product_reviews WHERE productId = :productId ORDER BY createdAt DESC")
    fun observeReviewsForProduct(productId: String): Flow<List<ProductReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ProductReviewEntity)

    @Query("DELETE FROM product_reviews WHERE productId = :productId")
    suspend fun clearCommentsForProduct(productId: String)

    @Query("DELETE FROM product_reviews WHERE businessId = :businessId")
    suspend fun clearCommentsForBusiness(businessId: String)
}

@Dao
interface StoreRatingHistoryDao {
    @Query("SELECT * FROM store_rating_history WHERE businessId = :businessId ORDER BY recordedAt ASC")
    fun observeHistoryForBusiness(businessId: String): Flow<List<StoreRatingHistoryEntity>>

    @Insert
    suspend fun insertSnapshot(snapshot: StoreRatingHistoryEntity)

    @Query("DELETE FROM store_rating_history WHERE businessId = :businessId")
    suspend fun clearHistoryForBusiness(businessId: String)
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 'local_user' LIMIT 1")
    fun observeUserProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 'local_user' LIMIT 1")
    suspend fun getUserProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    @Query("UPDATE user_profile SET alertsEnabled = :enabled WHERE id = 'local_user'")
    suspend fun setAlertsEnabled(enabled: Boolean)

    @Query("DELETE FROM user_profile")
    suspend fun deleteUserProfile()
}

@Dao
interface JobAlertSubscriptionDao {
    @Query("SELECT * FROM job_alert_subscriptions ORDER BY businessName ASC")
    fun observeSubscriptions(): Flow<List<JobAlertSubscriptionEntity>>

    @Query("SELECT * FROM job_alert_subscriptions WHERE businessId = :businessId LIMIT 1")
    suspend fun getSubscription(businessId: String): JobAlertSubscriptionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<JobAlertSubscriptionEntity>)

    @Query("DELETE FROM job_alert_subscriptions")
    suspend fun clearAll()

    @Query("DELETE FROM job_alert_subscriptions WHERE businessId = :businessId")
    suspend fun deleteSubscriptionForBusiness(businessId: String)
}

@Dao
interface SavedHistoryDao {
    @Query("SELECT * FROM saved_history_items ORDER BY savedAt DESC")
    fun observeSavedItems(): Flow<List<SavedHistoryItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveItem(item: SavedHistoryItemEntity)

    @Query("DELETE FROM saved_history_items WHERE id = :id")
    suspend fun deleteItem(id: String)

    @Query("DELETE FROM saved_history_items WHERE businessId = :businessId")
    suspend fun deleteItemsForBusiness(businessId: String)

    @Query("DELETE FROM saved_history_items")
    suspend fun clearAll()
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM app_notifications WHERE ecosystem = :ecosystem ORDER BY createdAt DESC")
    fun observeNotifications(ecosystem: String): Flow<List<AppNotificationEntity>>

    @Query("SELECT COUNT(*) FROM app_notifications WHERE ecosystem = :ecosystem AND isRead = 0")
    fun observeUnreadCount(ecosystem: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotificationEntity)

    @Query("UPDATE app_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markAsRead(id: String)

    @Query("DELETE FROM app_notifications WHERE id = :id")
    suspend fun deleteNotificationById(id: String)

    @Query("DELETE FROM app_notifications WHERE ecosystem = :ecosystem")
    suspend fun clearNotifications(ecosystem: String)
}

@Dao
interface FollowedBusinessDao {
    @Query("SELECT * FROM followed_businesses ORDER BY followedAt DESC")
    fun observeFollowedBusinesses(): Flow<List<FollowedBusinessEntity>>

    @Query("SELECT businessId FROM followed_businesses")
    fun observeFollowedBusinessIds(): Flow<List<String>>

    @Query("SELECT businessId FROM followed_businesses")
    suspend fun getFollowedBusinessIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun followBusiness(item: FollowedBusinessEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun followAll(items: List<FollowedBusinessEntity>)

    @Query("DELETE FROM followed_businesses WHERE businessId = :businessId")
    suspend fun unfollowBusiness(businessId: String)

    @Query("DELETE FROM followed_businesses")
    suspend fun clearAll()
}

@Dao
interface PendingSyncDao {
    @Query("SELECT * FROM pending_sync_operations ORDER BY createdAt ASC")
    fun observePendingOperations(): Flow<List<PendingSyncOperationEntity>>

    @Query("SELECT COUNT(*) FROM pending_sync_operations")
    fun observePendingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM pending_sync_operations WHERE entityType IN ('BUSINESS_PROFILE', 'BUSINESS_PROFILE_PROV')")
    fun observePendingBusinessCount(): Flow<Int>

    @Query("SELECT * FROM pending_sync_operations ORDER BY createdAt ASC")
    suspend fun getPendingOperations(): List<PendingSyncOperationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueue(operation: PendingSyncOperationEntity)

    @Query("DELETE FROM pending_sync_operations WHERE dedupeKey = :dedupeKey")
    suspend fun deleteByKey(dedupeKey: String)

    @Query("UPDATE pending_sync_operations SET attempts = attempts + 1, lastError = :error WHERE dedupeKey = :dedupeKey")
    suspend fun recordFailure(dedupeKey: String, error: String)

    @Query("DELETE FROM pending_sync_operations")
    suspend fun clearAll()
}

