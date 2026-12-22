package com.met.mainsystem.ui.dashboard

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.met.mainsystem.R
import kotlinx.coroutines.launch

private const val ROUTE_HOME = "home"
private const val ROUTE_SCHEDULE = "schedule"
private const val ROUTE_SERVICES = "services"
private const val ROUTE_LEARNING = "learning"
private const val ROUTE_ACCOUNT = "account"
private const val ROUTE_LECTURES = "lectures"
private const val ROUTE_GRADES = "grades"
private const val ROUTE_ATTENDANCE = "attendance"
private const val ROUTE_EXAMS = "exams"
private const val ROUTE_FACULTY = "faculty"
private const val ROUTE_FEES = "fees"
private const val ROUTE_LIBRARY = "library"
private const val ROUTE_ACTIVE_EXAM = "active_exam"
private const val ROUTE_READER = "reader"
private const val ROUTE_LIVE_LECTURE = "live_lecture"
private const val ROUTE_INSTRUCTOR = "instructor"
private const val ROUTE_DOCTOR = "doctor"
private const val ROUTE_INSTRUCTOR_SERVICES = "instructor_services"
private const val ROUTE_DOCTOR_SERVICES = "doctor_services"
private const val ROUTE_STAFF_ATTENDANCE = "staff/attendance"

private data class PortalDestination(
    val route: String,
    @param:StringRes val label: Int,
    val icon: ImageVector,
)

private val portalDestinations = listOf(
    PortalDestination(ROUTE_HOME, R.string.nav_home, Icons.Default.Home),
    PortalDestination(ROUTE_SCHEDULE, R.string.nav_schedule, Icons.Default.CalendarMonth),
    PortalDestination(ROUTE_SERVICES, R.string.nav_services, Icons.Default.Apps),
    PortalDestination(ROUTE_LEARNING, R.string.nav_learning, Icons.AutoMirrored.Filled.MenuBook),
    PortalDestination(ROUTE_ACCOUNT, R.string.nav_account, Icons.Default.AccountCircle),
)

@Composable
internal fun UniMateTheme(content: @Composable () -> Unit) {
    val blue = colorResource(R.color.academic_blue)
    val navy = colorResource(R.color.academic_navy)
    val canvas = colorResource(R.color.academic_canvas)
    val muted = colorResource(R.color.academic_muted)
    val tonal = colorResource(R.color.academic_tonal)
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = blue,
            onPrimary = Color.White,
            secondary = navy,
            background = canvas,
            surface = Color.White,
            onSurface = navy,
            surfaceVariant = tonal,
            onSurfaceVariant = muted,
        ),
        content = content,
    )
}

