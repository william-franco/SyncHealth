package br.com.williamfranco.synchealthapp.src.services

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

class PhoneGpsBridgeController(
    private val context: Context,
) {
    fun startForSession(sessionId: String) {
        val intent = Intent(context, PhoneGpsBridge::class.java)
            .putExtra(PhoneGpsBridge.EXTRA_SESSION_ID, sessionId)
        ContextCompat.startForegroundService(context, intent)
    }

    fun stop() {
        context.startService(
            Intent(context, PhoneGpsBridge::class.java).setAction(PhoneGpsBridge.ACTION_STOP),
        )
    }
}
