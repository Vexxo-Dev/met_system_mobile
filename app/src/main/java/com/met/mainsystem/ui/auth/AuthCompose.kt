package com.met.mainsystem.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.met.mainsystem.R
import com.met.mainsystem.ui.dashboard.UniMateTheme

@Composable
internal fun LoginScreen(
    onLogin: (String) -> Unit,
    onSignUp: () -> Unit,
    onShowMessage: (String) -> Unit,
) {
    var studentId by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var rememberMe by rememberSaveable { mutableStateOf(true) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var attempted by rememberSaveable { mutableStateOf(false) }
    val comingSoon = stringResource(R.string.msg_coming_soon)
    val navy = colorResource(R.color.met_navy)
    val background = colorResource(R.color.met_card)

    UniMateTheme {
        Column(
            Modifier.fillMaxSize().background(background).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            LoginBrandHeader()
            Column(Modifier.fillMaxWidth().padding(horizontal = 21.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.login_title), color = navy, fontSize = 23.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                Text(stringResource(R.string.login_subtitle), color = colorResource(R.color.met_text_gray), fontSize = 14.sp, modifier = Modifier.padding(top = 3.dp))
                Box(Modifier.padding(top = 8.dp).width(42.dp).height(3.dp).clip(CircleShape).background(colorResource(R.color.met_orange)))

                AuthInput(
                    value = studentId,
                    onValueChange = { studentId = it },
                    hint = stringResource(R.string.hint_id_or_email),
                    icon = R.drawable.ic_person,
                    error = attempted && studentId.isBlank(),
                    modifier = Modifier.padding(top = 24.dp),
                )
                AuthInput(
                    value = password,
                    onValueChange = { password = it },
                    hint = stringResource(R.string.hint_password),
                    icon = R.drawable.ic_lock,
                    secret = true,
                    visible = passwordVisible,
                    onToggleVisibility = { passwordVisible = !passwordVisible },
                    error = attempted && password.length < 6,
                    errorText = if (password.isBlank()) R.string.error_required else R.string.error_password_short,
                    modifier = Modifier.padding(top = 14.dp),
                )

                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = rememberMe, onCheckedChange = { rememberMe = it }, modifier = Modifier.size(36.dp))
                    Text(stringResource(R.string.remember_me), color = colorResource(R.color.met_text_dark), fontSize = 13.sp)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { onShowMessage(comingSoon) }, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 3.dp)) {
                        Text(stringResource(R.string.forgot_password), color = colorResource(R.color.met_royal), fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    }
                }

                AuthPrimaryButton(text = stringResource(R.string.action_login), onClick = {
                    attempted = true
                    if (studentId.isNotBlank() && password.length >= 6) onLogin(studentId.trim())
                }, modifier = Modifier.padding(top = 15.dp))

                SocialDivider(stringResource(R.string.or_continue_with), Modifier.padding(top = 19.dp, bottom = 16.dp))
                SocialButtons(onClick = { onShowMessage(comingSoon) })
                Row(Modifier.padding(top = 17.dp, bottom = 34.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.no_account), color = colorResource(R.color.met_text_dark), fontSize = 13.sp)
                    TextButton(onClick = onSignUp, contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 7.dp, end = 0.dp)) {
                        Text(stringResource(R.string.action_sign_up), color = colorResource(R.color.met_royal), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = colorResource(R.color.met_royal), modifier = Modifier.padding(start = 4.dp).size(17.dp))
                    }
                }
            }
            Image(painterResource(R.drawable.bg_wave_bottom), null, Modifier.fillMaxWidth().height(38.dp), contentScale = androidx.compose.ui.layout.ContentScale.FillBounds)
        }
    }
}

@Composable
private fun LoginBrandHeader() {
    val navy = colorResource(R.color.met_navy)
    Box(Modifier.fillMaxWidth().height(282.dp)) {
        Image(painterResource(R.drawable.met_campus), stringResource(R.string.cd_campus), Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(navy.copy(alpha = .94f), navy.copy(alpha = .78f)))))
        Column(Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(top = 49.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(92.dp).shadow(4.dp, CircleShape).background(colorResource(R.color.met_card), CircleShape).border(2.dp, colorResource(R.color.met_orange), CircleShape), contentAlignment = Alignment.Center) {
                Image(painterResource(R.drawable.met_logo), stringResource(R.string.cd_logo), Modifier.size(66.dp))
            }
            Text(stringResource(R.string.app_name), color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 9.dp))
            Text(stringResource(R.string.app_tagline), color = Color.White, fontSize = 14.sp, modifier = Modifier.padding(top = 1.dp))
        }
        Image(painterResource(R.drawable.bg_wave_header), null, Modifier.fillMaxWidth().height(52.dp).align(Alignment.BottomCenter), contentScale = androidx.compose.ui.layout.ContentScale.FillBounds)
    }
}

