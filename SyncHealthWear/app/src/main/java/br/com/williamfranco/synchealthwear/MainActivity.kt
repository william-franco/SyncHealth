package br.com.williamfranco.synchealthwear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import br.com.williamfranco.synchealthwear.src.routes.WearRoutesApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WearRoutesApp()
        }
    }
}
