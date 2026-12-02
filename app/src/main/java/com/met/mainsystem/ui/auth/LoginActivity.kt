package com.met.mainsystem.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity
import com.met.mainsystem.R
import com.met.mainsystem.ui.dashboard.DashboardActivity

class LoginActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LoginScreen(
                onLogin = { startActivity(Intent(this, DashboardActivity::class.java)) },
                onSignUp = { startActivity(Intent(this, SignUpActivity::class.java)) },
                onShowMessage = { message -> Toast.makeText(this, message, Toast.LENGTH_SHORT).show() },
            )
        }
    }
}
