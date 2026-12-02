package com.met.mainsystem.ui.exams

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.met.mainsystem.R
import com.met.mainsystem.databinding.ActivityElectronicExamsBinding
import com.met.mainsystem.databinding.ItemExamHistoryBinding
import com.met.mainsystem.databinding.ItemExamUpcomingBinding
import com.met.mainsystem.ui.common.applyEdgeToEdge
import com.met.mainsystem.ui.common.PortalBottomNavigation
import com.met.mainsystem.ui.dashboard.DashboardActivity
import com.met.mainsystem.ui.learningcenter.LearningCenterActivity
import com.met.mainsystem.ui.activeexam.ActiveExamActivity
import com.met.mainsystem.ui.schedule.WeeklyScheduleActivity
import com.met.mainsystem.ui.services.UniversityServicesActivity

class ElectronicExamsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityElectronicExamsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityElectronicExamsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyEdgeToEdge(binding.root, binding.headerContent, lightStatusBar = true)

        bindUpcoming(binding.upcomingCisco, R.string.exams_it204, R.string.exams_attempt, R.string.exams_tomorrow, R.string.exams_time_10, R.string.exams_cisco_quiz, R.string.exams_cisco_ar, R.string.exams_30_min, R.string.exams_15_items, R.string.exams_pass_70, R.string.exams_proctoring)
        bindUpcoming(binding.upcomingMl, R.string.exams_cs305, R.string.exams_midterm_quiz, R.string.exams_nov_02, R.string.exams_time_130, R.string.exams_ml_quiz, R.string.exams_ml_ar, R.string.exams_50_min, R.string.exams_25_items, R.string.exams_pass_60, R.string.exams_campus_terminal)
        bindHistory(binding.historySe401, "SE401", R.string.exams_history_se401_meta, R.string.exams_history_se401, R.string.exams_score_19, R.string.exams_95_excellent, R.string.exams_verified, R.string.exams_model_solution)
        bindHistory(binding.historyDb201, "DB201", R.string.exams_history_db201_meta, R.string.exams_history_db201, R.string.exams_score_17, R.string.exams_85_good, R.string.exams_reviewed, R.string.exams_review_answers)
        bindHistory(binding.historyMa102, "MA102", R.string.exams_history_ma102_meta, R.string.exams_history_ma102, R.string.exams_score_10, R.string.exams_100_perfect, R.string.exams_auto_evaluation, R.string.exams_model_solution)
        bindActions()
        PortalBottomNavigation.bind(this, binding.root, PortalBottomNavigation.Section.SERVICES)
    }

    private fun bindUpcoming(
        binding: ItemExamUpcomingBinding,
        courseId: Int,
        attemptId: Int,
        dateId: Int,
        timeId: Int,
        titleId: Int,
        arabicId: Int,
        durationId: Int,
        questionsId: Int,
        passMarkId: Int,
        modeId: Int,
    ) {
        binding.examCourse.setText(courseId)
        binding.examAttempt.setText(attemptId)
        binding.examDate.setText(dateId)
        binding.examTime.setText(timeId)
        binding.examTitle.setText(titleId)
        binding.examArabic.setText(arabicId)
        binding.examDuration.setText(durationId)
        binding.examQuestions.setText(questionsId)
        binding.examPassMark.setText(passMarkId)
        binding.examMode.setText(modeId)
        binding.buttonInstructions.setOnClickListener { showMessage(R.string.exams_action_soon) }
        binding.root.setOnClickListener { showMessage(R.string.exams_action_soon) }
    }

    private fun bindHistory(
        binding: ItemExamHistoryBinding,
        course: String,
        metaId: Int,
        titleId: Int,
        scoreId: Int,
        gradeId: Int,
        reviewId: Int,
        solutionId: Int,
    ) {
        binding.historyCourse.text = course
        binding.historyMeta.setText(metaId)
        binding.historyTitle.setText(titleId)
        binding.historyScore.setText(scoreId)
        binding.historyGrade.setText(gradeId)
        binding.historyReview.setText(reviewId)
        binding.historySolution.setText(solutionId)
        binding.root.setOnClickListener { showMessage(R.string.exams_action_soon) }
    }

    private fun bindActions() {
        binding.buttonNotifications.setOnClickListener { showMessage(R.string.schedule_notification_count) }
        binding.buttonAccount.setOnClickListener { showMessage(R.string.nav_account) }
        binding.buttonEnterExam.setOnClickListener {
            startActivity(Intent(this, ActiveExamActivity::class.java))
        }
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
