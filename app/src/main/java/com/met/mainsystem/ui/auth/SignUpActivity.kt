package com.met.mainsystem.ui.auth

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity

class SignUpActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SignUpScreen(
                onBack = { finish() },
                onShowMessage = { message -> Toast.makeText(this, message, Toast.LENGTH_SHORT).show() },
            )
        }
    }
}
