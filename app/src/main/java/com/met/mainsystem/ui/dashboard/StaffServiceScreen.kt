package com.met.mainsystem.ui.dashboard

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.met.mainsystem.R

internal enum class StaffSection(val feature: String) {
    SCHEDULE("schedule"),
    LECTURES("lectures"),
    EXAMS("exams"),
    GRADES("grades"),
    TASKS("tasks"),
    MATERIALS("materials"),
    INVIGILATION("invigilation"),
    PROJECTS("projects");

    val route: String get() = "staff/$feature"
}

private data class StaffEntry(
    val title: Int,
    val detail: Int,
    val action: Int? = null,
    val completed: Int? = null,
)

@Composable
internal fun StaffServiceScreen(section: StaffSection, isDoctor: Boolean, onBack: () -> Unit) {
    val title = when (section) {
        StaffSection.SCHEDULE -> if (isDoctor) R.string.doctor_schedule_service else R.string.instructor_schedule_title
        StaffSection.LECTURES -> if (isDoctor) R.string.doctor_lectures_service else R.string.instructor_lectures
        StaffSection.EXAMS -> if (isDoctor) R.string.doctor_exams_service else R.string.instructor_exams
        StaffSection.GRADES -> R.string.doctor_review_service
        StaffSection.TASKS -> R.string.instructor_tasks
        StaffSection.MATERIALS -> R.string.instructor_materials
        StaffSection.INVIGILATION -> R.string.instructor_invigilation
        StaffSection.PROJECTS -> R.string.instructor_projects
    }
    val entries = when (section) {
        StaffSection.SCHEDULE -> if (isDoctor) {
            listOf(
                StaffEntry(R.string.session_algorithms_title, R.string.staff_doctor_morning_slot),
                StaffEntry(R.string.live_lecture_course, R.string.staff_doctor_online_slot),
            )
        } else {
            listOf(
                StaffEntry(R.string.staff_instructor_lab, R.string.staff_instructor_lab_slot),
                StaffEntry(R.string.instructor_next_course, R.string.instructor_next_location),
            )
        }
        StaffSection.LECTURES -> listOf(
            StaffEntry(R.string.lectures_next_title, R.string.staff_lecture_graph_details, R.string.staff_mark_prepared, R.string.staff_prepared),
            StaffEntry(R.string.reader_document, R.string.staff_lecture_memory_details, R.string.staff_mark_prepared, R.string.staff_prepared),
        )
        StaffSection.EXAMS -> listOf(
            StaffEntry(R.string.dashboard_exam_course, R.string.staff_exam_cs301_details, R.string.staff_mark_exam_reviewed, R.string.staff_exam_reviewed),
            StaffEntry(R.string.exams_live_title, R.string.staff_exam_cs302_details, R.string.staff_mark_exam_reviewed, R.string.staff_exam_reviewed),
        )
        StaffSection.GRADES -> listOf(
            StaffEntry(R.string.staff_grade_request_1, R.string.staff_grade_request_1_detail, R.string.staff_mark_reviewed, R.string.staff_reviewed),
            StaffEntry(R.string.staff_grade_request_2, R.string.staff_grade_request_2_detail, R.string.staff_mark_reviewed, R.string.staff_reviewed),
        )
        StaffSection.TASKS -> listOf(
            StaffEntry(R.string.staff_task_1, R.string.staff_task_1_detail, R.string.staff_mark_reviewed, R.string.staff_reviewed),
            StaffEntry(R.string.staff_task_2, R.string.staff_task_2_detail, R.string.staff_mark_reviewed, R.string.staff_reviewed),
        )
        StaffSection.MATERIALS -> listOf(
            StaffEntry(R.string.library_material_lecture, R.string.library_material_lecture_meta, R.string.staff_mark_prepared, R.string.staff_prepared),
            StaffEntry(R.string.library_material_lab, R.string.library_material_lab_meta, R.string.staff_mark_prepared, R.string.staff_prepared),
        )
        StaffSection.INVIGILATION -> listOf(
            StaffEntry(R.string.staff_invigilation_1, R.string.staff_invigilation_1_detail, R.string.staff_register_shift, R.string.staff_shift_registered),
            StaffEntry(R.string.staff_invigilation_2, R.string.staff_invigilation_2_detail, R.string.staff_register_shift, R.string.staff_shift_registered),
        )
        StaffSection.PROJECTS -> listOf(
            StaffEntry(R.string.staff_project_1, R.string.staff_project_1_detail, R.string.staff_mark_followed_up, R.string.staff_followed_up),
            StaffEntry(R.string.staff_project_2, R.string.staff_project_2_detail, R.string.staff_mark_followed_up, R.string.staff_followed_up),
        )
    }
    val context = LocalContext.current
    val preferences = remember(context) { context.getSharedPreferences("staff_service_demo", 0) }
    val role = if (isDoctor) "doctor" else "instructor"
    BackHandler(onBack = onBack)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        PortalPage(title, if (isDoctor) R.string.doctor_header else R.string.staff_instructor_portal, Icons.Default.Apps) {
            TextButton(onClick = onBack) { Text(stringResource(R.string.staff_back)) }
            Text(
                stringResource(R.string.staff_demo_data),
                color = colorResource(R.color.academic_muted),
                modifier = Modifier.padding(bottom = 12.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                entries.forEachIndexed { index, entry ->
                    val key = "$role/${section.feature}/$index"
                    var done by remember(key) { mutableStateOf(preferences.getBoolean(key, false)) }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(stringResource(entry.title), fontWeight = FontWeight.Bold, color = colorResource(R.color.academic_navy))
                            Text(stringResource(entry.detail), color = colorResource(R.color.academic_muted))
                            if (entry.action != null && entry.completed != null) {
                                if (done) Text(stringResource(entry.completed), color = colorResource(R.color.academic_success))
                                OutlinedButton(onClick = {
                                    done = !done
                                    preferences.edit().putBoolean(key, done).apply()
                                }) {
                                    Text(stringResource(if (done) R.string.staff_undo else entry.action))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
