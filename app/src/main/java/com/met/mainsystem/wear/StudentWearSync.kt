package com.met.mainsystem.wear

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.wearable.DataMap
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import com.met.mainsystem.R
import com.met.mainsystem.ui.dashboard.DashboardActivity

/** Phone-side sync contract shared by the watch module through matching path and key names. */
object StudentWearSync {
    private const val TAG = "StudentWearSync"
    private const val STUDENT_PATH = "/student/profile"
    private const val ATTENDANCE_PATH = "/attendance/latest"
    private const val KEY_STUDENT_ID = "student_id"
    private const val KEY_STUDENT_NAME = "student_name"
    private const val KEY_QR_PAYLOAD = "qr_payload"
    private const val KEY_COURSE = "course"
    private const val KEY_RECORDED_AT = "recorded_at"
    private const val CHANNEL_ID = "attendance_updates"

    fun syncStudentProfile(context: Context, studentId: String, studentName: String) {
        val request = PutDataMapRequest.create(STUDENT_PATH).apply {
            dataMap.putString(KEY_STUDENT_ID, studentId)
            dataMap.putString(KEY_STUDENT_NAME, studentName)
            dataMap.putString(KEY_QR_PAYLOAD, studentId)
        }.asPutDataRequest().setUrgent()
        putDataItem(context, request)
    }

    /** Call this only after the attendance service confirms a scan for this student. */
    fun onAttendanceRecorded(context: Context, studentId: String, courseName: String) {
        val recordedAt = System.currentTimeMillis()
        val request = PutDataMapRequest.create(ATTENDANCE_PATH).apply {
            dataMap.putString(KEY_STUDENT_ID, studentId)
            dataMap.putString(KEY_COURSE, courseName)
            dataMap.putLong(KEY_RECORDED_AT, recordedAt)
        }.asPutDataRequest().setUrgent()
        putDataItem(context, request)
        showAttendanceNotification(context, courseName, recordedAt)
    }

    private fun putDataItem(context: Context, request: com.google.android.gms.wearable.PutDataRequest) {
        try {
            Wearable.getDataClient(context.applicationContext)
                .putDataItem(request)
                .addOnSuccessListener { Log.d(TAG, "Wear data item stored: ${request.uri.path}") }
                .addOnFailureListener { error -> Log.w(TAG, "Wear data sync failed", error) }
        } catch (error: RuntimeException) {
            Log.w(TAG, "Wear Data Layer is unavailable", error)
        }
    }

    private fun showAttendanceNotification(context: Context, courseName: String, recordedAt: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.attendance_notification_channel),
                    NotificationManager.IMPORTANCE_DEFAULT,
                ),
            )
        }

        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, DashboardActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_attendance_notification)
            .setContentTitle(context.getString(R.string.attendance_notification_title))
            .setContentText(context.getString(R.string.attendance_notification_body, courseName))
            .setContentIntent(openApp)
            .setWhen(recordedAt)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .build()

        runCatching { NotificationManagerCompat.from(context).notify(recordedAt.hashCode(), notification) }
            .onFailure { error -> Log.w(TAG, "Attendance notification could not be posted", error) }
    }
}