@Composable
internal fun SignUpScreen(
    onBack: () -> Unit,
    onRegister: (name: String, id: String, email: String, roleKey: String) -> Unit,
    onShowMessage: (String) -> Unit,
) {
    var role by rememberSaveable { mutableStateOf(R.string.role_student) }
    var name by rememberSaveable { mutableStateOf("") }
    var id by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var attempted by rememberSaveable { mutableStateOf(false) }
    val comingSoon = stringResource(R.string.msg_coming_soon)
    val background = colorResource(R.color.met_background)
    val roleKey = when (role) {
        R.string.role_instructor -> "instructor"
        R.string.role_doctor -> "doctor"
        R.string.role_admin -> "admin"
        else -> "student"
    }
    val idLabel = when (role) {
        R.string.role_doctor, R.string.role_instructor -> R.string.hint_staff_id
        R.string.role_admin -> R.string.hint_admin_id
        else -> R.string.hint_student_id
    }

    UniMateTheme {
        Box(Modifier.fillMaxSize().background(background)) {
            Image(painterResource(R.drawable.bg_wave_top), null, Modifier.fillMaxWidth().height(124.dp), contentScale = androidx.compose.ui.layout.ContentScale.FillBounds)
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 21.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().height(48.dp).padding(top = 18.dp), contentAlignment = Alignment.CenterStart) {
                    Surface(color = Color.White, shape = CircleShape, shadowElevation = 3.dp, modifier = Modifier.size(42.dp)) {
                        Box(Modifier.clickable(onClick = onBack), contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.cd_back), tint = colorResource(R.color.met_navy), modifier = Modifier.size(23.dp))
                        }
                    }
                }
                Image(painterResource(R.drawable.met_logo), stringResource(R.string.cd_logo), Modifier.padding(top = 5.dp).size(100.dp))
                Text(stringResource(R.string.app_tagline), color = colorResource(R.color.met_navy), fontSize = 12.sp, modifier = Modifier.padding(top = 1.dp))
                Text(stringResource(R.string.signup_title), color = colorResource(R.color.met_navy), fontSize = 23.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 17.dp))
                Text(stringResource(R.string.signup_subtitle), color = colorResource(R.color.met_text_gray), fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 3.dp, bottom = 17.dp))
                RoleSelector(role = role, onRoleSelected = { role = it })

                AuthInput(name, { name = it }, stringResource(R.string.hint_full_name), R.drawable.ic_person, attempted && name.isBlank(), modifier = Modifier.padding(top = 21.dp))
                AuthInput(id, { id = it }, stringResource(idLabel), R.drawable.ic_id_card, attempted && id.isBlank(), modifier = Modifier.padding(top = 14.dp))
                AuthInput(email, { email = it }, stringResource(R.string.hint_email), R.drawable.ic_email, attempted && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches(), modifier = Modifier.padding(top = 14.dp))
                AuthInput(password, { password = it }, stringResource(R.string.hint_password), R.drawable.ic_lock, attempted && password.length < 6, secret = true, visible = passwordVisible, onToggleVisibility = { passwordVisible = !passwordVisible }, errorText = if (password.isBlank()) R.string.error_required else R.string.error_password_short, modifier = Modifier.padding(top = 14.dp))

                AuthPrimaryButton(text = stringResource(R.string.action_sign_up), onClick = {
                    attempted = true
                    val valid = name.isNotBlank() && id.isNotBlank() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() && password.length >= 6
                    if (valid) onRegister(name.trim(), id.trim(), email.trim(), roleKey)
                }, modifier = Modifier.padding(top = 21.dp))
                SocialDivider(stringResource(R.string.or_sign_up_with), Modifier.padding(top = 18.dp, bottom = 15.dp))
                SocialButtons(onClick = { onShowMessage(comingSoon) })
                Row(Modifier.padding(top = 18.dp, bottom = 28.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.have_account), color = colorResource(R.color.met_text_dark), fontSize = 13.sp)
                    TextButton(onClick = onBack, contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 7.dp, end = 0.dp)) {
                        Text(stringResource(R.string.action_login), color = colorResource(R.color.met_royal), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = colorResource(R.color.met_royal), modifier = Modifier.padding(start = 4.dp).size(17.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleSelector(role: Int, onRoleSelected: (Int) -> Unit) {
    val roles = listOf(
        Triple(R.string.role_student, Icons.Default.School, "student"),
        Triple(R.string.role_instructor, Icons.Default.School, "instructor"),
        Triple(R.string.role_doctor, Icons.Default.PersonAdd, "doctor"),
        Triple(R.string.role_admin, Icons.Default.Settings, "admin"),
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        roles.forEach { (label, icon, _) ->
            val selected = role == label
            Column(
                Modifier.weight(1f).height(64.dp).shadow(if (selected) 3.dp else 1.dp, RoundedCornerShape(16.dp))
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (selected) Brush.verticalGradient(listOf(colorResource(R.color.met_royal), colorResource(R.color.met_navy))) else Brush.verticalGradient(listOf(Color.White, Color.White)))
                    .border(1.dp, if (selected) Color.Transparent else colorResource(R.color.met_field_stroke), RoundedCornerShape(16.dp))
                    .clickable { onRoleSelected(label) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(icon, null, tint = if (selected) Color.White else colorResource(R.color.met_navy), modifier = Modifier.size(22.dp))
                Text(
                    stringResource(label),
                    color = if (selected) Color.White else colorResource(R.color.met_navy),
                    fontSize = 13.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 3.dp),
                )
            }
        }
    }
}

@Composable
private fun AuthInput(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    icon: Int,
    error: Boolean,
    modifier: Modifier = Modifier,
    secret: Boolean = false,
    visible: Boolean = false,
    onToggleVisibility: (() -> Unit)? = null,
    errorText: Int? = null,
) {
    val navy = colorResource(R.color.met_navy)
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val shape = RoundedCornerShape(40.dp)
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().height(58.dp).clip(shape)
                .background(colorResource(R.color.met_field_fill))
                .border(if (isFocused || error) 1.5.dp else 1.dp, if (error) colorResource(R.color.met_error) else if (isFocused) colorResource(R.color.met_royal) else colorResource(R.color.met_field_stroke), shape)
                .padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(painterResource(icon), null, Modifier.size(22.dp), colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(navy))
            Spacer(Modifier.width(15.dp))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                interactionSource = interactionSource,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = colorResource(R.color.met_text_dark), fontSize = 14.sp),
                cursorBrush = SolidColor(colorResource(R.color.met_orange)),
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = if (secret) androidx.compose.ui.text.input.KeyboardType.Password else androidx.compose.ui.text.input.KeyboardType.Text),
                visualTransformation = if (secret && !visible) PasswordVisualTransformation() else VisualTransformation.None,
                decorationBox = { innerTextField ->
                    Box {
                        if (value.isEmpty()) Text(hint, color = colorResource(R.color.met_text_gray), fontSize = 14.sp)
                        innerTextField()
                    }
                },
            )
            if (secret && onToggleVisibility != null) {
                Icon(
                    if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (visible) "Hide password" else "Show password",
                    tint = navy,
                    modifier = Modifier.size(24.dp).clickable(onClick = onToggleVisibility),
                )
            }
        }
        if (error) {
            Text(
                text = stringResource(errorText ?: if (secret) R.string.error_password_short else if (hint == stringResource(R.string.hint_email)) R.string.error_email else R.string.error_required),
                color = colorResource(R.color.met_error), fontSize = 11.sp, modifier = Modifier.padding(start = 16.dp, top = 3.dp),
            )
        }
    }
}

