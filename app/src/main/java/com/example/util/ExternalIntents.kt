package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import java.net.URLEncoder

object ExternalIntents {

    fun buildGoogleMapsUrl(
        latitude: Double?,
        longitude: Double?,
        label: String,
        fallbackAddress: String
    ): String {
        val webQuery = if (latitude != null && longitude != null) {
            "$latitude,$longitude"
        } else {
            URLEncoder.encode("$label $fallbackAddress Cuba", "UTF-8")
        }
        return "https://www.google.com/maps/search/?api=1&query=$webQuery"
    }

    fun openGoogleMaps(
        context: Context,
        latitude: Double?,
        longitude: Double?,
        label: String,
        fallbackAddress: String
    ) {
        try {
            val uri = if (latitude != null && longitude != null) {
                val encodedLabel = URLEncoder.encode(label.ifBlank { "Ubicación" }, "UTF-8")
                Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($encodedLabel)")
            } else {
                val query = URLEncoder.encode("$label, $fallbackAddress, Cuba", "UTF-8")
                Uri.parse("geo:0,0?q=$query")
            }
            val mapIntent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (mapIntent.resolveActivity(context.packageManager) != null) {
                context.startActivity(mapIntent)
            } else {
                val webIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(buildGoogleMapsUrl(latitude, longitude, label, fallbackAddress))
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(webIntent)
            }
        } catch (_: Exception) {
            Toast.makeText(context, "No se pudo abrir la aplicación de mapas", Toast.LENGTH_SHORT).show()
        }
    }

    fun dialPhone(context: Context, phone: String) {
        val clean = phone.trim()
        if (clean.isEmpty()) return
        try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "No hay aplicación de teléfono disponible", Toast.LENGTH_SHORT).show()
        }
    }

    fun sendSms(context: Context, phone: String, message: String = "") {
        val clean = phone.trim()
        if (clean.isEmpty()) return
        try {
            val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$clean")).apply {
                if (message.isNotBlank()) putExtra("sms_body", message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "No hay aplicación de mensajería SMS disponible", Toast.LENGTH_SHORT).show()
        }
    }

    fun openWhatsApp(context: Context, phone: String, message: String = "") {
        val digits = phone.filter { it.isDigit() }
        if (digits.isEmpty()) return
        val normalized = if (digits.length == 8) "53$digits" else digits
        try {
            val encodedMsg = URLEncoder.encode(message, "UTF-8")
            val url = if (message.isNotBlank()) {
                "https://wa.me/$normalized?text=$encodedMsg"
            } else {
                "https://wa.me/$normalized"
            }
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "No se pudo abrir WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }

    const val SUPPORT_EMAIL = "neoappsoluciones@gmail.com"

    fun openSupportEmail(context: Context, ecosystemName: String, senderName: String = "") {
        val subject = "Soporte Dtó ($ecosystemName)"
        val body = buildString {
            append("Hola equipo de soporte de Dtó,\n\n")
            if (senderName.isNotBlank()) {
                append("Usuario/Empresa: $senderName\n")
            }
            append("Ecosistema: $ecosystemName\n")
            append("Consulta: ")
        }
        try {
            val uri = Uri.parse(
                "mailto:$SUPPORT_EMAIL?subject=${URLEncoder.encode(subject, "UTF-8")}&body=${URLEncoder.encode(body, "UTF-8")}"
            )
            val intent = Intent(Intent.ACTION_SENDTO, uri).apply {
                putExtra(Intent.EXTRA_EMAIL, arrayOf(SUPPORT_EMAIL))
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, body)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                "Escribe a $SUPPORT_EMAIL desde tu app de correo",
                Toast.LENGTH_LONG
            ).show()
        }
    }
}
