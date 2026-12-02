package com.met.mainsystem.ui.dashboard

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity

/** Hosts a portal destination using the shared Compose shell. */
abstract class PortalComposeActivity : ComponentActivity() {

    protected abstract val portalStartRoute: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { UniMatePortal(startDestination = portalStartRoute) }
    }
}
