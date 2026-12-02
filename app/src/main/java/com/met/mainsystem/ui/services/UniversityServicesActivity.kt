package com.met.mainsystem.ui.services

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.content.Context
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.snackbar.Snackbar
import com.met.mainsystem.R
import com.met.mainsystem.databinding.ActivityUniversityServicesBinding
import com.met.mainsystem.ui.common.applyEdgeToEdge
import com.met.mainsystem.ui.common.PortalBottomNavigation
import com.met.mainsystem.ui.dashboard.DashboardActivity
import com.met.mainsystem.ui.schedule.WeeklyScheduleActivity
import com.met.mainsystem.ui.learning.LecturesSectionsActivity
import com.met.mainsystem.ui.grades.MidtermGradesActivity
import com.met.mainsystem.ui.attendance.AttendanceTrackerActivity
import com.met.mainsystem.ui.learningcenter.LearningCenterActivity
import com.met.mainsystem.ui.exams.ElectronicExamsActivity
import com.met.mainsystem.ui.faculty.FacultyDashboardActivity
import com.met.mainsystem.ui.fees.FeePaymentActivity
import com.met.mainsystem.ui.library.MaterialLibraryActivity

class UniversityServicesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityUniversityServicesBinding
    private var selectedCategory: ServiceCategory? = null
    private var query: String = ""
    private val categories = ServiceCategory.values().toList()

    private val services by lazy {
        listOf(
            service(ServiceCategory.ACADEMIC, R.string.service_study_materials, R.string.service_study_materials_ar, R.string.service_study_materials_desc, R.drawable.ic_dashboard_book, action = ServiceAction.MATERIAL_LIBRARY),
            service(ServiceCategory.ACADEMIC, R.string.service_lectures, R.string.service_lectures_ar, R.string.service_lectures_desc, R.drawable.ic_dashboard_calendar, action = ServiceAction.LECTURES),
            service(ServiceCategory.ACADEMIC, R.string.service_exercises, R.string.service_exercises_ar, R.string.service_exercises_desc, R.drawable.ic_dashboard_grid),
            service(ServiceCategory.ACADEMIC, R.string.service_requirements, R.string.service_requirements_ar, R.string.service_requirements_desc, R.drawable.ic_dashboard_book),
            service(ServiceCategory.ACADEMIC, R.string.service_weekly_schedule, R.string.service_weekly_schedule_ar, R.string.service_weekly_schedule_desc, R.drawable.ic_dashboard_calendar, action = ServiceAction.WEEKLY_SCHEDULE),
            service(ServiceCategory.ACADEMIC, R.string.service_timetables, R.string.service_timetables_ar, R.string.service_timetables_desc, R.drawable.ic_dashboard_calendar),
            service(ServiceCategory.ACADEMIC, R.string.service_faculty_dashboard, R.string.service_faculty_dashboard_ar, R.string.service_faculty_dashboard_desc, R.drawable.ic_doctor, action = ServiceAction.FACULTY_DASHBOARD),

            service(ServiceCategory.EXAMS, R.string.service_midterm_grades, R.string.service_midterm_grades_ar, R.string.service_midterm_grades_desc, R.drawable.ic_dashboard_book, R.string.service_badge_updated, action = ServiceAction.GRADES),
            service(ServiceCategory.EXAMS, R.string.service_electronic_exams, R.string.service_electronic_exams_ar, R.string.service_electronic_exams_desc, R.drawable.ic_dashboard_grid, R.string.service_badge_upcoming, action = ServiceAction.ELECTRONIC_EXAMS),
            service(ServiceCategory.EXAMS, R.string.service_makeup_exams, R.string.service_makeup_exams_ar, R.string.service_makeup_exams_desc, R.drawable.ic_dashboard_calendar),
            service(ServiceCategory.EXAMS, R.string.service_attendance_system, R.string.service_attendance_system_ar, R.string.service_attendance_system_desc, R.drawable.ic_person, R.string.service_badge_safe, action = ServiceAction.ATTENDANCE),

            service(ServiceCategory.ADMIN, R.string.service_profile, R.string.service_profile_ar, R.string.service_profile_desc, R.drawable.ic_id_card),
            service(ServiceCategory.ADMIN, R.string.service_fee_payment, R.string.service_fee_payment_ar, R.string.service_fee_payment_desc, R.drawable.ic_dashboard_notice, R.string.service_badge_installment, action = ServiceAction.FEE_PAYMENT),
            service(ServiceCategory.ADMIN, R.string.service_security, R.string.service_security_ar, R.string.service_security_desc, R.drawable.ic_lock),

            service(ServiceCategory.COMMUNITY, R.string.service_system_mail, R.string.service_system_mail_ar, R.string.service_system_mail_desc, R.drawable.ic_email, R.string.service_badge_unread),
            service(ServiceCategory.COMMUNITY, R.string.service_activities, R.string.service_activities_ar, R.string.service_activities_desc, R.drawable.ic_school),
            service(ServiceCategory.COMMUNITY, R.string.service_university_news, R.string.service_university_news_ar, R.string.service_university_news_desc, R.drawable.ic_dashboard_notice),
            service(ServiceCategory.COMMUNITY, R.string.service_assignments, R.string.service_assignments_ar, R.string.service_assignments_desc, R.drawable.ic_dashboard_book),
            service(ServiceCategory.COMMUNITY, R.string.service_college_website, R.string.service_college_website_ar, R.string.service_college_website_desc, R.drawable.ic_settings),
            service(ServiceCategory.COMMUNITY, R.string.service_facebook_group, R.string.service_facebook_group_ar, R.string.service_facebook_group_desc, R.drawable.ic_school),
            service(ServiceCategory.COMMUNITY, R.string.service_support_contact, R.string.service_support_contact_ar, R.string.service_support_contact_desc, R.drawable.ic_doctor),
            service(ServiceCategory.COMMUNITY, R.string.service_logout, R.string.service_logout_ar, R.string.service_logout_desc, R.drawable.ic_arrow_back, action = ServiceAction.LOGOUT),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityUniversityServicesBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyEdgeToEdge(binding.root, binding.headerContent, lightStatusBar = true)

        selectedCategory = savedInstanceState?.getString(KEY_CATEGORY)?.let(ServiceCategory::valueOf)
        query = savedInstanceState?.getString(KEY_QUERY).orEmpty()
        binding.editServiceSearch.setText(query)
        renderFilters()
        bindActions()
        PortalBottomNavigation.bind(this, binding.root, PortalBottomNavigation.Section.SERVICES)
        renderServices()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(KEY_CATEGORY, selectedCategory?.name)
        outState.putString(KEY_QUERY, binding.editServiceSearch.text?.toString().orEmpty())
        super.onSaveInstanceState(outState)
    }

    private fun renderFilters() {
        binding.categoryFilters.removeAllViews()
        val filterItems = listOf(null) + categories
        filterItems.forEach { category ->
            val button = MaterialButton(this).apply {
                text = getString(category?.filterLabelId ?: R.string.services_filter_all)
                isAllCaps = false
                textSize = 13f
                cornerRadius = dp(28)
                insetTop = 0
                insetBottom = 0
                elevation = 0f
                minHeight = dp(42)
                minimumHeight = dp(42)
                setPadding(dp(16), 0, dp(16), 0)
                setOnClickListener {
                    selectedCategory = category
                    hideKeyboard()
                    renderFilters()
                    renderServices()
                }
            }
            val active = category == selectedCategory
            button.backgroundTintList = ContextCompat.getColorStateList(this, if (active) R.color.academic_navy else R.color.academic_tonal)
            button.setTextColor(ContextCompat.getColor(this, if (active) R.color.white else R.color.academic_navy))
            val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(42)).apply {
                marginEnd = dp(8)
            }
            binding.categoryFilters.addView(button, params)
        }
    }

    private fun bindActions() {
        binding.editServiceSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s?.toString().orEmpty()
                renderServices()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        binding.editServiceSearch.setOnEditorActionListener { view, _, _ ->
            (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(view.windowToken, 0)
            view.clearFocus()
            true
        }
        binding.buttonNotifications.setOnClickListener { showMessage(R.string.schedule_notification_count) }
        binding.buttonAccount.setOnClickListener { showMessage(R.string.nav_account) }
        binding.navHome.setOnClickListener { navigate(DashboardActivity::class.java) }
        binding.navSchedule.setOnClickListener { navigate(WeeklyScheduleActivity::class.java) }
        binding.navServices.setOnClickListener { binding.servicesScroll.smoothScrollTo(0, 0) }
        binding.navLearning.setOnClickListener { navigate(LearningCenterActivity::class.java) }
        binding.navAccount.setOnClickListener { showMessage(R.string.nav_account) }
    }

    private fun renderServices() {
        binding.serviceSections.removeAllViews()
        val normalizedQuery = query.trim().lowercase()
        var visibleCount = 0
        ServiceCategory.values().forEach { category ->
            if (selectedCategory != null && selectedCategory != category) return@forEach
            val matching = services.filter { item ->
                item.category == category && (normalizedQuery.isEmpty() || listOf(
                    getString(item.titleId), getString(item.arabicId), getString(item.descriptionId),
                ).any { it.lowercase().contains(normalizedQuery) })
            }
            if (matching.isEmpty()) return@forEach
            visibleCount += matching.size
            binding.serviceSections.addView(createGroupHeading(category, matching.size))
            matching.forEach { binding.serviceSections.addView(createServiceRow(it)) }
        }
        binding.serviceSections.visibility = if (visibleCount == 0) View.GONE else View.VISIBLE
        binding.noResults.visibility = if (visibleCount == 0) View.VISIBLE else View.GONE
    }

    private fun createGroupHeading(category: ServiceCategory, count: Int): View {
        val heading = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(0, dp(14), 0, dp(10))
        }
        val marker = View(this).apply {
            background = ContextCompat.getDrawable(this@UniversityServicesActivity, R.drawable.bg_accent_bar)
        }
        heading.addView(marker, LinearLayout.LayoutParams(dp(6), dp(22)).apply { marginEnd = dp(10) })
        val title = TextView(this).apply {
            text = getString(category.headingId)
            setTextColor(ContextCompat.getColor(this@UniversityServicesActivity, R.color.academic_navy))
            textSize = 19f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        heading.addView(title, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        val arabic = TextView(this).apply {
            text = getString(category.arabicHeadingId)
            setTextColor(ContextCompat.getColor(this@UniversityServicesActivity, R.color.academic_muted))
            textSize = 11f
        }
        heading.addView(arabic, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginEnd = dp(8) })
        val countPill = TextView(this).apply {
            text = getString(R.string.services_tools_count, count)
            setTextColor(ContextCompat.getColor(this@UniversityServicesActivity, R.color.academic_muted))
            textSize = 12f
            setPadding(dp(10), dp(5), dp(10), dp(5))
            background = ContextCompat.getDrawable(this@UniversityServicesActivity, R.drawable.bg_dashboard_muted)
        }
        heading.addView(countPill)
        return heading
    }

    private fun createServiceRow(item: ServiceItem): View {
        val card = LayoutInflater.from(this).inflate(R.layout.item_university_service, binding.serviceSections, false) as MaterialCardView
        val iconBackground = if (item.category == ServiceCategory.EXAMS && item.badgeId == R.string.service_badge_updated) R.drawable.bg_dashboard_icon_amber else when (item.category) {
            ServiceCategory.ACADEMIC -> R.drawable.bg_dashboard_icon_blue
            ServiceCategory.EXAMS -> R.drawable.bg_dashboard_icon_blue
            ServiceCategory.ADMIN -> R.drawable.bg_dashboard_muted
            ServiceCategory.COMMUNITY -> R.drawable.bg_dashboard_icon_blue
        }
        card.findViewById<View>(R.id.serviceIconContainer).background = ContextCompat.getDrawable(this, iconBackground)
        card.findViewById<ImageView>(R.id.serviceIcon).setImageResource(item.iconId)
        card.findViewById<ImageView>(R.id.serviceIcon).imageTintList = ContextCompat.getColorStateList(this, R.color.academic_navy)
        card.findViewById<TextView>(R.id.serviceTitle).setText(item.titleId)
        card.findViewById<TextView>(R.id.serviceArabic).setText(item.arabicId)
        card.findViewById<TextView>(R.id.serviceDescription).setText(item.descriptionId)
        item.badgeId?.let { badgeId ->
            card.findViewById<TextView>(R.id.serviceBadge).apply {
                visibility = View.VISIBLE
                setText(badgeId)
                if (badgeId == R.string.service_badge_upcoming || badgeId == R.string.service_badge_unread) {
                    background = ContextCompat.getDrawable(this@UniversityServicesActivity, R.drawable.bg_dashboard_icon_amber)
                    setTextColor(ContextCompat.getColor(this@UniversityServicesActivity, R.color.academic_navy))
                }
            }
        }
        card.contentDescription = getString(item.titleId) + ". " + getString(item.descriptionId)
        card.setOnClickListener { openService(item.action) }
        return card
    }

    private fun openService(action: ServiceAction) {
        when (action) {
            ServiceAction.WEEKLY_SCHEDULE -> navigate(WeeklyScheduleActivity::class.java)
            ServiceAction.LOGOUT -> showMessage(R.string.logout_requires_auth)
            ServiceAction.LECTURES -> navigate(LecturesSectionsActivity::class.java)
            ServiceAction.GRADES -> navigate(MidtermGradesActivity::class.java)
            ServiceAction.ATTENDANCE -> navigate(AttendanceTrackerActivity::class.java)
            ServiceAction.ELECTRONIC_EXAMS -> navigate(ElectronicExamsActivity::class.java)
            ServiceAction.FACULTY_DASHBOARD -> navigate(FacultyDashboardActivity::class.java)
            ServiceAction.FEE_PAYMENT -> navigate(FeePaymentActivity::class.java)
            ServiceAction.MATERIAL_LIBRARY -> navigate(MaterialLibraryActivity::class.java)
            ServiceAction.NONE -> showMessage(R.string.service_not_available)
        }
    }

    private fun navigate(activityClass: Class<out AppCompatActivity>) {
        startActivity(Intent(this, activityClass))
        finish()
    }

    private fun hideKeyboard() {
        (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(binding.editServiceSearch.windowToken, 0)
        binding.editServiceSearch.clearFocus()
    }

    private fun showMessage(messageId: Int) {
        Snackbar.make(binding.root, messageId, Snackbar.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun service(
        category: ServiceCategory,
        titleId: Int,
        arabicId: Int,
        descriptionId: Int,
        iconId: Int,
        badgeId: Int? = null,
        action: ServiceAction = ServiceAction.NONE,
    ) = ServiceItem(category, titleId, arabicId, descriptionId, iconId, badgeId, action)

    private data class ServiceItem(
        val category: ServiceCategory,
        val titleId: Int,
        val arabicId: Int,
        val descriptionId: Int,
        val iconId: Int,
        val badgeId: Int?,
        val action: ServiceAction,
    )

    private enum class ServiceCategory(val filterLabelId: Int, val headingId: Int, val arabicHeadingId: Int) {
        ACADEMIC(R.string.services_filter_academic, R.string.services_academic_group, R.string.services_academic_group_ar),
        EXAMS(R.string.services_filter_exams, R.string.services_exam_group, R.string.services_exam_group_ar),
        ADMIN(R.string.services_filter_admin, R.string.services_admin_group, R.string.services_admin_group_ar),
        COMMUNITY(R.string.services_filter_community, R.string.services_community_group, R.string.services_community_group_ar),
    }

    private enum class ServiceAction { NONE, WEEKLY_SCHEDULE, LECTURES, GRADES, ATTENDANCE, ELECTRONIC_EXAMS, FACULTY_DASHBOARD, FEE_PAYMENT, MATERIAL_LIBRARY, LOGOUT }

    private companion object {
        const val KEY_CATEGORY = "selected_category"
        const val KEY_QUERY = "service_query"
    }
}
