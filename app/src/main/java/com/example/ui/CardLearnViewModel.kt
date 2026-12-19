package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CourseOverview
import com.example.data.CourseRepository
import com.example.data.CourseSource
import com.example.data.CourseSubscription
import com.example.data.LocalImportResult
import com.example.data.UnitItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ActiveRoute {
    DECK,
    SAVED,
    IMPORT,
    DETAIL
}

data class ImportSummaryInfo(
    val courseTitles: List<String>,
    val totalUnitsImported: Int,
    val skippedCount: Int,
    val fromZip: Boolean,
    val sourceFileName: String? = null
)

data class BailianUiState(
    val isLoading: Boolean = true,
    val route: ActiveRoute = ActiveRoute.DECK,
    val previousTabRoute: ActiveRoute = ActiveRoute.DECK,
    val courses: List<CourseOverview> = emptyList(),
    val activeCourse: CourseOverview? = null,
    val activeCourseUnits: List<UnitItem> = emptyList(),
    val bookmarkedUnits: List<UnitItem> = emptyList(),
    val notedUnits: List<UnitItem> = emptyList(),
    val selectedUnitIndex: Int = 0,
    val expandedUnit: UnitItem? = null,
    val isReviewMode: Boolean = false,
    val showCourseSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showImportSheet: Boolean = false,
    val importTabIndex: Int = 0,
    val isSyncingCatalog: Boolean = false
)

fun isUnitUnlocked(units: List<UnitItem>, index: Int): Boolean {
    if (index <= 0) return true
    return units.getOrNull(index - 1)?.isCompleted == true
}

class BailianViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences("bailian_prefs", Context.MODE_PRIVATE)
    private val repository = CourseRepository(
        dao = AppDatabase.getInstance(application).courseDao(),
        appContext = application
    )

    private val selectedCourseId = MutableStateFlow(prefs.getString(KEY_ACTIVE_COURSE_ID, null))

    private val _uiState = MutableStateFlow(BailianUiState())
    val uiState: StateFlow<BailianUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            combine(
                repository.coursesOverview,
                repository.allUnits,
                selectedCourseId
            ) { courses, allUnits, preferredCourseId ->
                Triple(courses, allUnits, preferredCourseId)
            }.collect { (courses, allUnits, preferredCourseId) ->
                val resolvedCourse = courses.firstOrNull { it.entity.id == preferredCourseId }
                    ?: courses.firstOrNull()
                val activeId = resolvedCourse?.entity?.id
                if (activeId != null && activeId != preferredCourseId) {
                    selectedCourseId.value = activeId
                    prefs.edit().putString(KEY_ACTIVE_COURSE_ID, activeId).apply()
                }
                val unitsForCourse = if (activeId != null) {
                    allUnits.filter { it.courseId == activeId }
                } else {
                    emptyList()
                }
                val bookmarked = allUnits.filter { it.isBookmarked }
                val noted = allUnits.filter { it.userNote.isNotBlank() }

                _uiState.update { prev ->
                    val syncedExpanded = prev.expandedUnit?.let { exp ->
                        allUnits.firstOrNull { it.courseId == exp.courseId && it.id == exp.id }
                    }
                    val maxIdx = (unitsForCourse.size - 1).coerceAtLeast(0)
                    val safeIndex = if (prev.activeCourse?.entity?.id != activeId) {
                        val firstUncompleted = unitsForCourse.indexOfFirst { !it.isCompleted }
                        if (firstUncompleted >= 0) firstUncompleted else 0
                    } else {
                        prev.selectedUnitIndex.coerceIn(0, maxIdx)
                    }

                    prev.copy(
                        isLoading = false,
                        courses = courses,
                        activeCourse = resolvedCourse,
                        activeCourseUnits = unitsForCourse,
                        bookmarkedUnits = bookmarked,
                        notedUnits = noted,
                        selectedUnitIndex = safeIndex,
                        expandedUnit = syncedExpanded ?: prev.expandedUnit
                    )
                }
            }
        }
    }

    fun selectTab(route: ActiveRoute) {
        if (route == ActiveRoute.DETAIL) return
        _uiState.update {
            it.copy(
                route = route,
                previousTabRoute = route,
                showCourseSheet = false,
                showSettingsSheet = false,
                showImportSheet = false
            )
        }
    }

    fun selectUnitIndex(index: Int) {
        _uiState.update { state ->
            val maxIdx = (state.activeCourseUnits.size - 1).coerceAtLeast(0)
            state.copy(selectedUnitIndex = index.coerceIn(0, maxIdx))
        }
    }

    fun selectCourse(courseId: String) {
        selectedCourseId.value = courseId
        prefs.edit().putString(KEY_ACTIVE_COURSE_ID, courseId).apply()
        _uiState.update {
            it.copy(
                showCourseSheet = false,
                route = ActiveRoute.DECK,
                previousTabRoute = ActiveRoute.DECK
            )
        }
    }

    fun openLessonDetail(unit: UnitItem) {
        _uiState.update {
            val prevTab = if (it.route == ActiveRoute.DETAIL) it.previousTabRoute else it.route
            it.copy(
                expandedUnit = unit,
                isReviewMode = unit.isCompleted,
                route = ActiveRoute.DETAIL,
                previousTabRoute = prevTab
            )
        }
    }

    fun closeLessonDetail() {
        _uiState.update {
            it.copy(
                route = it.previousTabRoute,
                expandedUnit = null,
                isReviewMode = false
            )
        }
    }

    fun setCourseSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showCourseSheet = visible) }
    }

    fun setSettingsSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showSettingsSheet = visible) }
    }

    fun setImportSheetVisible(visible: Boolean, initialTab: Int = 0) {
        _uiState.update {
            it.copy(
                showImportSheet = visible,
                importTabIndex = if (visible) initialTab else it.importTabIndex
            )
        }
    }

    fun setImportTab(index: Int) {
        _uiState.update { it.copy(importTabIndex = index) }
    }

    fun toggleUnitBookmarked(unit: UnitItem) {
        viewModelScope.launch {
            repository.setUnitBookmarked(unit.courseId, unit.id, !unit.isBookmarked)
        }
    }

    fun toggleUnitCompleted(unit: UnitItem) {
        viewModelScope.launch {
            repository.setUnitCompleted(unit.courseId, unit.id, !unit.isCompleted)
        }
    }

    fun markUnitCompleted(unit: UnitItem) {
        viewModelScope.launch {
            repository.setUnitCompleted(unit.courseId, unit.id, true)
        }
    }

    fun saveNote(unit: UnitItem, note: String) {
        viewModelScope.launch {
            repository.saveUnitNote(unit.courseId, unit.id, note)
        }
    }

    fun recordQuizResult(unit: UnitItem, score: Int, total: Int) {
        viewModelScope.launch {
            val best = maxOf(unit.bestQuizScore ?: 0, score)
            repository.recordQuizScore(unit.courseId, unit.id, best, total)
        }
    }

    fun importLocalUri(uri: Uri, displayName: String? = null) {
        viewModelScope.launch {
            when (val res = repository.importFromUri(uri, displayName)) {
                is LocalImportResult.Success -> {
                    val firstId = res.importedCourses.firstOrNull()?.id
                    if (firstId != null) {
                        selectedCourseId.value = firstId
                        prefs.edit().putString(KEY_ACTIVE_COURSE_ID, firstId).apply()
                    }
                    _uiState.update {
                        it.copy(showImportSheet = false)
                    }
                }
                is LocalImportResult.Error -> Unit
            }
        }
    }

    fun syncOnlineCatalog() {
        if (_uiState.value.isSyncingCatalog) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncingCatalog = true) }
            try {
                repository.syncFromCatalog(
                    catalogUrl = CourseSubscription.CATALOG_URL,
                    base = CourseSubscription.COURSES_BASE_URL,
                    source = CourseSource.URL
                )
            } finally {
                _uiState.update { it.copy(isSyncingCatalog = false) }
            }
        }
    }

    fun deleteCourse(overview: CourseOverview) {
        viewModelScope.launch {
            repository.deleteCourse(overview.entity.id)
        }
    }

    fun restoreBundledCourse() {
        viewModelScope.launch {
            repository.restoreBundledCourse()
        }
    }

    companion object {
        private const val KEY_ACTIVE_COURSE_ID = "active_course_id"
    }
}
