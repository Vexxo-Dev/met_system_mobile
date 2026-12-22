package com.met.mainsystem.ui.attendance

import android.content.Context

/** Device-local attendance for the CS301 demo roster and QR scan flow. */
class LocalQrAttendanceStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    fun rosterAttendance(): List<Boolean> {
        val saved = preferences.getString(ROSTER_ATTENDANCE, null)
        return if (saved != null && saved.length == DEFAULT_ATTENDANCE.size) {
            saved.map { it == '1' }
        } else {
            DEFAULT_ATTENDANCE
        }
    }

    fun saveRosterAttendance(attendance: List<Boolean>) {
        val saved = attendance.joinToString("") { if (it) "1" else "0" }
        preferences.edit().putString(ROSTER_ATTENDANCE, saved).apply()
    }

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
        const val ROSTER_ATTENDANCE = "cs301_roster_attendance"
        val DEFAULT_ATTENDANCE = listOf(true, true, true, false, false)
    }
}