@Composable
@Preview
fun UniMatePortal(startDestination: String = ROUTE_HOME) {
    var currentRoute by rememberSaveable(startDestination) { mutableStateOf(startDestination) }
    var staffReturnRoute by rememberSaveable(startDestination) { mutableStateOf(startDestination) }
    var documentTitle by rememberSaveable { mutableIntStateOf(R.string.reader_document) }
    var documentSubtitle by rememberSaveable { mutableIntStateOf(R.string.reader_course) }
    val isStaffPortal = startDestination == ROUTE_INSTRUCTOR || startDestination == ROUTE_DOCTOR
    val isDoctorPortal = startDestination == ROUTE_DOCTOR
    val staffDashboardRoute = if (isDoctorPortal) ROUTE_DOCTOR else ROUTE_INSTRUCTOR
    val staffServicesRoute = if (isDoctorPortal) ROUTE_DOCTOR_SERVICES else ROUTE_INSTRUCTOR_SERVICES
    val staffSection = if (isStaffPortal) StaffSection.entries.firstOrNull { it.route == currentRoute } else null
    val isStaffDetail = isStaffPortal && currentRoute != staffDashboardRoute && currentRoute != staffServicesRoute
    val isDoctorClassroom = isDoctorPortal && currentRoute == ROUTE_LIVE_LECTURE
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val blue = colorResource(R.color.academic_blue)
    val navy = colorResource(R.color.academic_navy)
    val canvas = colorResource(R.color.academic_canvas)
    val muted = colorResource(R.color.academic_muted)
    val lightBlue = colorResource(R.color.academic_blue_light)
    val unavailableStaffAction = stringResource(R.string.instructor_action_unavailable)
    val openDocument: (Int, Int) -> Unit = { title, subtitle ->
        documentTitle = title
        documentSubtitle = subtitle
        currentRoute = ROUTE_READER
    }
    val openStaffFeature: (String) -> Unit = { feature ->
        val route = staffRouteForFeature(feature, isDoctorPortal)
        if (route == null) scope.launch { snackbarHostState.showSnackbar(unavailableStaffAction) }
        else {
            if (currentRoute == staffDashboardRoute || currentRoute == staffServicesRoute) staffReturnRoute = currentRoute
            currentRoute = route
        }
    }

    UniMateTheme {
        Scaffold(
            containerColor = canvas,
            snackbarHost = { androidx.compose.material3.SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (isStaffPortal && !isDoctorClassroom) {
                    StaffNavigationBar(
                        currentRoute = if (isStaffDetail) staffReturnRoute else currentRoute,
                        dashboardRoute = staffDashboardRoute,
                        servicesRoute = staffServicesRoute,
                        onSelect = { currentRoute = it },
                    )
                } else if (!isStaffPortal) {
                NavigationBar(
                    containerColor = Color.White,
                    tonalElevation = 6.dp,
                ) {
                    portalDestinations.forEach { destination ->
                        val selected = tabForRoute(currentRoute) == destination.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (currentRoute != destination.route) {
                                    currentRoute = destination.route
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destination.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(23.dp),
                                )
                            },
                            label = {
                                val label = if (currentRoute == ROUTE_FACULTY) {
                                    instructorNavigationLabel(destination.route)
                                } else {
                                    destination.label
                                }
                                Text(stringResource(label), fontSize = 10.sp)
                            },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = blue,
                                selectedTextColor = navy,
                                indicatorColor = lightBlue,
                                unselectedIconColor = muted,
                                unselectedTextColor = muted,
                            ),
                        )
                    }
                }
                }
            },
        ) { contentPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
            ) {
                when (currentRoute) {
                    ROUTE_INSTRUCTOR -> InstructorDashboardScreen(
                        onOpenFeature = openStaffFeature,
                        onOpenTab = openStaffFeature,
                        onShowMessage = { scope.launch { snackbarHostState.showSnackbar(it) } },
                    )
                    ROUTE_DOCTOR -> DoctorDashboardScreen(
                        onOpenFeature = openStaffFeature,
                        onOpenTab = openStaffFeature,
                        onShowMessage = { scope.launch { snackbarHostState.showSnackbar(it) } },
                    )
                    ROUTE_INSTRUCTOR_SERVICES -> StaffServicesScreen(
                        isDoctor = false,
                        onOpenFeature = openStaffFeature,
                    )
                    ROUTE_DOCTOR_SERVICES -> StaffServicesScreen(
                        isDoctor = true,
                        onOpenFeature = openStaffFeature,
                    )
                    ROUTE_STAFF_ATTENDANCE -> {
                        BackHandler { currentRoute = staffReturnRoute }
                        StaffDashboardScreen(
                            isDoctor = isDoctorPortal,
                            onOpenFeature = openStaffFeature,
                            onOpenTab = openStaffFeature,
                            onShowMessage = { scope.launch { snackbarHostState.showSnackbar(it) } },
                            attendanceOnly = true,
                        )
                    }
                    ROUTE_HOME -> HomePage(
                        onOpenTab = { currentRoute = it },
                        onOpenFeature = { currentRoute = routeForFeature(it) },
                        onShowMessage = { message -> scope.launch { snackbarHostState.showSnackbar(message) } },
                    )
                    ROUTE_SCHEDULE -> SchedulePage(onOpenFeature = { currentRoute = routeForFeature(it) })
                    ROUTE_LECTURES -> LecturesSectionsScreen(onOpenDocument = openDocument, onShowMessage = { scope.launch { snackbarHostState.showSnackbar(it) } })
                    ROUTE_GRADES -> GradesScreen(onShowMessage = { scope.launch { snackbarHostState.showSnackbar(it) } })
                    ROUTE_ATTENDANCE -> AttendanceScreen(onShowMessage = { scope.launch { snackbarHostState.showSnackbar(it) } })
                    ROUTE_SERVICES -> ServicesPage(onOpenFeature = { currentRoute = routeForFeature(it) }, onShowMessage = { scope.launch { snackbarHostState.showSnackbar(it) } })
                    ROUTE_LEARNING -> LearningCenterScreen(onOpenFeature = { currentRoute = routeForFeature(it) }, onOpenDocument = openDocument)
                    ROUTE_EXAMS -> ExamsScreen(onOpenFeature = { currentRoute = routeForFeature(it) }, onOpenDocument = openDocument)
                    ROUTE_FACULTY -> FacultyScreen(onOpenFeature = { currentRoute = routeForFeature(it) }, onShowMessage = { scope.launch { snackbarHostState.showSnackbar(it) } })
                    ROUTE_FEES -> FeesScreen(onShowMessage = { scope.launch { snackbarHostState.showSnackbar(it) } })
                    ROUTE_LIBRARY -> LibraryScreen(onOpenDocument = openDocument, onShowMessage = { scope.launch { snackbarHostState.showSnackbar(it) } })
                    ROUTE_ACTIVE_EXAM -> ActiveExamScreen(onShowMessage = { scope.launch { snackbarHostState.showSnackbar(it) } })
                    ROUTE_READER -> ReaderScreen(documentTitle, documentSubtitle, onShowMessage = { scope.launch { snackbarHostState.showSnackbar(it) } })
                    ROUTE_LIVE_LECTURE -> {
                        val showMessage: (String) -> Unit = { message ->
                            scope.launch { snackbarHostState.showSnackbar(message) }
                        }
                        if (isDoctorClassroom) {
                            DoctorMeetingScreen(onShowMessage = showMessage, onLeave = { currentRoute = staffReturnRoute })
                        } else {
                            LiveLectureScreen(isDoctor = false, onShowMessage = showMessage, onLeave = { currentRoute = ROUTE_LEARNING })
                        }
                    }
                    ROUTE_ACCOUNT -> AccountPage()
                    else -> if (staffSection != null) {
                        StaffServiceScreen(staffSection, isDoctorPortal, onBack = { currentRoute = staffReturnRoute })
                    } else HomePage(
                        onOpenTab = { currentRoute = it },
                        onOpenFeature = { currentRoute = routeForFeature(it) },
                        onShowMessage = { message -> scope.launch { snackbarHostState.showSnackbar(message) } },
                    )
                }
            }
        }
    }
}

