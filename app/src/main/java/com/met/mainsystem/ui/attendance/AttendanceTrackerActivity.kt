package com.met.mainsystem.ui.attendance

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.card.MaterialCardView
import com.google.android.material.snackbar.Snackbar
import com.met.mainsystem.R
import com.met.mainsystem.databinding.ActivityAttendanceTrackerBinding
import com.met.mainsystem.databinding.ItemAttendanceHistoryBinding
import com.met.mainsystem.databinding.ItemAttendanceMetricBinding
import com.met.mainsystem.ui.common.applyEdgeToEdge
import com.met.mainsystem.ui.common.PortalBottomNavigation
import com.met.mainsystem.ui.dashboard.DashboardActivity
import com.met.mainsystem.ui.learning.LecturesSectionsActivity
import com.met.mainsystem.ui.schedule.WeeklyScheduleActivity
import com.met.mainsystem.ui.services.UniversityServicesActivity
import com.met.mainsystem.ui.learningcenter.LearningCenterActivity

class AttendanceTrackerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAttendanceTrackerBinding

    private val courses by lazy {
        listOf(
            AttendanceCourse("CS301", R.string.attendance_safe, R.string.attendance_course_cs301, R.string.attendance_course_cs301_ar, R.string.attendance_rate_100, R.string.attendance_sessions_10, R.string.attendance_safe_detail, null, 100, AttendanceState.SAFE),
            AttendanceCourse("CS302", R.string.attendance_excused_badge, R.string.attendance_course_cs302, R.string.attendance_course_cs302_ar, R.string.attendance_rate_90, R.string.attendance_sessions_9, R.string.attendance_excused_detail, null, 90, AttendanceState.EXCUSED),
            AttendanceCourse("IT204", R.string.attendance_warning, R.string.attendance_course_it204, R.string.attendance_course_it204_ar, R.string.attendance_rate_875, R.string.attendance_sessions_7_8, null, R.string.attendance_warning_detail, 87, AttendanceState.WARNING),
            AttendanceCourse("CS305", R.string.attendance_safe, R.string.attendance_course_cs305, R.string.attendance_course_cs305_ar, R.string.attendance_rate_888, R.string.attendance_sessions_8_9, R.string.attendance_next_session, null, 89, AttendanceState.SAFE),
            AttendanceCourse("HU102", R.string.attendance_safe, R.string.attendance_course_hu102, R.string.attendance_course_hu102_ar, R.string.attendance_rate_100, R.string.attendance_sessions_10, R.string.attendance_perfect_record, null, 100, AttendanceState.SAFE),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAttendanceTrackerBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyEdgeToEdge(binding.root, binding.headerContent, lightStatusBar = true)

        bindMetrics()
        renderCourses()
        renderHistory()
        bindActions()
        PortalBottomNavigation.bind(this, binding.root, PortalBottomNavigation.Section.SERVICES)
    }

    private fun bindMetrics() {
        setMetric(binding.metricSessions, R.string.attendance_total_sessions, R.string.attendance_sessions_label)
        setMetric(binding.metricAttended, R.string.attendance_attended, R.string.attendance_attended_label, R.color.academic_blue)
        setMetric(binding.metricExcused, R.string.attendance_excused, R.string.attendance_excused_label, R.color.academic_amber)
        setMetric(binding.metricUnexcused, R.string.attendance_unexcused, R.string.attendance_unexcused_label, R.color.met_error)
    }

    private fun setMetric(binding: ItemAttendanceMetricBinding, valueId: Int, labelId: Int, colorId: Int = R.color.academic_navy) {
        binding.metricValue.setText(valueId)
        binding.metricValue.setTextColor(ContextCompat.getColor(this, colorId))
        binding.metricLabel.setText(labelId)
    }

    private fun renderCourses() {
        binding.courseAttendanceList.removeAllViews()
        courses.forEach { course ->
            val card = LayoutInflater.from(this).inflate(R.layout.item_attendance_course, binding.courseAttendanceList, false) as MaterialCardView
            val accentColor = when (course.state) {
                AttendanceState.SAFE -> R.color.academic_blue
                AttendanceState.EXCUSED -> R.color.academic_blue_light
                AttendanceState.WARNING -> R.color.academic_amber
            }
            card.findViewById<View>(R.id.courseAccent).setBackgroundColor(ContextCompat.getColor(this, accentColor))
            card.findViewById<TextView>(R.id.courseCode).text = course.code
            card.findViewById<TextView>(R.id.courseStatus).apply {
                setText(course.statusId)
                setBackgroundResource(if (course.state == AttendanceState.WARNING) R.drawable.bg_dashboard_icon_amber else R.drawable.bg_dashboard_icon_blue)
            }
            card.findViewById<TextView>(R.id.attendancePercent).apply {
                setText(course.percentId)
                setTextColor(ContextCompat.getColor(this@AttendanceTrackerActivity, if (course.state == AttendanceState.WARNING) R.color.academic_amber else R.color.academic_navy))
            }
            card.findViewById<TextView>(R.id.sessionsCount).setText(course.sessionsId)
            card.findViewById<TextView>(R.id.courseTitle).setText(course.titleId)
            card.findViewById<TextView>(R.id.courseArabic).setText(course.arabicId)
            card.findViewById<TextView>(R.id.courseDetail).apply {
                if (course.detailId == null) visibility = View.GONE else setText(course.detailId)
            }
            card.findViewById<TextView>(R.id.courseWarning).apply {
                if (course.warningId == null) visibility = View.GONE else setText(course.warningId)
            }
            card.setOnClickListener { showMessage(R.string.attendance_action_soon) }
            binding.courseAttendanceList.addView(card)
        }
    }

    private fun renderHistory() {
        bindHistory(binding.historyClinic, R.string.attendance_clinic_report, R.string.attendance_clinic_meta, R.string.attendance_accepted, R.string.attendance_dean_office, true)
        bindHistory(binding.historyContest, R.string.attendance_contest, R.string.attendance_contest_meta, R.string.attendance_verified, R.string.attendance_activity_delegation, false)
    }

    private fun bindHistory(binding: ItemAttendanceHistoryBinding, titleId: Int, metaId: Int, statusId: Int, issuerId: Int, accepted: Boolean) {
        binding.historyTitle.setText(titleId)
        binding.historyMeta.setText(metaId)
        binding.historyStatus.setText(statusId)
        binding.historyIssuer.setText(issuerId)
        binding.historyStatus.setBackgroundResource(if (accepted) R.drawable.bg_dashboard_icon_blue else R.drawable.bg_dashboard_muted)
        binding.historyIcon.setImageResource(if (accepted) R.drawable.ic_id_card else R.drawable.ic_dashboard_book)
    }

    private fun bindActions() {
        binding.buttonNotifications.setOnClickListener { showMessage(R.string.schedule_notification_count) }
        binding.buttonAccount.setOnClickListener { showMessage(R.string.nav_account) }
        binding.buttonScanQr.setOnClickListener { showMessage(R.string.attendance_action_soon) }
        binding.liveCheckInCard.setOnClickListener { showMessage(R.string.attendance_action_soon) }
        binding.buttonNewExcuse.setOnClickListener { showMessage(R.string.attendance_action_soon) }
        binding.buttonAttendanceBylaws.setOnClickListener { showMessage(R.string.attendance_action_soon) }
        binding.navHome.setOnClickListener { navigate(DashboardActivity::class.java) }
        binding.navSchedule.setOnClickListener { navigate(WeeklyScheduleActivity::class.java) }
        binding.navServices.setOnClickListener { navigate(UniversityServicesActivity::class.java) }
        binding.navLearning.setOnClickListener { navigate(LearningCenterActivity::class.java) }
        binding.navAccount.setOnClickListener { showMessage(R.string.nav_account) }
    }

    private fun navigate(activityClass: Class<out AppCompatActivity>) {
        startActivity(Intent(this, activityClass))
        finish()
    }

    private fun showMessage(messageId: Int) {
        Snackbar.make(binding.root, messageId, Snackbar.LENGTH_SHORT).show()
    }

    private data class AttendanceCourse(
        val code: String,
        val statusId: Int,
        val titleId: Int,
        val arabicId: Int,
        val percentId: Int,
        val sessionsId: Int,
        val detailId: Int?,
        val warningId: Int?,
        val progress: Int,
        val state: AttendanceState,
    )

    private enum class AttendanceState { SAFE, EXCUSED, WARNING }
}
