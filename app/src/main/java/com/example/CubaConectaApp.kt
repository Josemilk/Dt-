package com.example

import android.app.Application
import com.example.data.CubaConectaRepository
import com.example.data.local.AppDatabase
import com.example.data.mqtt.MqttTlsManager
import com.example.notifications.LocalPushNotifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class CubaConectaApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val mqttTlsManager: MqttTlsManager by lazy { MqttTlsManager(appScope) }
    val pushNotifier: LocalPushNotifier by lazy { LocalPushNotifier(this) }
    val repository: CubaConectaRepository by lazy {
        CubaConectaRepository(
            context = this,
            db = database,
            mqttManager = mqttTlsManager,
            pushNotifier = pushNotifier,
            appScope = appScope
        )
    }
}