private fun routeForFeature(feature: String): String = when (feature) {
    "schedule" -> ROUTE_SCHEDULE
    "lectures" -> ROUTE_LECTURES
    "grades" -> ROUTE_GRADES
    "attendance" -> ROUTE_ATTENDANCE
    "exams" -> ROUTE_EXAMS
    "faculty" -> ROUTE_FACULTY
    "fees" -> ROUTE_FEES
    "library" -> ROUTE_LIBRARY
    "learning" -> ROUTE_LEARNING
    "services" -> ROUTE_SERVICES
    "account" -> ROUTE_ACCOUNT
    "active_exam" -> ROUTE_ACTIVE_EXAM
    "reader" -> ROUTE_READER
    "live_lecture" -> ROUTE_LIVE_LECTURE
    else -> ROUTE_HOME
}

private fun staffRouteForFeature(feature: String, isDoctor: Boolean): String? = when (feature) {
    "home", "faculty" -> if (isDoctor) ROUTE_DOCTOR else ROUTE_INSTRUCTOR
    "attendance", "attendance_scan" -> ROUTE_STAFF_ATTENDANCE
    "live_lecture" -> if (isDoctor) ROUTE_LIVE_LECTURE else null
    "services" -> if (isDoctor) ROUTE_DOCTOR_SERVICES else ROUTE_INSTRUCTOR_SERVICES
    else -> StaffSection.entries.firstOrNull { it.feature == feature }?.route
}

