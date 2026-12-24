package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "businesses")
data class BusinessEntity(
    @PrimaryKey val id: String,
    val isOwnBusiness: Boolean,
    val name: String,
    val province: String,
    val municipality: String,
    val address: String,
    val latitude: Double?,
    val longitude: Double?,
    val phone: String,
    val category: String,
    val description: String,
    val imagePath: String? = null,
    val connectionLink: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
    val deletionScheduledAt: Long? = null,
    val isDeleted: Boolean = false
)

@Entity(tableName = "followed_businesses")
data class FollowedBusinessEntity(
    @PrimaryKey val businessId: String,
    val businessName: String,
    val connectionLink: String,
    val followedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "job_offers")
data class JobOfferEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val businessName: String,
    val businessCategory: String,
    val title: String,
    val description: String,
    val address: String,
    val latitude: Double?,
    val longitude: Double?,
    val phone: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isCancelled: Boolean = false,
    val cancelledAt: Long? = null
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val businessId: String,
    val businessName: String,
    val businessAddress: String,
    val businessLatitude: Double?,
    val businessLongitude: Double?,
    val businessPhone: String,
    val title: String,
    val description: String,
    val priceText: String,
    val category: String,
    val otherCategoryDetail: String,
    val measureUnit: String,
    val measureValue: String,
    val imagePathsJoined: String,
    val ratingSum: Int = 0,
    val ratingCount: Int = 0,
    val averageRating: Float = 0f,
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "product_reviews")
data class ProductReviewEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val businessId: String,
    val authorName: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "store_rating_history")
data class StoreRatingHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val businessId: String,
    val averageRating: Float,
    val recordedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: String = "local_user",
    val name: String,
    val province: String,
    val municipality: String,
    val phone: String,
    val profession: String,
    val alertsEnabled: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "job_alert_subscriptions")
data class JobAlertSubscriptionEntity(
    @PrimaryKey val businessId: String,
    val businessName: String,
    val subscribedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_history_items")
data class SavedHistoryItemEntity(
    @PrimaryKey val id: String,
    val itemType: String, // "OFFER" or "PRODUCT"
    val referenceId: String,
    val businessId: String,
    val businessName: String,
    val title: String,
    val subtitle: String,
    val address: String,
    val latitude: Double?,
    val longitude: Double?,
    val phone: String,
    val badgeText: String,
    val imagePath: String? = null,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_notifications")
data class AppNotificationEntity(
    @PrimaryKey val id: String,
    val ecosystem: String, // "BUSINESS" or "USER"
    val title: String,
    val message: String,
    val businessName: String,
    val offerTitle: String,
    val address: String,
    val latitude: Double?,
    val longitude: Double?,
    val phone: String,
    val referenceId: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "pending_sync_operations")
data class PendingSyncOperationEntity(
    @PrimaryKey val dedupeKey: String,
    val entityType: String, // "BUSINESS_PROFILE", "BUSINESS_PROFILE_PROV", "JOB_OFFER", "PRODUCT", "PRODUCT_INTERACTION"
    val entityId: String,
    val province: String = "",
    val topic: String,
    val payloadJson: String,
    val retained: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val attempts: Int = 0,
    val lastError: String? = null
)

