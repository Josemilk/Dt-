package com.example.data.mqtt

import android.util.Log
import com.example.data.CubaGeography
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallbackExtended
import org.eclipse.paho.client.mqttv3.MqttClient
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import java.util.UUID
import javax.net.ssl.SSLSocketFactory

sealed interface MqttConnectionState {
    data object Disconnected : MqttConnectionState
    data object Connecting : MqttConnectionState
    data object Connected : MqttConnectionState
    data class Error(val message: String) : MqttConnectionState
}

interface MqttIncomingListener {
    suspend fun onRemoteBusinessProfile(payload: BusinessPayload)
    suspend fun onRemoteJobOffer(payload: JobOfferPayload)
    suspend fun onRemoteProduct(payload: ProductPayload)
    suspend fun onRemoteProductInteraction(payload: ProductInteractionPayload)
}

open class MqttTlsManager(
    private val scope: CoroutineScope,
    private val brokerUri: String = DEFAULT_TLS_BROKER
) {
    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val businessAdapter = moshi.adapter(BusinessPayload::class.java)
    private val offerAdapter = moshi.adapter(JobOfferPayload::class.java)
    private val productAdapter = moshi.adapter(ProductPayload::class.java)
    private val interactionAdapter = moshi.adapter(ProductInteractionPayload::class.java)

    private val _connectionState = MutableStateFlow<MqttConnectionState>(MqttConnectionState.Disconnected)
    val connectionState: StateFlow<MqttConnectionState> = _connectionState.asStateFlow()

    private var client: MqttClient? = null
    private var incomingListener: MqttIncomingListener? = null
    private var onConnectedCallback: (() -> Unit)? = null
    private var ownBusinessId: String? = null
    private var userProvince: String? = null
    private val followedBusinessIds = mutableSetOf<String>()
    private var connectJob: Job? = null

    fun setIncomingListener(listener: MqttIncomingListener) {
        incomingListener = listener
    }

    fun setOnConnectedCallback(callback: () -> Unit) {
        onConnectedCallback = callback
    }

    fun updateOwnBusinessId(businessId: String?) {
        val previous = ownBusinessId
        ownBusinessId = businessId
        if (businessId != null && businessId != previous && client?.isConnected == true) {
            scope.launch(Dispatchers.IO) {
                subscribeBusinessInteractions(businessId)
            }
        }
    }

    fun updateUserProvince(province: String?) {
        val normalized = province?.trim()?.takeIf { it.isNotBlank() }
        val previous = userProvince
        userProvince = normalized
        if (normalized != null && !CubaGeography.sameProvince(normalized, previous) && client?.isConnected == true) {
            scope.launch(Dispatchers.IO) {
                subscribeProvinceTopics(normalized)
            }
        }
    }

    fun setFollowedBusinessIds(businessIds: Collection<String>) {
        synchronized(followedBusinessIds) {
            followedBusinessIds.clear()
            followedBusinessIds.addAll(businessIds)
        }
        if (client?.isConnected == true) {
            scope.launch(Dispatchers.IO) {
                businessIds.forEach { subscribeToDirectBusinessTopics(it) }
            }
        }
    }

    fun subscribeToBusinessLink(businessId: String, connectionLink: String) {
        synchronized(followedBusinessIds) {
            followedBusinessIds.add(businessId)
        }
        if (client?.isConnected == true) {
            scope.launch(Dispatchers.IO) {
                subscribeToDirectBusinessTopics(businessId)
            }
        } else {
            connectIfNeeded()
        }
    }

    open fun isConnected(): Boolean = client?.isConnected == true

    open fun connectIfNeeded() {
        if (client?.isConnected == true || _connectionState.value is MqttConnectionState.Connecting) return
        connectJob?.cancel()
        connectJob = scope.launch(Dispatchers.IO) {
            _connectionState.value = MqttConnectionState.Connecting
            try {
                val clientId = "dto_${UUID.randomUUID().toString().take(12)}"
                val mqttClient = MqttClient(brokerUri, clientId, MemoryPersistence())
                mqttClient.setCallback(object : MqttCallbackExtended {
                    override fun connectComplete(reconnect: Boolean, serverURI: String?) {
                        _connectionState.value = MqttConnectionState.Connected
                        scope.launch(Dispatchers.IO) {
                            subscribeAllTopics()
                            onConnectedCallback?.invoke()
                        }
                    }

                    override fun connectionLost(cause: Throwable?) {
                        _connectionState.value = MqttConnectionState.Disconnected
                    }

                    override fun messageArrived(topic: String, message: MqttMessage) {
                        val json = String(message.payload, Charsets.UTF_8)
                        scope.launch(Dispatchers.IO) {
                            handleIncomingMessage(topic, json)
                        }
                    }

                    override fun deliveryComplete(token: IMqttDeliveryToken?) = Unit
                })

                val options = MqttConnectOptions().apply {
                    isAutomaticReconnect = true
                    isCleanSession = true
                    connectionTimeout = 12
                    keepAliveInterval = 30
                    socketFactory = SSLSocketFactory.getDefault()
                }
                mqttClient.connect(options)
                client = mqttClient
                _connectionState.value = MqttConnectionState.Connected
                subscribeAllTopics()
                onConnectedCallback?.invoke()
            } catch (e: Exception) {
                Log.w(TAG, "MQTT TLS connection error: ${e.message}")
                _connectionState.value = MqttConnectionState.Error(e.message ?: "Sin conexión TLS")
                delay(15_000)
                if (_connectionState.value !is MqttConnectionState.Connected) {
                    _connectionState.value = MqttConnectionState.Disconnected
                }
            }
        }
    }

    open suspend fun refreshSubscriptions() {
        withContext(Dispatchers.IO) {
            if (client?.isConnected == true) {
                subscribeAllTopics()
                onConnectedCallback?.invoke()
            } else {
                connectIfNeeded()
            }
            delay(850)
        }
    }

    private fun subscribeAllTopics() {
        try {
            val activeClient = client ?: return
            if (!activeClient.isConnected) return
            // Province-scoped discovery topic for businesses registered in the user's province
            userProvince?.let { subscribeProvinceTopics(it) }
            // Legacy bridge discovery topic so previously registered businesses also sync
            activeClient.subscribe("$TOPIC_PREFIX/businesses/+/profile", 1)
            activeClient.subscribe("$TOPIC_PREFIX/businesses/+/offers/+", 1)
            activeClient.subscribe("$TOPIC_PREFIX/businesses/+/products/+", 1)
            // Direct link subscriptions for all followed businesses
            val followedCopy = synchronized(followedBusinessIds) { followedBusinessIds.toList() }
            followedCopy.forEach { subscribeToDirectBusinessTopics(it) }
            ownBusinessId?.let { subscribeBusinessInteractions(it) }
        } catch (e: Exception) {
            Log.w(TAG, "MQTT subscribe error: ${e.message}")
        }
    }

    private fun subscribeProvinceTopics(province: String) {
        try {
            val activeClient = client ?: return
            if (!activeClient.isConnected) return
            val slug = CubaGeography.provinceSlug(province)
            activeClient.subscribe("$TOPIC_PREFIX/provinces/$slug/businesses/+/profile", 1)
            activeClient.subscribe("$TOPIC_PREFIX/provinces/$slug/businesses/+/offers/+", 1)
            activeClient.subscribe("$TOPIC_PREFIX/provinces/$slug/businesses/+/products/+", 1)
        } catch (e: Exception) {
            Log.w(TAG, "MQTT province subscribe error: ${e.message}")
        }
    }

    private fun subscribeToDirectBusinessTopics(businessId: String) {
        try {
            val activeClient = client ?: return
            if (!activeClient.isConnected) return
            activeClient.subscribe("$TOPIC_PREFIX/businesses/$businessId/profile", 1)
            activeClient.subscribe("$TOPIC_PREFIX/businesses/$businessId/offers/+", 1)
            activeClient.subscribe("$TOPIC_PREFIX/businesses/$businessId/products/+", 1)
        } catch (e: Exception) {
            Log.w(TAG, "MQTT direct link subscribe error: ${e.message}")
        }
    }

    private fun subscribeBusinessInteractions(businessId: String) {
        try {
            val activeClient = client ?: return
            if (!activeClient.isConnected) return
            activeClient.subscribe("$TOPIC_PREFIX/businesses/$businessId/interactions", 1)
        } catch (e: Exception) {
            Log.w(TAG, "MQTT interaction subscribe error: ${e.message}")
        }
    }

    private suspend fun handleIncomingMessage(topic: String, json: String) {
        val listener = incomingListener ?: return
        try {
            when {
                topic.endsWith("/profile") -> {
                    businessAdapter.fromJson(json)?.let { listener.onRemoteBusinessProfile(it) }
                }
                topic.contains("/offers/") -> {
                    offerAdapter.fromJson(json)?.let { listener.onRemoteJobOffer(it) }
                }
                topic.contains("/products/") -> {
                    productAdapter.fromJson(json)?.let { listener.onRemoteProduct(it) }
                }
                topic.endsWith("/interactions") -> {
                    interactionAdapter.fromJson(json)?.let { listener.onRemoteProductInteraction(it) }
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "MQTT payload parse error on $topic: ${e.message}")
        }
    }

    fun encodeBusinessPayload(payload: BusinessPayload): String = businessAdapter.toJson(payload)
    fun encodeJobOfferPayload(payload: JobOfferPayload): String = offerAdapter.toJson(payload)
    fun encodeProductPayload(payload: ProductPayload): String = productAdapter.toJson(payload)
    fun encodeInteractionPayload(payload: ProductInteractionPayload): String = interactionAdapter.toJson(payload)

    open suspend fun publishNow(topic: String, json: String, retained: Boolean): Boolean =
        withContext(Dispatchers.IO) {
            try {
                val activeClient = client
                if (activeClient != null && activeClient.isConnected) {
                    val msg = MqttMessage(json.toByteArray(Charsets.UTF_8)).apply {
                        qos = 1
                        isRetained = retained
                    }
                    activeClient.publish(topic, msg)
                    true
                } else {
                    false
                }
            } catch (e: Exception) {
                Log.w(TAG, "MQTT publish failed on $topic: ${e.message}")
                false
            }
        }

    fun publishBusinessProfile(payload: BusinessPayload) {
        val json = encodeBusinessPayload(payload)
        publish(businessProfileTopic(payload.id), json, retained = true)
        if (payload.province.isNotBlank()) {
            publish(provinceBusinessProfileTopic(payload.province, payload.id), json, retained = true)
        }
    }

    fun publishJobOffer(payload: JobOfferPayload) {
        val json = encodeJobOfferPayload(payload)
        publish(jobOfferTopic(payload.businessId, payload.id), json, retained = true)
    }

    fun publishProduct(payload: ProductPayload) {
        val json = encodeProductPayload(payload)
        publish(productTopic(payload.businessId, payload.id), json, retained = true)
    }

    fun publishInteraction(payload: ProductInteractionPayload) {
        val json = encodeInteractionPayload(payload)
        publish(interactionTopic(payload.businessId), json, retained = false)
    }

    private fun publish(topic: String, json: String, retained: Boolean) {
        scope.launch(Dispatchers.IO) {
            if (!isConnected()) {
                connectIfNeeded()
            }
            publishNow(topic, json, retained)
        }
    }

    companion object {
        private const val TAG = "MqttTlsManager"
        const val DEFAULT_TLS_BROKER = "ssl://broker.hivemq.com:8883"
        const val TOPIC_PREFIX = "cubaconecta/v1"

        fun businessProfileTopic(businessId: String): String =
            "$TOPIC_PREFIX/businesses/$businessId/profile"

        fun provinceBusinessProfileTopic(province: String, businessId: String): String =
            "$TOPIC_PREFIX/provinces/${CubaGeography.provinceSlug(province)}/businesses/$businessId/profile"

        fun jobOfferTopic(businessId: String, offerId: String): String =
            "$TOPIC_PREFIX/businesses/$businessId/offers/$offerId"

        fun productTopic(businessId: String, productId: String): String =
            "$TOPIC_PREFIX/businesses/$businessId/products/$productId"

        fun interactionTopic(businessId: String): String =
            "$TOPIC_PREFIX/businesses/$businessId/interactions"
    }
}
