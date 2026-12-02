package com.met.mainsystem.ui.common

import android.app.Activity
import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.children
import androidx.core.widget.NestedScrollView
import com.met.mainsystem.R
import com.met.mainsystem.ui.dashboard.DashboardActivity
import com.met.mainsystem.ui.grades.MidtermGradesActivity
import com.met.mainsystem.ui.learningcenter.LearningCenterActivity
import com.met.mainsystem.ui.library.MaterialLibraryActivity
import com.met.mainsystem.ui.schedule.WeeklyScheduleActivity
import com.met.mainsystem.ui.services.UniversityServicesActivity

/** Keeps the portal destinations, active state, and tap behavior consistent across screens. */
object PortalBottomNavigation {

    enum class Section { HOME, SCHEDULE, SERVICES, LEARNING, LIBRARY, GRADES, NONE }

    private data class Destination(val id: Int, val section: Section, val activity: Class<out Activity>?)

    private val destinations = listOf(
        Destination(R.id.navHome, Section.HOME, DashboardActivity::class.java),
        Destination(R.id.navSchedule, Section.SCHEDULE, WeeklyScheduleActivity::class.java),
        Destination(R.id.navServices, Section.SERVICES, UniversityServicesActivity::class.java),
        Destination(R.id.navLearning, Section.LEARNING, LearningCenterActivity::class.java),
        Destination(R.id.navLibrary, Section.LIBRARY, MaterialLibraryActivity::class.java),
        Destination(R.id.navGrades, Section.GRADES, MidtermGradesActivity::class.java),
        Destination(R.id.navProfile, Section.NONE, null),
    )

    fun bind(activity: Activity, root: View, activeSection: Section) {
        val selectedColor = ContextCompat.getColor(activity, R.color.academic_blue)
        val idleColor = ContextCompat.getColor(activity, R.color.academic_muted)

        destinations.forEach { destination ->
            val item = root.findViewById<View>(destination.id) ?: return@forEach
            val selected = destination.section == activeSection
            item.isSelected = selected
            item.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_YES
            item.contentDescription = item.contentDescription?.toString()?.let { label ->
                if (selected) "$label, selected" else label
            }
            if (item is ViewGroup) {
                item.children.forEach { child ->
                    when (child) {
                        is ImageView -> child.setColorFilter(if (selected) selectedColor else idleColor)
                        is TextView -> {
                            child.setTextColor(if (selected) selectedColor else idleColor)
                            child.isSelected = selected
                        }
                    }
                }
            }

            val target = destination.activity ?: return@forEach
            item.setOnClickListener {
                if (activity.javaClass == target) {
                    findFirstScrollView(root)?.smoothScrollTo(0, 0)
                } else {
                    activity.startActivity(Intent(activity, target))
                    activity.finish()
                }
            }
        }
    }

    private fun findFirstScrollView(view: View): NestedScrollView? {
        if (view is NestedScrollView) return view
        if (view !is ViewGroup) return null
        for (child in view.children) {
            val scrollView = findFirstScrollView(child)
            if (scrollView != null) return scrollView
        }
        return null
    }
}
