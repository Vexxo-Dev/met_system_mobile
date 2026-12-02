package com.met.mainsystem.ui.activeexam

import android.os.Bundle
import android.os.CountDownTimer
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.snackbar.Snackbar
import com.met.mainsystem.R
import com.met.mainsystem.databinding.ActivityActiveExamBinding

class ActiveExamActivity : AppCompatActivity() {

    private lateinit var binding: ActivityActiveExamBinding
    private var currentQuestion = QUESTION_WITH_CONTENT
    private var remainingMillis = DEFAULT_REMAINING_MILLIS
    private var countdown: CountDownTimer? = null
    private val selectedAnswers = mutableMapOf<Int, String>()
    private val answeredQuestions = mutableSetOf<Int>()
    private val flaggedQuestions = mutableSetOf(15)

    private val options by lazy {
        listOf(
            ExamOption("A", R.string.active_exam_option_a, R.string.active_exam_option_a_ar),
            ExamOption("B", R.string.active_exam_option_b, R.string.active_exam_option_b_ar),
            ExamOption("C", R.string.active_exam_option_c, R.string.active_exam_option_c_ar),
            ExamOption("D", R.string.active_exam_option_d, R.string.active_exam_option_d_ar),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityActiveExamBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentQuestion = savedInstanceState?.getInt(KEY_QUESTION, QUESTION_WITH_CONTENT) ?: QUESTION_WITH_CONTENT
        remainingMillis = savedInstanceState?.getLong(KEY_REMAINING, DEFAULT_REMAINING_MILLIS) ?: DEFAULT_REMAINING_MILLIS
        savedInstanceState?.getIntArray(KEY_ANSWERED)?.let { answeredQuestions.addAll(it.toList()) } ?: answeredQuestions.addAll(1..14)
        savedInstanceState?.getIntArray(KEY_FLAGGED)?.let { flaggedQuestions.clear(); flaggedQuestions.addAll(it.toList()) }
        if (savedInstanceState == null) {
            selectedAnswers[QUESTION_WITH_CONTENT] = "B"
        } else if (savedInstanceState.containsKey(KEY_SELECTED_ANSWER)) {
            savedInstanceState.getString(KEY_SELECTED_ANSWER)?.takeIf(String::isNotEmpty)?.let { selectedAnswers[QUESTION_WITH_CONTENT] = it }
        }

        renderQuestionNavigator()
        renderQuestion()
        bindActions()
        updateProgress()
        startTimer()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_QUESTION, currentQuestion)
        outState.putLong(KEY_REMAINING, remainingMillis)
        outState.putIntArray(KEY_ANSWERED, answeredQuestions.toIntArray())
        outState.putIntArray(KEY_FLAGGED, flaggedQuestions.toIntArray())
        outState.putString(KEY_SELECTED_ANSWER, selectedAnswers[QUESTION_WITH_CONTENT].orEmpty())
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        countdown?.cancel()
        super.onDestroy()
    }

