package com.met.mainsystem.ui.dashboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Speaker
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.met.mainsystem.R
import kotlinx.coroutines.delay

private val courseFilterIds = listOf(
    R.string.lectures_filter_all,
    R.string.lectures_filter_cs,
    R.string.lectures_filter_it,
    R.string.lectures_filter_math,
)

@Composable
internal fun LecturesSectionsScreen(onOpenDocument: (Int, Int) -> Unit, onShowMessage: (String) -> Unit) {
    var selectedFilter by rememberSaveable { mutableIntStateOf(0) }
    val context = LocalContext.current
    PortalPage(R.string.lectures_title, R.string.lectures_subtitle_ar, Icons.Default.School) {
        Text(stringResource(R.string.lectures_header_context), color = colorResource(R.color.academic_blue), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = .6.sp)
        Spacer(Modifier.height(6.dp))
        Text(stringResource(R.string.lectures_semester), color = colorResource(R.color.academic_muted), fontSize = 13.sp)
        FilterRow(courseFilterIds, selectedFilter) { selectedFilter = it }
        Text(stringResource(R.string.lectures_courses_count), color = colorResource(R.color.academic_navy), fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
        val courses = listOf(
            Triple(R.string.lectures_course_cs301, R.string.lectures_course_cs301_ar, "CS"),
            Triple(R.string.lectures_course_cs302, R.string.lectures_course_cs302_ar, "CS"),
            Triple(R.string.lectures_course_cs305, R.string.lectures_course_cs305_ar, "CS"),
            Triple(R.string.lectures_course_it204, R.string.lectures_course_it204_ar, "IT"),
            Triple(R.string.lectures_course_hu102, R.string.lectures_course_hu102_ar, "Math"),
        )
        courses.filter { selectedFilter == 0 || (selectedFilter == 1 && it.third == "CS") || (selectedFilter == 2 && it.third == "IT") || (selectedFilter == 3 && it.third == "Math") }.forEach { (name, arabic, _) ->
            PortalInfoCard(Icons.Default.MenuBook, stringResource(name), stringResource(arabic), stringResource(R.string.lectures_instructor_name) + " • " + stringResource(R.string.lectures_office), stringResource(R.string.lectures_course_head), onClick = {
                if (name == R.string.lectures_course_cs302) {
                    onOpenDocument(R.string.reader_document, R.string.reader_course)
                } else {
                    onOpenDocument(name, arabic)
                }
            })
            Spacer(Modifier.height(9.dp))
        }
        PortalSectionTitle(stringResource(R.string.lectures_next_title), stringResource(R.string.lectures_next_badge), Icons.Default.CalendarMonth)
        PortalInfoCard(Icons.Default.CalendarMonth, stringResource(R.string.lectures_next_time), stringResource(R.string.lectures_next_title), stringResource(R.string.lectures_location) + " • " + stringResource(R.string.lectures_duration), stringResource(R.string.lectures_slides_download), onClick = { onOpenDocument(R.string.lectures_next_title, R.string.lectures_course_cs301) })
        Spacer(Modifier.height(12.dp))
        PortalInfoCard(Icons.Default.Groups, stringResource(R.string.lectures_ta_name), stringResource(R.string.lectures_ta_meta), stringResource(R.string.lectures_timeline_title), stringResource(R.string.lectures_reminder), onClick = { onShowMessage(context.getString(R.string.msg_coming_soon)) })
        Spacer(Modifier.height(10.dp))
        PortalInfoCard(Icons.Default.Folder, stringResource(R.string.lectures_archive_title), stringResource(R.string.lectures_archive_size), stringResource(R.string.lectures_exam_archives), stringResource(R.string.lectures_ask_ta), onClick = { onShowMessage(context.getString(R.string.lectures_details_unavailable_title)) })
    }
}

@Composable
internal fun GradesScreen(onShowMessage: (String) -> Unit) {
    var selectedTerm by rememberSaveable { mutableIntStateOf(0) }
    val actionSoon = stringResource(R.string.grades_soon)
    val terms = listOf(R.string.grades_term_fall_2024, R.string.grades_term_spring_2024, R.string.grades_term_fall_2023)
    PortalPage(R.string.grades_title, R.string.grades_faculty, Icons.Default.CheckCircle) {
        FilterRow(terms, selectedTerm) { selectedTerm = it }
        if (selectedTerm != 0) {
            EmptyState(R.string.grades_term_unavailable_title, R.string.grades_term_unavailable_body, Icons.Default.Info)
        } else {
            MetricRow(
                R.string.grades_midterm_average_label, R.string.grades_midterm_average,
                R.string.grades_projected_gpa_label, R.string.grades_projected_gpa,
            )
            Surface(color = colorResource(R.color.academic_blue_light), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.grades_academic_status), color = colorResource(R.color.academic_navy), fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.grades_average_percent), color = colorResource(R.color.academic_blue), fontSize = 13.sp)
                    Text(stringResource(R.string.grades_top_percent) + " • " + stringResource(R.string.grades_distribution_description), color = colorResource(R.color.academic_muted), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
            PortalSectionTitle(stringResource(R.string.grades_registered_title), stringResource(R.string.grades_registered_meta), Icons.Default.MenuBook)
            val rows = listOf(
                Triple(R.string.grades_course_cs301, R.string.grades_course_cs301_ar, R.string.grades_course_cs301_score to R.string.grades_grade_aplus),
                Triple(R.string.grades_course_cs302, R.string.grades_course_cs302_ar, R.string.grades_course_cs302_score to R.string.grades_grade_a),
                Triple(R.string.grades_course_cs305, R.string.grades_course_cs305_ar, R.string.grades_course_cs305_score to R.string.grades_grade_aplus),
                Triple(R.string.grades_course_it204, R.string.grades_course_it204_ar, R.string.grades_course_it204_score to R.string.grades_grade_bplus),
                Triple(R.string.grades_course_hu102, R.string.grades_course_hu102_ar, R.string.grades_course_hu102_score to R.string.grades_grade_a),
            )
            rows.forEach { (course, arabic, scoreAndGrade) ->
                PortalInfoCard(Icons.Default.School, stringResource(course), stringResource(arabic), stringResource(R.string.grades_exam_label) + " • " + stringResource(scoreAndGrade.first), stringResource(scoreAndGrade.second))
                Spacer(Modifier.height(8.dp))
            }
            PortalSectionTitle(stringResource(R.string.grades_petition_title), stringResource(R.string.grades_petition_days), Icons.Default.Info)
            Text(stringResource(R.string.grades_petition_description), color = colorResource(R.color.academic_muted), fontSize = 13.sp)
            Button(onClick = { onShowMessage(actionSoon) }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) { Text(stringResource(R.string.grades_request_review)) }
        }
        TextButton(onClick = { onShowMessage(actionSoon) }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text(stringResource(R.string.grades_download_transcript)) }
    }
}