private fun tabForRoute(route: String): String = when (route) {
    ROUTE_SCHEDULE -> ROUTE_SCHEDULE
    ROUTE_SERVICES, ROUTE_GRADES, ROUTE_ATTENDANCE, ROUTE_EXAMS, ROUTE_FACULTY, ROUTE_FEES, ROUTE_ACTIVE_EXAM -> ROUTE_SERVICES
    ROUTE_LEARNING, ROUTE_LECTURES, ROUTE_LIBRARY, ROUTE_READER, ROUTE_LIVE_LECTURE -> ROUTE_LEARNING
    ROUTE_ACCOUNT -> ROUTE_ACCOUNT
    else -> ROUTE_HOME
}

private fun instructorNavigationLabel(route: String): Int = when (route) {
    ROUTE_HOME -> R.string.instructor_home
    ROUTE_SCHEDULE -> R.string.instructor_schedule
    ROUTE_SERVICES -> R.string.instructor_services
    ROUTE_LEARNING -> R.string.instructor_learning
    ROUTE_ACCOUNT -> R.string.instructor_account
    else -> R.string.instructor_home
}

@Composable
private fun StaffNavigationBar(
    currentRoute: String,
    dashboardRoute: String,
    servicesRoute: String,
    onSelect: (String) -> Unit,
) {
    val selectedRoute = if (currentRoute == dashboardRoute) dashboardRoute else servicesRoute
    NavigationBar(containerColor = Color.White, tonalElevation = 6.dp) {
        listOf(
            Triple(dashboardRoute, R.string.staff_dashboard, Icons.Default.Home),
            Triple(servicesRoute, R.string.staff_services, Icons.Default.Apps),
        ).forEach { (route, label, icon) ->
            NavigationBarItem(
                selected = selectedRoute == route,
                onClick = { onSelect(route) },
                icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(23.dp)) },
                label = { Text(stringResource(label), fontSize = 10.sp) },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colorResource(R.color.academic_blue),
                    selectedTextColor = colorResource(R.color.academic_navy),
                    indicatorColor = colorResource(R.color.academic_blue_light),
                    unselectedIconColor = colorResource(R.color.academic_muted),
                    unselectedTextColor = colorResource(R.color.academic_muted),
                ),
            )
        }
    }
}