    private fun startTimer() {
        countdown?.cancel()
        countdown = object : CountDownTimer(remainingMillis, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                remainingMillis = millisUntilFinished
                val totalSeconds = millisUntilFinished / 1000
                binding.timeRemaining.text = getString(R.string.active_exam_time_format, totalSeconds / 60, totalSeconds % 60)
            }

            override fun onFinish() {
                remainingMillis = 0
                binding.timeRemaining.text = getString(R.string.active_exam_time_format, 0, 0)
                showSubmitDialog()
            }
        }.start()
    }

    private fun renderQuestionNavigator() {
        binding.questionNavigator.removeAllViews()
        (1..TOTAL_QUESTIONS).forEach { number ->
            val isCurrent = number == currentQuestion
            val isFlagged = number in flaggedQuestions
            val button = MaterialButton(this).apply {
                text = when {
                    isFlagged -> "⚑"
                    number in answeredQuestions -> "✓"
                    else -> number.toString()
                }
                isAllCaps = false
                textSize = 12f
                cornerRadius = dp(24)
                insetTop = 0
                insetBottom = 0
                minWidth = dp(42)
                minimumWidth = dp(42)
                minHeight = dp(42)
                minimumHeight = dp(42)
                setPadding(0, 0, 0, 0)
                backgroundTintList = ContextCompat.getColorStateList(
                    this@ActiveExamActivity,
                    when {
                        isCurrent -> R.color.academic_navy
                        isFlagged -> R.color.academic_amber
                        number in answeredQuestions -> R.color.academic_blue
                        else -> R.color.white
                    },
                )
                setTextColor(ContextCompat.getColor(this@ActiveExamActivity, if (isCurrent || number in answeredQuestions) R.color.white else R.color.academic_navy))
                setOnClickListener { currentQuestion = number; renderQuestionNavigator(); renderQuestion() }
            }
            binding.questionNavigator.addView(button, LinearLayout.LayoutParams(dp(42), dp(42)).apply { marginEnd = dp(7) })
        }
    }

    private fun renderQuestion() {
        val hasLocalQuestion = currentQuestion == QUESTION_WITH_CONTENT
        binding.questionTitle.visibility = View.VISIBLE
        binding.questionArabic.visibility = if (hasLocalQuestion) View.VISIBLE else View.GONE
        binding.memoryDiagram.visibility = if (hasLocalQuestion) View.VISIBLE else View.GONE
        binding.questionTitle.setText(if (hasLocalQuestion) R.string.active_exam_question else R.string.active_exam_other_question)
        binding.questionArabic.setText(R.string.active_exam_question_ar)
        binding.answerOptions.visibility = if (hasLocalQuestion) View.VISIBLE else View.GONE
        binding.buttonMarkReview.setText(if (currentQuestion in flaggedQuestions) R.string.active_exam_unmark_review else R.string.active_exam_mark_review)
        if (hasLocalQuestion) renderOptions() else binding.answerOptions.removeAllViews()
        updateProgress()
    }

    private fun renderOptions() {
        binding.answerOptions.removeAllViews()
        val selectedKey = selectedAnswers[currentQuestion]
        options.forEach { option ->
            val card = LayoutInflater.from(this).inflate(R.layout.item_active_exam_answer, binding.answerOptions, false) as MaterialCardView
            val selected = option.key == selectedKey
            card.findViewById<TextView>(R.id.answerLetter).apply {
                text = option.key
                setBackgroundResource(if (selected) R.drawable.bg_dashboard_primary else R.drawable.bg_dashboard_muted)
                setTextColor(ContextCompat.getColor(this@ActiveExamActivity, if (selected) R.color.white else R.color.academic_navy))
            }
            card.findViewById<TextView>(R.id.answerTitle).setText(option.titleId)
            card.findViewById<TextView>(R.id.answerArabic).setText(option.arabicId)
            card.findViewById<View>(R.id.answerCheck).visibility = if (selected) View.VISIBLE else View.GONE
            if (selected) card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.academic_blue_light))
            card.setOnClickListener {
                selectedAnswers[currentQuestion] = option.key
                answeredQuestions.add(currentQuestion)
                renderOptions()
                renderQuestionNavigator()
                updateProgress()
            }
            binding.answerOptions.addView(card)
        }
    }

    private fun bindActions() {
        binding.buttonMarkReview.setOnClickListener {
            if (!flaggedQuestions.add(currentQuestion)) flaggedQuestions.remove(currentQuestion)
            renderQuestionNavigator()
            renderQuestion()
        }
        binding.buttonClearSelection.setOnClickListener {
            selectedAnswers.remove(currentQuestion)
            answeredQuestions.remove(currentQuestion)
            renderQuestionNavigator()
            renderQuestion()
        }
        binding.buttonScratchpad.setOnClickListener { showScratchpad() }
        binding.buttonPrevious.setOnClickListener { moveToQuestion((currentQuestion - 1).coerceAtLeast(1)) }
        binding.buttonNext.setOnClickListener { moveToQuestion((currentQuestion + 1).coerceAtMost(TOTAL_QUESTIONS)) }
        binding.buttonSubmitExam.setOnClickListener { showSubmitDialog() }
    }

    private fun moveToQuestion(number: Int) {
        currentQuestion = number
        renderQuestionNavigator()
        renderQuestion()
        binding.questionScroll.smoothScrollTo(0, 0)
    }

    private fun updateProgress() {
        binding.questionProgressText.text = getString(R.string.active_exam_question_position, currentQuestion)
        binding.examProgressBar.progress = answeredQuestions.size
        binding.violationCount.text = getString(R.string.active_exam_flags, 0)
        binding.summaryText.text = getString(R.string.active_exam_summary, answeredQuestions.size, flaggedQuestions.size, TOTAL_QUESTIONS - answeredQuestions.size)
    }

    private fun showScratchpad() {
        val input = EditText(this).apply {
            hint = getString(R.string.active_exam_scratchpad_hint)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            minLines = 4
            setPadding(dp(18), dp(14), dp(18), dp(14))
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.active_exam_scratchpad_title)
            .setView(input)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun showSubmitDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.active_exam_submit_title)
            .setMessage(getString(R.string.active_exam_submit_body, answeredQuestions.size, flaggedQuestions.size))
            .setNegativeButton(R.string.active_exam_cancel, null)
            .setPositiveButton(R.string.active_exam_confirm_submit) { _, _ ->
                countdown?.cancel()
                binding.buttonSubmitExam.isEnabled = false
                showMessage(R.string.active_exam_submitted)
            }
            .show()
    }

    private fun showMessage(messageId: Int) {
        Snackbar.make(binding.root, messageId, Snackbar.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private data class ExamOption(val key: String, val titleId: Int, val arabicId: Int)

    private companion object {
        const val KEY_QUESTION = "exam_question"
        const val KEY_REMAINING = "exam_remaining"
        const val KEY_ANSWERED = "exam_answered"
        const val KEY_FLAGGED = "exam_flagged"
        const val KEY_SELECTED_ANSWER = "exam_selected_answer"
        const val TOTAL_QUESTIONS = 25
        const val QUESTION_WITH_CONTENT = 14
        const val DEFAULT_REMAINING_MILLIS = 28 * 60 * 1000L + 42_000L
    }
}
