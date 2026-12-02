package com.met.mainsystem.ui.schedule

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.children
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.snackbar.Snackbar
import com.met.mainsystem.R
import com.met.mainsystem.databinding.ActivityWeeklyScheduleBinding
import com.met.mainsystem.ui.common.applyEdgeToEdge
import com.met.mainsystem.ui.common.PortalBottomNavigation
import com.met.mainsystem.ui.dashboard.DashboardActivity
import com.met.mainsystem.ui.learningcenter.LearningCenterActivity

class WeeklyScheduleActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWeeklyScheduleBinding
    private var selectedDay = 1
    private var weeklyMode = false

    private val days by lazy {
        listOf(
            ScheduleDay(R.string.schedule_sun_ar, R.string.schedule_sun_short, R.string.schedule_day_15, R.string.schedule_day_sunday, DayState.UNAVAILABLE),
            ScheduleDay(R.string.schedule_mon_ar, R.string.schedule_mon_short, R.string.schedule_day_16, R.string.schedule_day_monday, DayState.POPULATED),
            ScheduleDay(R.string.schedule_tue_ar, R.string.schedule_tue_short, R.string.schedule_day_17, R.string.schedule_day_tuesday, DayState.UNAVAILABLE),
            ScheduleDay(R.string.schedule_wed_ar, R.string.schedule_wed_short, R.string.schedule_day_18, R.string.schedule_day_wednesday, DayState.UNAVAILABLE),
            ScheduleDay(R.string.schedule_thu_ar, R.string.schedule_thu_short, R.string.schedule_day_19, R.string.schedule_day_thursday, DayState.UNAVAILABLE),
            ScheduleDay(R.string.schedule_fri_ar, R.string.schedule_fri_short, R.string.schedule_day_20, R.string.schedule_day_friday, DayState.EMPTY),
            ScheduleDay(R.string.schedule_sat_ar, R.string.schedule_sat_short, R.string.schedule_day_21, R.string.schedule_day_saturday, DayState.EMPTY),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityWeeklyScheduleBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyEdgeToEdge(binding.root, binding.headerContent, lightStatusBar = true)

        selectedDay = savedInstanceState?.getInt(KEY_DAY, 1)?.coerceIn(days.indices) ?: 1
        weeklyMode = savedInstanceState?.getBoolean(KEY_WEEKLY, false) ?: false
        renderDaySelector()
        renderMondaySessions()
        renderWeekOverview()
        bindActions()
        PortalBottomNavigation.bind(this, binding.root, PortalBottomNavigation.Section.SCHEDULE)
        updateScreen()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_DAY, selectedDay)
        outState.putBoolean(KEY_WEEKLY, weeklyMode)
        outState.putBoolean(KEY_ALERT_VISIBLE, binding.roomAlert.visibility == View.VISIBLE)
        super.onSaveInstanceState(outState)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        if (!savedInstanceState.getBoolean(KEY_ALERT_VISIBLE, true)) binding.roomAlert.visibility = View.GONE
    }

    private fun renderDaySelector() {
        days.forEachIndexed { index, day ->
            val chip = LayoutInflater.from(this).inflate(R.layout.item_schedule_day, binding.daySelector, false) as MaterialCardView
            chip.contentDescription = getString(day.fullNameId) + ", " + getString(day.dateId)
            chip.isSelected = index == selectedDay
            chip.setOnClickListener {
                selectedDay = index
                updateScreen()
            }
            chip.findViewById<TextView>(R.id.dayArabic).setText(day.arabicNameId)
            chip.findViewById<TextView>(R.id.dayNumber).setText(day.dateId)
            chip.findViewById<TextView>(R.id.dayEnglish).setText(day.shortNameId)
            binding.daySelector.addView(chip)
        }
    }

    private fun renderMondaySessions() {
        val sessions = listOf(
            ScheduleSession(R.string.session_algorithms_code, R.string.session_algorithms_status, R.string.session_algorithms_time, R.string.session_algorithms_title, R.string.session_algorithms_teacher, R.string.session_algorithms_room, R.color.academic_blue),
            ScheduleSession(R.string.session_networks_code, R.string.session_room_changed, R.string.session_networks_time, R.string.session_networks_title, R.string.session_networks_teacher, R.string.session_networks_new_room, R.color.academic_amber, oldRoomId = R.string.session_networks_old_room),
            ScheduleSession(R.string.session_lab_code, R.string.session_laptop_required, R.string.session_lab_time, R.string.session_lab_title, R.string.session_lab_teacher, R.string.session_lab_room, R.color.academic_muted),
            ScheduleSession(R.string.session_writing_code, R.string.session_online_badge, R.string.session_writing_time, R.string.session_writing_title, R.string.session_writing_teacher, R.string.session_zoom, R.color.academic_blue_light, online = true),
        )
        sessions.forEach { session ->
            val card = LayoutInflater.from(this).inflate(R.layout.item_schedule_session, binding.sessionList, false)
            card.findViewById<View>(R.id.sessionAccent).setBackgroundColor(ContextCompat.getColor(this, session.accentColorId))
            card.findViewById<TextView>(R.id.sessionCode).setText(session.codeId)
            card.findViewById<TextView>(R.id.sessionStatus).setText(session.statusId)
            card.findViewById<TextView>(R.id.sessionTime).setText(session.timeId)
            card.findViewById<TextView>(R.id.sessionTitle).setText(session.titleId)
            card.findViewById<TextView>(R.id.sessionTeacher).setText(session.teacherId)
            card.findViewById<TextView>(R.id.sessionRoom).setText(session.roomId)

            session.oldRoomId?.let { oldRoomId ->
                card.findViewById<View>(R.id.roomChangeNotice).visibility = View.VISIBLE
                card.findViewById<TextView>(R.id.oldRoom).setText(oldRoomId)
                card.findViewById<TextView>(R.id.newRoom).setText(session.roomId)
                card.findViewById<TextView>(R.id.sessionRoom).visibility = View.GONE
            }
            if (session.online) {
                card.findViewById<TextView>(R.id.sessionRoom).visibility = View.GONE
                card.findViewById<MaterialButton>(R.id.buttonJoinSession).apply {
                    visibility = View.VISIBLE
                    setOnClickListener { showMessage(R.string.schedule_soon) }
                }
            }
            binding.sessionList.addView(card)
        }
    }

    private fun renderWeekOverview() {
        val counts = mapOf(
            DayState.POPULATED to R.string.schedule_count_four,
            DayState.EMPTY to R.string.schedule_count_none,
            DayState.UNAVAILABLE to R.string.schedule_day_count_unknown,
        )
        days.forEachIndexed { index, day ->
            val row = LayoutInflater.from(this).inflate(R.layout.item_schedule_week_overview, binding.weekOverviewList, false) as MaterialCardView
            row.findViewById<TextView>(R.id.overviewDayName).text = "${getString(day.fullNameId)}  ${getString(day.dateId)}"
            row.findViewById<TextView>(R.id.overviewDayCount).setText(counts.getValue(day.state))
            row.setOnClickListener {
                selectedDay = index
                setMode(weekly = false)
            }
            binding.weekOverviewList.addView(row)
        }
    }

    private fun bindActions() {
        binding.buttonDismissAlert.setOnClickListener { binding.roomAlert.visibility = View.GONE }
        binding.buttonDaily.setOnClickListener { setMode(weekly = false) }
        binding.buttonWeekly.setOnClickListener { setMode(weekly = true) }
        binding.buttonNotifications.setOnClickListener { showMessage(R.string.schedule_notification_count) }
        binding.buttonAccount.setOnClickListener { showMessage(R.string.nav_account) }
        binding.buttonDownloadPdf.setOnClickListener { showMessage(R.string.schedule_soon) }
        binding.buttonSyncGoogle.setOnClickListener { showMessage(R.string.schedule_soon) }
        binding.buttonEmailOffice.setOnClickListener { showMessage(R.string.schedule_soon) }
        binding.buttonBookOffice.setOnClickListener { showMessage(R.string.schedule_soon) }
        binding.campusMapCard.setOnClickListener { showMessage(R.string.schedule_soon) }

        binding.navHome.setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        }
        binding.navSchedule.setOnClickListener { binding.scheduleScroll.smoothScrollTo(0, 0) }
        binding.navServices.setOnClickListener { showMessage(R.string.schedule_soon) }
        binding.navLearning.setOnClickListener { navigate(LearningCenterActivity::class.java) }
        binding.navAccount.setOnClickListener { showMessage(R.string.nav_account) }
    }

    private fun setMode(weekly: Boolean) {
        weeklyMode = weekly
        updateScreen()
        if (weekly) binding.scheduleScroll.smoothScrollTo(0, 0)
    }

    private fun updateScreen() {
        val activeColor = ContextCompat.getColor(this, R.color.academic_navy)
        val idleColor = ContextCompat.getColor(this, android.R.color.transparent)
        val activeText = ContextCompat.getColor(this, R.color.white)
        val idleText = ContextCompat.getColor(this, R.color.academic_muted)
        binding.buttonDaily.backgroundTintList = android.content.res.ColorStateList.valueOf(if (weeklyMode) idleColor else activeColor)
        binding.buttonDaily.setTextColor(if (weeklyMode) idleText else activeText)
        binding.buttonWeekly.backgroundTintList = android.content.res.ColorStateList.valueOf(if (weeklyMode) activeColor else idleColor)
        binding.buttonWeekly.setTextColor(if (weeklyMode) activeText else idleText)

        binding.dailyContent.visibility = if (weeklyMode) View.GONE else View.VISIBLE
        binding.weeklyContent.visibility = if (weeklyMode) View.VISIBLE else View.GONE
        val state = days[selectedDay].state
        binding.daySelector.children.forEachIndexed { index, view ->
            val chip = view as MaterialCardView
            val selected = index == selectedDay
            chip.setCardBackgroundColor(ContextCompat.getColor(this, if (selected) R.color.academic_navy else R.color.academic_tonal))
            chip.findViewById<TextView>(R.id.dayArabic).setTextColor(ContextCompat.getColor(this, if (selected) R.color.white else R.color.academic_navy))
            chip.findViewById<TextView>(R.id.dayNumber).setTextColor(ContextCompat.getColor(this, if (selected) R.color.white else R.color.academic_navy))
            chip.findViewById<TextView>(R.id.dayEnglish).setTextColor(ContextCompat.getColor(this, if (selected) R.color.academic_blue_light else R.color.academic_muted))
        }
        binding.textDayHeading.text = getString(R.string.schedule_day_heading_format, getString(days[selectedDay].fullNameId))
        binding.sessionList.visibility = if (!weeklyMode && state == DayState.POPULATED) View.VISIBLE else View.GONE
        binding.daySummaryCard.visibility = if (!weeklyMode && state == DayState.POPULATED) View.VISIBLE else View.GONE
        binding.emptyDayState.visibility = if (!weeklyMode && state == DayState.EMPTY) View.VISIBLE else View.GONE
        binding.partialDayState.visibility = if (!weeklyMode && state == DayState.UNAVAILABLE) View.VISIBLE else View.GONE
        binding.textClassCount.visibility = if (state == DayState.POPULATED && !weeklyMode) View.VISIBLE else View.GONE
        binding.textClassHours.visibility = if (state == DayState.POPULATED && !weeklyMode) View.VISIBLE else View.GONE
        binding.textDayHeading.visibility = if (!weeklyMode && state == DayState.POPULATED) View.VISIBLE else View.GONE
    }

    private fun showMessage(messageId: Int) {
        Snackbar.make(binding.root, messageId, Snackbar.LENGTH_SHORT).show()
    }

    private fun navigate(activityClass: Class<out AppCompatActivity>) {
        startActivity(Intent(this, activityClass))
        finish()
    }

    private data class ScheduleDay(
        val arabicNameId: Int,
        val shortNameId: Int,
        val dateId: Int,
        val fullNameId: Int,
        val state: DayState,
    )

    private data class ScheduleSession(
        val codeId: Int,
        val statusId: Int,
        val timeId: Int,
        val titleId: Int,
        val teacherId: Int,
        val roomId: Int,
        val accentColorId: Int,
        val oldRoomId: Int? = null,
        val online: Boolean = false,
    )

    private enum class DayState { POPULATED, EMPTY, UNAVAILABLE }

    private companion object {
        const val KEY_DAY = "selected_day"
        const val KEY_WEEKLY = "weekly_mode"
        const val KEY_ALERT_VISIBLE = "room_alert_visible"
    }
}