@Composable
private fun HomePage(
    onOpenTab: (String) -> Unit,
    onOpenFeature: (String) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val notificationMessage = stringResource(R.string.dashboard_notifications)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 20.dp),
    ) {
        PortalHeader(
            title = "UniMate",
            subtitle = stringResource(R.string.dashboard_home),
            onNotifications = { onShowMessage(notificationMessage) },
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.dashboard_welcome).uppercase(),
                    color = colorResource(R.color.academic_blue),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = stringResource(R.string.dashboard_student_name),
                    color = colorResource(R.color.academic_navy),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Surface(color = colorResource(R.color.academic_blue_light), shape = RoundedCornerShape(20.dp)) {
                Text(
                    text = stringResource(R.string.dashboard_semester_chip).removePrefix("●").trim(),
                    color = colorResource(R.color.academic_blue),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                )
            }
        }
        StudentIdentityCard()
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard(
                modifier = Modifier.weight(1f),
                title = stringResource(R.string.dashboard_gpa_label),
                value = stringResource(R.string.dashboard_gpa),
                status = stringResource(R.string.dashboard_gpa_status),
                statusColor = colorResource(R.color.academic_success),
                onClick = { onOpenFeature("grades") },
            )
            MetricCard(
                modifier = Modifier.weight(1f),
                title = stringResource(R.string.dashboard_attendance_label),
                value = stringResource(R.string.dashboard_attendance).replace("%%", "%"),
                status = stringResource(R.string.dashboard_attendance_status),
                statusColor = colorResource(R.color.academic_blue),
                onClick = { onOpenFeature("attendance") },
            )
        }
        MidtermCard(onClick = { onOpenFeature("exams") })
        SectionHeading(
            title = stringResource(R.string.dashboard_services),
            subtitle = stringResource(R.string.dashboard_services_ar),
            icon = Icons.Default.Apps,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ServiceCard(
                modifier = Modifier.weight(1f),
                title = stringResource(R.string.service_timetable),
                subtitle = stringResource(R.string.service_timetable_ar),
                icon = Icons.Default.CalendarMonth,
                iconColor = colorResource(R.color.academic_blue),
                iconBackground = colorResource(R.color.academic_blue_light),
                onClick = { onOpenTab(ROUTE_SCHEDULE) },
            )
            ServiceCard(
                modifier = Modifier.weight(1f),
                title = stringResource(R.string.service_grades),
                subtitle = stringResource(R.string.service_grades_ar),
                icon = Icons.Default.CheckCircle,
                iconColor = colorResource(R.color.academic_blue),
                iconBackground = colorResource(R.color.academic_blue_light),
                onClick = { onOpenFeature("grades") },
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ServiceCard(
                modifier = Modifier.weight(1f),
                title = stringResource(R.string.service_attendance),
                subtitle = stringResource(R.string.service_attendance_ar),
                icon = Icons.Default.EventBusy,
                iconColor = colorResource(R.color.academic_success),
                iconBackground = Color(0xFFD2F8E8),
                onClick = { onOpenFeature("attendance") },
            )
            ServiceCard(
                modifier = Modifier.weight(1f),
                title = stringResource(R.string.service_exams),
                subtitle = stringResource(R.string.service_exams_ar),
                icon = Icons.Default.Quiz,
                iconColor = colorResource(R.color.academic_amber),
                iconBackground = Color(0xFFFFE2C5),
                onClick = { onOpenFeature("exams") },
            )
        }
        Spacer(Modifier.height(16.dp))
        SectionHeading(
            title = stringResource(R.string.dashboard_schedule),
            subtitle = stringResource(R.string.dashboard_sessions_left),
            icon = Icons.Default.Schedule,
        )
        InfoCard(
            icon = Icons.Default.School,
            title = stringResource(R.string.schedule_os),
            detail = stringResource(R.string.schedule_live_time),
            meta = stringResource(R.string.schedule_live_details).replace("⌂", "").trim(),
            badge = stringResource(R.string.schedule_live),
            onClick = { onOpenTab(ROUTE_SCHEDULE) },
        )
    }
}

@Composable
private fun StudentIdentityCard() {
    var showStudentQr by rememberSaveable { mutableStateOf(false) }
    val studentId = stringResource(R.string.dashboard_student_id_value)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = colorResource(R.color.academic_navy)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                color = colorResource(R.color.academic_blue_light),
                shape = RoundedCornerShape(14.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = stringResource(R.string.dashboard_student_name),
                    tint = colorResource(R.color.academic_navy),
                    modifier = Modifier.padding(13.dp),
                )
            }
            Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
                Text(
                    text = stringResource(R.string.dashboard_student_name),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = stringResource(R.string.dashboard_program),
                    color = colorResource(R.color.academic_blue_light),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.dashboard_student_id, studentId),
                    color = colorResource(R.color.academic_blue_light),
                    fontSize = 12.sp,
                )
            }
            Surface(
                modifier = Modifier
                    .size(width = 54.dp, height = 58.dp)
                    .clickable { showStudentQr = true },
                color = Color.White.copy(alpha = .94f),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.QrCode2, contentDescription = stringResource(R.string.dashboard_qr_title), tint = colorResource(R.color.academic_navy), modifier = Modifier.size(25.dp))
                    Text(stringResource(R.string.dashboard_qr), fontSize = 8.sp, color = colorResource(R.color.academic_navy), fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
    if (showStudentQr) {
        val qrBitmap = remember(studentId) {
            runCatching {
                val matrix = QRCodeWriter().encode(
                    studentId,
                    BarcodeFormat.QR_CODE,
                    360,
                    360,
                    mapOf(EncodeHintType.MARGIN to 4),
                )
                Bitmap.createBitmap(matrix.width, matrix.height, Bitmap.Config.ARGB_8888).apply {
                    for (x in 0 until matrix.width) {
                        for (y in 0 until matrix.height) {
                            setPixel(x, y, if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
                        }
                    }
                }
            }.getOrNull()
        }
        AlertDialog(
            onDismissRequest = { showStudentQr = false },
            title = { Text(stringResource(R.string.dashboard_qr_title)) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (qrBitmap != null) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = stringResource(R.string.cd_student_qr, studentId),
                            modifier = Modifier.size(220.dp),
                        )
                    } else {
                        Text(stringResource(R.string.dashboard_qr_error), color = colorResource(R.color.met_error))
                    }
                    Text(
                        text = stringResource(R.string.dashboard_student_id, studentId),
                        color = colorResource(R.color.academic_navy),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                    Text(
                        text = stringResource(R.string.dashboard_qr_description),
                        color = colorResource(R.color.academic_muted),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 5.dp),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showStudentQr = false }) { Text(stringResource(R.string.dashboard_qr_close)) }
            },
        )
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier,
    title: String,
    value: String,
    status: String,
    statusColor: Color,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, color = colorResource(R.color.academic_blue_light), fontSize = 12.sp)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(value, color = colorResource(R.color.academic_navy), fontSize = 23.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Surface(color = statusColor.copy(alpha = .13f), shape = RoundedCornerShape(18.dp)) {
                    Text(status, color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp))
                }
            }
        }
    }
}

