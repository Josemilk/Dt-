package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CubaConectaRepository
import com.example.data.local.AppDatabase
import com.example.data.mqtt.MqttTlsManager
import com.example.notifications.LocalPushNotifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())
    }

    @Test
    fun `business account deletion schedules 15 days, notifies, allows restore, and purges after 15 days`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val repo = CubaConectaRepository(
            context = context,
            db = db,
            mqttManager = MqttTlsManager(scope),
            pushNotifier = LocalPushNotifier(context),
            appScope = scope
        )

        try {
            val biz = repo.saveOwnBusiness(
                name = "Panadería Sol",
                province = "La Habana",
                municipality = "Playa",
                address = "Calle 42 #10",
                latitude = 23.11,
                longitude = -82.42,
                phone = "+53 51234567",
                category = "Comercio de venta de alimentos",
                description = "Pan fresco diario",
                imagePath = null
            )
            repo.publishOrUpdateJobOffer(title = "Panadero", description = "Turno mañana")

            val baseTime = 1_700_000_000_000L
            val scheduledAt = repo.scheduleOwnBusinessDeletion(nowMs = baseTime)
            assertEquals(baseTime + CubaConectaRepository.ACCOUNT_DELETION_GRACE_MS, scheduledAt)

            // Notification is reflected in business notifications
            val notifications = repo.observeNotifications(CubaConectaRepository.ECOSYSTEM_BUSINESS).first()
            val deletionNotif = notifications.firstOrNull { it.referenceId == CubaConectaRepository.ACCOUNT_DELETION_REF }
            assertNotNull(deletionNotif)
            assertEquals(CubaConectaRepository.ACCOUNT_DELETION_MESSAGE, deletionNotif?.message)

            // Restoring account before 15 days keeps account and clears notification
            val restored = repo.restoreOwnBusinessAccount(nowMs = baseTime + 3_600_000L)
            assertTrue(restored)
            assertNull(repo.observeOwnBusiness().first()?.deletionScheduledAt)
            assertTrue(repo.observeAllBusinesses().first().any { it.id == biz.id })
            assertTrue(
                repo.observeNotifications(CubaConectaRepository.ECOSYSTEM_BUSINESS).first()
                    .none { it.referenceId == CubaConectaRepository.ACCOUNT_DELETION_REF }
            )

            // Schedule again and verify it stays active at 14 days
            val scheduledAgain = repo.scheduleOwnBusinessDeletion(nowMs = baseTime)!!
            repo.purgeExpiredBusinessDeletions(nowMs = baseTime + 14L * 24L * 60L * 60L * 1000L)
            assertTrue(repo.observeAllBusinesses().first().any { it.id == biz.id })

            // After 15 days pass with no recovery, business and its offers are permanently removed
            val purgedCount = repo.purgeExpiredBusinessDeletions(nowMs = scheduledAgain + 1L)
            assertEquals(1, purgedCount)
            assertNull(repo.observeOwnBusiness().first())
            assertTrue(repo.observeAllBusinesses().first().none { it.id == biz.id })
            assertTrue(repo.observeAllActiveOffers().first().none { it.businessId == biz.id })
        } finally {
            scope.cancel()
            db.close()
        }
    }

    @Test
    fun `user account deletion clears profile and saved data`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val repo = CubaConectaRepository(
            context = context,
            db = db,
            mqttManager = MqttTlsManager(scope),
            pushNotifier = LocalPushNotifier(context),
            appScope = scope
        )

        try {
            repo.saveUserProfile(
                name = "Carlos Pérez",
                province = "La Habana",
                municipality = "Vedado",
                phone = "+53 52345678",
                profession = "Electricista"
            )
            assertNotNull(repo.observeUserProfile().first())

            repo.deleteUserAccount()
            assertNull(repo.observeUserProfile().first())
            assertTrue(repo.observeSavedHistory().first().isEmpty())
            assertTrue(repo.observeFollowedBusinessIds().first().isEmpty())
        } finally {
            scope.cancel()
            db.close()
        }
    }
}

