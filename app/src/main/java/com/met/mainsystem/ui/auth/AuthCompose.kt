package com.met.mainsystem.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.met.mainsystem.R
import com.met.mainsystem.ui.dashboard.UniMateTheme
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.Wallpapers

@Composable
internal fun LoginScreen(
    onLogin: () -> Unit,
    onSignUp: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    var studentId by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var rememberMe by rememberSaveable { mutableStateOf(true) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var attempted by rememberSaveable { mutableStateOf(false) }
    val comingSoon = stringResource(R.string.msg_coming_soon)
    val idError = if (attempted && studentId.isBlank()) stringResource(R.string.error_required) else null
    val passwordError = when {
        !attempted || password.isNotEmpty() && password.length >= 6 -> null
        password.isBlank() -> stringResource(R.string.error_required)
        else -> stringResource(R.string.error_password_short)
    }
    UniMateTheme {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Image(painterResource(R.drawable.met_logo), stringResource(R.string.cd_logo), modifier = Modifier.padding(top = 40.dp).size(110.dp))
            Text(stringResource(R.string.app_tagline), color = colorResource(R.color.met_navy), fontSize = 13.sp)
            Text(stringResource(R.string.login_title), color = colorResource(R.color.met_navy), fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 22.dp))
            Text(stringResource(R.string.login_subtitle), color = colorResource(R.color.met_text_gray), modifier = Modifier.padding(top = 4.dp, bottom = 24.dp))
            OutlinedTextField(
                value = studentId,
                onValueChange = { studentId = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text(stringResource(R.string.hint_id_or_email)) },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                isError = idError != null,
                supportingText = idError?.let { { Text(it) } },
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                singleLine = true,
                label = { Text(stringResource(R.string.hint_password)) },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                trailingIcon = { TextButton(onClick = { passwordVisible = !passwordVisible }) { Text(if (passwordVisible) "Hide" else "Show") } },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                isError = passwordError != null,
                supportingText = passwordError?.let { { Text(it) } },
            )
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = rememberMe, onCheckedChange = { rememberMe = it })
                Text(stringResource(R.string.remember_me), color = colorResource(R.color.met_text_dark))
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { onShowMessage(comingSoon) }) { Text(stringResource(R.string.forgot_password)) }
            }
            Button(
                onClick = {
                    attempted = true
                    if (studentId.isNotBlank() && password.length >= 6) onLogin()
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(18.dp),
            ) {
                Text(stringResource(R.string.action_login), fontSize = 17.sp)
                Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.padding(start = 8.dp))
            }
            Text(stringResource(R.string.or_continue_with), color = colorResource(R.color.met_text_gray), modifier = Modifier.padding(vertical = 18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { onShowMessage(comingSoon) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.google)) }
                OutlinedButton(onClick = { onShowMessage(comingSoon) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.microsoft)) }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 18.dp)) {
                Text(stringResource(R.string.no_account), color = colorResource(R.color.met_text_dark))
                TextButton(onClick = onSignUp) { Text(stringResource(R.string.action_sign_up)); Icon(Icons.Default.ArrowForward, null, modifier = Modifier.padding(start = 4.dp)) }
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
internal fun SignUpScreen(onBack: () -> Unit, onShowMessage: (String) -> Unit) {
    var role by rememberSaveable { mutableStateOf(R.string.role_student) }
    var name by rememberSaveable { mutableStateOf("") }
    var id by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var attempted by rememberSaveable { mutableStateOf(false) }
    val comingSoon = stringResource(R.string.msg_coming_soon)
    val signupSuccess = stringResource(R.string.msg_signup_ok)
    val idLabel = when (role) {
        R.string.role_doctor -> R.string.hint_staff_id
        R.string.role_admin -> R.string.hint_admin_id
        else -> R.string.hint_student_id
    }
    UniMateTheme {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().padding(top = 24.dp), contentAlignment = Alignment.CenterStart) {
                Surface(color = Color.White, shape = CircleShape, modifier = Modifier.size(44.dp)) {
                    TextButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, stringResource(R.string.cd_back), tint = colorResource(R.color.met_navy)) }
                }
            }
            Image(painterResource(R.drawable.met_logo), stringResource(R.string.cd_logo), modifier = Modifier.size(96.dp))
            Text(stringResource(R.string.app_tagline), color = colorResource(R.color.met_navy), fontSize = 13.sp)
            Text(stringResource(R.string.signup_title), color = colorResource(R.color.met_navy), fontSize = 26.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 14.dp))
            Text(stringResource(R.string.signup_subtitle), color = colorResource(R.color.met_text_gray), modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(R.string.role_student, R.string.role_doctor, R.string.role_admin).forEach { item ->
                    FilterChip(selected = role == item, onClick = { role = item }, label = { Text(stringResource(item)) })
                }
            }
            AuthField(name, { name = it }, R.string.hint_full_name, attempted && name.isBlank())
            AuthField(id, { id = it }, idLabel, attempted && id.isBlank())
            AuthField(email, { email = it }, R.string.hint_email, attempted && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches())
            AuthField(password, { password = it }, R.string.hint_password, attempted && password.length < 6, secret = true)
            Button(onClick = {
                attempted = true
                val valid = name.isNotBlank() && id.isNotBlank() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() && password.length >= 6
                if (valid) onShowMessage(signupSuccess)
            }, modifier = Modifier.fillMaxWidth().height(54.dp).padding(top = 6.dp)) { Text(stringResource(R.string.action_sign_up)) }
            Text(stringResource(R.string.or_sign_up_with), color = colorResource(R.color.met_text_gray), modifier = Modifier.padding(vertical = 16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { onShowMessage(comingSoon) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.google)) }
                OutlinedButton(onClick = { onShowMessage(comingSoon) }, modifier = Modifier.weight(1f)) { Text(stringResource(R.string.microsoft)) }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 18.dp)) {
                Text(stringResource(R.string.have_account), color = colorResource(R.color.met_text_dark))
                TextButton(onClick = onBack) { Text(stringResource(R.string.action_login)) }
            }
        }
    }
}

@Composable
private fun AuthField(value: String, onValueChange: (String) -> Unit, labelId: Int, error: Boolean, secret: Boolean = false) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        singleLine = true,
        label = { Text(stringResource(labelId)) },
        visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
        isError = error,
        supportingText = if (error) ({ Text(stringResource(if (secret) R.string.error_password_short else R.string.error_required)) }) else null,
    )
}