@Composable
private fun MidtermCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(width = 5.dp, height = 80.dp).clip(RoundedCornerShape(4.dp)).background(colorResource(R.color.academic_amber)),
            )
            Surface(
                modifier = Modifier.padding(start = 12.dp).size(50.dp),
                color = Color(0xFFFFE2C5),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = colorResource(R.color.academic_amber), modifier = Modifier.padding(14.dp))
            }
            Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                Text(stringResource(R.string.dashboard_midterm), color = colorResource(R.color.academic_navy), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.dashboard_exam_time), color = colorResource(R.color.academic_muted), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                Text(stringResource(R.string.dashboard_exam_course), color = colorResource(R.color.academic_navy), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 6.dp))
                Text(stringResource(R.string.dashboard_exam_location), color = colorResource(R.color.academic_muted), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = colorResource(R.color.academic_muted))
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String, icon: ImageVector) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 22.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = colorResource(R.color.academic_navy), modifier = Modifier.size(19.dp))
        Text(title, color = colorResource(R.color.academic_navy), fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp).weight(1f))
        Text(subtitle, color = colorResource(R.color.academic_muted), fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun ServiceCard(
    modifier: Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconColor: Color,
    iconBackground: Color,
    onClick: () -> Unit,
) {
    Card(
        modifier = modifier.height(116.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F7FC)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Surface(color = iconBackground, shape = CircleShape, modifier = Modifier.size(40.dp)) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.padding(10.dp))
            }
            Column {
                Text(title, color = colorResource(R.color.academic_navy), fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, color = colorResource(R.color.academic_muted), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun InfoCard(
    icon: ImageVector,
    title: String,
    detail: String,
    meta: String,
    badge: String,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = colorResource(R.color.academic_blue), modifier = Modifier.size(26.dp))
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(title, color = colorResource(R.color.academic_navy), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(detail, color = colorResource(R.color.academic_muted), fontSize = 12.sp)
                Text(meta, color = colorResource(R.color.academic_muted), fontSize = 11.sp)
            }
            Text(badge, color = colorResource(R.color.academic_success), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PortalHeader(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Default.School,
    onNotifications: (() -> Unit)? = null,
) {
    var showNotifications by rememberSaveable { mutableStateOf(false) }
    Row(
        modifier = Modifier.fillMaxWidth().height(64.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(color = colorResource(R.color.academic_navy), shape = RoundedCornerShape(14.dp), modifier = Modifier.size(42.dp)) {
            Icon(icon, contentDescription = null, tint = colorResource(R.color.academic_blue_light), modifier = Modifier.padding(9.dp))
        }
        Column(modifier = Modifier.weight(1f).padding(start = 10.dp)) {
            Text(title, color = colorResource(R.color.academic_navy), fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text(subtitle, color = colorResource(R.color.academic_muted), fontSize = 12.sp)
        }
        androidx.compose.material3.IconButton(onClick = { onNotifications?.invoke() ?: run { showNotifications = true } }) {
            Icon(Icons.Default.NotificationsNone, contentDescription = stringResource(R.string.dashboard_notifications), tint = colorResource(R.color.academic_navy))
        }
    }
    if (showNotifications) {
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            title = { Text(stringResource(R.string.portal_notifications_title)) },
            text = { Text(stringResource(R.string.dashboard_notifications)) },
            confirmButton = {
                TextButton(onClick = { showNotifications = false }) { Text(stringResource(android.R.string.ok)) }
            },
        )
    }
}

@Composable
private fun SchedulePage(onOpenFeature: (String) -> Unit) {
    PortalPage(title = stringResource(R.string.schedule_title), subtitle = stringResource(R.string.schedule_week_number), icon = Icons.Default.CalendarMonth) {
        Text(stringResource(R.string.schedule_day_heading), color = colorResource(R.color.academic_navy), fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.schedule_timezone), color = colorResource(R.color.academic_muted), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp, bottom = 12.dp))
        InfoCard(Icons.Default.School, stringResource(R.string.session_algorithms_title), stringResource(R.string.session_algorithms_time), stringResource(R.string.session_algorithms_teacher), stringResource(R.string.session_algorithms_code), onClick = { onOpenFeature("lectures") })
        Spacer(Modifier.height(10.dp))
        InfoCard(Icons.Default.Apps, stringResource(R.string.session_networks_title), stringResource(R.string.session_networks_time), stringResource(R.string.session_networks_teacher), stringResource(R.string.session_networks_code), onClick = { onOpenFeature("lectures") })
        Spacer(Modifier.height(10.dp))
        InfoCard(Icons.AutoMirrored.Filled.MenuBook, stringResource(R.string.session_lab_title), stringResource(R.string.session_lab_time), stringResource(R.string.session_lab_teacher), stringResource(R.string.session_lab_code), onClick = { onOpenFeature("lectures") })
        Spacer(Modifier.height(10.dp))
        InfoCard(
            Icons.Default.LiveTv,
            stringResource(R.string.session_writing_title),
            stringResource(R.string.session_writing_time),
            stringResource(R.string.session_writing_teacher) + " • " + stringResource(R.string.session_online_badge),
            stringResource(R.string.session_writing_code),
            onClick = { onOpenFeature("lectures") },
        )
    }
}

@Composable
private fun ServicesPage(onOpenFeature: (String) -> Unit, onShowMessage: (String) -> Unit) {
    UniversityServicesScreen(onOpenFeature = onOpenFeature, onShowMessage = onShowMessage)
}

@Composable
private fun AccountPage() {
    PortalPage(title = stringResource(R.string.nav_account), subtitle = stringResource(R.string.dashboard_student_name), icon = Icons.Default.AccountCircle) {
        StudentIdentityCard()
        Spacer(Modifier.height(14.dp))
        DestinationRow(Icons.Default.Person, stringResource(R.string.dashboard_student_name), stringResource(R.string.dashboard_student_id, stringResource(R.string.dashboard_student_id_value))) {}
        DestinationRow(Icons.Default.Apps, stringResource(R.string.service_grades), stringResource(R.string.dashboard_program)) {}
    }
}

@Composable
internal fun PortalPage(
    title: String,
    subtitle: String,
    icon: ImageVector,
    showHeader: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 18.dp),
    ) {
        if (showHeader) {
            PortalHeader(title = title, subtitle = subtitle, icon = icon)
            Spacer(Modifier.height(14.dp))
        }
        content()
    }
}

@Composable
internal fun PortalPage(
    titleId: Int,
    subtitleId: Int,
    icon: ImageVector,
    showHeader: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) = PortalPage(
    title = stringResource(titleId),
    subtitle = stringResource(subtitleId),
    icon = icon,
    showHeader = showHeader,
    content = content,
)

@Composable
internal fun DestinationRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = colorResource(R.color.academic_blue_light), shape = CircleShape, modifier = Modifier.size(42.dp)) {
                Icon(icon, contentDescription = null, tint = colorResource(R.color.academic_blue), modifier = Modifier.padding(10.dp))
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(title, color = colorResource(R.color.academic_navy), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = colorResource(R.color.academic_muted), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = colorResource(R.color.academic_muted))
        }
    }
}
