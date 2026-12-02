package com.met.mainsystem.ui.faculty

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.met.mainsystem.R
import com.met.mainsystem.databinding.ActivityFacultyDashboardBinding
import com.met.mainsystem.databinding.ItemAttendanceMetricBinding
import com.met.mainsystem.databinding.ItemFacultyCourseBinding
import com.met.mainsystem.databinding.ItemFacultyReviewBinding
import com.met.mainsystem.ui.common.applyEdgeToEdge
import com.met.mainsystem.ui.common.PortalBottomNavigation
import com.met.mainsystem.ui.dashboard.DashboardActivity
import com.met.mainsystem.ui.learningcenter.LearningCenterActivity
import com.met.mainsystem.ui.livelecture.LiveLectureActivity
import com.met.mainsystem.ui.schedule.WeeklyScheduleActivity
import com.met.mainsystem.ui.services.UniversityServicesActivity

class FacultyDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFacultyDashboardBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityFacultyDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyEdgeToEdge(binding.root, binding.headerContent, lightStatusBar = true)

        bindMetric(binding.facultyMetricCourses, R.string.faculty_courses_count, R.string.faculty_courses_label)
        bindMetric(binding.facultyMetricStudents, R.string.faculty_students_count, R.string.faculty_students_label)
        bindMetric(binding.facultyMetricLectures, R.string.faculty_lectures_count, R.string.faculty_lectures_label, R.color.academic_blue)
        bindMetric(binding.facultyMetricPending, R.string.faculty_pending_count, R.string.faculty_pending_label, R.color.academic_amber)
        bindReview(binding.reviewPetitions, R.string.faculty_remarking, R.string.faculty_remarking_subtitle, R.string.faculty_remarking_count, R.string.faculty_deadline, R.string.faculty_review_papers)
        bindReview(binding.reviewExemptions, R.string.faculty_exemptions, R.string.faculty_exemptions_subtitle, R.string.faculty_exemptions_count, R.string.faculty_medical_reports, R.string.faculty_review)
        bindCourse(binding.courseCs301, "CS301", R.string.faculty_course_cs301, R.string.faculty_course_cs301_ar, R.string.faculty_cs301_stats, R.string.faculty_cs301_footer)
        bindCourse(binding.courseCs402, "CS402", R.string.faculty_course_cs402, R.string.faculty_course_cs402_ar, R.string.faculty_cs402_stats, R.string.faculty_cs402_footer)
        bindActions()
        PortalBottomNavigation.bind(this, binding.root, PortalBottomNavigation.Section.HOME)
    }

    private fun bindMetric(binding: ItemAttendanceMetricBinding, valueId: Int, labelId: Int, colorId: Int = R.color.academic_navy) {
        binding.metricValue.setText(valueId)
        binding.metricLabel.setText(labelId)
        binding.metricValue.setTextColor(ContextCompat.getColor(this, colorId))
    }

    private fun bindReview(binding: ItemFacultyReviewBinding, titleId: Int, subtitleId: Int, countId: Int, metaId: Int, actionId: Int) {
        binding.reviewTitle.setText(titleId)
        binding.reviewSubtitle.setText(subtitleId)
        binding.reviewCount.setText(countId)
        binding.reviewMeta.setText(metaId)
        binding.reviewAction.setText(actionId)
        binding.root.setOnClickListener { showMessage(R.string.faculty_action_soon) }
    }

    private fun bindCourse(binding: ItemFacultyCourseBinding, code: String, nameId: Int, arabicId: Int, statsId: Int, footerId: Int) {
        binding.courseCode.text = code
        binding.courseName.setText(nameId)
        binding.courseArabic.setText(arabicId)
        binding.courseStats.setText(statsId)
        binding.courseFootnote.setText(footerId)
        binding.buttonManageCourse.setOnClickListener { showMessage(R.string.faculty_action_soon) }
        binding.buttonCourseMore.setOnClickListener { showMessage(R.string.faculty_action_soon) }
    }

    private fun bindActions() {
        binding.switchAvailable.setOnCheckedChangeListener { _, checked ->
            binding.availabilityState.setText(if (checked) R.string.faculty_availability else R.string.faculty_unavailable)
            binding.availabilityState.setTextColor(ContextCompat.getColor(this, if (checked) R.color.academic_success else R.color.academic_muted))
        }
        binding.buttonNotifications.setOnClickListener { showMessage(R.string.schedule_notification_count) }
        binding.buttonAccount.setOnClickListener { showMessage(R.string.nav_account) }
        binding.buttonFacultyQr.setOnClickListener { showMessage(R.string.dashboard_qr) }
        binding.buttonStartZoom.setOnClickListener { startActivity(Intent(this, LiveLectureActivity::class.java)) }
        binding.buttonFacultyNotice.setOnClickListener { showMessage(R.string.faculty_action_soon) }
        binding.buttonCreateAssignment.setOnClickListener { showMessage(R.string.faculty_action_soon) }
        binding.buttonUploadSlides.setOnClickListener { showMessage(R.string.faculty_action_soon) }
        binding.buttonCloseAttendance.setOnClickListener { showMessage(R.string.faculty_action_soon) }
        binding.buttonRefreshAttendance.setOnClickListener { showMessage(R.string.faculty_action_soon) }
        binding.currentLectureCard.setOnClickListener { startActivity(Intent(this, LiveLectureActivity::class.java)) }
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
}
