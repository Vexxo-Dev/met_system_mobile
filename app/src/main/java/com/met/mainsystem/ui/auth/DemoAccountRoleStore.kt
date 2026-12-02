package com.met.mainsystem.ui.auth

import android.content.Context
import java.util.Locale

enum class DemoAccountRole(val key: String, val startDestination: String) {
    STUDENT("student", "home"),
    INSTRUCTOR("instructor", "instructor"),
    DOCTOR("doctor", "doctor"),
    ADMIN("admin", "home");

    companion object {
        fun fromKey(key: String?): DemoAccountRole = entries.firstOrNull { it.key == key } ?: STUDENT
    }
}

/** Stores only the role and profile label for the local demo; authentication remains backend-free. */
class DemoAccountRoleStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)

    fun saveAccount(id: String, email: String, role: DemoAccountRole) {
        preferences.edit()
            .putString(keyFor(id), role.key)
            .putString(keyFor(email), role.key)
            .apply()
    }

    fun roleFor(identifier: String): DemoAccountRole {
        val stored = preferences.getString(keyFor(identifier), null)
        if (stored != null) return DemoAccountRole.fromKey(stored)

        return when (identifier.trim().uppercase(Locale.ROOT)) {
            "INS-2048" -> DemoAccountRole.INSTRUCTOR
            "DOC-1094" -> DemoAccountRole.DOCTOR
            else -> DemoAccountRole.STUDENT
        }
    }

    private fun keyFor(identifier: String) = "role:${identifier.trim().lowercase(Locale.ROOT)}"
    private companion object {
        const val PREFERENCES = "met_demo_accounts"
    }
}
