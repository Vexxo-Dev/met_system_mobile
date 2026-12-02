package com.met.mainsystem.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity
import com.met.mainsystem.ui.dashboard.DashboardActivity

class LoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val roles = DemoAccountRoleStore(this)
        setContent {
            LoginScreen(
                onLogin = { identifier ->
                    val role = roles.roleFor(identifier)
                    startActivity(
                        Intent(this, DashboardActivity::class.java)
                            .putExtra(DashboardActivity.EXTRA_START_DESTINATION, role.startDestination),
                    )
                },
                onSignUp = { startActivity(Intent(this, SignUpActivity::class.java)) },
                onShowMessage = { message -> Toast.makeText(this, message, Toast.LENGTH_SHORT).show() },
            )
        }
    }
}
