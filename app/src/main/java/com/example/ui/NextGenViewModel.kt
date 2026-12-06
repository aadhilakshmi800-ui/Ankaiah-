package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.catalog.NextGenCatalog
import com.example.data.local.AiInteractionEntity
import com.example.data.local.CourseProgressEntity
import com.example.data.local.ExperimentEntity
import com.example.data.local.StudentProfileEntity
import com.example.data.repository.AiResponse
import com.example.data.repository.HubRepository
import com.example.model.AiToolType
import com.example.model.AppLanguage
import com.example.model.CourseItem
import com.example.model.NextGenTab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AiRunState {
    data object Idle : AiRunState
    data object Loading : AiRunState
    data class Result(val output: String, val tool: AiToolType) : AiRunState
    data class Error(val message: String) : AiRunState
}

data class AcademySelection(
    val course: CourseItem? = null,
    val quizMode: Boolean = false
)

class NextGenViewModel(
    private val repository: HubRepository
) : ViewModel() {

    private val _selectedTab = MutableStateFlow(NextGenTab.HUB)
    val selectedTab: StateFlow<NextGenTab> = _selectedTab.asStateFlow()

    private val _aiStudioSubTab = MutableStateFlow(0) // 0 = AI Assistant, 1 = AI Tools Hub
    val aiStudioSubTab: StateFlow<Int> = _aiStudioSubTab.asStateFlow()

    private val _academySubTab = MutableStateFlow(0) // 0 = Learning Center, 1 = Developer Zone
    val academySubTab: StateFlow<Int> = _academySubTab.asStateFlow()

    private val _selectedTool = MutableStateFlow(AiToolType.TEXT_GENERATOR)
    val selectedTool: StateFlow<AiToolType> = _selectedTool.asStateFlow()

    private val _aiToolRunState = MutableStateFlow<AiRunState>(AiRunState.Idle)
    val aiToolRunState: StateFlow<AiRunState> = _aiToolRunState.asStateFlow()

    private val _chatSending = MutableStateFlow(false)
    val chatSending: StateFlow<Boolean> = _chatSending.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _academySelection = MutableStateFlow(AcademySelection())
    val academySelection: StateFlow<AcademySelection> = _academySelection.asStateFlow()

    private val _statusBannerMessage = MutableStateFlow<String?>(null)
    val statusBannerMessage: StateFlow<String?> = _statusBannerMessage.asStateFlow()

    val isLiveFirebaseAi: Boolean = repository.aiRepository.isLiveFirebaseConnected

    val activeProfile: StateFlow<StudentProfileEntity?> = repository.activeProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val allProfiles: StateFlow<List<StudentProfileEntity>> = repository.allProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val language: StateFlow<AppLanguage> = repository.activeProfile
        .combine(MutableStateFlow(Unit)) { profile, _ ->
            if (profile?.preferredLanguage == "TE") AppLanguage.TE else AppLanguage.EN
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), AppLanguage.EN)

    val courseProgressMap: StateFlow<Map<String, CourseProgressEntity>> = repository.courseProgress
        .combine(MutableStateFlow(Unit)) { list, _ -> list.associateBy { it.courseId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyMap())

    val experiments: StateFlow<List<ExperimentEntity>> = repository.experiments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val chatMessages: StateFlow<List<AiInteractionEntity>> = repository.observeChatMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val recentToolOutputs: StateFlow<List<AiInteractionEntity>> = repository.recentToolOutputs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: NextGenTab) {
        _selectedTab.value = tab
    }

    fun openAiAssistant() {
        _aiStudioSubTab.value = 0
        _selectedTab.value = NextGenTab.AI_STUDIO
    }

    fun openAiToolsHub(tool: AiToolType? = null) {
        if (tool != null) _selectedTool.value = tool
        _aiStudioSubTab.value = 1
        _selectedTab.value = NextGenTab.AI_STUDIO
    }

    fun openLearningCenter(course: CourseItem? = null) {
        _academySubTab.value = 0
        _academySelection.value = AcademySelection(course = course, quizMode = false)
        _selectedTab.value = NextGenTab.ACADEMY
    }

    fun openDeveloperZone() {
        _academySubTab.value = 1
        _academySelection.value = AcademySelection()
        _selectedTab.value = NextGenTab.ACADEMY
    }

    fun setAiStudioSubTab(index: Int) {
        _aiStudioSubTab.value = index
    }

    fun setAcademySubTab(index: Int) {
        _academySubTab.value = index
        _academySelection.value = AcademySelection()
    }

    fun selectTool(tool: AiToolType) {
        _selectedTool.value = tool
        _aiToolRunState.value = AiRunState.Idle
    }

    fun toggleLanguage() {
        val next = if (language.value == AppLanguage.EN) AppLanguage.TE else AppLanguage.EN
        viewModelScope.launch {
            repository.setLanguage(next)
        }
    }

    fun sendChat(prompt: String) {
        viewModelScope.launch {
            _chatError.value = null
            _chatSending.value = true
            when (val res = repository.sendAssistantMessage(prompt, language.value)) {
                is AiResponse.Error -> _chatError.value = res.message
                is AiResponse.Success -> Unit
            }
            _chatSending.value = false
        }
    }

    fun clearChat() {
        viewModelScope.launch {
            repository.clearChatHistory()
        }
    }

    fun runSelectedTool(prompt: String) {
        val tool = _selectedTool.value
        viewModelScope.launch {
            _aiToolRunState.value = AiRunState.Loading
            when (val res = repository.runAiTool(tool, prompt, language.value)) {
                is AiResponse.Success -> _aiToolRunState.value = AiRunState.Result(res.content, tool)
                is AiResponse.Error -> _aiToolRunState.value = AiRunState.Error(res.message)
            }
        }
    }

    fun openCourse(course: CourseItem) {
        _academySelection.value = AcademySelection(course = course, quizMode = false)
    }

    fun startCourseQuiz(course: CourseItem) {
        _academySelection.value = AcademySelection(course = course, quizMode = true)
    }

    fun closeCourseDetail() {
        val current = _academySelection.value
        if (current.quizMode && current.course != null) {
            _academySelection.value = AcademySelection(course = current.course, quizMode = false)
        } else {
            _academySelection.value = AcademySelection()
        }
    }

    fun toggleLesson(courseId: String, lessonId: String) {
        viewModelScope.launch {
            repository.toggleLessonCompletion(courseId, lessonId)
        }
    }

    fun submitQuiz(courseId: String, scorePercent: Int) {
        viewModelScope.launch {
            repository.submitQuizScore(courseId, scorePercent)
            val msg = if (language.value == AppLanguage.TE) {
                if (scorePercent >= 70) "అభినందనలు! $scorePercent% స్కోర్‌తో సర్టిఫికెట్ పొందారు."
                else "క్విజ్ స్కోర్: $scorePercent%. సర్టిఫికెట్ కోసం 70%+ సాధించండి."
            } else {
                if (scorePercent >= 70) "Passed with $scorePercent%! Certificate unlocked."
                else "Quiz score: $scorePercent%. Score 70%+ to unlock your certificate."
            }
            _statusBannerMessage.value = msg
        }
    }

    fun toggleBookmark(exp: ExperimentEntity) {
        viewModelScope.launch {
            repository.toggleExperimentBookmark(exp.id, exp.bookmarked)
        }
    }

    fun cycleExperimentStatus(exp: ExperimentEntity) {
        viewModelScope.launch {
            repository.cycleExperimentStatus(exp.id, exp.status)
        }
    }

    fun addExperiment(title: String, summary: String, category: String, difficulty: String, techStack: String) {
        viewModelScope.launch {
            val result = repository.addCustomExperiment(title, summary, category, difficulty, techStack)
            _statusBannerMessage.value = result.fold(
                onSuccess = {
                    if (language.value == AppLanguage.TE) "కొత్త ఆవిష్కరణ ఆలోచన సేవ్ చేయబడింది!"
                    else "Innovation idea saved (+50 XP)!"
                },
                onFailure = { it.message ?: "Unable to save experiment" }
            )
        }
    }

    fun deleteExperiment(id: String) {
        viewModelScope.launch {
            repository.deleteCustomExperiment(id)
        }
    }

    fun registerStudent(fullName: String, email: String, role: String) {
        viewModelScope.launch {
            val res = repository.registerOrSignInStudent(fullName, email, role, language.value)
            _statusBannerMessage.value = res.fold(
                onSuccess = {
                    if (language.value == AppLanguage.TE) "విద్యార్థి ప్రొఫైల్ సక్రియం చేయబడింది!"
                    else "Student profile signed in & saved!"
                },
                onFailure = { it.message ?: "Registration error" }
            )
        }
    }

    fun switchStudentProfile(profileId: Int) {
        viewModelScope.launch {
            repository.switchProfile(profileId)
        }
    }

    fun dismissBanner() {
        _statusBannerMessage.value = null
    }

    fun totalCourseCount(): Int = NextGenCatalog.courses.size

    companion object {
        fun provideFactory(repository: HubRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { NextGenViewModel(repository) }
        }
    }
}
