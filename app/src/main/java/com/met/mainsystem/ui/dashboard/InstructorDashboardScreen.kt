package com.met.mainsystem.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.FactCheck
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AssignmentInd
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import com.met.mainsystem.R
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.met.mainsystem.ui.attendance.LocalQrAttendanceStore
import java.text.NumberFormat
import kotlinx.coroutines.launch

private data class InstructorService(
    val title: Int,
    val detail: Int,
    val icon: ImageVector,
    val route: String?,
)

private data class InstructorDrawerItem(
    val title: Int,
    val icon: ImageVector,
    val route: String? = null,
)

@Composable
internal fun InstructorDashboardScreen(
    onOpenFeature: (String) -> Unit,
    onOpenTab: (String) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    StaffDashboardScreen(isDoctor = false, onOpenFeature, onOpenTab, onShowMessage)
}

@Composable
internal fun DoctorDashboardScreen(
    onOpenFeature: (String) -> Unit,
    onOpenTab: (String) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    StaffDashboardScreen(isDoctor = true, onOpenFeature, onOpenTab, onShowMessage)
}

@Composable
private fun StaffDashboardScreen(
    isDoctor: Boolean,
    onOpenFeature: (String) -> Unit,
    onOpenTab: (String) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val attendanceStore = remember(context) { LocalQrAttendanceStore(context) }
    val scanner = remember(context) {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .enableAutoZoom()
            .build()
        GmsBarcodeScanning.getClient(context, options)
    }
    var attendance by rememberSaveable { mutableStateOf(attendanceStore.rosterAttendance()) }
    var scannedStudentIds by rememberSaveable { mutableStateOf(attendanceStore.studentIds()) }
    var scannerOpening by rememberSaveable { mutableStateOf(false) }

    val navy = colorResource(R.color.academic_navy)
    val blue = colorResource(R.color.academic_blue)
    val canvas = colorResource(R.color.academic_canvas)
    val unavailableMessage = stringResource(R.string.instructor_action_unavailable)
    val attendanceSavedMessage = stringResource(
        R.string.instructor_attendance_saved,
        attendance.count { it } + scannedStudentIds.size,
        attendance.size + scannedStudentIds.size,
    )
    val scanErrorMessage = stringResource(R.string.instructor_scan_qr_error)
    val invalidQrMessage = stringResource(R.string.instructor_scan_qr_invalid)
    val duplicateQrMessage = stringResource(R.string.instructor_scan_qr_duplicate)
    val performance = if (isDoctor) 0.936f else 0.94f
    val performanceLabel = NumberFormat.getPercentInstance().apply { maximumFractionDigits = 1 }
        .format(performance.toDouble())

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                InstructorDrawer(
                    isDoctor = isDoctor,
                    onClose = { scope.launch { drawerState.close() } },
                    onNavigate = { item ->
                        scope.launch { drawerState.close() }
                        if (item.route != null) onOpenFeature(item.route)
                        else onShowMessage(unavailableMessage)
                    },
                )
            },
            gesturesEnabled = true,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(canvas)
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                InstructorTopBar(
                    isDoctor = isDoctor,
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                    onNotifications = { onShowMessage(unavailableMessage) },
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .padding(top = 14.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    InstructorProfileCard(isDoctor, performanceLabel)
                    InstructorAttendanceCard(
                        attendance = attendance,
                        scannedStudentIds = scannedStudentIds,
                        scannerOpening = scannerOpening,
                        onAttendanceChange = { index, present ->
                            attendance = attendance.toMutableList().also { it[index] = present }
                        },
                        onSave = {
                            attendanceStore.saveRosterAttendance(attendance)
                            onShowMessage(attendanceSavedMessage)
                        },
                        onScan = {
                            if (!scannerOpening) {
                                scannerOpening = true
                                scanner.startScan()
                                    .addOnSuccessListener { barcode ->
                                        scannerOpening = false
                                        val studentId = barcode.rawValue?.trim()
                                        when {
                                            studentId.isNullOrEmpty() || !studentId.matches(Regex("[A-Za-z0-9_-]{4,32}")) -> {
                                                onShowMessage(invalidQrMessage)
                                            }
                                            attendanceStore.markPresent(studentId) -> {
                                                scannedStudentIds = attendanceStore.studentIds()
                                                onShowMessage(context.getString(R.string.instructor_scan_qr_success, studentId))
                                            }
                                            else -> onShowMessage(duplicateQrMessage)
                                        }
                                    }
                                    .addOnCanceledListener { scannerOpening = false }
                                    .addOnFailureListener {
                                        scannerOpening = false
                                        onShowMessage(scanErrorMessage)
                                    }
                            }
                        },
                    )
                    InstructorServices(
                        isDoctor = isDoctor,
                        onOpenFeature = onOpenFeature,
                        onShowMessage = { onShowMessage(unavailableMessage) },
                    )
                    InstructorScheduleAndPerformance(performance, performanceLabel, onOpenTab = { onOpenTab("schedule") })
                    InstructorNews(onOpenFeature = { onShowMessage(unavailableMessage) })
                }
            }
        }
    }
}