@Composable
internal fun AttendanceScreen(onShowMessage: (String) -> Unit) {
    val actionSoon = stringResource(R.string.attendance_action_soon)
    PortalPage(R.string.attendance_title, R.string.attendance_subtitle, Icons.Default.EventBusy) {
        Text(stringResource(R.string.attendance_semester) + " • " + stringResource(R.string.attendance_department), color = colorResource(R.color.academic_muted), fontSize = 12.sp)
        Surface(color = colorResource(R.color.academic_navy), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text(stringResource(R.string.attendance_overall_rate), color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.attendance_overall_label), color = colorResource(R.color.academic_blue_light), fontSize = 13.sp)
                LinearProgressIndicator(progress = { .938f }, modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp), color = colorResource(R.color.academic_success), trackColor = Color.White.copy(alpha = .2f))
                Text(stringResource(R.string.attendance_standing), color = Color.White, fontSize = 13.sp)
                Text(stringResource(R.string.attendance_rate_ar), color = colorResource(R.color.academic_blue_light), fontSize = 12.sp, modifier = Modifier.padding(top = 3.dp))
            }
        }
        MetricRow(R.string.attendance_total_sessions_label, R.string.attendance_total_sessions, R.string.attendance_attended_label, R.string.attendance_attended)
        PortalSectionTitle(stringResource(R.string.attendance_courses_title), stringResource(R.string.attendance_courses_count), Icons.Default.MenuBook)
        val courses = listOf(
            Triple(R.string.attendance_course_cs301, R.string.attendance_rate_100, R.string.attendance_safe_detail),
            Triple(R.string.attendance_course_cs302, R.string.attendance_rate_90, R.string.attendance_excused_detail),
            Triple(R.string.attendance_course_it204, R.string.attendance_rate_875, R.string.attendance_warning_detail),
            Triple(R.string.attendance_course_cs305, R.string.attendance_rate_888, R.string.attendance_next_session),
            Triple(R.string.attendance_course_hu102, R.string.attendance_rate_100, R.string.attendance_perfect_record),
        )
        courses.forEach { (course, rate, status) ->
            val badge = if (course == R.string.attendance_course_it204) R.string.attendance_warning else R.string.attendance_safe
            PortalInfoCard(Icons.Default.EventBusy, stringResource(course), stringResource(rate), stringResource(status), stringResource(badge))
            Spacer(Modifier.height(8.dp))
        }
        PortalSectionTitle(stringResource(R.string.attendance_history_title), stringResource(R.string.attendance_history_ar), Icons.Default.CalendarMonth)
        PortalInfoCard(Icons.Default.Info, stringResource(R.string.attendance_clinic_report), stringResource(R.string.attendance_clinic_meta), stringResource(R.string.attendance_accepted), stringResource(R.string.attendance_verified))
        Spacer(Modifier.height(8.dp))
        PortalInfoCard(Icons.Default.Person, stringResource(R.string.attendance_dean_office), stringResource(R.string.attendance_contest_meta), stringResource(R.string.attendance_activity_delegation), stringResource(R.string.attendance_verified))
        Button(onClick = { onShowMessage(actionSoon) }, modifier = Modifier.fillMaxWidth().padding(top = 14.dp)) { Text(stringResource(R.string.attendance_new_request)) }
    }
}

private data class PortalServiceItem(val category: Int, val title: Int, val arabic: Int, val description: Int, val icon: ImageVector, val action: String? = null)

private val portalServiceItems = listOf(
    PortalServiceItem(0, R.string.service_study_materials, R.string.service_study_materials_ar, R.string.service_study_materials_desc, Icons.AutoMirrored.Filled.MenuBook, "library"),
    PortalServiceItem(0, R.string.service_lectures, R.string.service_lectures_ar, R.string.service_lectures_desc, Icons.Default.CalendarMonth, "lectures"),
    PortalServiceItem(0, R.string.service_exercises, R.string.service_exercises_ar, R.string.service_exercises_desc, Icons.Default.Quiz),
    PortalServiceItem(0, R.string.service_requirements, R.string.service_requirements_ar, R.string.service_requirements_desc, Icons.Default.MenuBook),
    PortalServiceItem(0, R.string.service_weekly_schedule, R.string.service_weekly_schedule_ar, R.string.service_weekly_schedule_desc, Icons.Default.CalendarMonth, "schedule"),
    PortalServiceItem(0, R.string.service_timetables, R.string.service_timetables_ar, R.string.service_timetables_desc, Icons.Default.CalendarMonth),
    PortalServiceItem(1, R.string.service_midterm_grades, R.string.service_midterm_grades_ar, R.string.service_midterm_grades_desc, Icons.Default.CheckCircle, "grades"),
    PortalServiceItem(1, R.string.service_electronic_exams, R.string.service_electronic_exams_ar, R.string.service_electronic_exams_desc, Icons.Default.Quiz, "exams"),
    PortalServiceItem(1, R.string.service_makeup_exams, R.string.service_makeup_exams_ar, R.string.service_makeup_exams_desc, Icons.Default.CalendarMonth),
    PortalServiceItem(1, R.string.service_attendance_system, R.string.service_attendance_system_ar, R.string.service_attendance_system_desc, Icons.Default.EventBusy, "attendance"),
    PortalServiceItem(2, R.string.service_profile, R.string.service_profile_ar, R.string.service_profile_desc, Icons.Default.Person, "account"),
    PortalServiceItem(2, R.string.service_fee_payment, R.string.service_fee_payment_ar, R.string.service_fee_payment_desc, Icons.Default.AccountBalanceWallet, "fees"),
    PortalServiceItem(2, R.string.service_security, R.string.service_security_ar, R.string.service_security_desc, Icons.Default.Info),
    PortalServiceItem(3, R.string.service_system_mail, R.string.service_system_mail_ar, R.string.service_system_mail_desc, Icons.Default.Send),
    PortalServiceItem(3, R.string.service_activities, R.string.service_activities_ar, R.string.service_activities_desc, Icons.Default.Groups),
    PortalServiceItem(3, R.string.service_university_news, R.string.service_university_news_ar, R.string.service_university_news_desc, Icons.Default.Info),
    PortalServiceItem(3, R.string.service_assignments, R.string.service_assignments_ar, R.string.service_assignments_desc, Icons.AutoMirrored.Filled.MenuBook),
    PortalServiceItem(3, R.string.service_college_website, R.string.service_college_website_ar, R.string.service_college_website_desc, Icons.Default.School),
    PortalServiceItem(3, R.string.service_facebook_group, R.string.service_facebook_group_ar, R.string.service_facebook_group_desc, Icons.Default.Groups),
    PortalServiceItem(3, R.string.service_support_contact, R.string.service_support_contact_ar, R.string.service_support_contact_desc, Icons.Default.Person),
    PortalServiceItem(3, R.string.service_logout, R.string.service_logout_ar, R.string.service_logout_desc, Icons.Default.Close),
)

