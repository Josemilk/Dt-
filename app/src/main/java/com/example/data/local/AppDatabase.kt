package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BusinessEntity::class,
        JobOfferEntity::class,
        ProductEntity::class,
        ProductReviewEntity::class,
        StoreRatingHistoryEntity::class,
        UserProfileEntity::class,
        JobAlertSubscriptionEntity::class,
        SavedHistoryItemEntity::class,
        AppNotificationEntity::class,
        FollowedBusinessEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun businessDao(): BusinessDao
    abstract fun jobOfferDao(): JobOfferDao
    abstract fun productDao(): ProductDao
    abstract fun productReviewDao(): ProductReviewDao
    abstract fun storeRatingHistoryDao(): StoreRatingHistoryDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun jobAlertSubscriptionDao(): JobAlertSubscriptionDao
    abstract fun savedHistoryDao(): SavedHistoryDao
    abstract fun notificationDao(): NotificationDao
    abstract fun followedBusinessDao(): FollowedBusinessDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cubaconecta_local.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
