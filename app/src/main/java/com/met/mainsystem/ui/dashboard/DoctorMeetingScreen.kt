package com.met.mainsystem.ui.dashboard

import android.app.Activity
import android.media.projection.MediaProjectionManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.met.mainsystem.R
import com.met.mainsystem.ui.livelecture.MeetingScreenShareService

private val meetingStudents = listOf(
    R.string.instructor_student_10,
    R.string.instructor_student_11,
    R.string.instructor_student_12,
)

private val meetingQuestions = listOf(
    R.string.live_lecture_poll_question to R.string.meeting_dijkstra_choices,
    R.string.meeting_bfs_question to R.string.meeting_bfs_choices,
    R.string.meeting_heap_question to R.string.meeting_heap_choices,
)

@Composable
internal fun DoctorMeetingScreen(onShowMessage: (String) -> Unit, onLeave: () -> Unit) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val titleDefault = stringResource(R.string.live_lecture_course)
    var title by rememberSaveable { mutableStateOf(titleDefault) }
    var started by rememberSaveable { mutableStateOf(false) }
    var muteOnEntry by rememberSaveable { mutableStateOf(true) }
    var selectedQuestion by rememberSaveable { mutableIntStateOf(-1) }
    var showQuestionBank by rememberSaveable { mutableStateOf(false) }
    var muted by rememberSaveable { mutableStateOf(BooleanArray(meetingStudents.size)) }
    var banned by rememberSaveable { mutableStateOf(BooleanArray(meetingStudents.size)) }
    var pendingBan by rememberSaveable { mutableIntStateOf(-1) }
    val screenShare by MeetingScreenShareService.state.collectAsState()
    val shareCancelled = stringResource(R.string.meeting_share_cancelled)
    val shareFailed = stringResource(R.string.meeting_share_failed)
    val shareConsent = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val data = result.data
        if (result.resultCode == Activity.RESULT_OK && data != null) {
            MeetingScreenShareService.start(appContext, data)
        } else {
            onShowMessage(shareCancelled)
        }
    }
    DisposableEffect(appContext) {
        onDispose { MeetingScreenShareService.stop(appContext) }
    }

    if (!started) {
        BackHandler(onBack = onLeave)
        PortalPage(R.string.meeting_create, R.string.doctor_profile_name, Icons.Default.LiveTv) {
            Text(stringResource(R.string.meeting_local), modifier = Modifier.padding(bottom = 12.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it.take(100) },
                label = { Text(stringResource(R.string.meeting_title)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.meeting_mute_on_entry), Modifier.weight(1f))
                Switch(checked = muteOnEntry, onCheckedChange = { muteOnEntry = it })
            }
            Button(onClick = {
                muted = BooleanArray(meetingStudents.size) { muteOnEntry }
                started = true
            }, enabled = title.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.meeting_start))
            }
            TextButton(onClick = onLeave) { Text(stringResource(R.string.staff_back)) }
        }
        return
    }

    LiveLectureScreen(
        isDoctor = true,
        onShowMessage = onShowMessage,
        onLeave = onLeave,
        hostPanel = {
            Text(title.trim(), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(
                stringResource(R.string.meeting_host, stringResource(R.string.doctor_profile_name)),
                color = colorResource(R.color.academic_blue_light),
            )
            Text(
                stringResource(R.string.meeting_participant_count, banned.count { !it }),
                color = Color.White,
            )
            Button(onClick = {
                if (screenShare.active) {
                    MeetingScreenShareService.stop(appContext)
                } else {
                    val manager = context.getSystemService(MediaProjectionManager::class.java)
                    if (manager != null) shareConsent.launch(manager.createScreenCaptureIntent())
                    else onShowMessage(shareFailed)
                }
            }) {
                Text(stringResource(if (screenShare.active) R.string.meeting_share_stop else R.string.meeting_share_start))
            }
            if (screenShare.failed) Text(shareFailed, color = Color.White)
        },
        sharePreview = if (screenShare.active) {
            {
                val frame = screenShare.frame
                if (frame == null) {
                    Text(stringResource(R.string.meeting_share_waiting), color = Color.White)
                } else {
                    Image(
                        bitmap = frame.asImageBitmap(),
                        contentDescription = stringResource(R.string.meeting_share_local),
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        } else null,
        questionPanel = {
            Surface(color = colorResource(R.color.academic_blue_light), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Column(Modifier.padding(12.dp)) {
                    val question = meetingQuestions.getOrNull(selectedQuestion)
                    if (question != null) {
                        Text(stringResource(question.first), fontWeight = FontWeight.SemiBold)
                        Text(stringResource(question.second), modifier = Modifier.padding(top = 6.dp))
                    }
                    Row {
                        TextButton(onClick = { showQuestionBank = true }) { Text(stringResource(R.string.meeting_question_bank)) }
                        if (question != null) TextButton(onClick = { selectedQuestion = -1 }) {
                            Text(stringResource(R.string.meeting_hide_question))
                        }
                    }
                }
            }
        },
        participantsPanel = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.meeting_participants_demo))
                meetingStudents.forEachIndexed { index, name ->
                    HorizontalDivider()
                    Text(stringResource(name), fontWeight = FontWeight.SemiBold)
                    Row {
                        if (banned[index]) {
                            TextButton(onClick = {
                                banned = banned.copyOf().also { it[index] = false }
                                muted = muted.copyOf().also { it[index] = muteOnEntry }
                            }) { Text(stringResource(R.string.meeting_unban)) }
                        } else {
                            TextButton(onClick = { muted = muted.copyOf().also { it[index] = !it[index] } }) {
                                Text(stringResource(if (muted[index]) R.string.meeting_unmute else R.string.meeting_mute))
                            }
                            TextButton(onClick = { pendingBan = index }) { Text(stringResource(R.string.meeting_ban)) }
                        }
                    }
                    val status = when {
                        banned[index] -> R.string.meeting_status_banned
                        muted[index] -> R.string.meeting_status_muted
                        else -> R.string.meeting_status_allowed
                    }
                    Text(stringResource(status), color = colorResource(R.color.academic_muted))
                }
            }
        },
    )
    if (showQuestionBank) {
        AlertDialog(
            onDismissRequest = { showQuestionBank = false },
            title = { Text(stringResource(R.string.meeting_question_bank)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    meetingQuestions.forEachIndexed { index, (question, _) ->
                        TextButton(onClick = {
                            selectedQuestion = index
                            showQuestionBank = false
                        }) { Text(stringResource(question)) }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQuestionBank = false }) { Text(stringResource(android.R.string.cancel)) }
            },
        )
    }
    if (pendingBan >= 0) {
        AlertDialog(
            onDismissRequest = { pendingBan = -1 },
            title = { Text(stringResource(R.string.meeting_ban_confirm, stringResource(meetingStudents[pendingBan]))) },
            confirmButton = {
                TextButton(onClick = {
                    banned = banned.copyOf().also { it[pendingBan] = true }
                    pendingBan = -1
                }) { Text(stringResource(R.string.meeting_ban)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingBan = -1 }) { Text(stringResource(android.R.string.cancel)) }
            },
        )
    }
}
