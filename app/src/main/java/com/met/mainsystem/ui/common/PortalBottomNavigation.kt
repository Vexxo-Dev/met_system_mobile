package com.met.mainsystem.ui.common

import android.content.Intent
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.children
import com.met.mainsystem.R
import com.met.mainsystem.ui.dashboard.DashboardActivity

/** Keeps the portal destinations, active state, and tap behavior consistent across screens. */
object PortalBottomNavigation {

    enum class Section { HOME, SCHEDULE, SERVICES, LEARNING, LIBRARY, ACCOUNT, NONE }

    private data class Destination(val id: Int, val section: Section, val route: String?)

    private val destinations = listOf(
        Destination(R.id.navHome, Section.HOME, DashboardActivity.DESTINATION_HOME),
        Destination(R.id.navSchedule, Section.SCHEDULE, DashboardActivity.DESTINATION_SCHEDULE),
        Destination(R.id.navServices, Section.SERVICES, DashboardActivity.DESTINATION_SERVICES),
        Destination(R.id.navLearning, Section.LEARNING, DashboardActivity.DESTINATION_LEARNING),
        Destination(R.id.navLibrary, Section.LIBRARY, DashboardActivity.DESTINATION_LEARNING),
        Destination(R.id.navGrades, Section.SERVICES, DashboardActivity.DESTINATION_SERVICES),
        Destination(R.id.navProfile, Section.ACCOUNT, DashboardActivity.DESTINATION_ACCOUNT),
        Destination(R.id.navAccount, Section.ACCOUNT, DashboardActivity.DESTINATION_ACCOUNT),
    )

    fun bind(activity: androidx.appcompat.app.AppCompatActivity, root: View, activeSection: Section) {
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

            val route = destination.route ?: return@forEach
            item.setOnClickListener {
                activity.startActivity(
                    Intent(activity, DashboardActivity::class.java)
                        .putExtra(DashboardActivity.EXTRA_START_DESTINATION, route)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP),
                )
                activity.finish()
            }
        }
    }
}
