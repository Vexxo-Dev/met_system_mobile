package com.met.mainsystem.ui.livelecture

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.inputmethod.EditorInfo
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.met.mainsystem.R
import com.met.mainsystem.databinding.ActivityLiveLectureBinding
import com.met.mainsystem.ui.common.applyEdgeToEdge

class LiveLectureActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLiveLectureBinding
    private var elapsedSeconds = 42 * 60 + 18
    private var muted = true
    private var cameraOn = false
    private var handRaised = true
    private var speakerOn = true
    private var selectedPollAnswer = 1

    private val clockHandler = Handler(Looper.getMainLooper())
    private val clockTick = object : Runnable {
        override fun run() {
            elapsedSeconds += 1
            binding.liveStatus.text = getString(R.string.live_lecture_live_time).substringBeforeLast(" ") + " " +
                String.format(java.util.Locale.getDefault(), "%02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60)
            clockHandler.postDelayed(this, CLOCK_INTERVAL_MS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLiveLectureBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyEdgeToEdge(binding.root, binding.roomHeader, lightStatusBar = false)

        savedInstanceState?.let { state ->
            elapsedSeconds = state.getInt(KEY_ELAPSED, elapsedSeconds)
            muted = state.getBoolean(KEY_MUTED, true)
            cameraOn = state.getBoolean(KEY_CAMERA, false)
            handRaised = state.getBoolean(KEY_HAND, true)
            speakerOn = state.getBoolean(KEY_SPEAKER, true)
            selectedPollAnswer = state.getInt(KEY_POLL, 1)
        }
        renderControls()
        bindActions()
    }

    override fun onResume() {
        super.onResume()
        clockHandler.removeCallbacks(clockTick)
        clockHandler.postDelayed(clockTick, CLOCK_INTERVAL_MS)
    }

    override fun onPause() {
        clockHandler.removeCallbacks(clockTick)
        super.onPause()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_ELAPSED, elapsedSeconds)
        outState.putBoolean(KEY_MUTED, muted)
        outState.putBoolean(KEY_CAMERA, cameraOn)
        outState.putBoolean(KEY_HAND, handRaised)
        outState.putBoolean(KEY_SPEAKER, speakerOn)
        outState.putInt(KEY_POLL, selectedPollAnswer)
        super.onSaveInstanceState(outState)
    }

    private fun bindActions() {
        binding.buttonLeave.setOnClickListener { confirmLeave() }
        binding.buttonMic.setOnClickListener {
            muted = !muted
            renderControls()
        }
        binding.buttonCamera.setOnClickListener {
            cameraOn = !cameraOn
            renderControls()
            showMessage(if (cameraOn) R.string.live_lecture_video_on else R.string.live_lecture_video_off)
        }
        binding.buttonRaiseHand.setOnClickListener {
            handRaised = !handRaised
            renderControls()
        }
        binding.buttonBoard.setOnClickListener { showMessage(R.string.live_lecture_board_open) }
        binding.buttonSpeaker.setOnClickListener {
            speakerOn = !speakerOn
            renderControls()
        }
        binding.pollAnswerA.setOnClickListener { selectPoll(0) }
        binding.pollAnswerB.setOnClickListener { selectPoll(1) }
        binding.pollAnswerC.setOnClickListener { selectPoll(2) }
        binding.tabChat.setOnClickListener { showLectureTab(0) }
        binding.tabQuestions.setOnClickListener { showLectureTab(1) }
        binding.tabParticipants.setOnClickListener { showLectureTab(2) }
        listOf(
            binding.reactionThumb to "👍",
            binding.reactionClap to "👏",
            binding.reactionHeart to "❤️",
            binding.reactionIdea to "💡",
            binding.reactionHand to "🙋",
        ).forEach { (view, reaction) ->
            view.setOnClickListener {
                Snackbar.make(binding.root, getString(R.string.live_lecture_reaction_sent, reaction), Snackbar.LENGTH_SHORT).show()
            }
        }
        binding.buttonSend.setOnClickListener { sendMessage() }
        binding.editMessage.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage()
                true
            } else false
        }
    }

    private fun renderControls() {
        binding.micLabel.setText(if (muted) R.string.live_lecture_muted else R.string.live_lecture_unmute)
        binding.micIcon.text = if (muted) "Mic ×" else "Mic ✓"
        binding.micIcon.setTextColor(ContextCompat.getColor(this, if (muted) R.color.met_error else R.color.academic_success))
        binding.micIcon.setBackgroundResource(if (muted) R.drawable.bg_dashboard_icon_amber else R.drawable.bg_dashboard_icon_green)
        binding.cameraLabel.setText(if (cameraOn) R.string.live_lecture_video_on else R.string.live_lecture_video_off)
        binding.cameraIcon.text = if (cameraOn) "Video ✓" else "Video ×"
        binding.handLabel.setText(if (handRaised) R.string.live_lecture_hand_raised else R.string.live_lecture_raise_hand)
        binding.handIcon.setBackgroundResource(if (handRaised) R.drawable.bg_dashboard_icon_amber else R.drawable.bg_dashboard_muted)
        binding.speakerLabel.setText(if (speakerOn) R.string.live_lecture_speaker_on else R.string.live_lecture_speaker_off)
        binding.speakerIcon.text = if (speakerOn) "◖))" else "◖×"
        val answers = listOf(binding.pollAnswerA, binding.pollAnswerB, binding.pollAnswerC)
        answers.forEachIndexed { index, button ->
            button.backgroundTintList = ContextCompat.getColorStateList(
                this,
                if (index == selectedPollAnswer) R.color.academic_blue_light else R.color.white,
            )
        }
    }

    private fun selectPoll(answer: Int) {
        selectedPollAnswer = answer
        renderControls()
        showMessage(R.string.live_lecture_poll_answered)
    }

    private fun showLectureTab(tab: Int) {
        val selected = listOf(binding.tabChat, binding.tabQuestions, binding.tabParticipants)
        val labels = listOf(R.string.live_lecture_tab_chat, R.string.live_lecture_tab_questions, R.string.live_lecture_tab_people)
        selected.forEachIndexed { index, button ->
            button.text = getString(labels[index])
            button.backgroundTintList = ContextCompat.getColorStateList(
                this,
                if (index == tab) R.color.academic_blue else R.color.academic_canvas,
            )
            button.setTextColor(ContextCompat.getColor(this, if (index == tab) R.color.white else R.color.academic_navy))
        }
        when (tab) {
            1 -> showMessage(R.string.live_lecture_question_tab)
            2 -> showMessage(R.string.live_lecture_people_tab)
        }
    }

    private fun sendMessage() {
        val message = binding.editMessage.text?.toString()?.trim().orEmpty()
        if (message.isEmpty()) {
            showMessage(R.string.live_lecture_empty_message)
            return
        }
        val bubble = TextView(this).apply {
            text = getString(R.string.live_lecture_sent_message, message)
            setTextColor(ContextCompat.getColor(this@LiveLectureActivity, R.color.academic_navy))
            textSize = 14f
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundResource(R.drawable.bg_dashboard_muted)
        }
        binding.messageList.addView(bubble, binding.messageList.childCount.coerceAtMost(8))
        binding.editMessage.text?.clear()
        binding.roomScroll.post { binding.roomScroll.smoothScrollTo(0, binding.editMessage.bottom) }
        showMessage(R.string.live_lecture_message_sent)
    }

    private fun confirmLeave() {
        AlertDialog.Builder(this)
            .setTitle(R.string.live_lecture_leave_title)
            .setMessage(R.string.live_lecture_leave_body)
            .setNegativeButton(R.string.live_lecture_stay, null)
            .setPositiveButton(R.string.live_lecture_leave) { _, _ ->
                setResult(RESULT_OK)
                finish()
            }
            .show()
    }

    private fun showMessage(messageId: Int) {
        Snackbar.make(binding.root, messageId, Snackbar.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private companion object {
        const val CLOCK_INTERVAL_MS = 1_000L
        const val KEY_ELAPSED = "live_elapsed"
        const val KEY_MUTED = "live_muted"
        const val KEY_CAMERA = "live_camera"
        const val KEY_HAND = "live_hand"
        const val KEY_SPEAKER = "live_speaker"
        const val KEY_POLL = "live_poll"
    }
}
