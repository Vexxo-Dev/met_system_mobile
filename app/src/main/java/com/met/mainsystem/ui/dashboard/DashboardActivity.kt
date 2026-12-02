package com.met.mainsystem.ui.dashboard

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.met.mainsystem.R
import com.met.mainsystem.databinding.ActivityDashboardBinding
import com.met.mainsystem.ui.common.applyEdgeToEdge
import com.met.mainsystem.ui.common.PortalBottomNavigation
import com.met.mainsystem.ui.schedule.WeeklyScheduleActivity
import com.met.mainsystem.ui.services.UniversityServicesActivity
import com.met.mainsystem.ui.learning.LecturesSectionsActivity
import com.met.mainsystem.ui.grades.MidtermGradesActivity
import com.met.mainsystem.ui.attendance.AttendanceTrackerActivity
import com.met.mainsystem.ui.learningcenter.LearningCenterActivity
import com.met.mainsystem.ui.exams.ElectronicExamsActivity

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyEdgeToEdge(binding.root, binding.headerContent, lightStatusBar = true)

        populateCoursework()
        bindActions()
        PortalBottomNavigation.bind(this, binding.root, PortalBottomNavigation.Section.HOME)
    }

    private fun populateCoursework() {
        val courses = listOf(
            CourseProgress(R.id.progressDataStructures, R.string.course_data_structures, 78),
            CourseProgress(R.id.progressOperatingSystems, R.string.course_operating_systems, 65),
            CourseProgress(R.id.progressMachineLearning, R.string.course_machine_learning, 84),
            CourseProgress(R.id.progressSoftwareEngineering, R.string.course_software_engineering, 90),
            CourseProgress(R.id.progressDatabases, R.string.course_databases, 72),
        )
        courses.forEach { course ->
            val row = findViewById<View>(course.rowId)
            row.findViewById<TextView>(R.id.courseName).setText(course.nameId)
            row.findViewById<TextView>(R.id.coursePercent).text = getString(R.string.course_percent, course.percent)
            row.findViewById<ProgressBar>(R.id.courseProgress).progress = course.percent
        }
    }

    private fun bindActions() {
        binding.buttonNotifications.setOnClickListener { showMessage(R.string.dashboard_notifications) }
        binding.buttonAccount.setOnClickListener { showMessage(R.string.nav_account) }
        binding.buttonStudentQr.setOnClickListener { showMessage(R.string.dashboard_qr) }
        binding.buttonConnect.setOnClickListener { showMessage(R.string.dashboard_connect) }
        binding.serviceTimetable.setOnClickListener { openSchedule() }
        binding.serviceGrades.setOnClickListener { openGrades() }
        binding.serviceAttendance.setOnClickListener { openAttendance() }
        binding.serviceExams.setOnClickListener { openExams() }

        binding.navHome.setOnClickListener { scrollToTop() }
        binding.navSchedule.setOnClickListener { openSchedule() }
        binding.navServices.setOnClickListener { openServices() }
        binding.navLearning.setOnClickListener { openLearning() }
        binding.navAccount.setOnClickListener { showMessage(R.string.nav_account) }
    }

    private fun scrollTo(view: View) {
        binding.dashboardScroll.post {
            binding.dashboardScroll.smoothScrollTo(0, view.top + binding.dashboardScroll.scrollY)
        }
    }

    private fun scrollToTop() {
        binding.dashboardScroll.smoothScrollTo(0, 0)
    }

    private fun openSchedule() {
        startActivity(android.content.Intent(this, WeeklyScheduleActivity::class.java))
    }

    private fun openServices() {
        startActivity(android.content.Intent(this, UniversityServicesActivity::class.java))
    }

    private fun openLearning() {
        startActivity(android.content.Intent(this, LearningCenterActivity::class.java))
    }

    private fun openGrades() {
        startActivity(android.content.Intent(this, MidtermGradesActivity::class.java))
    }

    private fun openAttendance() {
        startActivity(android.content.Intent(this, AttendanceTrackerActivity::class.java))
    }

    private fun openExams() {
        startActivity(android.content.Intent(this, ElectronicExamsActivity::class.java))
    }

    private fun showMessage(messageId: Int) {
        Snackbar.make(binding.root, messageId, Snackbar.LENGTH_SHORT).show()
    }

    private data class CourseProgress(val rowId: Int, val nameId: Int, val percent: Int)
}
