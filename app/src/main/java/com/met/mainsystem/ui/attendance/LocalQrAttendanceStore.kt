package com.met.mainsystem.ui.attendance

import android.content.Context

/** Device-local demo attendance for the instructor QR scan flow. */
class LocalQrAttendanceStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    @Synchronized
    fun studentIds(): List<String> = preferences.getStringSet(STUDENT_IDS, emptySet()).orEmpty().sorted()

    @Synchronized
    fun markPresent(studentId: String): Boolean {
        val ids = preferences.getStringSet(STUDENT_IDS, emptySet()).orEmpty().toMutableSet()
        if (!ids.add(studentId)) return false
        preferences.edit().putStringSet(STUDENT_IDS, ids).apply()
        return true
    }

    private companion object {
        const val PREFERENCES = "local_qr_attendance"
        const val STUDENT_IDS = "cs301_student_ids"
    }
}