@Composable
private fun InstructorTopBar(isDoctor: Boolean, onOpenDrawer: () -> Unit, onNotifications: () -> Unit) {
    val navy = colorResource(R.color.academic_navy)
    Surface(color = Color.White, shadowElevation = 2.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(onClick = onOpenDrawer) {
                Icon(Icons.Default.Menu, contentDescription = stringResource(R.string.instructor_drawer_open), tint = navy)
            }
            Surface(color = navy, shape = RoundedCornerShape(12.dp), modifier = Modifier.size(36.dp)) {
                Icon(Icons.Default.School, contentDescription = null, tint = Color.White, modifier = Modifier.padding(7.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("UniMate", color = navy, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(if (isDoctor) R.string.doctor_header else R.string.instructor_header), color = colorResource(R.color.academic_muted), fontSize = 10.sp, maxLines = 1)
            }
            IconButton(onClick = onNotifications) {
                Icon(Icons.Default.NotificationsNone, contentDescription = stringResource(R.string.instructor_notifications), tint = navy)
            }
        }
    }
}

@Composable
private fun InstructorDrawer(isDoctor: Boolean, onClose: () -> Unit, onNavigate: (InstructorDrawerItem) -> Unit) {
    val navy = colorResource(R.color.academic_navy)
    val profileName = if (isDoctor) R.string.doctor_profile_name else R.string.instructor_profile_name
    val roleHeader = if (isDoctor) R.string.doctor_header else R.string.instructor_header
    val items = if (isDoctor) {
        listOf(
            InstructorDrawerItem(R.string.staff_dashboard, Icons.Default.Home, "home"),
            InstructorDrawerItem(R.string.doctor_attendance_service, Icons.Default.FactCheck, "attendance"),
            InstructorDrawerItem(R.string.doctor_lectures_service, Icons.AutoMirrored.Filled.MenuBook, "lectures"),
            InstructorDrawerItem(R.string.doctor_exams_service, Icons.Default.School, "exams"),
            InstructorDrawerItem(R.string.doctor_schedule_service, Icons.Default.CalendarMonth, "schedule"),
            InstructorDrawerItem(R.string.doctor_live_service, Icons.Default.School, "live_lecture"),
            InstructorDrawerItem(R.string.doctor_review_service, Icons.Default.CheckCircle, "grades"),
        )
    } else {
        listOf(
            InstructorDrawerItem(R.string.staff_dashboard, Icons.Default.Home, "home"),
            InstructorDrawerItem(R.string.instructor_attendance_title, Icons.Default.FactCheck, "attendance"),
            InstructorDrawerItem(R.string.instructor_exams, Icons.Default.School, "exams"),
            InstructorDrawerItem(R.string.instructor_schedule, Icons.Default.CalendarMonth, "schedule"),
            InstructorDrawerItem(R.string.instructor_lectures, Icons.AutoMirrored.Filled.MenuBook, "lectures"),
            InstructorDrawerItem(R.string.instructor_tasks, Icons.AutoMirrored.Filled.Assignment),
            InstructorDrawerItem(R.string.instructor_materials, Icons.AutoMirrored.Filled.MenuBook, "lectures"),
            InstructorDrawerItem(R.string.instructor_invigilation, Icons.Default.AssignmentInd),
            InstructorDrawerItem(R.string.instructor_projects, Icons.Default.Sell),
        )
    }

    ModalDrawerSheet(
        drawerContainerColor = navy,
        drawerContentColor = Color.White,
        drawerShape = RoundedCornerShape(topStart = 0.dp, bottomStart = 0.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(color = colorResource(R.color.academic_blue), shape = CircleShape, modifier = Modifier.size(40.dp)) {
                Text("ش م", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(11.dp))
            }
            Column(modifier = Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text(stringResource(profileName), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(stringResource(roleHeader), color = Color.White.copy(alpha = .72f), fontSize = 11.sp)
            }
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.instructor_drawer_open), tint = Color.White)
            }
        }
        HorizontalDivider(color = Color.White.copy(alpha = .16f))
        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 8.dp, vertical = 8.dp)) {
            items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(item) }
                        .padding(horizontal = 10.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Icon(item.icon, contentDescription = null, tint = Color.White.copy(alpha = .86f), modifier = Modifier.size(19.dp))
                    Text(stringResource(item.title), color = Color.White.copy(alpha = .92f), fontSize = 13.sp)
                }
            }
        }
        HorizontalDivider(color = Color.White.copy(alpha = .16f))
        Row(
            modifier = Modifier.fillMaxWidth().clickable { onClose() }.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Color.White)
            Text(stringResource(R.string.instructor_account), color = Color.White, fontSize = 13.sp)
        }
    }
}

