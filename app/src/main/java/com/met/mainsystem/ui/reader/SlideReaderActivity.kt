package com.met.mainsystem.ui.reader

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.snackbar.Snackbar
import com.met.mainsystem.R
import com.met.mainsystem.databinding.ActivitySlideReaderBinding

class SlideReaderActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySlideReaderBinding
    private var currentPage = START_PAGE
    private var zoom = 100
    private var nightMode = false
    private var bookmarked = false
    private var audioPlaying = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySlideReaderBinding.inflate(layoutInflater)
        setContentView(binding.root)

        currentPage = savedInstanceState?.getInt(KEY_PAGE, START_PAGE) ?: START_PAGE
        zoom = savedInstanceState?.getInt(KEY_ZOOM, 100) ?: 100
        nightMode = savedInstanceState?.getBoolean(KEY_NIGHT, false) ?: false
        bookmarked = savedInstanceState?.getBoolean(KEY_BOOKMARK, false) ?: false
        renderPageControls()
        renderThumbnails()
        updateNightMode()
        bindActions()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt(KEY_PAGE, currentPage)
        outState.putInt(KEY_ZOOM, zoom)
        outState.putBoolean(KEY_NIGHT, nightMode)
        outState.putBoolean(KEY_BOOKMARK, bookmarked)
        super.onSaveInstanceState(outState)
    }

    private fun renderPageControls() {
        binding.pageProgressText.text = getString(R.string.reader_page_progress, currentPage, currentPage * 100 / TOTAL_PAGES)
        binding.pageProgress.progress = currentPage
        binding.slideNumber.text = getString(R.string.reader_slide, currentPage)
        binding.buttonZoom.text = "$zoom%"
        binding.pageSeekBar.progress = currentPage - 1
    }

    private fun renderThumbnails() {
        binding.pageThumbnails.removeAllViews()
        (currentPage - 2..currentPage + 2).filter { it in 1..TOTAL_PAGES }.forEach { page ->
            val thumbnail = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = android.view.Gravity.CENTER
                setPadding(dp(7), dp(2), dp(7), dp(2))
                setBackgroundResource(if (page == currentPage) R.drawable.bg_dashboard_icon_blue else R.drawable.bg_dashboard_muted)
                setOnClickListener { setPage(page) }
            }
            val preview = TextView(this).apply {
                text = if (page == currentPage) "▤" else "────\n───"
                gravity = android.view.Gravity.CENTER
                setTextColor(ContextCompat.getColor(this@SlideReaderActivity, if (page == currentPage) R.color.academic_blue else R.color.academic_muted))
                textSize = 11f
            }
            val pageLabel = TextView(this).apply {
                text = getString(R.string.reader_page_label, page)
                setTextColor(ContextCompat.getColor(this@SlideReaderActivity, if (page == currentPage) R.color.academic_blue else R.color.academic_muted))
                textSize = 10f
            }
            thumbnail.addView(preview)
            thumbnail.addView(pageLabel)
            binding.pageThumbnails.addView(thumbnail, LinearLayout.LayoutParams(dp(68), dp(42)).apply { marginEnd = dp(7) })
        }
    }

    private fun setPage(page: Int) {
        currentPage = page.coerceIn(1, TOTAL_PAGES)
        renderPageControls()
        renderThumbnails()
    }

    private fun bindActions() {
        binding.buttonBack.setOnClickListener { finish() }
        binding.buttonZoom.setOnClickListener {
            zoom = when (zoom) { 75 -> 100; 100 -> 125; 125 -> 150; else -> 75 }
            binding.buttonZoom.text = "$zoom%"
        }
        binding.buttonBookmark.setOnClickListener {
            bookmarked = !bookmarked
            binding.buttonBookmark.setColorFilter(ContextCompat.getColor(this, if (bookmarked) R.color.academic_amber else R.color.academic_blue_light))
        }
        binding.buttonNightMode.setOnClickListener { nightMode = !nightMode; updateNightMode() }
        binding.buttonMore.setOnClickListener { showMessage(R.string.reader_action_soon) }
        binding.buttonAudio.setOnClickListener {
            audioPlaying = !audioPlaying
            binding.buttonAudio.text = if (audioPlaying) "Ⅱ" else "▶"
            binding.buttonAudio.contentDescription = getString(if (audioPlaying) R.string.reader_audio_pause else R.string.reader_audio_play)
        }
        binding.buttonCloseAudio.setOnClickListener { binding.audioNoteCard.visibility = View.GONE }
        binding.buttonPersonalNotes.setOnClickListener { showMessage(R.string.reader_personal_notes) }
        binding.buttonSearchSlides.setOnClickListener { showSearchDialog() }
        binding.buttonExportPdf.setOnClickListener { showMessage(R.string.reader_action_soon) }
        binding.toolPan.setOnClickListener { showMessage(R.string.reader_tool_pan) }
        binding.toolPen.setOnClickListener { showMessage(R.string.reader_tool_pen) }
        binding.toolHighlight.setOnClickListener { showMessage(R.string.reader_tool_highlight) }
        binding.toolNote.setOnClickListener { showAddNoteDialog() }
        binding.toolText.setOnClickListener { showMessage(R.string.reader_tool_text) }
        binding.toolErase.setOnClickListener { showMessage(R.string.reader_tool_erase) }
        binding.buttonPreviousPage.setOnClickListener { setPage(currentPage - 1) }
        binding.buttonNextPage.setOnClickListener { setPage(currentPage + 1) }
        binding.pageSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) setPage(progress + 1)
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
        })
    }

    private fun updateNightMode() {
        binding.slideCard.setCardBackgroundColor(ContextCompat.getColor(this, if (nightMode) R.color.academic_navy else R.color.white))
        binding.readerScroll.setBackgroundColor(ContextCompat.getColor(this, if (nightMode) R.color.academic_navy else R.color.academic_canvas))
        binding.buttonNightMode.setColorFilter(ContextCompat.getColor(this, if (nightMode) R.color.academic_amber else R.color.white))
        binding.slideCard.findViewById<TextView>(R.id.slideNumber).setTextColor(ContextCompat.getColor(this, if (nightMode) R.color.academic_blue_light else R.color.academic_blue))
    }

    private fun showSearchDialog() {
        val search = EditText(this).apply {
            hint = getString(R.string.library_search_hint)
            inputType = InputType.TYPE_CLASS_TEXT
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.reader_search_slides)
            .setView(search)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(R.string.reader_search_action) { _, _ -> showMessage(R.string.reader_action_soon) }
            .show()
    }

    private fun showAddNoteDialog() {
        val note = EditText(this).apply {
            hint = getString(R.string.reader_add_note_hint)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            minLines = 4
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.reader_add_note_title)
            .setView(note)
            .setNegativeButton(android.R.string.cancel, null)
            .setPositiveButton(android.R.string.ok) { _, _ -> showMessage(R.string.reader_note_saved) }
            .show()
    }

    private fun showMessage(messageId: Int) {
        Snackbar.make(binding.root, messageId, Snackbar.LENGTH_SHORT).show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private companion object {
        const val KEY_PAGE = "reader_page"
        const val KEY_ZOOM = "reader_zoom"
        const val KEY_NIGHT = "reader_night"
        const val KEY_BOOKMARK = "reader_bookmark"
        const val START_PAGE = 18
        const val TOTAL_PAGES = 42
    }
}