@Composable
private fun AuthPrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(62.dp).shadow(5.dp, CircleShape),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = colorResource(R.color.met_navy)),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
    ) {
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(colorResource(R.color.met_navy), colorResource(R.color.met_royal)))), contentAlignment = Alignment.Center) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White, modifier = Modifier.padding(start = 9.dp).size(20.dp))
            }
        }
    }
}

@Composable
private fun SocialDivider(text: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.weight(1f).height(1.dp).background(colorResource(R.color.met_divider)))
        Text(text, color = colorResource(R.color.met_text_gray), fontSize = 12.sp)
        Box(Modifier.weight(1f).height(1.dp).background(colorResource(R.color.met_divider)))
    }
}

@Composable
private fun SocialButtons(onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        SocialButton(R.drawable.ic_google, stringResource(R.string.google), onClick, Modifier.weight(1f))
        SocialButton(R.drawable.ic_microsoft, stringResource(R.string.microsoft), onClick, Modifier.weight(1f))
    }
}

@Composable
private fun SocialButton(icon: Int, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(39.dp).clickable(onClick = onClick),
        shape = CircleShape,
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, colorResource(R.color.met_field_stroke)),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            Image(painterResource(icon), null, Modifier.size(19.dp))
            Text(label, color = colorResource(R.color.met_text_dark), fontSize = 14.sp, modifier = Modifier.padding(start = 8.dp))
        }
    }
}
