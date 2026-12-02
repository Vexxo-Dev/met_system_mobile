package com.met.mainsystem.ui.dashboard

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat
import com.met.mainsystem.R
import com.met.mainsystem.wear.StudentWearSync

class DashboardActivity : ComponentActivity() {

    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        StudentWearSync.syncStudentProfile(
            context = applicationContext,
            studentId = getString(R.string.dashboard_student_id_value),
            studentName = getString(R.string.dashboard_student_name),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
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