@Composable
private fun InstructorProfileCard(isDoctor: Boolean, performanceLabel: String) {
    val navy = colorResource(R.color.academic_navy)
    val blue = colorResource(R.color.academic_blue)
    val name = if (isDoctor) R.string.doctor_profile_name else R.string.instructor_profile_name
    val department = if (isDoctor) R.string.doctor_role_department else R.string.instructor_role_department
    val staffId = if (isDoctor) R.string.doctor_id else R.string.instructor_id
    val courseCount = if (isDoctor) R.string.doctor_courses_count else R.string.instructor_courses_count
    val lectureCount = if (isDoctor) R.string.doctor_lectures_count else R.string.instructor_lectures_count
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(color = navy, shape = CircleShape, modifier = Modifier.size(46.dp)) {
                    Text("ش م", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(13.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(name), color = navy, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(stringResource(department), color = colorResource(R.color.academic_muted), fontSize = 11.sp, maxLines = 2, lineHeight = 15.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                        Text(stringResource(staffId), color = navy, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.background(colorResource(R.color.academic_tonal), RoundedCornerShape(6.dp)).padding(horizontal = 7.dp, vertical = 3.dp))
                        Text(stringResource(R.string.instructor_available), color = blue, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                    }
                }
                Icon(Icons.Default.MoreVert, contentDescription = null, tint = navy)
            }
            Surface(color = colorResource(R.color.academic_canvas), shape = RoundedCornerShape(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp, horizontal = 2.dp)) {
                    InstructorMetric(stringResource(courseCount), R.string.instructor_courses, Modifier.weight(1f))
                    InstructorMetric(stringResource(R.string.instructor_students_count), R.string.instructor_students, Modifier.weight(1f))
                    InstructorMetric(stringResource(lectureCount), R.string.instructor_lectures, Modifier.weight(1f))
                    InstructorMetric(performanceLabel, R.string.instructor_performance, Modifier.weight(1f))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InstructorProfileAction(Icons.Default.Badge, R.string.instructor_basic_info, Modifier.weight(1f))
                InstructorProfileAction(Icons.Default.LockReset, R.string.instructor_change_password, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun InstructorMetric(value: String, label: Int, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(value, color = colorResource(R.color.academic_navy), fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(label), color = colorResource(R.color.academic_muted), fontSize = 9.sp, textAlign = TextAlign.Center, maxLines = 1)
    }
}

@Composable
private fun InstructorProfileAction(icon: ImageVector, label: Int, modifier: Modifier = Modifier) {
    Surface(color = colorResource(R.color.academic_tonal), shape = RoundedCornerShape(10.dp), modifier = modifier) {
        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = null, tint = colorResource(R.color.academic_navy), modifier = Modifier.size(16.dp))
            Text(stringResource(label), color = colorResource(R.color.academic_navy), fontSize = 10.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(start = 5.dp), maxLines = 1)
        }
    }
}

@Composable
private fun InstructorAttendanceCard(
    attendance: List<Boolean>,
    scannedStudentIds: List<String>,
    scannerOpening: Boolean,
    onAttendanceChange: (Int, Boolean) -> Unit,
    onSave: () -> Unit,
    onScan: () -> Unit,
) {
    val navy = colorResource(R.color.academic_navy)
    val students = listOf(
        R.string.instructor_student_10,
        R.string.instructor_student_11,
        R.string.instructor_student_12,
        R.string.instructor_student_13,
        R.string.instructor_student_14,
    )
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(18.dp), elevation = CardDefaults.cardElevation(2.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.FactCheck, contentDescription = null, tint = colorResource(R.color.academic_blue), modifier = Modifier.size(20.dp))
                Text(stringResource(R.string.instructor_attendance_title), color = navy, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(horizontal = 7.dp))
                Text(stringResource(R.string.instructor_attendance_date), color = colorResource(R.color.academic_blue), fontSize = 9.sp, maxLines = 1)
            }
            Surface(color = colorResource(R.color.academic_canvas), shape = RoundedCornerShape(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.instructor_attendance_course), color = navy, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(stringResource(R.string.instructor_attendance_location), color = colorResource(R.color.academic_muted), fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
                    }
                    Text(stringResource(R.string.instructor_attendance_count, attendance.count { it } + scannedStudentIds.size, attendance.size + scannedStudentIds.size), color = navy, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
            Row(modifier = Modifier.fillMaxWidth().background(colorResource(R.color.academic_tonal), RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp)).padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.instructor_student_name), color = colorResource(R.color.academic_muted), fontSize = 10.sp, modifier = Modifier.weight(1f))
                Text(stringResource(R.string.instructor_presence), color = colorResource(R.color.academic_muted), fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp))
            }
            students.forEachIndexed { index, name ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(name), color = navy, fontSize = 11.sp, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Checkbox(
                        checked = attendance.getOrElse(index) { false },
                        onCheckedChange = { onAttendanceChange(index, it) },
                        modifier = Modifier.size(38.dp),
                    )
                    Text(if (attendance.getOrElse(index) { false }) stringResource(R.string.instructor_present) else stringResource(R.string.instructor_absent), color = if (attendance.getOrElse(index) { false }) colorResource(R.color.academic_success) else colorResource(R.color.academic_muted), fontSize = 10.sp, modifier = Modifier.width(42.dp))
                }
            }
            if (scannedStudentIds.isNotEmpty()) {
                Text(stringResource(R.string.instructor_scanned_students), color = navy, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 3.dp))
                scannedStudentIds.takeLast(5).forEach { studentId ->
                    Row(modifier = Modifier.fillMaxWidth().background(colorResource(R.color.academic_canvas), RoundedCornerShape(8.dp)).padding(horizontal = 10.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.instructor_scanned_student_id, studentId), color = navy, fontSize = 11.sp, modifier = Modifier.weight(1f))
                        Text(stringResource(R.string.instructor_present), color = colorResource(R.color.academic_success), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            OutlinedButton(
                onClick = onScan,
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = !scannerOpening,
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(
                    stringResource(if (scannerOpening) R.string.instructor_scan_qr_opening else R.string.instructor_scan_qr),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 7.dp),
                )
            }
            Button(
                onClick = onSave,
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.academic_blue)),
            ) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Text(stringResource(R.string.instructor_save_attendance), fontSize = 12.sp, modifier = Modifier.padding(start = 7.dp))
            }
        }
    }
}

