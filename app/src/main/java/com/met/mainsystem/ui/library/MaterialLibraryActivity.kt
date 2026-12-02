package com.met.mainsystem.ui.library

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.snackbar.Snackbar
import com.met.mainsystem.R
import com.met.mainsystem.databinding.ActivityMaterialLibraryBinding
import com.met.mainsystem.databinding.ItemLibraryBookBinding
import com.met.mainsystem.ui.common.applyEdgeToEdge
import com.met.mainsystem.ui.common.PortalBottomNavigation
import com.met.mainsystem.ui.dashboard.DashboardActivity
import com.met.mainsystem.ui.reader.SlideReaderActivity
import com.met.mainsystem.ui.grades.MidtermGradesActivity
import com.met.mainsystem.ui.schedule.WeeklyScheduleActivity
import com.met.mainsystem.ui.services.UniversityServicesActivity

class MaterialLibraryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMaterialLibraryBinding
    private var selectedSemester = SEMESTER_FALL
    private var selectedSubject = SUBJECT_ALL
    private var selectedType = MaterialType.ALL
    private var query = ""

    private val materials by lazy {
        listOf(
            LibraryMaterial("CS302", R.string.library_material_lecture, R.string.library_instructor_lecture, R.string.library_material_lecture_meta, R.string.library_downloaded, MaterialType.SLIDES, SEMESTER_FALL, true),
            LibraryMaterial("CS302", R.string.library_material_lab, R.string.library_instructor_lab, R.string.library_material_lab_meta, R.string.library_download, MaterialType.LAB, SEMESTER_FALL),
            LibraryMaterial("CS301", R.string.library_material_guide, R.string.library_instructor_guide, R.string.library_material_guide_meta, R.string.library_download, MaterialType.SLIDES, SEMESTER_FALL, badgeId = R.string.faculty_verified_badge, isVerified = true),
            LibraryMaterial("CS305", R.string.library_material_exam, R.string.library_instructor_exam, R.string.library_material_exam_meta, R.string.library_view_solutions, MaterialType.EXAM, SEMESTER_SPRING, true),
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMaterialLibraryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyEdgeToEdge(binding.root, binding.headerContent, lightStatusBar = true)

        selectedSemester = savedInstanceState?.getString(KEY_SEMESTER) ?: SEMESTER_FALL
        selectedSubject = savedInstanceState?.getString(KEY_SUBJECT) ?: SUBJECT_ALL
        selectedType = savedInstanceState?.getString(KEY_TYPE)?.let(MaterialType::valueOf) ?: MaterialType.ALL
        query = savedInstanceState?.getString(KEY_QUERY).orEmpty()
        binding.editLibrarySearch.setText(query)
        bindBooks()
        renderSemesterFilters()
        renderSubjectFilters()
        renderTypeFilters()
        renderMaterials()
        bindActions()
        PortalBottomNavigation.bind(this, binding.root, PortalBottomNavigation.Section.LIBRARY)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(KEY_SEMESTER, selectedSemester)
        outState.putString(KEY_SUBJECT, selectedSubject)
        outState.putString(KEY_TYPE, selectedType.name)
        outState.putString(KEY_QUERY, binding.editLibrarySearch.text?.toString().orEmpty())
        super.onSaveInstanceState(outState)
    }

    private fun bindBooks() {
        bindBook(binding.bookOs, R.string.library_cs302, R.string.library_book_os, R.string.library_book_os_meta, R.string.library_book_os_file)
        bindBook(binding.bookAlgorithms, R.string.library_cs301, R.string.library_book_algorithms, R.string.library_book_algorithms_meta, R.string.library_book_os_file)
    }

    private fun bindBook(binding: ItemLibraryBookBinding, courseId: Int, titleId: Int, metaId: Int, fileMetaId: Int) {
        binding.bookCourse.setText(courseId)
        binding.bookTitle.setText(titleId)
        binding.bookMeta.setText(metaId)
        binding.bookFileMeta.setText(fileMetaId)
        binding.buttonOpenBook.setOnClickListener { openSlideReader() }
    }

    private fun renderSemesterFilters() {
        binding.semesterFilters.removeAllViews()
        listOf(
            SEMESTER_FALL to R.string.library_semester_current,
            SEMESTER_ALL to R.string.library_semester_all,
            SEMESTER_SPRING to R.string.library_semester_spring,
        ).forEach { (semester, labelId) ->
            val active = semester == selectedSemester
            val button = createFilterButton(labelId, active) {
                selectedSemester = semester
                renderSemesterFilters()
                renderMaterials()
            }
            binding.semesterFilters.addView(button, LinearLayout.LayoutParams(-2, dp(42)).apply { marginEnd = dp(7) })
        }
    }

    private fun renderSubjectFilters() {
        binding.subjectFilters.removeAllViews()
        listOf(
            SUBJECT_ALL to R.string.library_all_subjects,
            "CS301" to R.string.library_cs301,
            "CS302" to R.string.library_cs302,
            "CS305" to R.string.library_cs305,
            "IT204" to R.string.library_it204,
            "HU102" to R.string.library_hu102,
        ).forEach { (subject, labelId) ->
            val active = subject == selectedSubject
            val button = createFilterButton(labelId, active) {
                selectedSubject = subject
                renderSubjectFilters()
                renderMaterials()
            }
            binding.subjectFilters.addView(button, LinearLayout.LayoutParams(-2, dp(40)).apply { marginEnd = dp(7) })
        }
    }

    private fun renderTypeFilters() {
        binding.materialTypeFilters.removeAllViews()
        MaterialType.values().forEach { type ->
            val button = createFilterButton(type.labelId, type == selectedType) {
                selectedType = type
                renderTypeFilters()
                renderMaterials()
            }
            binding.materialTypeFilters.addView(button, LinearLayout.LayoutParams(-2, dp(40)).apply { marginEnd = dp(7) })
        }
    }

    private fun createFilterButton(labelId: Int, active: Boolean, onClick: () -> Unit) = MaterialButton(this).apply {
        setText(labelId)
        isAllCaps = false
        textSize = 12f
        cornerRadius = dp(20)
        insetTop = 0
        insetBottom = 0
        minHeight = dp(40)
        minimumHeight = dp(40)
        setPadding(dp(13), 0, dp(13), 0)
        backgroundTintList = ContextCompat.getColorStateList(this@MaterialLibraryActivity, if (active) R.color.academic_navy else R.color.academic_tonal)
        setTextColor(ContextCompat.getColor(this@MaterialLibraryActivity, if (active) R.color.white else R.color.academic_navy))
        setOnClickListener { onClick() }
    }

    private fun renderMaterials() {
        binding.libraryMaterialList.removeAllViews()
        val normalizedQuery = query.trim().lowercase()
        val matching = materials.filter { item ->
            (selectedSemester == SEMESTER_ALL || item.semester == selectedSemester) &&
                (selectedSubject == SUBJECT_ALL || item.courseCode == selectedSubject) &&
                (selectedType == MaterialType.ALL || item.type == selectedType) &&
                (normalizedQuery.isEmpty() || (getString(item.titleId) + " " + getString(item.metaId) + " " + item.courseCode).lowercase().contains(normalizedQuery))
        }
        matching.forEach { item ->
            val card = LayoutInflater.from(this).inflate(R.layout.item_library_resource, binding.libraryMaterialList, false) as MaterialCardView
            card.findViewById<TextView>(R.id.resourceCourse).text = item.courseCode + " " + courseLabel(item.courseCode)
            card.findViewById<TextView>(R.id.resourceTitle).setText(item.titleId)
            card.findViewById<TextView>(R.id.resourceInstructor).setText(item.instructorId)
            card.findViewById<TextView>(R.id.resourceMeta).setText(item.metaId)
            card.findViewById<TextView>(R.id.resourceFootnote).apply {
                if (item.footnoteId == null) visibility = View.GONE else setText(item.footnoteId)
            }
            card.findViewById<TextView>(R.id.resourceBadge).apply {
                if (item.badgeId == null) visibility = View.GONE else setText(item.badgeId)
            }
            card.findViewById<View>(R.id.resourceAccent).setBackgroundColor(ContextCompat.getColor(this, if (item.isVerified) R.color.academic_amber else R.color.academic_blue))
            card.findViewById<MaterialButton>(R.id.buttonResourceAction).apply {
                setText(item.actionId)
                setOnClickListener {
                    if (item.downloaded && item.titleId == R.string.library_material_lecture) {
                        openSlideReader()
                    } else {
                        showMessage(if (item.downloaded) R.string.library_action_soon else R.string.library_download_complete)
                    }
                    if (!item.downloaded) setText(R.string.library_downloaded)
                }
            }
            card.findViewById<ImageButton>(R.id.buttonShareResource).setOnClickListener { showMessage(R.string.library_action_soon) }
            card.findViewById<ImageButton>(R.id.buttonSaveResource).setOnClickListener { showMessage(R.string.library_action_soon) }
            card.setOnClickListener { showMessage(R.string.library_action_soon) }
            binding.libraryMaterialList.addView(card)
        }
        binding.emptyLibraryState.visibility = if (matching.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun courseLabel(code: String): String = when (code) {
        "CS301" -> "Algorithms"
        "CS302" -> "OS"
        "CS305" -> "ML"
        "IT204" -> "Networks"
        else -> ""
    }

    private fun bindActions() {
        binding.editLibrarySearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                query = s?.toString().orEmpty()
                renderMaterials()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })
        binding.buttonNotifications.setOnClickListener { showMessage(R.string.schedule_notification_count) }
        binding.buttonAccount.setOnClickListener { showMessage(R.string.nav_account) }
        binding.buttonLibraryFilter.setOnClickListener { showMessage(R.string.library_action_soon) }
        binding.buttonViewAllBooks.setOnClickListener { showMessage(R.string.library_action_soon) }
        binding.buttonManageStorage.setOnClickListener { showMessage(R.string.library_action_soon) }
        binding.buttonBatchArchive.setOnClickListener { showMessage(R.string.library_action_soon) }
        binding.buttonDownloadArchive.setOnClickListener { showMessage(R.string.library_action_soon) }
        binding.navHome.setOnClickListener { navigate(DashboardActivity::class.java) }
        binding.navSchedule.setOnClickListener { navigate(WeeklyScheduleActivity::class.java) }
        binding.navLibrary.setOnClickListener { binding.libraryScroll.smoothScrollTo(0, 0) }
        binding.navGrades.setOnClickListener { navigate(MidtermGradesActivity::class.java) }
        binding.navProfile.setOnClickListener { navigate(UniversityServicesActivity::class.java) }
    }

    private fun navigate(activityClass: Class<out AppCompatActivity>) {
        startActivity(Intent(this, activityClass))
        finish()
    }

    private fun showMessage(messageId: Int) {
        Snackbar.make(binding.root, messageId, Snackbar.LENGTH_SHORT).show()
    }

    private fun openSlideReader() {
        startActivity(Intent(this, SlideReaderActivity::class.java))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private data class LibraryMaterial(
        val courseCode: String,
        val titleId: Int,
        val instructorId: Int,
        val metaId: Int,
        val actionId: Int,
        val type: MaterialType,
        val semester: String,
        val downloaded: Boolean = false,
        val badgeId: Int? = null,
        val footnoteId: Int? = null,
        val isVerified: Boolean = false,
    )

    private enum class MaterialType(val labelId: Int) {
        ALL(R.string.library_filter_all), SLIDES(R.string.library_filter_slides), LAB(R.string.library_filter_labs), EXAM(R.string.library_filter_exams),
    }

    private companion object {
        const val KEY_SEMESTER = "library_semester"
        const val KEY_SUBJECT = "library_subject"
        const val KEY_TYPE = "library_type"
        const val KEY_QUERY = "library_query"
        const val SEMESTER_FALL = "fall"
        const val SEMESTER_SPRING = "spring"
        const val SEMESTER_ALL = "all"
        const val SUBJECT_ALL = "all"
    }
}
