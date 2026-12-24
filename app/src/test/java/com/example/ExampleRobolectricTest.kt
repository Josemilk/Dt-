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

    @Test
    fun `province matching is accent and case insensitive`() {
        assertEquals("pinar_del_rio", com.example.data.CubaGeography.provinceSlug("Pinar del Río"))
        assertTrue(com.example.data.CubaGeography.sameProvince("Pinar del Rio", "Pinar del Río"))
        assertTrue(!com.example.data.CubaGeography.sameProvince("Pinar del Río", "La Habana"))
    }

    @Test
    fun `offline business registration queues with province topic, deduplicates edits, and flushes on reconnect`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

        var online = false
        val publishedTopics = mutableListOf<String>()
        val fakeMqtt = object : MqttTlsManager(scope) {
            override fun isConnected(): Boolean = online
            override fun connectIfNeeded() = Unit
            override suspend fun refreshSubscriptions() = Unit
            override suspend fun publishNow(topic: String, json: String, retained: Boolean): Boolean {
                if (!online) return false
                publishedTopics.add(topic)
                return true
            }
        }

        val repo = CubaConectaRepository(
            context = context,
            db = db,
            mqttManager = fakeMqtt,
            pushNotifier = LocalPushNotifier(context),
            appScope = scope
        )

        try {
            // Register business while offline
            val biz = repo.saveOwnBusiness(
                name = "Bodega Viñales",
                province = "Pinar del Río",
                municipality = "Viñales",
                address = "Calle Salvador Cisneros #5",
                latitude = 22.61,
                longitude = -83.71,
                phone = "+53 51112233",
                category = "Comercio de venta de alimentos",
                description = "Víveres frescos",
                imagePath = null
            )

            val pendingAfterCreate = repo.getPendingSyncOperations()
            assertEquals(2, pendingAfterCreate.size)
            assertTrue(
                pendingAfterCreate.any {
                    it.topic == "cubaconecta/v1/provinces/pinar_del_rio/businesses/${biz.id}/profile"
                }
            )

            // Update same business while still offline -> should deduplicate cleanly
            repo.saveOwnBusiness(
                name = "Bodega Viñales Plus",
                province = "Pinar del Río",
                municipality = "Viñales",
                address = "Calle Salvador Cisneros #5",
                latitude = 22.61,
                longitude = -83.71,
                phone = "+53 51112233",
                category = "Comercio de venta de alimentos",
                description = "Víveres y frutas",
                imagePath = null
            )

            val pendingAfterEdit = repo.getPendingSyncOperations()
            assertEquals(2, pendingAfterEdit.size)
            assertTrue(pendingAfterEdit.all { it.payloadJson.contains("Bodega Viñales Plus") })
            assertTrue(publishedTopics.isEmpty())

            // Connection returns -> flush uploads both queued topics and clears queue
            online = true
            val flushed = repo.flushPendingSyncQueue()
            assertEquals(2, flushed)
            assertTrue(repo.getPendingSyncOperations().isEmpty())
            assertTrue(
                publishedTopics.contains(
                    "cubaconecta/v1/provinces/pinar_del_rio/businesses/${biz.id}/profile"
                )
            )
        } finally {
            scope.cancel()
            db.close()
        }
    }

    @Test
    fun `remote business profiles persist only for the user registered province`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        val fakeMqtt = object : MqttTlsManager(scope) {
            override fun isConnected(): Boolean = false
            override fun connectIfNeeded() = Unit
            override suspend fun refreshSubscriptions() = Unit
            override suspend fun publishNow(topic: String, json: String, retained: Boolean): Boolean = false
        }
        val repo = CubaConectaRepository(
            context = context,
            db = db,
            mqttManager = fakeMqtt,
            pushNotifier = LocalPushNotifier(context),
            appScope = scope
        )

        try {
            repo.saveUserProfile(
                name = "Laura",
                province = "Pinar del Río",
                municipality = "Viñales",
                phone = "+53 54445566",
                profession = "Dependienta"
            )

            // Same province -> permanently saved
            repo.onRemoteBusinessProfile(
                com.example.data.mqtt.BusinessPayload(
                    id = "biz_pinar",
                    name = "Mercado Pinar",
                    province = "Pinar del Rio",
                    municipality = "Pinar del Río",
                    address = "Martí #10",
                    latitude = null,
                    longitude = null,
                    phone = "+53 50000001",
                    category = "Comercio de venta de alimentos",
                    description = "Alimentos",
                    updatedAt = 1_700_000_000_000L
                )
            )

            // Different province -> ignored
            repo.onRemoteBusinessProfile(
                com.example.data.mqtt.BusinessPayload(
                    id = "biz_habana",
                    name = "Tienda Habana",
                    province = "La Habana",
                    municipality = "Playa",
                    address = "5ta Avenida",
                    latitude = null,
                    longitude = null,
                    phone = "+53 50000002",
                    category = "Comercio de venta de alimentos",
                    description = "Alimentos",
                    updatedAt = 1_700_000_000_000L
                )
            )

            val saved = repo.observeAllBusinesses().first()
            assertEquals(1, saved.size)
            assertEquals("biz_pinar", saved.first().id)
        } finally {
            scope.cancel()
            db.close()
        }
    }
}


