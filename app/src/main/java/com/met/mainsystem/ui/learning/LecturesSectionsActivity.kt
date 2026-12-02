package com.met.mainsystem.ui.learning

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.snackbar.Snackbar
import com.met.mainsystem.R
import com.met.mainsystem.databinding.ActivityLecturesSectionsBinding
import com.met.mainsystem.ui.common.applyEdgeToEdge
import com.met.mainsystem.ui.common.PortalBottomNavigation
import com.met.mainsystem.ui.dashboard.DashboardActivity
import com.met.mainsystem.ui.schedule.WeeklyScheduleActivity
import com.met.mainsystem.ui.services.UniversityServicesActivity
import com.met.mainsystem.ui.learningcenter.LearningCenterActivity

class LecturesSectionsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLecturesSectionsBinding
    private var selectedDepartment = Department.ALL
    private var selectedCourseCode: String? = COURSE_ALGORITHMS

    private val courses = listOf(
        Course("CS301", R.string.lectures_course_cs301, R.string.lectures_course_cs301_ar, Department.CS),
        Course("CS302", R.string.lectures_course_cs302, R.string.lectures_course_cs302_ar, Department.CS),
        Course("CS305", R.string.lectures_course_cs305, R.string.lectures_course_cs305_ar, Department.CS),
        Course("IT204", R.string.lectures_course_it204, R.string.lectures_course_it204_ar, Department.IT),
        Course("HU102", R.string.lectures_course_hu102, R.string.lectures_course_hu102_ar, Department.OTHER),
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLecturesSectionsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyEdgeToEdge(binding.root, binding.headerContent, lightStatusBar = true)

        selectedDepartment = savedInstanceState?.getString(KEY_DEPARTMENT)?.let(Department::valueOf) ?: Department.ALL
        selectedCourseCode = savedInstanceState?.getString(KEY_COURSE) ?: COURSE_ALGORITHMS
        updateSelectionForDepartment()
        renderDepartmentFilters()
        renderCourses()
        renderTimeline()
        bindActions()
        PortalBottomNavigation.bind(this, binding.root, PortalBottomNavigation.Section.LEARNING)
        updateContentState()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(KEY_DEPARTMENT, selectedDepartment.name)
        selectedCourseCode?.let { outState.putString(KEY_COURSE, it) }
        super.onSaveInstanceState(outState)
    }

    private fun renderDepartmentFilters() {
        binding.departmentFilters.removeAllViews()
        Department.values().filter { it != Department.OTHER }.forEach { department ->
            val button = MaterialButton(this).apply {
                text = getString(department.labelId)
                isAllCaps = false
                textSize = 13f
                cornerRadius = dp(24)
                insetTop = 0
                insetBottom = 0
                elevation = 0f
                minHeight = dp(40)
                minimumHeight = dp(40)
                setPadding(dp(14), 0, dp(14), 0)
                setOnClickListener {
                    selectedDepartment = department
                    updateSelectionForDepartment()
                    renderDepartmentFilters()
                    renderCourses()
                    updateContentState()
                }
            }
            val active = department == selectedDepartment
            button.backgroundTintList = ContextCompat.getColorStateList(this, if (active) R.color.academic_blue else R.color.academic_tonal)
            button.setTextColor(ContextCompat.getColor(this, if (active) R.color.white else R.color.academic_navy))
            binding.departmentFilters.addView(button, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(40)).apply { marginEnd = dp(8) })
        }
    }

    private fun renderCourses() {
        binding.courseCarousel.removeAllViews()
        val visibleCourses = courses.filter { selectedDepartment == Department.ALL || it.department == selectedDepartment }
        visibleCourses.forEach { course ->
            val card = LayoutInflater.from(this).inflate(R.layout.item_course_chip, binding.courseCarousel, false) as MaterialCardView
            val active = course.code == selectedCourseCode
            card.setCardBackgroundColor(ContextCompat.getColor(this, if (active) R.color.academic_navy else R.color.white))
            card.findViewById<TextView>(R.id.courseCode).text = course.code.take(2)
            card.findViewById<TextView>(R.id.courseTitle).setText(course.titleId)
            card.findViewById<TextView>(R.id.courseArabic).setText(course.arabicId)
            card.findViewById<TextView>(R.id.courseCode).apply {
                setTextColor(ContextCompat.getColor(this@LecturesSectionsActivity, if (active) R.color.academic_navy else R.color.academic_blue))
                setBackgroundResource(if (active) R.drawable.bg_dashboard_icon_blue else R.drawable.bg_dashboard_icon_blue)
            }
            card.findViewById<TextView>(R.id.courseTitle).setTextColor(ContextCompat.getColor(this, if (active) R.color.white else R.color.academic_navy))
            card.findViewById<TextView>(R.id.courseArabic).setTextColor(ContextCompat.getColor(this, if (active) R.color.academic_blue_light else R.color.academic_muted))
            card.setOnClickListener {
                selectedCourseCode = course.code
                renderCourses()
                updateContentState()
            }
            binding.courseCarousel.addView(card)
        }
        binding.courseCarousel.visibility = if (visibleCourses.isEmpty()) View.GONE else View.VISIBLE
        binding.noCoursesState.visibility = if (visibleCourses.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun renderTimeline() {
        listOf(
            ArchiveItem(R.string.lecture_01, R.string.lecture_01_duration, R.string.lecture_01_status, R.string.lecture_01_title, R.string.lecture_01_description, R.string.lecture_01_slides, R.string.lecture_01_audio),
            ArchiveItem(R.string.lecture_02, R.string.lecture_02_duration, R.string.lecture_02_status, R.string.lecture_02_title, R.string.lecture_02_description, R.string.lecture_watch_video, R.string.lecture_board_notes),
            ArchiveItem(R.string.section_01, R.string.section_01_location, R.string.section_01_status, R.string.section_01_title, R.string.section_01_description, R.string.section_source_code, R.string.section_quiz_grades),
            ArchiveItem(R.string.lecture_03, R.string.lecture_03_module, R.string.lecture_03_status, R.string.lecture_03_title, R.string.lecture_03_description, R.string.lecture_online, R.string.lecture_practice_quiz),
            ArchiveItem(R.string.section_02, R.string.section_02_time, R.string.section_02_status, R.string.section_02_title, R.string.section_02_description, null, null),
        ).forEach { item ->
            val card = LayoutInflater.from(this).inflate(R.layout.item_lecture_archive, binding.timelineList, false) as MaterialCardView
            card.findViewById<TextView>(R.id.archiveType).setText(item.typeId)
            card.findViewById<TextView>(R.id.archiveDuration).setText(item.durationId)
            card.findViewById<TextView>(R.id.archiveStatus).setText(item.statusId)
            card.findViewById<TextView>(R.id.archiveTitle).setText(item.titleId)
            card.findViewById<TextView>(R.id.archiveDescription).setText(item.descriptionId)
            val firstAction = card.findViewById<MaterialButton>(R.id.archiveActionOne)
            val secondAction = card.findViewById<MaterialButton>(R.id.archiveActionTwo)
            if (item.actionOneId == null) {
                firstAction.visibility = View.GONE
                secondAction.visibility = View.GONE
            } else {
                firstAction.setText(item.actionOneId)
                secondAction.setText(item.actionTwoId!!)
                firstAction.setOnClickListener { showMessage(R.string.schedule_soon) }
                secondAction.setOnClickListener { showMessage(R.string.schedule_soon) }
            }
            card.setOnClickListener { showMessage(R.string.schedule_soon) }
            binding.timelineList.addView(card)
        }
    }

    private fun bindActions() {
        binding.buttonNotifications.setOnClickListener { showMessage(R.string.schedule_notification_count) }
        binding.buttonAccount.setOnClickListener { showMessage(R.string.nav_account) }
        binding.buttonSemester.setOnClickListener { showMessage(R.string.schedule_soon) }
        binding.buttonMessageInstructor.setOnClickListener { showMessage(R.string.schedule_soon) }
        binding.buttonDownloadSlides.setOnClickListener { showMessage(R.string.schedule_soon) }
        binding.buttonReminder.setOnClickListener { showMessage(R.string.schedule_soon) }
        binding.buttonCourseArchive.setOnClickListener { showMessage(R.string.schedule_soon) }
        binding.cardAskTeachingTeam.setOnClickListener { showMessage(R.string.schedule_soon) }
        binding.cardExamArchives.setOnClickListener { showMessage(R.string.schedule_soon) }
        binding.navHome.setOnClickListener { navigate(DashboardActivity::class.java) }
        binding.navSchedule.setOnClickListener { navigate(WeeklyScheduleActivity::class.java) }
        binding.navServices.setOnClickListener { navigate(UniversityServicesActivity::class.java) }
        binding.navLearning.setOnClickListener { navigate(LearningCenterActivity::class.java) }
        binding.navAccount.setOnClickListener { showMessage(R.string.nav_account) }
    }

    private fun updateSelectionForDepartment() {
        val available = courses.filter { selectedDepartment == Department.ALL || it.department == selectedDepartment }
        if (available.none { it.code == selectedCourseCode }) selectedCourseCode = available.firstOrNull()?.code
    }

    private fun updateContentState() {
        val hasCourses = courses.any { selectedDepartment == Department.ALL || it.department == selectedDepartment }
        val hasTimeline = selectedCourseCode == COURSE_ALGORITHMS
        binding.courseDetails.visibility = if (hasCourses && hasTimeline) View.VISIBLE else View.GONE
        binding.courseUnavailableState.visibility = if (hasCourses && !hasTimeline) View.VISIBLE else View.GONE
        binding.noCoursesState.visibility = if (hasCourses) View.GONE else View.VISIBLE
    }

    private fun navigate(activityClass: Class<out AppCompatActivity>) {
        startActivity(Intent(this, activityClass))
        finish()
    }

    private fun showMessage(messageId: Int) {
        Snackbar.make(binding.root, messageId, Snackbar.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private data class Course(val code: String, val titleId: Int, val arabicId: Int, val department: Department)
    private data class ArchiveItem(val typeId: Int, val durationId: Int, val statusId: Int, val titleId: Int, val descriptionId: Int, val actionOneId: Int?, val actionTwoId: Int?)

    private enum class Department(val labelId: Int) {
        ALL(R.string.lectures_filter_all), CS(R.string.lectures_filter_cs), IT(R.string.lectures_filter_it), MATH(R.string.lectures_filter_math), OTHER(-1),
    }

    private companion object {
        const val KEY_DEPARTMENT = "selected_department"
        const val KEY_COURSE = "selected_course"
        const val COURSE_ALGORITHMS = "CS301"
    }
}
