package com.met.mainsystem.ui.auth

import android.os.Bundle
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity
import com.met.mainsystem.ui.dashboard.DashboardActivity

class SignUpActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val roles = DemoAccountRoleStore(this)
            SignUpScreen(
                onBack = { finish() },
                onRegister = { _, id, email, roleKey ->
                    val role = DemoAccountRole.fromKey(roleKey)
                    roles.saveAccount(id, email, role)
                    startActivity(
                        Intent(this, DashboardActivity::class.java)
                            .putExtra(DashboardActivity.EXTRA_START_DESTINATION, role.startDestination),
                    )
                    finish()
                },
                onShowMessage = { message -> Toast.makeText(this, message, Toast.LENGTH_SHORT).show() },
            )
        }
    }
}