private val serviceCategoryIds = listOf(
    R.string.services_academic_group to R.string.services_academic_group_ar,
    R.string.services_exam_group to R.string.services_exam_group_ar,
    R.string.services_admin_group to R.string.services_admin_group_ar,
    R.string.services_community_group to R.string.services_community_group_ar,
)

@Composable
internal fun UniversityServicesScreen(onOpenFeature: (String) -> Unit, onShowMessage: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableIntStateOf(-1) }
    val context = LocalContext.current
    val categoryLabels = listOf(R.string.services_filter_academic, R.string.services_filter_exams, R.string.services_filter_admin, R.string.services_filter_community)
    val visible = portalServiceItems.filter { item ->
        (selectedCategory == -1 || selectedCategory == item.category) &&
            (query.isBlank() || listOf(item.title, item.arabic, item.description).any { context.getString(it).contains(query.trim(), ignoreCase = true) })
    }
    PortalPage(R.string.services_title, R.string.services_semester, Icons.Default.Apps) {
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, leadingIcon = { Icon(Icons.Default.Search, null) }, placeholder = { Text(stringResource(R.string.services_search_hint)) })
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = selectedCategory == -1, onClick = { selectedCategory = -1 }, label = { Text(stringResource(R.string.services_filter_all)) })
            categoryLabels.forEachIndexed { index, id -> FilterChip(selected = selectedCategory == index, onClick = { selectedCategory = index }, label = { Text(stringResource(id)) }) }
        }
        Surface(color = colorResource(R.color.academic_blue_light), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Column(Modifier.padding(14.dp)) {
                Text(stringResource(R.string.services_program), color = colorResource(R.color.academic_navy), fontWeight = FontWeight.SemiBold)
                Text(stringResource(R.string.services_active), color = colorResource(R.color.academic_blue), fontSize = 12.sp)
            }
        }
        if (visible.isEmpty()) EmptyState(R.string.services_no_results_title, R.string.services_no_results_body, Icons.Default.Search)
        else {
            visible.groupBy { it.category }.forEach { (category, items) ->
                if (selectedCategory == -1) PortalSectionTitle(serviceCategoryIds[category].first, serviceCategoryIds[category].second, Icons.Default.Apps)
                items.forEach { item ->
                    DestinationRow(item.icon, stringResource(item.title), stringResource(item.description)) {
                        item.action?.let(onOpenFeature) ?: onShowMessage(context.getString(R.string.service_not_available))
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
internal fun LearningCenterScreen(onOpenFeature: (String) -> Unit, onOpenDocument: (Int, Int) -> Unit) {
    PortalPage(R.string.learning_center_title, R.string.learning_current_term, Icons.AutoMirrored.Filled.MenuBook) {
        Surface(color = colorResource(R.color.academic_navy), shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text(stringResource(R.string.learning_center_kicker), color = colorResource(R.color.academic_blue_light), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.learning_center_hero_title), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp, modifier = Modifier.padding(top = 8.dp))
                Text(stringResource(R.string.learning_center_hero_body), color = colorResource(R.color.academic_blue_light), fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
            }
        }
        PortalSectionTitle(stringResource(R.string.learning_live_title), stringResource(R.string.learning_live_badge), Icons.Default.LiveTv)
        PortalInfoCard(Icons.Default.LiveTv, stringResource(R.string.live_lecture_course), stringResource(R.string.learning_live_meta), stringResource(R.string.live_lecture_professor), stringResource(R.string.learning_join_now), onClick = { onOpenFeature("live_lecture") })
        Button(onClick = { onOpenFeature("live_lecture") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text(stringResource(R.string.learning_join_now)) }
        PortalSectionTitle(stringResource(R.string.learning_materials_title), stringResource(R.string.learning_recent_lectures), Icons.AutoMirrored.Filled.MenuBook)
        DestinationRow(Icons.AutoMirrored.Filled.MenuBook, stringResource(R.string.learning_material_algorithms), stringResource(R.string.learning_material_algorithms_meta)) { onOpenFeature("library") }
        Spacer(Modifier.height(8.dp))
        DestinationRow(Icons.Default.MenuBook, stringResource(R.string.learning_material_database), stringResource(R.string.learning_material_database_meta)) { onOpenDocument(R.string.learning_material_database, R.string.learning_material_database_meta) }
        Spacer(Modifier.height(8.dp))
        DestinationRow(Icons.Default.MenuBook, stringResource(R.string.learning_material_networks), stringResource(R.string.learning_material_networks_meta)) { onOpenFeature("library") }
        PortalSectionTitle(stringResource(R.string.learning_quick_quiz_title), stringResource(R.string.learning_quick_quiz_body), Icons.Default.Quiz)
        PortalInfoCard(Icons.Default.Quiz, stringResource(R.string.learning_quiz_title), stringResource(R.string.learning_quiz_meta), stringResource(R.string.learning_quiz_result), stringResource(R.string.learning_start_quiz), onClick = { onOpenFeature("active_exam") })
        PortalSectionTitle(stringResource(R.string.learning_weekly_progress), stringResource(R.string.learning_weekly_progress_meta), Icons.Default.Star)
        Text(stringResource(R.string.learning_weekly_progress_value), color = colorResource(R.color.academic_blue), fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
internal fun ExamsScreen(onOpenFeature: (String) -> Unit, onOpenDocument: (Int, Int) -> Unit) {
    PortalPage(R.string.exams_title, R.string.exams_subtitle, Icons.Default.Quiz) {
        PortalSectionTitle(stringResource(R.string.exams_upcoming_title), stringResource(R.string.exams_upcoming_count), Icons.Default.CalendarMonth)
        PortalInfoCard(Icons.Default.Timer, stringResource(R.string.dashboard_midterm), stringResource(R.string.dashboard_exam_time), stringResource(R.string.dashboard_exam_course), stringResource(R.string.dashboard_exam_location))
        Text(stringResource(R.string.exams_upcoming_unavailable), color = colorResource(R.color.academic_muted), modifier = Modifier.padding(vertical = 10.dp))
        PortalInfoCard(Icons.Default.LiveTv, stringResource(R.string.exams_live_title), stringResource(R.string.exams_live_now), stringResource(R.string.exams_live_course), stringResource(R.string.exams_enter_secure), onClick = { onOpenFeature("active_exam") })
        PortalSectionTitle(stringResource(R.string.exams_history_title), stringResource(R.string.exams_completed), Icons.Default.CheckCircle)
        val history = listOf(
            Triple(R.string.exams_history_se401, R.string.exams_history_se401_meta, R.string.exams_score_19),
            Triple(R.string.exams_history_db201, R.string.exams_history_db201_meta, R.string.exams_score_17),
            Triple(R.string.exams_history_ma102, R.string.exams_history_ma102_meta, R.string.exams_score_10),
        )
        history.forEach { (title, meta, badge) ->
            PortalInfoCard(Icons.Default.Quiz, stringResource(title), stringResource(meta), stringResource(R.string.exams_verified), stringResource(badge))
            Spacer(Modifier.height(8.dp))
        }
        DestinationRow(Icons.AutoMirrored.Filled.MenuBook, stringResource(R.string.library_material_exam), stringResource(R.string.library_material_exam_meta)) { onOpenDocument(R.string.library_material_exam, R.string.library_material_exam_meta) }
    }
}

@Composable
internal fun FacultyScreen(onOpenFeature: (String) -> Unit, onShowMessage: (String) -> Unit) {
    InstructorDashboardScreen(
        onOpenFeature = onOpenFeature,
        onOpenTab = onOpenFeature,
        onShowMessage = onShowMessage,
    )
}

@Composable
internal fun FeesScreen(onShowMessage: (String) -> Unit) {
    val context = LocalContext.current
    val paymentAction = stringResource(R.string.fees_action_soon)
    val copiedMessage = stringResource(R.string.fees_copied)
    val serviceCodeLabel = stringResource(R.string.fees_service_code)
    val serviceCode = stringResource(R.string.fees_service_code_value)
    PortalPage(R.string.fees_title, R.string.fees_subtitle, Icons.Default.AccountBalanceWallet) {
        Text(stringResource(R.string.fees_department) + " • " + stringResource(R.string.fees_year), color = colorResource(R.color.academic_muted), fontSize = 12.sp)
        Surface(color = colorResource(R.color.academic_navy), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
            Column(Modifier.padding(18.dp)) {
                Text(stringResource(R.string.fees_balance_label), color = colorResource(R.color.academic_blue_light), fontSize = 13.sp)
                Text(stringResource(R.string.fees_balance), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.fees_paid) + " / " + stringResource(R.string.fees_total), color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
                Text(stringResource(R.string.fees_due_date), color = colorResource(R.color.academic_blue_light), fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
            }
        }
        PortalSectionTitle(stringResource(R.string.fees_installment_plan), stringResource(R.string.fees_installment_count), Icons.Default.AccountBalanceWallet)
        val installments = listOf(
            Triple(R.string.fees_installment_1, R.string.fees_registration_fee, R.string.fees_amount_12500),
            Triple(R.string.fees_installment_2, R.string.fees_midsemester_balance, R.string.fees_amount_6000),
            Triple(R.string.fees_installment_3, R.string.fees_exam_clearance, R.string.fees_amount_4500),
        )
        installments.forEachIndexed { index, (title, detail, amount) ->
            PortalInfoCard(Icons.Default.AccountBalanceWallet, stringResource(title), stringResource(detail), stringResource(amount), stringResource(if (index == 0) R.string.fees_paid_oct_02 else R.string.fees_due_8_days), onClick = { onShowMessage(paymentAction) })
            Spacer(Modifier.height(8.dp))
        }
        PortalSectionTitle(stringResource(R.string.fees_payment_channels), stringResource(R.string.fees_secured), Icons.Default.CheckCircle)
        val fawryDetails = "$serviceCodeLabel $serviceCode\n" + stringResource(R.string.fees_fawry_meta)
        DestinationRow(Icons.Default.AccountBalanceWallet, stringResource(R.string.fees_fawry), fawryDetails) {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText(serviceCodeLabel, serviceCode))
            onShowMessage(copiedMessage)
        }
        Spacer(Modifier.height(8.dp))
        DestinationRow(Icons.Default.AccountBalanceWallet, stringResource(R.string.fees_cards), stringResource(R.string.fees_meeza)) { onShowMessage(paymentAction) }
        TextButton(onClick = { onShowMessage(paymentAction) }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text(stringResource(R.string.fees_support)) }
    }
}

private data class LibraryMaterial(val title: Int, val meta: Int, val instructor: Int, val filter: Int? = null)

@Composable
internal fun LibraryScreen(onOpenDocument: (Int, Int) -> Unit, onShowMessage: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var selectedType by rememberSaveable { mutableIntStateOf(0) }
    val filters = listOf(R.string.library_filter_all, R.string.library_filter_slides, R.string.library_filter_labs, R.string.library_filter_exams)
    val context = LocalContext.current
    val actionSoon = stringResource(R.string.library_action_soon)
    PortalPage(R.string.library_title, R.string.library_semester_current, Icons.AutoMirrored.Filled.MenuBook) {
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, leadingIcon = { Icon(Icons.Default.Search, null) }, placeholder = { Text(stringResource(R.string.library_search_hint)) })
        FilterRow(filters, selectedType) { selectedType = it }
        PortalSectionTitle(stringResource(R.string.library_reading_shelf), stringResource(R.string.library_subjects), Icons.Default.MenuBook)
        PortalInfoCard(Icons.Default.MenuBook, stringResource(R.string.library_book_os), stringResource(R.string.library_book_os_meta), stringResource(R.string.library_book_os_file), stringResource(R.string.library_open_reader), onClick = { onOpenDocument(R.string.library_book_os, R.string.library_book_os_meta) })
        Spacer(Modifier.height(8.dp))
        PortalInfoCard(Icons.Default.MenuBook, stringResource(R.string.library_book_algorithms), stringResource(R.string.library_book_algorithms_meta), stringResource(R.string.library_open_reader), stringResource(R.string.library_read_now), onClick = { onOpenDocument(R.string.library_book_algorithms, R.string.library_book_algorithms_meta) })
        PortalSectionTitle(stringResource(R.string.library_filter_all), stringResource(R.string.library_semester_current), Icons.Default.Folder)
        val materials = listOf(
            LibraryMaterial(R.string.library_material_lecture, R.string.library_material_lecture_meta, R.string.library_instructor_lecture, R.string.library_filter_slides),
            LibraryMaterial(R.string.library_material_lab, R.string.library_material_lab_meta, R.string.library_instructor_lab, R.string.library_filter_labs),
            LibraryMaterial(R.string.library_material_guide, R.string.library_material_guide_meta, R.string.library_instructor_guide),
            LibraryMaterial(R.string.library_material_exam, R.string.library_material_exam_meta, R.string.library_instructor_exam, R.string.library_filter_exams),
        )
        val filteredMaterials = materials.filter { material ->
            (selectedType == 0 || material.filter == filters[selectedType]) &&
                (query.isBlank() || (context.getString(material.title) + context.getString(material.meta)).contains(query.trim(), true))
        }
        if (filteredMaterials.isEmpty()) EmptyState(R.string.library_empty_title, R.string.library_empty_body, Icons.Default.Search)
        filteredMaterials.forEach { (title, meta, instructor) ->
            PortalInfoCard(Icons.Default.PictureAsPdf, stringResource(title), stringResource(meta), stringResource(instructor), stringResource(R.string.library_read_now), onClick = {
                if (title == R.string.library_material_lecture) {
                    onOpenDocument(R.string.reader_document, R.string.reader_course)
                } else {
                    onOpenDocument(title, meta)
                }
            })
            Spacer(Modifier.height(8.dp))
        }
        PortalSectionTitle(stringResource(R.string.library_offline_storage), stringResource(R.string.library_cached) + " • " + stringResource(R.string.library_quota), Icons.Default.Download)
        DestinationRow(Icons.Default.Download, stringResource(R.string.library_batch_archive), stringResource(R.string.library_batch_archive_meta)) { onShowMessage(actionSoon) }
    }
}

@Composable
internal fun ActiveExamScreen(onShowMessage: (String) -> Unit) {
    var question by rememberSaveable { mutableIntStateOf(14) }
    var sampleAnswer by rememberSaveable { mutableStateOf<String?>("B") }
    var flagged by rememberSaveable { mutableStateOf(intArrayOf(15)) }
    var secondsLeft by rememberSaveable { mutableIntStateOf(28 * 60 + 42) }
    var showSubmit by rememberSaveable { mutableStateOf(false) }
    var showScratchpad by rememberSaveable { mutableStateOf(false) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val submittedMessage = stringResource(R.string.active_exam_submitted)
    val actionSoon = stringResource(R.string.active_exam_action_soon)
    // Questions 1–13 are already answered in the demo. Only question 14 is editable.
    val answeredCount = if (sampleAnswer == null) 13 else 14
    LaunchedEffect(submitted) {
        while (!submitted && secondsLeft > 0) { delay(1000); secondsLeft-- }
        if (secondsLeft == 0 && !submitted) showSubmit = true
    }
    val answerLabels = listOf(
        "A" to R.string.active_exam_option_a,
        "B" to R.string.active_exam_option_b,
        "C" to R.string.active_exam_option_c,
        "D" to R.string.active_exam_option_d,
    )
    PortalPage(R.string.active_exam_title, R.string.active_exam_proctored, Icons.Default.Timer) {
        Surface(color = colorResource(R.color.academic_navy), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text(stringResource(R.string.active_exam_time_label), color = colorResource(R.color.academic_blue_light), fontSize = 12.sp)
                Text(stringResource(R.string.active_exam_time_format, secondsLeft / 60, secondsLeft % 60), color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.active_exam_switch_warning), color = Color.White.copy(alpha = .85f), fontSize = 12.sp)
                Text(stringResource(R.string.active_exam_summary, answeredCount, flagged.size, 25 - answeredCount), color = colorResource(R.color.academic_blue_light), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
            }
        }
        PortalSectionTitle(stringResource(R.string.active_exam_navigator), stringResource(R.string.active_exam_tap_jump), Icons.Default.Apps)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..25).forEach { number ->
                val active = number == question
                val answered = number <= answeredCount
                val bg = when { active -> colorResource(R.color.academic_navy); number in flagged -> colorResource(R.color.academic_amber); answered -> colorResource(R.color.academic_blue); else -> Color.White }
                Surface(color = bg, shape = CircleShape, modifier = Modifier.size(40.dp).clickable { question = number }) {
                    Box(contentAlignment = Alignment.Center) { Text(if (number in flagged) "⚑" else number.toString(), color = if (active || answered) Color.White else colorResource(R.color.academic_navy), fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                }
            }
        }
        PortalSectionTitle(stringResource(R.string.active_exam_mcq), stringResource(R.string.active_exam_marks), Icons.Default.Quiz)
        Text(if (question == 14) stringResource(R.string.active_exam_question) else stringResource(R.string.active_exam_other_question), color = colorResource(R.color.academic_navy), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        if (question == 14) {
            Text(stringResource(R.string.active_exam_question_ar), color = colorResource(R.color.academic_muted), fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
            Surface(color = colorResource(R.color.academic_tonal), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(top = 10.dp)) {
                Column(Modifier.padding(12.dp)) {
                    Text(stringResource(R.string.active_exam_memory_reference), color = colorResource(R.color.academic_navy), fontSize = 12.sp)
                    Text(stringResource(R.string.active_exam_three_frames) + " • " + stringResource(R.string.active_exam_four_frames), color = colorResource(R.color.academic_blue), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
            answerLabels.forEach { (key, label) ->
                Card(modifier = Modifier.fillMaxWidth().padding(top = 8.dp).clickable(enabled = !submitted) { sampleAnswer = key }, colors = CardDefaults.cardColors(containerColor = if (sampleAnswer == key) colorResource(R.color.academic_blue_light) else Color.White)) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = sampleAnswer == key, enabled = !submitted, onClick = { sampleAnswer = key })
                        Column(Modifier.weight(1f)) { Text(stringResource(label), color = colorResource(R.color.academic_navy), fontWeight = FontWeight.SemiBold, fontSize = 14.sp); Text(stringResource(when (key) { "A" -> R.string.active_exam_option_a_ar; "B" -> R.string.active_exam_option_b_ar; "C" -> R.string.active_exam_option_c_ar; else -> R.string.active_exam_option_d_ar }), color = colorResource(R.color.academic_muted), fontSize = 12.sp) }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(
                onClick = { flagged = if (question in flagged) flagged.filterNot { it == question }.toIntArray() else flagged + question },
                enabled = !submitted,
            ) { Text(stringResource(if (question in flagged) R.string.active_exam_unmark_review else R.string.active_exam_mark_review)) }
            TextButton(onClick = { sampleAnswer = null }, enabled = !submitted && question == 14 && sampleAnswer != null) {
                Text(stringResource(R.string.active_exam_clear))
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = { question = (question - 1).coerceAtLeast(1) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.active_exam_previous)) }
            Button(onClick = { question = (question + 1).coerceAtMost(25) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.active_exam_next)) }
        }
        OutlinedButton(onClick = { showScratchpad = true }, enabled = !submitted, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text(stringResource(R.string.active_exam_scratchpad)) }
        PortalSectionTitle(stringResource(R.string.active_exam_ready), stringResource(R.string.active_exam_summary, answeredCount, flagged.size, 25 - answeredCount), Icons.Default.CheckCircle)
        Button(onClick = { showSubmit = true }, enabled = !submitted, modifier = Modifier.fillMaxWidth()) { Text(stringResource(if (submitted) R.string.active_exam_submitted else R.string.active_exam_submit)) }
    }
    if (showSubmit) AlertDialog(onDismissRequest = { showSubmit = false }, title = { Text(stringResource(R.string.active_exam_submit_title)) }, text = { Text(stringResource(R.string.active_exam_submit_body, answeredCount, flagged.size)) }, confirmButton = { TextButton(onClick = { submitted = true; showSubmit = false; onShowMessage(submittedMessage) }) { Text(stringResource(R.string.active_exam_confirm_submit)) } }, dismissButton = { TextButton(onClick = { showSubmit = false }) { Text(stringResource(R.string.active_exam_cancel)) } })
    if (showScratchpad && !submitted) ScratchpadDialog(onDismiss = { showScratchpad = false }, onSaved = { showScratchpad = false; onShowMessage(actionSoon) })
}

private val virtualMemorySlides = listOf(
    R.string.reader_slide_title to R.string.reader_slide_body,
    R.string.reader_second_slide_title to R.string.reader_second_slide_body,
)

@Composable
internal fun ReaderScreen(documentTitle: Int, documentSubtitle: Int, onShowMessage: (String) -> Unit) {
    if (documentTitle != R.string.reader_document) {
        PortalPage(documentTitle, documentSubtitle, Icons.Default.PictureAsPdf) {
            Text(stringResource(R.string.reader_preview_unavailable), color = colorResource(R.color.academic_muted))
        }
        return
    }
    var selectedPage by rememberSaveable { mutableIntStateOf(1) }
    var selectedTool by rememberSaveable { mutableIntStateOf(0) }
    var search by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf(Array(virtualMemorySlides.size) { "" }) }
    var showNoteDialog by rememberSaveable { mutableStateOf(false) }
    var playing by rememberSaveable { mutableStateOf(false) }
    val tools = listOf(R.string.reader_tool_pan, R.string.reader_tool_pen, R.string.reader_tool_highlight, R.string.reader_tool_note, R.string.reader_tool_text, R.string.reader_tool_erase)
    val context = LocalContext.current
    val noteSavedMessage = stringResource(R.string.reader_note_saved)
    val pageCount = virtualMemorySlides.size
    val page = selectedPage.coerceIn(1, pageCount)
    val (slideTitle, slideBody) = virtualMemorySlides[page - 1]
    val note = notes[page - 1]
    PortalPage(documentTitle, documentSubtitle, Icons.Default.PictureAsPdf) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.reader_page_progress, page, pageCount, page * 100 / pageCount), color = colorResource(R.color.academic_muted), fontSize = 12.sp, modifier = Modifier.weight(1f))
            IconButton(onClick = { onShowMessage(context.getString(R.string.reader_action_soon)) }) { Icon(Icons.Default.Download, stringResource(R.string.reader_export_pdf)) }
        }
        Surface(color = Color.White, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp)) {
                Text(stringResource(R.string.reader_chapter), color = colorResource(R.color.academic_blue), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.reader_slide, page), color = colorResource(R.color.academic_muted), fontSize = 10.sp, modifier = Modifier.padding(top = 14.dp))
                Text(stringResource(slideTitle), color = colorResource(R.color.academic_navy), fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                Text(stringResource(slideBody), color = colorResource(R.color.academic_muted), fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                if (page == 1) {
                    Surface(color = colorResource(R.color.academic_tonal), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
                        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Slideshow, null, tint = colorResource(R.color.academic_blue), modifier = Modifier.size(42.dp))
                            Text(stringResource(R.string.reader_diagram_title), color = colorResource(R.color.academic_navy), fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                            Text(stringResource(R.string.reader_diagram_labels), color = colorResource(R.color.academic_muted), fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                        }
                    }
                    Text(stringResource(R.string.reader_positive_note), color = colorResource(R.color.academic_success), fontSize = 12.sp)
                    Text(stringResource(R.string.reader_caution_title) + " " + stringResource(R.string.reader_caution_body), color = colorResource(R.color.academic_muted), fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            tools.forEachIndexed { index, tool -> FilterChip(selected = selectedTool == index, onClick = { selectedTool = index; if (tool == R.string.reader_tool_note) showNoteDialog = true }, label = { Text(stringResource(tool)) }) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { selectedPage = page - 1 }, enabled = page > 1) { Text(stringResource(R.string.reader_previous)) }
            Text(stringResource(R.string.reader_page_label, page), color = colorResource(R.color.academic_navy), fontWeight = FontWeight.Bold)
            TextButton(onClick = { selectedPage = page + 1; playing = false }, enabled = page < pageCount) { Text(stringResource(R.string.reader_next)) }
        }
        OutlinedTextField(value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, leadingIcon = { Icon(Icons.Default.Search, null) }, placeholder = { Text(stringResource(R.string.reader_search_slides)) }, trailingIcon = { TextButton(onClick = { onShowMessage(context.getString(R.string.reader_search_action)) }) { Text(stringResource(R.string.reader_search_action)) } })
        if (page == 1) {
            PortalInfoCard(Icons.Default.PlayArrow, stringResource(R.string.reader_audio_title), stringResource(R.string.reader_audio_summary), stringResource(R.string.reader_audio_duration), stringResource(if (playing) R.string.reader_audio_pause else R.string.reader_audio_play), onClick = { playing = !playing })
        }
        PortalSectionTitle(stringResource(R.string.reader_personal_notes), stringResource(R.string.reader_page_label, page), Icons.Default.Info)
        val noteText = if (page == 1 && note.isBlank()) stringResource(R.string.reader_personal_note) else note
        if (noteText.isNotBlank()) Text(noteText, color = colorResource(R.color.academic_muted), fontSize = 13.sp)
        TextButton(onClick = { showNoteDialog = true }) { Text(stringResource(R.string.reader_tool_note)) }
    }
    if (showNoteDialog) NoteDialog(initialValue = note, onDismiss = { showNoteDialog = false }, onSave = {
        notes = notes.copyOf().also { updated -> updated[page - 1] = it }
        showNoteDialog = false
        onShowMessage(noteSavedMessage)
    })
}

@Composable
internal fun LiveLectureScreen(
    isDoctor: Boolean,
    onShowMessage: (String) -> Unit,
    onLeave: () -> Unit,
    hostPanel: @Composable (() -> Unit)? = null,
    sharePreview: @Composable (() -> Unit)? = null,
    questionPanel: @Composable (() -> Unit)? = null,
    participantsPanel: @Composable (() -> Unit)? = null,
) {
    var micOn by rememberSaveable { mutableStateOf(false) }
    var cameraOn by rememberSaveable { mutableStateOf(false) }
    var handRaised by rememberSaveable { mutableStateOf(false) }
    var speakerOn by rememberSaveable { mutableStateOf(true) }
    var selectedPoll by rememberSaveable { mutableIntStateOf(1) }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var message by rememberSaveable { mutableStateOf("") }
    var sentMessages by rememberSaveable { mutableStateOf(arrayListOf<String>()) }
    var showLeave by rememberSaveable { mutableStateOf(false) }
    var showBoard by rememberSaveable { mutableStateOf(false) }
    var board by rememberSaveable { mutableStateOf("") }
    val messageSent = stringResource(R.string.live_lecture_message_sent)
    val emptyMessage = stringResource(R.string.live_lecture_empty_message)
    val leftMessage = stringResource(R.string.live_lecture_left)
    BackHandler(enabled = !showLeave) { showLeave = true }
    val controls: @Composable () -> Unit = {
        val labelColor = if (isDoctor) Color.White else colorResource(R.color.academic_muted)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            LectureControl(if (micOn) Icons.Default.Mic else Icons.Default.MicOff, stringResource(if (micOn) R.string.live_lecture_mic_on else R.string.live_lecture_muted), labelColor) { micOn = !micOn }
            LectureControl(if (cameraOn) Icons.Default.Videocam else Icons.Default.VideocamOff, stringResource(if (cameraOn) R.string.live_lecture_video_on else R.string.live_lecture_video_off), labelColor) { cameraOn = !cameraOn }
            if (!isDoctor) {
                LectureControl(
                    Icons.Default.WavingHand,
                    stringResource(if (handRaised) R.string.live_lecture_lower_hand else R.string.live_lecture_raise_hand),
                    labelColor,
                ) { handRaised = !handRaised }
            }
            if (isDoctor) LectureControl(Icons.Default.Slideshow, stringResource(R.string.live_lecture_board), labelColor) { showBoard = true }
            LectureControl(Icons.Default.Speaker, stringResource(if (speakerOn) R.string.live_lecture_speaker_on else R.string.live_lecture_speaker_off), labelColor) { speakerOn = !speakerOn }
        }
    }
    val classroom: @Composable () -> Unit = {
        PortalPage(R.string.live_lecture_course, R.string.live_lecture_professor, Icons.Default.LiveTv, showHeader = !isDoctor) {
            Surface(color = colorResource(R.color.academic_navy), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = colorResource(R.color.academic_success), shape = CircleShape) { Text(stringResource(if (isDoctor) R.string.meeting_running else R.string.live_lecture_live_time), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) }
                        Spacer(Modifier.weight(1f))
                        if (!isDoctor) Text(stringResource(R.string.live_lecture_hd), color = Color.White, fontSize = 12.sp)
                        IconButton(onClick = { showLeave = true }) { Icon(Icons.Default.Close, stringResource(R.string.live_lecture_leave), tint = Color.White) }
                    }
                    hostPanel?.invoke()
                    Spacer(Modifier.height(14.dp))
                    Surface(color = Color(0xFF223B5C), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(190.dp)) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                            if (sharePreview != null) {
                                sharePreview()
                            } else if (isDoctor) {
                                Text(stringResource(R.string.live_lecture_code_title), color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
                                Text(stringResource(R.string.live_lecture_code_example), color = colorResource(R.color.academic_blue_light), fontFamily = FontFamily.Monospace, fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(top = 12.dp))
                            } else {
                            Icon(Icons.Default.Slideshow, null, tint = colorResource(R.color.academic_blue_light), modifier = Modifier.size(42.dp))
                            Text(stringResource(R.string.live_lecture_sharing), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
                            Text(stringResource(R.string.live_lecture_shared_file), color = colorResource(R.color.academic_blue_light), fontSize = 11.sp)
                            }
                        }
                    }
                    if (!isDoctor) {
                        Text(stringResource(R.string.live_lecture_enrolled), color = colorResource(R.color.academic_blue_light), fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
                    }
                }
            }
            if (!isDoctor) controls()
            if (questionPanel != null) {
                questionPanel()
            } else Surface(color = colorResource(R.color.academic_blue_light), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Column(Modifier.padding(14.dp)) {
                    Text(stringResource(R.string.live_lecture_poll), color = colorResource(R.color.academic_blue), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(stringResource(R.string.live_lecture_poll_question), color = colorResource(R.color.academic_navy), fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 7.dp))
                    listOf(R.string.live_lecture_poll_a, R.string.live_lecture_poll_b, R.string.live_lecture_poll_c).forEachIndexed { index, id ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { selectedPoll = index }) { RadioButton(selected = selectedPoll == index, onClick = { selectedPoll = index }); Text(stringResource(id), color = colorResource(R.color.academic_navy), fontSize = 12.sp) }
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val tabs = if (isDoctor) {
                    listOf(R.string.meeting_chat, R.string.meeting_questions, R.string.meeting_participants)
                } else {
                    listOf(R.string.live_lecture_tab_chat, R.string.live_lecture_tab_questions, R.string.live_lecture_tab_people)
                }
                tabs.forEachIndexed { index, id -> FilterChip(selected = selectedTab == index, onClick = { selectedTab = index }, label = { Text(stringResource(id)) }) }
            }
            when (selectedTab) {
                0 -> {
                    listOf(R.string.live_lecture_message_one, R.string.live_lecture_message_two, R.string.live_lecture_message_three).forEach {
                        Text(stringResource(it), color = colorResource(R.color.academic_navy), fontSize = 12.sp, modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp))
                    }
                    sentMessages.forEach {
                        Text(stringResource(R.string.live_lecture_sent_message, it), color = colorResource(R.color.academic_blue), fontSize = 12.sp)
                    }
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text(stringResource(R.string.live_lecture_message_hint)) },
                        trailingIcon = {
                            IconButton(onClick = {
                                if (message.isBlank()) {
                                    onShowMessage(emptyMessage)
                                } else {
                                    sentMessages = ArrayList(sentMessages).apply { add(message.trim()) }
                                    message = ""
                                    onShowMessage(messageSent)
                                }
                            }) { Icon(Icons.Default.Send, stringResource(R.string.live_lecture_send)) }
                        },
                    )
                }
                1 -> Text(stringResource(if (isDoctor) R.string.meeting_questions_empty else R.string.live_lecture_question_tab), color = colorResource(R.color.academic_muted))
                else -> if (participantsPanel != null) participantsPanel()
                    else Text(stringResource(R.string.live_lecture_people_tab), color = colorResource(R.color.academic_muted))
            }
        }
    }
    if (isDoctor) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.weight(1f)) { classroom() }
            Surface(color = colorResource(R.color.academic_navy), content = controls)
        }
    } else {
        classroom()
    }
    if (showBoard) {
        AlertDialog(
            onDismissRequest = { showBoard = false },
            title = { Text(stringResource(R.string.live_lecture_board)) },
            text = {
                OutlinedTextField(
                    value = board,
                    onValueChange = { board = it },
                    label = { Text(stringResource(R.string.live_lecture_board_notes)) },
                    minLines = 4,
                )
            },
            confirmButton = {
                TextButton(onClick = { showBoard = false }) { Text(stringResource(android.R.string.ok)) }
            },
        )
    }
    if (showLeave) AlertDialog(
        onDismissRequest = { showLeave = false },
        title = { Text(stringResource(if (isDoctor) R.string.meeting_end_title else R.string.live_lecture_leave_title)) },
        text = { Text(stringResource(if (isDoctor) R.string.meeting_end_body else R.string.live_lecture_leave_body)) },
        confirmButton = {
            TextButton(onClick = {
                showLeave = false
                if (!isDoctor) onShowMessage(leftMessage)
                onLeave()
            }) { Text(stringResource(if (isDoctor) R.string.meeting_end else R.string.live_lecture_leave)) }
        },
        dismissButton = { TextButton(onClick = { showLeave = false }) { Text(stringResource(R.string.live_lecture_stay)) } },
    )
}

