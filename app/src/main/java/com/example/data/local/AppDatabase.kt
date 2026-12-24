package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
        FollowedBusinessEntity::class,
        PendingSyncOperationEntity::class
    ],
    version = 4,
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
    abstract fun pendingSyncDao(): PendingSyncDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `pending_sync_operations` (
                        `dedupeKey` TEXT NOT NULL,
                        `entityType` TEXT NOT NULL,
                        `entityId` TEXT NOT NULL,
                        `province` TEXT NOT NULL,
                        `topic` TEXT NOT NULL,
                        `payloadJson` TEXT NOT NULL,
                        `retained` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `attempts` INTEGER NOT NULL,
                        `lastError` TEXT,
                        PRIMARY KEY(`dedupeKey`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cubaconecta_local.db"
                )
                    .addMigrations(MIGRATION_3_4)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
