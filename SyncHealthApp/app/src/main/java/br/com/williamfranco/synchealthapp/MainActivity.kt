package br.com.williamfranco.synchealthapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import br.com.williamfranco.synchealthapp.src.design.theme.SyncHealthTheme
import br.com.williamfranco.synchealthapp.src.routes.RoutesApp
import br.com.williamfranco.synchealthapp.src.services.BleConnectionService

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        startForegroundService(Intent(this, BleConnectionService::class.java))

        setContent {
            SyncHealthTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    RoutesApp()
                }
            }
        }
    }
}