@Composable
private fun LectureControl(icon: ImageVector, label: String, labelColor: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick).padding(8.dp)) {
        Surface(color = colorResource(R.color.academic_tonal), shape = CircleShape, modifier = Modifier.size(48.dp)) { Icon(icon, null, tint = colorResource(R.color.academic_navy), modifier = Modifier.padding(13.dp)) }
        Text(label, color = labelColor, fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun FilterRow(items: List<Int>, selectedIndex: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        items.forEachIndexed { index, item -> FilterChip(selected = index == selectedIndex, onClick = { onSelect(index) }, label = { Text(stringResource(item)) }) }
    }
}

@Composable
private fun MetricRow(labelOne: Int, valueOne: Int, labelTwo: Int, valueTwo: Int) {
    Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MetricCell(labelOne, valueOne, Modifier.weight(1f))
        MetricCell(labelTwo, valueTwo, Modifier.weight(1f))
    }
}

@Composable
private fun MetricCell(label: Int, value: Int, modifier: Modifier = Modifier) {
    Surface(modifier, color = Color.White, shape = RoundedCornerShape(16.dp), shadowElevation = 1.dp) {
        Column(Modifier.padding(14.dp)) {
            Text(stringResource(label), color = colorResource(R.color.academic_muted), fontSize = 11.sp)
            Text(stringResource(value), color = colorResource(R.color.academic_navy), fontWeight = FontWeight.Bold, fontSize = 20.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun PortalSectionTitle(title: String, subtitle: String, icon: ImageVector) {
    Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 9.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = colorResource(R.color.academic_blue), modifier = Modifier.size(19.dp))
        Text(title, color = colorResource(R.color.academic_navy), fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f).padding(start = 7.dp))
        Text(subtitle, color = colorResource(R.color.academic_muted), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun PortalSectionTitle(titleId: Int, subtitleId: Int, icon: ImageVector) = PortalSectionTitle(stringResource(titleId), stringResource(subtitleId), icon)

@Composable
private fun PortalInfoCard(icon: ImageVector, title: String, detail: String, meta: String, badge: String, onClick: (() -> Unit)? = null) {
    ElevatedCard(modifier = Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier), shape = RoundedCornerShape(17.dp), colors = CardDefaults.elevatedCardColors(containerColor = Color.White)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = colorResource(R.color.academic_blue_light), shape = CircleShape, modifier = Modifier.size(40.dp)) { Icon(icon, null, tint = colorResource(R.color.academic_blue), modifier = Modifier.padding(10.dp)) }
            Column(Modifier.weight(1f).padding(horizontal = 11.dp)) {
                Text(title, color = colorResource(R.color.academic_navy), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(detail, color = colorResource(R.color.academic_muted), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(meta, color = colorResource(R.color.academic_muted), fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Text(badge, color = colorResource(R.color.academic_blue), fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 2, modifier = Modifier.weight(.45f))
        }
    }
}

@Composable
private fun EmptyState(titleId: Int, bodyId: Int, icon: ImageVector) {
    Surface(color = colorResource(R.color.academic_tonal), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
        Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = colorResource(R.color.academic_blue), modifier = Modifier.size(32.dp))
            Text(stringResource(titleId), color = colorResource(R.color.academic_navy), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
            Text(stringResource(bodyId), color = colorResource(R.color.academic_muted), fontSize = 12.sp)
        }
    }
}

@Composable
private fun ScratchpadDialog(onDismiss: () -> Unit, onSaved: () -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(stringResource(R.string.active_exam_scratchpad_title)) }, text = { OutlinedTextField(value = text, onValueChange = { text = it }, placeholder = { Text(stringResource(R.string.active_exam_scratchpad_hint)) }, minLines = 4) }, confirmButton = { TextButton(onClick = onSaved) { Text(stringResource(android.R.string.ok)) } }, dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.active_exam_cancel)) } })
}

@Composable
private fun NoteDialog(initialValue: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf(initialValue) }
    AlertDialog(onDismissRequest = onDismiss, title = { Text(stringResource(R.string.reader_add_note_title)) }, text = { OutlinedTextField(value = text, onValueChange = { text = it }, placeholder = { Text(stringResource(R.string.reader_add_note_hint)) }, minLines = 3) }, confirmButton = { TextButton(onClick = { onSave(text) }) { Text(stringResource(R.string.active_exam_confirm_submit)) } }, dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.active_exam_cancel)) } })
}

