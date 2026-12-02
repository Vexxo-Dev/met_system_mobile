package com.met.mainsystem.ui.dashboard

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity

class DashboardActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UniMatePortal(startDestination = intent.getStringExtra(EXTRA_START_DESTINATION) ?: DESTINATION_HOME)
        }
    }

    companion object {
        const val EXTRA_START_DESTINATION = "com.met.mainsystem.extra.START_PORTAL_DESTINATION"
        const val DESTINATION_HOME = "home"
        const val DESTINATION_SCHEDULE = "schedule"
        const val DESTINATION_SERVICES = "services"
        const val DESTINATION_LEARNING = "learning"
        const val DESTINATION_ACCOUNT = "account"
    }
}
