package com.met.mainsystem.ui.grades

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.snackbar.Snackbar
import com.met.mainsystem.R
import com.met.mainsystem.databinding.ActivityMidtermGradesBinding
import com.met.mainsystem.databinding.ItemGradeDistributionBinding
import com.met.mainsystem.ui.common.applyEdgeToEdge
import com.met.mainsystem.ui.common.PortalBottomNavigation
import com.met.mainsystem.ui.dashboard.DashboardActivity
import com.met.mainsystem.ui.learning.LecturesSectionsActivity
import com.met.mainsystem.ui.schedule.WeeklyScheduleActivity
import com.met.mainsystem.ui.services.UniversityServicesActivity
import com.met.mainsystem.ui.learningcenter.LearningCenterActivity

class MidtermGradesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMidtermGradesBinding
    private var selectedTerm = TERM_FALL_2024

    private val courses by lazy {
        listOf(
            GradeCourse("CS301", R.string.grades_credits_3, R.string.grades_course_cs301, R.string.grades_course_cs301_ar, R.string.grades_course_cs301_score, 19.5f, R.string.grades_grade_aplus, R.string.grades_passed_ar, R.string.grades_class_avg_152, R.string.grades_highest_20, R.string.grades_rank_2, R.string.grades_coursework, R.string.grades_coursework_14, R.string.grades_total_accrued, R.string.grades_total_335),
            GradeCourse("CS302", R.string.grades_credits_3, R.string.grades_course_cs302, R.string.grades_course_cs302_ar, R.string.grades_course_cs302_score, 18f, R.string.grades_grade_a, R.string.grades_merit_ar, R.string.grades_class_avg_148, R.string.grades_highest_195, R.string.grades_rank_7, R.string.grades_lab_exam, R.string.grades_lab_95, R.string.grades_assignments, R.string.grades_assignments_5),
            GradeCourse("CS305", R.string.grades_credits_3, R.string.grades_course_cs305, R.string.grades_course_cs305_ar, R.string.grades_course_cs305_score, 19f, R.string.grades_grade_aplus, R.string.grades_passed_ar, R.string.grades_class_avg_136, null, null, null, R.string.grades_benchmark, null, null),
            GradeCourse("IT204", R.string.grades_credits_3, R.string.grades_course_it204, R.string.grades_course_it204_ar, R.string.grades_course_it204_score, 17.5f, R.string.grades_grade_bplus, R.string.grades_good_ar, R.string.grades_class_avg_141, null, null, R.string.grades_packet_tracer, null, null, null),
            GradeCourse("HU102", R.string.grades_credits_2, R.string.grades_course_hu102, R.string.grades_course_hu102_ar, R.string.grades_course_hu102_score, 19f, R.string.grades_grade_aplus, R.string.grades_passed_ar, R.string.grades_class_avg_160, null, null, R.string.grades_case_study, null, null, null),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMidtermGradesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyEdgeToEdge(binding.root, binding.headerContent, lightStatusBar = true)

        selectedTerm = savedInstanceState?.getString(KEY_TERM) ?: TERM_FALL_2024
        renderTermSelector()
        renderDistribution()
        renderCourses()
        bindActions()
        PortalBottomNavigation.bind(this, binding.root, PortalBottomNavigation.Section.SERVICES)
        updateTermContent()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(KEY_TERM, selectedTerm)
        super.onSaveInstanceState(outState)
    }

    private fun renderTermSelector() {
        binding.termSelector.removeAllViews()
        val terms = listOf(
            TERM_FALL_2024 to R.string.grades_term_fall_2024,
            TERM_SPRING_2024 to R.string.grades_term_spring_2024,
            TERM_FALL_2023 to R.string.grades_term_fall_2023,
        )
        terms.forEach { (term, labelId) ->
            val active = term == selectedTerm
            val button = MaterialButton(this).apply {
                setText(labelId)
                isAllCaps = false
                textSize = 12f
                cornerRadius = dp(22)
                insetTop = 0
                insetBottom = 0
                minHeight = dp(40)
                minimumHeight = dp(40)
                setPadding(dp(13), 0, dp(13), 0)
                backgroundTintList = ContextCompat.getColorStateList(
                    this@MidtermGradesActivity,
                    if (active) R.color.academic_blue else R.color.academic_tonal,
                )
                setTextColor(ContextCompat.getColor(this@MidtermGradesActivity, if (active) R.color.white else R.color.academic_navy))
                setOnClickListener {
                    selectedTerm = term
                    renderTermSelector()
                    updateTermContent()
                }
            }
            binding.termSelector.addView(button, android.widget.LinearLayout.LayoutParams(-2, dp(40)).apply { marginEnd = dp(7) })
        }
    }

    private fun renderDistribution() {
        setDistribution(binding.distributionAPlus, "A+", R.string.grades_a_plus_count, 3)
        setDistribution(binding.distributionA, "A", R.string.grades_a_count, 1)
        setDistribution(binding.distributionBPlus, "B+", R.string.grades_b_plus_count, 1)
    }

    private fun setDistribution(row: ItemGradeDistributionBinding, grade: String, countId: Int, count: Int) {
        row.distributionGrade.text = grade
        row.distributionProgress.progress = count
        row.distributionCount.setText(countId)
    }

    private fun renderCourses() {
        binding.courseGradesList.removeAllViews()
        courses.forEach { course ->
            val card = LayoutInflater.from(this).inflate(R.layout.item_grade_course, binding.courseGradesList, false)
            card.findViewById<TextView>(R.id.courseCode).text = course.code
            card.findViewById<TextView>(R.id.creditHours).setText(course.creditsId)
            card.findViewById<TextView>(R.id.courseTitle).setText(course.titleId)
            card.findViewById<TextView>(R.id.courseArabic).setText(course.arabicId)
            card.findViewById<TextView>(R.id.examScore).setText(course.scoreId)
            card.findViewById<ProgressBar>(R.id.examProgress).progress = course.score.toInt()
            card.findViewById<TextView>(R.id.gradeLetter).apply {
                setText(course.gradeId)
                contentDescription = getString(course.statusId)
                setBackgroundResource(if (course.gradeId == R.string.grades_grade_bplus) R.drawable.bg_dashboard_icon_amber else R.drawable.bg_dashboard_primary)
                setTextColor(ContextCompat.getColor(this@MidtermGradesActivity, if (course.gradeId == R.string.grades_grade_bplus) R.color.academic_navy else R.color.white))
            }
            card.findViewById<TextView>(R.id.statOne).setText(course.statOneId)
            setOptionalText(card.findViewById(R.id.statTwo), course.statTwoId)
            setOptionalText(card.findViewById(R.id.statThree), course.statThreeId)
            val extraScores = card.findViewById<View>(R.id.extraScores)
            if (course.extraOneId != null || course.extraTwoId != null) {
                extraScores.visibility = View.VISIBLE
                setOptionalValue(card.findViewById(R.id.extraOne), course.extraOneId, course.extraOneScoreId)
                setOptionalValue(card.findViewById(R.id.extraTwo), course.extraTwoId, course.extraTwoScoreId)
            }
            binding.courseGradesList.addView(card)
        }
    }

    private fun setOptionalText(view: TextView, textId: Int?) {
        if (textId == null) {
            view.visibility = View.GONE
        } else {
            view.visibility = View.VISIBLE
            view.setText(textId)
        }
    }

    private fun setOptionalValue(view: TextView, labelId: Int?, valueId: Int?) {
        if (labelId == null) {
            view.visibility = View.GONE
        } else {
            view.visibility = View.VISIBLE
            view.text = if (valueId == null) getString(labelId) else getString(labelId) + ": " + getString(valueId)
        }
    }

    private fun updateTermContent() {
        val hasPublishedResults = selectedTerm == TERM_FALL_2024
        val contentVisibility = if (hasPublishedResults) View.VISIBLE else View.GONE
        binding.gradesSummaryCard.visibility = contentVisibility
        binding.gradesDistributionCard.visibility = contentVisibility
        binding.registeredHeader.visibility = contentVisibility
        binding.courseGradesList.visibility = contentVisibility
        binding.petitionCard.visibility = contentVisibility
        binding.termUnavailableState.visibility = if (hasPublishedResults) View.GONE else View.VISIBLE
    }

    private fun bindActions() {
        binding.buttonNotifications.setOnClickListener { showMessage(R.string.schedule_notification_count) }
        binding.buttonAccount.setOnClickListener { showMessage(R.string.nav_account) }
        binding.buttonShare.setOnClickListener { showMessage(R.string.grades_soon) }
        binding.buttonTranscript.setOnClickListener { showMessage(R.string.grades_soon) }
        binding.buttonStudentQr.setOnClickListener { showMessage(R.string.grades_soon) }
        binding.buttonPaperReview.setOnClickListener { showMessage(R.string.grades_soon) }
        binding.buttonBylaws.setOnClickListener { showMessage(R.string.grades_soon) }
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

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private data class GradeCourse(
        val code: String,
        val creditsId: Int,
        val titleId: Int,
        val arabicId: Int,
        val scoreId: Int,
        val score: Float,
        val gradeId: Int,
        val statusId: Int,
        val statOneId: Int,
        val statTwoId: Int?,
        val statThreeId: Int?,
        val extraOneId: Int?,
        val extraOneScoreId: Int?,
        val extraTwoId: Int?,
        val extraTwoScoreId: Int?,
    )

    private companion object {
        const val KEY_TERM = "selected_grades_term"
        const val TERM_FALL_2024 = "fall_2024"
        const val TERM_SPRING_2024 = "spring_2024"
        const val TERM_FALL_2023 = "fall_2023"
    }
}