@Composable
private fun InstructorServices(isDoctor: Boolean, onOpenFeature: (String) -> Unit, onShowMessage: () -> Unit) {
    val services = if (isDoctor) {
        listOf(
            InstructorService(R.string.doctor_attendance_service, R.string.doctor_attendance_meta, Icons.Default.FactCheck, "attendance"),
            InstructorService(R.string.doctor_lectures_service, R.string.doctor_lectures_meta, Icons.AutoMirrored.Filled.MenuBook, "lectures"),
            InstructorService(R.string.doctor_exams_service, R.string.doctor_exams_meta, Icons.Default.School, "exams"),
            InstructorService(R.string.doctor_schedule_service, R.string.doctor_schedule_meta, Icons.Default.CalendarMonth, "schedule"),
            InstructorService(R.string.doctor_live_service, R.string.doctor_live_meta, Icons.Default.School, "live_lecture"),
            InstructorService(R.string.doctor_review_service, R.string.doctor_review_meta, Icons.Default.CheckCircle, "grades"),
        )
    } else {
        listOf(
            InstructorService(R.string.instructor_exams, R.string.instructor_exams_meta, Icons.Default.School, "exams"),
            InstructorService(R.string.instructor_lectures, R.string.instructor_lectures_meta, Icons.AutoMirrored.Filled.MenuBook, "lectures"),
            InstructorService(R.string.instructor_tasks, R.string.instructor_tasks_meta, Icons.AutoMirrored.Filled.Assignment, null),
            InstructorService(R.string.instructor_materials, R.string.instructor_materials_meta, Icons.AutoMirrored.Filled.MenuBook, "lectures"),
            InstructorService(R.string.instructor_invigilation, R.string.instructor_invigilation_meta, Icons.Default.AssignmentInd, null),
            InstructorService(R.string.instructor_projects, R.string.instructor_projects_meta, Icons.Default.Sell, null),
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(stringResource(if (isDoctor) R.string.doctor_services_title else R.string.instructor_services_title), color = colorResource(R.color.academic_navy), fontSize = 16.sp, fontWeight = FontWeight.Bold)
        services.chunked(2).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                rowItems.forEach { service ->
                    Card(
                        modifier = Modifier.weight(1f).clickable { service.route?.let(onOpenFeature) ?: onShowMessage() },
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        elevation = CardDefaults.cardElevation(1.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = colorResource(R.color.academic_blue_light), shape = RoundedCornerShape(10.dp), modifier = Modifier.size(34.dp)) {
                                Icon(service.icon, contentDescription = null, tint = colorResource(R.color.academic_navy), modifier = Modifier.padding(8.dp))
                            }
                            Column(modifier = Modifier.weight(1f).padding(horizontal = 7.dp)) {
                                Text(stringResource(service.title), color = colorResource(R.color.academic_navy), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(stringResource(service.detail), color = colorResource(R.color.academic_muted), fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = colorResource(R.color.academic_muted), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InstructorScheduleAndPerformance(performance: Float, performanceLabel: String, onOpenTab: () -> Unit) {
    val navy = colorResource(R.color.academic_navy)
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(1.dp), modifier = Modifier.clickable(onClick = onOpenTab)) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = colorResource(R.color.academic_blue), modifier = Modifier.size(19.dp))
                Text(stringResource(R.string.instructor_schedule_title), color = navy, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(horizontal = 7.dp))
                TextButton(onClick = onOpenTab) { Text(stringResource(R.string.instructor_schedule_all), fontSize = 10.sp) }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(stringResource(R.string.instructor_next_course), color = navy, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(stringResource(R.string.instructor_next_location), color = colorResource(R.color.academic_muted), fontSize = 10.sp, modifier = Modifier.padding(top = 4.dp))
                }
                Text(stringResource(R.string.instructor_next_label), color = colorResource(R.color.academic_blue), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(1.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = colorResource(R.color.academic_blue), modifier = Modifier.size(19.dp))
                Text(stringResource(R.string.instructor_performance), color = navy, fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(horizontal = 7.dp))
                Text(stringResource(R.string.instructor_rating), color = colorResource(R.color.academic_success), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
            Text(stringResource(R.string.instructor_lecture_completion), color = colorResource(R.color.academic_muted), fontSize = 11.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.LinearProgressIndicator(progress = { performance }, modifier = Modifier.weight(1f).height(7.dp), color = colorResource(R.color.academic_blue), trackColor = colorResource(R.color.academic_tonal))
                Text(performanceLabel, color = navy, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 9.dp))
            }
        }
    }
}

@Composable
private fun InstructorNews(onOpenFeature: () -> Unit) {
    Card(
        modifier = Modifier.clickable(onClick = onOpenFeature),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(1.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = colorResource(R.color.academic_blue), modifier = Modifier.size(19.dp))
                Text(stringResource(R.string.instructor_news_title), color = colorResource(R.color.academic_navy), fontSize = 14.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f).padding(horizontal = 7.dp))
                Text(stringResource(R.string.instructor_news_new), color = colorResource(R.color.academic_amber), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Text(stringResource(R.string.instructor_news_headline), color = colorResource(R.color.academic_navy), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.instructor_news_body), color = colorResource(R.color.academic_muted), fontSize = 10.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
internal fun StaffServicesScreen(
    isDoctor: Boolean,
    onOpenFeature: (String) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    val unavailableMessage = stringResource(R.string.instructor_action_unavailable)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colorResource(R.color.academic_canvas))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                stringResource(R.string.staff_services),
                color = colorResource(R.color.academic_navy),
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
            )
            InstructorServices(
                isDoctor = isDoctor,
                onOpenFeature = onOpenFeature,
                onShowMessage = { onShowMessage(unavailableMessage) },
            )
        }
    }
}
