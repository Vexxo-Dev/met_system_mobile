package com.met.mainsystem.ui.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.met.mainsystem.ui.attendance.AttendanceTrackerActivity
import com.met.mainsystem.ui.exams.ElectronicExamsActivity
import com.met.mainsystem.ui.fees.FeePaymentActivity
import com.met.mainsystem.ui.grades.MidtermGradesActivity
import com.met.mainsystem.ui.learning.LecturesSectionsActivity
import com.met.mainsystem.ui.learningcenter.LearningCenterActivity
import com.met.mainsystem.ui.library.MaterialLibraryActivity
import com.met.mainsystem.ui.schedule.WeeklyScheduleActivity
import com.met.mainsystem.ui.services.UniversityServicesActivity

class DashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UniMatePortal(
                startDestination = intent.getStringExtra(EXTRA_START_DESTINATION) ?: DESTINATION_HOME,
                onOpenFeature = ::openFeature,
            )
        }
    }

    private fun openFeature(feature: String) {
        val destination = when (feature) {
            "schedule" -> WeeklyScheduleActivity::class.java
            "lectures" -> LecturesSectionsActivity::class.java
            "grades" -> MidtermGradesActivity::class.java
            "attendance" -> AttendanceTrackerActivity::class.java
            "exams" -> ElectronicExamsActivity::class.java
            "fees" -> FeePaymentActivity::class.java
            "library" -> MaterialLibraryActivity::class.java
            "learning" -> LearningCenterActivity::class.java
            "services" -> UniversityServicesActivity::class.java
            else -> return
        }
        startActivity(Intent(this, destination))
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
