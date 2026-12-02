package com.met.mainsystem.ui.learningcenter

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.snackbar.Snackbar
import com.met.mainsystem.R
import com.met.mainsystem.databinding.ActivityLearningCenterBinding
import com.met.mainsystem.databinding.ItemLearningQuizBinding
import com.met.mainsystem.ui.attendance.AttendanceTrackerActivity
import com.met.mainsystem.ui.common.applyEdgeToEdge
import com.met.mainsystem.ui.common.PortalBottomNavigation
import com.met.mainsystem.ui.dashboard.DashboardActivity
import com.met.mainsystem.ui.livelecture.LiveLectureActivity
import com.met.mainsystem.ui.schedule.WeeklyScheduleActivity
import com.met.mainsystem.ui.services.UniversityServicesActivity

class LearningCenterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLearningCenterBinding
    private var selectedTab = LearningTab.LIBRARY
    private var selectedCourse = COURSE_ALL
    private var query = ""

    private val materials by lazy {
        listOf(
            LearningMaterial("CS301", R.string.learning_material_algorithms, R.string.learning_material_algorithms_meta, true),
            LearningMaterial("CS302", R.string.learning_material_database, R.string.learning_material_database_meta),
            LearningMaterial("IT204", R.string.learning_material_networks, R.string.learning_material_networks_meta),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLearningCenterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyEdgeToEdge(binding.root, binding.headerContent, lightStatusBar = true)

        selectedTab = savedInstanceState?.getString(KEY_TAB)?.let(LearningTab::valueOf) ?: LearningTab.LIBRARY
        selectedCourse = savedInstanceState?.getString(KEY_COURSE) ?: COURSE_ALL
        query = savedInstanceState?.getString(KEY_QUERY).orEmpty()
        binding.editLearningSearch.setText(query)
        renderTabs()
        renderCourseFilters()
        renderMaterials()
        bindQuizzes()
        updateContent()
        bindActions()
        PortalBottomNavigation.bind(this, binding.root, PortalBottomNavigation.Section.LEARNING)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(KEY_TAB, selectedTab.name)
        outState.putString(KEY_COURSE, selectedCourse)
        outState.putString(KEY_QUERY, binding.editLearningSearch.text?.toString().orEmpty())
        super.onSaveInstanceState(outState)
    }

    private fun renderTabs() {
        binding.learningTabs.removeAllViews()
        LearningTab.values().forEach { tab ->
            val active = tab == selectedTab
            val button = MaterialButton(this).apply {
                setText(tab.labelId)
                isAllCaps = false
                textSize = 13f
                cornerRadius = dp(22)
                insetTop = 0
                insetBottom = 0
                minHeight = dp(42)
                minimumHeight = dp(42)
                setPadding(dp(14), 0, dp(14), 0)
                backgroundTintList = ContextCompat.getColorStateList(this@LearningCenterActivity, if (active) R.color.academic_navy else R.color.academic_tonal)
                setTextColor(ContextCompat.getColor(this@LearningCenterActivity, if (active) R.color.white else R.color.academic_navy))
                setOnClickListener {
                    selectedTab = tab
                    renderTabs()
                    updateContent()
                }
            }
            binding.learningTabs.addView(button, LinearLayout.LayoutParams(-2, dp(42)).apply { marginEnd = dp(7) })
        }
    }

    private fun renderCourseFilters() {
        binding.courseFilters.removeAllViews()
        val filters = listOf(
            COURSE_ALL to R.string.learning_filter_all,
            "CS301" to R.string.learning_filter_cs301,
            "CS302" to R.string.learning_filter_cs302,
            "IT204" to R.string.learning_filter_it204,
            "HU102" to R.string.learning_filter_hu102,
        )
        filters.forEach { (course, labelId) ->
            val active = course == selectedCourse
            val button = MaterialButton(this).apply {
                setText(labelId)
                isAllCaps = false
                textSize = 12f
                cornerRadius = dp(19)
                insetTop = 0
                insetBottom = 0
                minHeight = dp(38)
                minimumHeight = dp(38)
                setPadding(dp(12), 0, dp(12), 0)
                backgroundTintList = ContextCompat.getColorStateList(this@LearningCenterActivity, if (active) R.color.academic_blue else R.color.academic_tonal)
                setTextColor(ContextCompat.getColor(this@LearningCenterActivity, if (active) R.color.white else R.color.academic_navy))
                setOnClickListener {
                    selectedCourse = course
                    renderCourseFilters()
                    renderMaterials()
                }
            }
            binding.courseFilters.addView(button, LinearLayout.LayoutParams(-2, dp(38)).apply { marginEnd = dp(7) })
        }
    }

    private fun renderMaterials() {
        binding.materialList.removeAllViews()
        val normalizedQuery = query.trim().lowercase()
        val visibleMaterials = materials.filter { material ->
            val matchesCourse = selectedCourse == COURSE_ALL || selectedCourse == material.courseCode
            val searchText = getString(material.titleId) + " " + getString(material.metaId) + " " + material.courseCode
            matchesCourse && (normalizedQuery.isEmpty() || searchText.lowercase().contains(normalizedQuery))
        }
        visibleMaterials.forEachIndexed { index, material ->
            val card = LayoutInflater.from(this).inflate(R.layout.item_learning_material, binding.materialList, false) as MaterialCardView
            card.findViewById<TextView>(R.id.materialTitle).setText(material.titleId)
            card.findViewById<TextView>(R.id.materialMeta).setText(material.metaId)
            card.findViewById<ImageButton>(R.id.buttonMaterialAction).setOnClickListener { showMessage(R.string.learning_action_soon) }
            card.setOnClickListener { showMessage(R.string.learning_action_soon) }
            if (material.progressVisible) {
                card.findViewById<ProgressBar>(R.id.materialProgress).apply { visibility = View.VISIBLE; progress = 78 }
            }
            card.contentDescription = getString(material.titleId) + ". " + getString(material.metaId)
            binding.materialList.addView(card)
        }
        binding.emptyResourcesState.visibility = if (visibleMaterials.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun bindQuizzes() {
        bindQuiz(
            binding.completedQuiz,
            R.string.learning_quiz_title,
            R.string.learning_quiz_meta,
            R.string.learning_quiz_result,
            R.string.learning_quiz_review,
            R.string.learning_quiz_retake,
            true,
        )
        bindQuiz(
            binding.practiceQuiz,
            R.string.learning_practice_title,
            R.string.learning_practice_meta,
            R.string.learning_practice_status,
            R.string.learning_practice_action,
            R.string.learning_tab_quizzes,
            false,
        )
    }

    private fun bindQuiz(binding: ItemLearningQuizBinding, title: Int, meta: Int, status: Int, primaryAction: Int, secondaryAction: Int, complete: Boolean) {
        binding.quizTitle.setText(title)
        binding.quizMeta.setText(meta)
        binding.quizStatus.setText(status)
        binding.quizStatus.setBackgroundResource(if (complete) R.drawable.bg_dashboard_icon_green else R.drawable.bg_dashboard_icon_amber)
        binding.quizPrimaryAction.setText(primaryAction)
        binding.quizSecondaryAction.setText(secondaryAction)
        binding.quizSecondaryAction.visibility = if (complete) View.VISIBLE else View.GONE
        binding.quizPrimaryAction.setOnClickListener { showMessage(R.string.learning_action_soon) }
        binding.quizSecondaryAction.setOnClickListener { showMessage(R.string.learning_action_soon) }
    }

    private fun updateContent() {
        binding.libraryContent.visibility = if (selectedTab == LearningTab.LIBRARY) View.VISIBLE else View.GONE
        binding.lecturesContent.visibility = if (selectedTab == LearningTab.LECTURES) View.VISIBLE else View.GONE
        binding.quizzesContent.visibility = if (selectedTab == LearningTab.QUIZZES) View.VISIBLE else View.GONE
        binding.progressContent.visibility = if (selectedTab == LearningTab.PROGRESS) View.VISIBLE else View.GONE
        binding.buttonAskQuestion.visibility = if (selectedTab == LearningTab.PROGRESS) View.GONE else View.VISIBLE
    }

    private fun bindActions() {
        binding.editLearningSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s?.toString().orEmpty()
                renderMaterials()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        binding.buttonNotifications.setOnClickListener { showMessage(R.string.schedule_notification_count) }
        binding.buttonAccount.setOnClickListener { showMessage(R.string.nav_account) }
        binding.buttonJoinLecture.setOnClickListener { openLiveLecture() }
        binding.liveLectureCard.setOnClickListener { openLiveLecture() }
        binding.buttonRemind.setOnClickListener { showMessage(R.string.learning_action_soon) }
        binding.buttonQuickQuiz.setOnClickListener {
            selectedTab = LearningTab.QUIZZES
            renderTabs()
            updateContent()
            binding.learningScroll.smoothScrollTo(0, binding.learningTabs.top)
        }
        binding.buttonShowAllMaterials.setOnClickListener {
            selectedCourse = COURSE_ALL
            query = ""
            binding.editLearningSearch.setText("")
            renderCourseFilters()
            renderMaterials()
        }
        binding.buttonAskQuestion.setOnClickListener { showMessage(R.string.learning_action_soon) }
        binding.secondaryRecordingCard.setOnClickListener { showMessage(R.string.learning_action_soon) }
        binding.navHome.setOnClickListener { navigate(DashboardActivity::class.java) }
        binding.navSchedule.setOnClickListener { navigate(WeeklyScheduleActivity::class.java) }
        binding.navServices.setOnClickListener { navigate(UniversityServicesActivity::class.java) }
        binding.navLearning.setOnClickListener { binding.learningScroll.smoothScrollTo(0, 0) }
        binding.navAccount.setOnClickListener { showMessage(R.string.nav_account) }
    }

    private fun navigate(activityClass: Class<out AppCompatActivity>) {
        startActivity(Intent(this, activityClass))
        finish()
    }

    private fun openLiveLecture() {
        startActivity(Intent(this, LiveLectureActivity::class.java))
    }

    private fun showMessage(messageId: Int) {
        Snackbar.make(binding.root, messageId, Snackbar.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private data class LearningMaterial(val courseCode: String, val titleId: Int, val metaId: Int, val progressVisible: Boolean = false)

    private enum class LearningTab(val labelId: Int) {
        LIBRARY(R.string.learning_tab_library), LECTURES(R.string.learning_tab_lectures), QUIZZES(R.string.learning_tab_quizzes), PROGRESS(R.string.learning_tab_progress),
    }

    private companion object {
        const val KEY_TAB = "learning_tab"
        const val KEY_COURSE = "learning_course"
        const val KEY_QUERY = "learning_query"
        const val COURSE_ALL = "all"
    }
}
