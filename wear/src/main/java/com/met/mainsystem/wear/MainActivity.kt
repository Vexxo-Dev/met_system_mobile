package com.met.mainsystem.wear

import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.foundation.lazy.TransformingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberTransformingLazyColumnState
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataItem
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.Wearable
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.text.DateFormat
import java.util.Date

private const val STUDENT_PATH = "/student/profile"
private const val ATTENDANCE_PATH = "/attendance/latest"
private const val KEY_STUDENT_ID = "student_id"
private const val KEY_STUDENT_NAME = "student_name"
private const val KEY_QR_PAYLOAD = "qr_payload"
private const val KEY_COURSE = "course"
private const val KEY_RECORDED_AT = "recorded_at"
private const val TAG = "METWearSync"

private data class WearStudentProfile(
    val studentId: String,
    val studentName: String,
    val qrPayload: String,
)

private data class WearAttendanceReceipt(
    val studentId: String,
    val courseName: String,
    val recordedAt: Long,
)

class MainActivity : ComponentActivity(), DataClient.OnDataChangedListener {
    private var student by mutableStateOf<WearStudentProfile?>(null)
    private var attendance by mutableStateOf<WearAttendanceReceipt?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                WearStudentScreen(student = student, attendance = attendance)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        try {
            val dataClient = Wearable.getDataClient(this)
            dataClient.addListener(this)
                .addOnFailureListener { error -> Log.e(TAG, "Could not listen for phone sync", error) }
            dataClient.getDataItems()
                .addOnSuccessListener { items ->
                    try {
                        for (item in items) applyDataItem(item)
                    } finally {
                        items.release()
                    }
                }
                .addOnFailureListener { error -> Log.e(TAG, "Could not read synced student data", error) }
        } catch (error: RuntimeException) {
            Log.e(TAG, "Wear Data Layer is unavailable", error)
        }
    }

    override fun onStop() {
        try {
            Wearable.getDataClient(this).removeListener(this)
                .addOnFailureListener { error -> Log.w(TAG, "Could not remove Wear data listener", error) }
        } catch (error: RuntimeException) {
            Log.w(TAG, "Wear Data Layer is unavailable while stopping", error)
        }
        super.onStop()
    }

    override fun onDataChanged(events: DataEventBuffer) {
        try {
            for (event in events) {
                val item = event.dataItem
                if (event.type == DataEvent.TYPE_DELETED) {
                    when (item.uri.path) {
                        STUDENT_PATH -> student = null
                        ATTENDANCE_PATH -> attendance = null
                    }
                } else {
                    applyDataItem(item)
                }
            }
        } finally {
            events.release()
        }
    }

    private fun applyDataItem(item: DataItem) {
        val data = DataMapItem.fromDataItem(item).dataMap
        when (item.uri.path) {
            STUDENT_PATH -> {
                val studentId = data.getString(KEY_STUDENT_ID).orEmpty()
                val studentName = data.getString(KEY_STUDENT_NAME).orEmpty()
                val qrPayload = data.getString(KEY_QR_PAYLOAD).orEmpty()
                if (studentId.isNotBlank() && qrPayload.isNotBlank()) {
                    student = WearStudentProfile(studentId, studentName, qrPayload)
                }
            }
            ATTENDANCE_PATH -> {
                val studentId = data.getString(KEY_STUDENT_ID).orEmpty()
                val course = data.getString(KEY_COURSE).orEmpty()
                val recordedAt = data.getLong(KEY_RECORDED_AT)
                if (studentId.isNotBlank() && course.isNotBlank() && recordedAt > (attendance?.recordedAt ?: 0L)) {
                    attendance = WearAttendanceReceipt(studentId, course, recordedAt)
                }
            }
        }
    }
}

@Composable
private fun WearStudentScreen(student: WearStudentProfile?, attendance: WearAttendanceReceipt?) {
    val screenWidth = LocalConfiguration.current.screenWidthDp.dp
    val qrSize = (screenWidth * 0.58f).coerceIn(112.dp, 172.dp)
    val qrBitmap = remember(student?.qrPayload) { student?.qrPayload?.let(::createQrBitmap) }
    val columnState = rememberTransformingLazyColumnState()

    AppScaffold {
        ScreenScaffold(scrollState = columnState) { contentPadding ->
            TransformingLazyColumn(
                state = columnState,
                contentPadding = contentPadding,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                item {
                    Text(
                        text = stringResource(R.string.watch_brand),
                        color = Color(0xFFFF9800),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        textAlign = TextAlign.Center,
                    )
                }
                if (student == null || qrBitmap == null) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(stringResource(R.string.watch_connect_title), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                            Text(
                                stringResource(R.string.watch_connect_body),
                                color = Color(0xFFB9C5D8),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                } else {
                    item {
                        Text(
                            text = student.studentName,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 3.dp),
                        )
                    }
                    item {
                        Text(
                            text = stringResource(R.string.watch_student_id),
                            color = Color(0xFFB9C5D8),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(bottom = 5.dp),
                        )
                    }
                    item {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = stringResource(R.string.watch_qr_content_description),
                            modifier = Modifier
                                .size(qrSize)
                                .background(Color.White, RoundedCornerShape(14.dp))
                                .padding(7.dp),
                        )
                    }
                    item {
                        Text(
                            text = student.studentId,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    item { Spacer(Modifier.height(12.dp)) }
                    item {
                        AttendanceStatus(studentId = student.studentId, attendance = attendance)
                    }
                }
            }
        }
    }
}

@Composable
private fun AttendanceStatus(studentId: String, attendance: WearAttendanceReceipt?) {
    val matchingAttendance = attendance?.takeIf { it.studentId == studentId }
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Text(stringResource(R.string.watch_attendance_title), color = Color(0xFFB9C5D8), fontSize = 12.sp)
        if (matchingAttendance == null) {
            Text(stringResource(R.string.watch_attendance_empty), color = Color(0xFFB9C5D8), textAlign = TextAlign.Center, fontSize = 12.sp)
        } else {
            Text(stringResource(R.string.watch_attendance_confirmed), color = Color(0xFF84D7A1), fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(matchingAttendance.courseName, color = Color.White, textAlign = TextAlign.Center, fontSize = 12.sp)
            Text(
                DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(matchingAttendance.recordedAt)),
                color = Color(0xFFB9C5D8),
                fontSize = 11.sp,
            )
        }
    }
}

private fun createQrBitmap(payload: String): Bitmap? = runCatching {
    val matrix = QRCodeWriter().encode(payload, BarcodeFormat.QR_CODE, 360, 360, mapOf(EncodeHintType.MARGIN to 4))
    Bitmap.createBitmap(matrix.width, matrix.height, Bitmap.Config.ARGB_8888).apply {
        for (x in 0 until matrix.width) {
            for (y in 0 until matrix.height) {
                setPixel(x, y, if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
            }
        }
    }
}.getOrNull()
