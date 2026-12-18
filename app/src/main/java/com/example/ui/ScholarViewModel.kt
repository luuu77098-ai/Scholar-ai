package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiTeacherRepository
import com.example.data.AuthErrorCode
import com.example.data.AuthResult
import com.example.data.ExamHistoryRepository
import com.example.data.LocalAuthRepository
import com.example.data.StudyPreferencesRepository
import com.example.data.SubjectCatalog
import com.example.localization.AppLanguage
import com.example.model.AcademicSubject
import com.example.model.BookmarkItem
import com.example.model.ChatMessage
import com.example.model.ExamAttemptResult
import com.example.model.ExamUiState
import com.example.model.GradeLevel
import com.example.model.MessageRole
import com.example.model.QuizUiState
import com.example.model.SearchEngine
import com.example.model.StudentAccount
import com.example.model.SubjectCategory
import com.example.model.TeacherUiState
import com.example.model.TeachingStyle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

enum class MainTab(val route: String) {
    SUBJECTS("subjects"),
    TEACHER("teacher"),
    EXAMS("exams"),
    BROWSER("browser")
}

data class BrowserUiState(
    val showPortalHome: Boolean = true,
    val currentUrl: String = "",
    val omniboxInput: String = "",
    val pageTitle: String = "Research Portal",
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val loadRequestId: Long = 0L,
    val pendingUrl: String? = null
)

sealed interface AccountUiState {
    data object Loading : AccountUiState
    data object SignedOut : AccountUiState
    data class SignedIn(val account: StudentAccount) : AccountUiState
}

class ScholarViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = StudyPreferencesRepository(application.applicationContext)
    private val authRepo = LocalAuthRepository(application.applicationContext)
    private val examHistoryRepo = ExamHistoryRepository(application.applicationContext)
    private val aiRepo = AiTeacherRepository()

    val accountUiState: StateFlow<AccountUiState> = authRepo.currentAccount
        .map { account ->
            if (account != null) AccountUiState.SignedIn(account) else AccountUiState.SignedOut
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountUiState.Loading)

    val currentAccount: StateFlow<StudentAccount?> = accountUiState
        .map { state -> (state as? AccountUiState.SignedIn)?.account }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _authErrorCode = MutableStateFlow<AuthErrorCode?>(null)
    val authErrorCode: StateFlow<AuthErrorCode?> = _authErrorCode.asStateFlow()

    val appLanguage: StateFlow<AppLanguage> = prefsRepo.appLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppLanguage.BENGALI)

    val searchEngine: StateFlow<SearchEngine> = prefsRepo.searchEngine
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchEngine.DUCKDUCKGO)

    val gradeLevel: StateFlow<GradeLevel> = prefsRepo.gradeLevel
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GradeLevel.HIGH_SCHOOL)

    val bookmarks: StateFlow<List<BookmarkItem>> = prefsRepo.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val recentSearches: StateFlow<List<String>> = prefsRepo.recentSearches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val exploredSubjects: StateFlow<Set<String>> = prefsRepo.exploredSubjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val examHistory: StateFlow<List<ExamAttemptResult>> = combine(
        examHistoryRepo.observeAllResults(),
        currentAccount
    ) { allResults, account ->
        val uid = account?.id ?: return@combine emptyList()
        allResults.filter { it.studentId == uid }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Navigation & Filtering
    private val _currentTab = MutableStateFlow(MainTab.SUBJECTS)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _selectedCategory = MutableStateFlow<SubjectCategory?>(null)
    val selectedCategory: StateFlow<SubjectCategory?> = _selectedCategory.asStateFlow()

    private val _subjectSearchQuery = MutableStateFlow("")
    val subjectSearchQuery: StateFlow<String> = _subjectSearchQuery.asStateFlow()

    private val _detailSubject = MutableStateFlow<AcademicSubject?>(null)
    val detailSubject: StateFlow<AcademicSubject?> = _detailSubject.asStateFlow()

    // AI Teacher State
    private val _activeTeacherSubject = MutableStateFlow<AcademicSubject?>(SubjectCatalog.allSubjects.first())
    val activeTeacherSubject: StateFlow<AcademicSubject?> = _activeTeacherSubject.asStateFlow()

    private val _teachingStyle = MutableStateFlow(TeachingStyle.CLEAR_EXPLAIN)
    val teachingStyle: StateFlow<TeachingStyle> = _teachingStyle.asStateFlow()

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                id = "welcome",
                role = MessageRole.TEACHER,
                text = "Welcome to **ScholarAI**! Pick any subject—including **বাংলা**, **العربية**, **اردو**, **فارسی**, Calculus, or History—ask me anything, upload a problem photo, or take a timed **Exam**.",
                subjectName = "All Subjects"
            )
        )
    )
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages.asStateFlow()

    private val _teacherUiState = MutableStateFlow<TeacherUiState>(TeacherUiState.Idle)
    val teacherUiState: StateFlow<TeacherUiState> = _teacherUiState.asStateFlow()

    private val _attachedImage = MutableStateFlow<Bitmap?>(null)
    val attachedImage: StateFlow<Bitmap?> = _attachedImage.asStateFlow()

    // Quiz State
    private val _quizUiState = MutableStateFlow<QuizUiState>(QuizUiState.Idle)
    val quizUiState: StateFlow<QuizUiState> = _quizUiState.asStateFlow()

    // Exam State
    private val _examUiState = MutableStateFlow<ExamUiState>(ExamUiState.Idle)
    val examUiState: StateFlow<ExamUiState> = _examUiState.asStateFlow()

    // Browser State
    private val _browserUiState = MutableStateFlow(BrowserUiState())
    val browserUiState: StateFlow<BrowserUiState> = _browserUiState.asStateFlow()

    private var activeTeacherJob: Job? = null
    private var examTimerJob: Job? = null
    private var feedbackJob: Job? = null

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch { prefsRepo.setAppLanguage(language) }
    }

    fun clearAuthError() {
        _authErrorCode.value = null
    }

    fun signIn(name: String, password: String) {
        _authBusy.value = true
        _authErrorCode.value = null
        viewModelScope.launch {
            try {
                when (val result = authRepo.signIn(name, password)) {
                    is AuthResult.Success -> _authErrorCode.value = null
                    is AuthResult.Failure -> _authErrorCode.value = result.code
                }
            } finally {
                _authBusy.value = false
            }
        }
    }

    fun signUp(name: String, password: String, confirmPassword: String) {
        _authBusy.value = true
        _authErrorCode.value = null
        viewModelScope.launch {
            try {
                when (val result = authRepo.signUp(name, password, confirmPassword)) {
                    is AuthResult.Success -> _authErrorCode.value = null
                    is AuthResult.Failure -> _authErrorCode.value = result.code
                }
            } finally {
                _authBusy.value = false
            }
        }
    }

    fun signOut() {
        examTimerJob?.cancel()
        feedbackJob?.cancel()
        _examUiState.value = ExamUiState.Idle
        _quizUiState.value = QuizUiState.Idle
        _detailSubject.value = null
        viewModelScope.launch {
            authRepo.signOut()
        }
    }

    fun selectTab(tab: MainTab) {
        _currentTab.value = tab
    }

    fun selectCategory(category: SubjectCategory?) {
        _selectedCategory.value = category
    }

    fun updateSubjectSearch(query: String) {
        _subjectSearchQuery.value = query
    }

    fun openSubjectDetail(subject: AcademicSubject) {
        _detailSubject.value = subject
        viewModelScope.launch {
            prefsRepo.markSubjectExplored(subject.id)
        }
    }

    fun closeSubjectDetail() {
        _detailSubject.value = null
    }

    fun setGradeLevel(level: GradeLevel) {
        viewModelScope.launch { prefsRepo.setGradeLevel(level) }
    }

    fun setTeachingStyle(style: TeachingStyle) {
        _teachingStyle.value = style
    }

    fun setActiveTeacherSubject(subject: AcademicSubject?) {
        _activeTeacherSubject.value = subject
        if (subject != null) {
            viewModelScope.launch { prefsRepo.markSubjectExplored(subject.id) }
        }
    }

    fun setSearchEngine(engine: SearchEngine) {
        viewModelScope.launch { prefsRepo.setSearchEngine(engine) }
    }

    fun openTeacherWithTopic(subject: AcademicSubject?, prompt: String? = null) {
        if (subject != null) {
            _activeTeacherSubject.value = subject
            viewModelScope.launch { prefsRepo.markSubjectExplored(subject.id) }
        }
        _detailSubject.value = null
        _examUiState.value = ExamUiState.Idle
        _currentTab.value = MainTab.TEACHER
        if (!prompt.isNullOrBlank()) {
            sendTeacherPrompt(prompt)
        }
    }

    fun attachImageFromUri(uri: Uri) {
        viewModelScope.launch {
            try {
                val bitmap = withContext(Dispatchers.IO) {
                    val resolver = getApplication<Application>().contentResolver
                    resolver.openInputStream(uri)?.use { stream ->
                        val decoded = BitmapFactory.decodeStream(stream)
                        decoded?.let { scaleDownBitmap(it, 1280) }
                    }
                }
                if (bitmap != null) {
                    _attachedImage.value = bitmap
                }
            } catch (e: Exception) {
                Log.e("ScholarViewModel", "Failed to load attached image", e)
            }
        }
    }

    fun clearAttachedImage() {
        _attachedImage.value = null
    }

    fun sendTeacherPrompt(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        val image = _attachedImage.value
        if (prompt.isBlank() && image == null) return

        val effectivePrompt = prompt.ifBlank { "Please examine this image and help me understand and solve it step-by-step." }
        val subject = _activeTeacherSubject.value
        val subjectLabel = subject?.name ?: "All Subjects"

        activeTeacherJob?.cancel()
        _attachedImage.value = null

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = MessageRole.USER,
            text = effectivePrompt,
            subjectName = subjectLabel,
            hasImage = image != null
        )
        val assistantMsgId = UUID.randomUUID().toString()
        val placeholderReply = ChatMessage(
            id = assistantMsgId,
            role = MessageRole.TEACHER,
            text = "",
            subjectName = subjectLabel,
            isStreaming = true
        )

        val historySnapshot = _chatMessages.value
        _chatMessages.value = historySnapshot + userMsg + placeholderReply
        _teacherUiState.value = TeacherUiState.Loading

        activeTeacherJob = viewModelScope.launch {
            try {
                aiRepo.streamTeacherReply(
                    subject = subject,
                    gradeLevel = gradeLevel.value,
                    style = _teachingStyle.value,
                    appLanguage = appLanguage.value,
                    history = historySnapshot,
                    userPrompt = effectivePrompt,
                    attachedBitmap = image
                ).collect { partial ->
                    _teacherUiState.value = TeacherUiState.Streaming
                    updateAssistantMessage(assistantMsgId, partial, isStreaming = true)
                }
                val finalMsg = _chatMessages.value.find { it.id == assistantMsgId }
                val finalQuery = extractSuggestedSearch(finalMsg?.text.orEmpty(), effectivePrompt, subjectLabel)
                updateAssistantMessage(
                    id = assistantMsgId,
                    text = finalMsg?.text.orEmpty(),
                    isStreaming = false,
                    suggestedQuery = finalQuery
                )
                _teacherUiState.value = TeacherUiState.Idle
            } catch (e: TimeoutCancellationException) {
                Log.e("ScholarViewModel", "Teacher prompt timed out", e)
                removeMessageById(assistantMsgId)
                _teacherUiState.value = TeacherUiState.Error("Response timed out after 60 seconds. Please check your connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ScholarViewModel", "Teacher prompt failed [${AiTeacherRepository.describeCauseSummary(e)}]", e)
                removeMessageById(assistantMsgId)
                _teacherUiState.value = TeacherUiState.Error(
                    AiTeacherRepository.describeError(e, "Unable to reach the AI Teacher right now.")
                )
            }
        }
    }

    fun explainBrowserPageWithAi(title: String, url: String, extractedText: String) {
        _currentTab.value = MainTab.TEACHER
        activeTeacherJob?.cancel()

        val userMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = MessageRole.USER,
            text = "Summarize & explain this page from the browser:\n**$title**\n$url",
            subjectName = "Web Research"
        )
        val assistantMsgId = UUID.randomUUID().toString()
        val placeholderReply = ChatMessage(
            id = assistantMsgId,
            role = MessageRole.TEACHER,
            text = "",
            subjectName = "Web Research",
            isStreaming = true
        )

        _chatMessages.update { it + userMsg + placeholderReply }
        _teacherUiState.value = TeacherUiState.Loading

        activeTeacherJob = viewModelScope.launch {
            try {
                aiRepo.summarizeWebPage(
                    pageTitle = title,
                    pageUrl = url,
                    pageText = extractedText.ifBlank { "Page title: $title at $url" },
                    gradeLevel = gradeLevel.value,
                    appLanguage = appLanguage.value
                ).collect { partial ->
                    _teacherUiState.value = TeacherUiState.Streaming
                    updateAssistantMessage(assistantMsgId, partial, isStreaming = true)
                }
                val finalMsg = _chatMessages.value.find { it.id == assistantMsgId }
                updateAssistantMessage(
                    id = assistantMsgId,
                    text = finalMsg?.text.orEmpty(),
                    isStreaming = false,
                    suggestedQuery = title
                )
                _teacherUiState.value = TeacherUiState.Idle
            } catch (e: TimeoutCancellationException) {
                removeMessageById(assistantMsgId)
                _teacherUiState.value = TeacherUiState.Error("Page summary timed out after 60 seconds. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ScholarViewModel", "Explain webpage failed [${AiTeacherRepository.describeCauseSummary(e)}]", e)
                removeMessageById(assistantMsgId)
                _teacherUiState.value = TeacherUiState.Error(
                    AiTeacherRepository.describeError(e, "Unable to summarize webpage.")
                )
            }
        }
    }

    fun clearTeacherError() {
        _teacherUiState.value = TeacherUiState.Idle
    }

    fun clearConversation() {
        activeTeacherJob?.cancel()
        _teacherUiState.value = TeacherUiState.Idle
        _chatMessages.value = listOf(
            ChatMessage(
                id = "welcome",
                role = MessageRole.TEACHER,
                text = "Fresh study session started! Choose any subject or ask a question below.",
                subjectName = _activeTeacherSubject.value?.name ?: "All Subjects"
            )
        )
    }

    // Quiz Operations
    fun startQuiz(subject: AcademicSubject, topic: String) {
        _detailSubject.value = null
        _quizUiState.value = QuizUiState.Loading
        viewModelScope.launch {
            prefsRepo.markSubjectExplored(subject.id)
            try {
                val questions = aiRepo.generateQuiz(subject, topic, gradeLevel.value, appLanguage.value)
                if (questions.isEmpty()) {
                    _quizUiState.value = QuizUiState.Error(subject, topic, "No quiz questions were generated.")
                } else {
                    _quizUiState.value = QuizUiState.Active(
                        subject = subject,
                        topic = topic,
                        questions = questions
                    )
                }
            } catch (e: TimeoutCancellationException) {
                _quizUiState.value = QuizUiState.Error(subject, topic, "Quiz generation timed out after 60 seconds.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ScholarViewModel", "Quiz generation failed [${AiTeacherRepository.describeCauseSummary(e)}]", e)
                _quizUiState.value = QuizUiState.Error(
                    subject,
                    topic,
                    AiTeacherRepository.describeError(e, "Failed to generate quiz.")
                )
            }
        }
    }

    fun selectQuizAnswer(optionIndex: Int) {
        val current = _quizUiState.value as? QuizUiState.Active ?: return
        if (current.selectedAnswers.containsKey(current.currentIndex)) return
        val updatedAnswers = current.selectedAnswers + (current.currentIndex to optionIndex)
        _quizUiState.value = current.copy(
            selectedAnswers = updatedAnswers,
            showExplanation = true
        )
    }

    fun advanceQuiz() {
        val current = _quizUiState.value as? QuizUiState.Active ?: return
        val nextIndex = current.currentIndex + 1
        if (nextIndex >= current.questions.size) {
            _quizUiState.value = QuizUiState.Completed(
                subject = current.subject,
                topic = current.topic,
                questions = current.questions,
                selectedAnswers = current.selectedAnswers
            )
        } else {
            _quizUiState.value = current.copy(
                currentIndex = nextIndex,
                showExplanation = false
            )
        }
    }

    fun dismissQuiz() {
        _quizUiState.value = QuizUiState.Idle
    }

    // Exam System & Result Feedback Operations
    fun startExam(subject: AcademicSubject, topic: String, questionCount: Int, durationMinutes: Int) {
        examTimerJob?.cancel()
        feedbackJob?.cancel()
        _detailSubject.value = null
        _currentTab.value = MainTab.EXAMS
        _examUiState.value = ExamUiState.Generating
        viewModelScope.launch {
            prefsRepo.markSubjectExplored(subject.id)
            try {
                val questions = aiRepo.generateExam(
                    subject = subject,
                    topic = topic,
                    gradeLevel = gradeLevel.value,
                    questionCount = questionCount,
                    appLanguage = appLanguage.value
                )
                if (questions.isEmpty()) {
                    _examUiState.value = ExamUiState.Error(
                        subject, topic, questionCount, durationMinutes, "No exam questions were generated."
                    )
                } else {
                    val totalSeconds = (durationMinutes.coerceAtLeast(0)) * 60
                    _examUiState.value = ExamUiState.Active(
                        subject = subject,
                        topic = topic,
                        gradeLevel = gradeLevel.value,
                        questions = questions,
                        durationSeconds = totalSeconds,
                        remainingSeconds = totalSeconds
                    )
                    startExamTimerLoop()
                }
            } catch (e: TimeoutCancellationException) {
                _examUiState.value = ExamUiState.Error(
                    subject, topic, questionCount, durationMinutes, "Exam generation timed out. Please retry."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ScholarViewModel", "Exam generation failed [${AiTeacherRepository.describeCauseSummary(e)}]", e)
                _examUiState.value = ExamUiState.Error(
                    subject, topic, questionCount, durationMinutes,
                    AiTeacherRepository.describeError(e, "Failed to generate exam.")
                )
            }
        }
    }

    private fun startExamTimerLoop() {
        examTimerJob?.cancel()
        examTimerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val current = _examUiState.value as? ExamUiState.Active ?: break
                val newElapsed = current.elapsedSeconds + 1
                if (current.durationSeconds > 0) {
                    val newRemaining = (current.remainingSeconds - 1).coerceAtLeast(0)
                    _examUiState.value = current.copy(
                        remainingSeconds = newRemaining,
                        elapsedSeconds = newElapsed
                    )
                    if (newRemaining == 0) {
                        submitExam()
                        break
                    }
                } else {
                    _examUiState.value = current.copy(elapsedSeconds = newElapsed)
                }
            }
        }
    }

    fun selectExamAnswer(questionIndex: Int, optionIndex: Int) {
        val current = _examUiState.value as? ExamUiState.Active ?: return
        _examUiState.value = current.copy(
            selectedAnswers = current.selectedAnswers + (questionIndex to optionIndex)
        )
    }

    fun navigateExamQuestion(index: Int) {
        val current = _examUiState.value as? ExamUiState.Active ?: return
        val safe = index.coerceIn(0, (current.questions.size - 1).coerceAtLeast(0))
        _examUiState.value = current.copy(currentIndex = safe)
    }

    fun toggleExamFlag(index: Int) {
        val current = _examUiState.value as? ExamUiState.Active ?: return
        val updated = if (current.flaggedIndices.contains(index)) {
            current.flaggedIndices - index
        } else {
            current.flaggedIndices + index
        }
        _examUiState.value = current.copy(flaggedIndices = updated)
    }

    fun submitExam() {
        val active = _examUiState.value as? ExamUiState.Active ?: return
        examTimerJob?.cancel()
        val studentId = currentAccount.value?.id.orEmpty()
        val attempt = ExamAttemptResult(
            id = UUID.randomUUID().toString(),
            studentId = studentId,
            subjectId = active.subject.id,
            subjectName = active.subject.name,
            topic = active.topic,
            gradeLevel = active.gradeLevel,
            languageCode = appLanguage.value.code,
            questions = active.questions,
            selectedAnswers = active.selectedAnswers,
            durationSeconds = active.durationSeconds,
            elapsedSeconds = active.elapsedSeconds,
            completedAt = System.currentTimeMillis()
        )
        _examUiState.value = ExamUiState.Result(attempt = attempt, isGeneratingFeedback = true)
        viewModelScope.launch {
            examHistoryRepo.saveResult(attempt)
            generateAiFeedbackInternal(attempt)
        }
    }

    fun openPastExamResult(attempt: ExamAttemptResult) {
        examTimerJob?.cancel()
        feedbackJob?.cancel()
        _examUiState.value = ExamUiState.Result(attempt = attempt)
    }

    fun generateAiFeedbackForCurrentResult() {
        val current = _examUiState.value as? ExamUiState.Result ?: return
        generateAiFeedbackInternal(current.attempt)
    }

    private fun generateAiFeedbackInternal(attempt: ExamAttemptResult) {
        feedbackJob?.cancel()
        _examUiState.update { state ->
            if (state is ExamUiState.Result && state.attempt.id == attempt.id) {
                state.copy(isGeneratingFeedback = true, feedbackError = null)
            } else state
        }
        feedbackJob = viewModelScope.launch {
            try {
                var latest = ""
                aiRepo.generateResultFeedback(attempt, appLanguage.value).collect { partial ->
                    latest = partial
                    _examUiState.update { state ->
                        if (state is ExamUiState.Result && state.attempt.id == attempt.id) {
                            state.copy(
                                attempt = state.attempt.copy(aiFeedback = partial),
                                isGeneratingFeedback = true,
                                feedbackError = null
                            )
                        } else state
                    }
                }
                if (latest.isNotBlank()) {
                    examHistoryRepo.updateAiFeedback(attempt.id, latest)
                }
                _examUiState.update { state ->
                    if (state is ExamUiState.Result && state.attempt.id == attempt.id) {
                        state.copy(isGeneratingFeedback = false)
                    } else state
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("ScholarViewModel", "AI result feedback failed [${AiTeacherRepository.describeCauseSummary(e)}]", e)
                _examUiState.update { state ->
                    if (state is ExamUiState.Result && state.attempt.id == attempt.id) {
                        state.copy(
                            isGeneratingFeedback = false,
                            feedbackError = AiTeacherRepository.describeError(e, "Unable to generate AI feedback.")
                        )
                    } else state
                }
            }
        }
    }

    fun saveStudentFeedback(rating: Int, comment: String) {
        val current = _examUiState.value as? ExamUiState.Result ?: return
        val updatedAttempt = current.attempt.copy(
            studentRating = rating.coerceIn(0, 5),
            studentFeedbackComment = comment.trim()
        )
        _examUiState.value = current.copy(attempt = updatedAttempt)
        viewModelScope.launch {
            examHistoryRepo.updateStudentFeedback(updatedAttempt.id, updatedAttempt.studentRating, updatedAttempt.studentFeedbackComment)
        }
    }

    fun dismissExam() {
        examTimerJob?.cancel()
        feedbackJob?.cancel()
        _examUiState.value = ExamUiState.Idle
    }

    // In-App Browser & Search Engine Operations
    fun submitOmnibox(input: String, overrideEngine: SearchEngine? = null) {
        val trimmed = input.trim()
        if (trimmed.isBlank()) return

        val engine = overrideEngine ?: searchEngine.value
        val targetUrl = resolveInputToUrl(trimmed, engine)
        if (!looksLikeUrl(trimmed)) {
            viewModelScope.launch { prefsRepo.addRecentSearch(trimmed) }
        }
        _detailSubject.value = null
        _quizUiState.value = QuizUiState.Idle
        _currentTab.value = MainTab.BROWSER
        _browserUiState.update {
            it.copy(
                showPortalHome = false,
                omniboxInput = targetUrl,
                pendingUrl = targetUrl,
                loadRequestId = it.loadRequestId + 1
            )
        }
    }

    fun openUrlInBrowser(url: String) {
        val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        _detailSubject.value = null
        _quizUiState.value = QuizUiState.Idle
        _currentTab.value = MainTab.BROWSER
        _browserUiState.update {
            it.copy(
                showPortalHome = false,
                omniboxInput = normalized,
                pendingUrl = normalized,
                loadRequestId = it.loadRequestId + 1
            )
        }
    }

    fun showBrowserPortalHome() {
        _browserUiState.update {
            it.copy(
                showPortalHome = true,
                omniboxInput = "",
                pageTitle = "Research Portal"
            )
        }
    }

    fun updateOmniboxDraft(text: String) {
        _browserUiState.update { it.copy(omniboxInput = text) }
    }

    fun onWebPageStarted(url: String) {
        _browserUiState.update {
            it.copy(
                showPortalHome = false,
                currentUrl = url,
                omniboxInput = url,
                isLoading = true,
                progress = 15
            )
        }
    }

    fun onWebPageFinished(url: String, title: String?, canGoBack: Boolean, canGoForward: Boolean) {
        _browserUiState.update {
            it.copy(
                currentUrl = url,
                omniboxInput = url,
                pageTitle = title?.takeIf { t -> t.isNotBlank() } ?: url,
                isLoading = false,
                progress = 100,
                canGoBack = canGoBack,
                canGoForward = canGoForward
            )
        }
    }

    fun onWebProgressChanged(progress: Int, title: String?, canGoBack: Boolean, canGoForward: Boolean) {
        _browserUiState.update {
            it.copy(
                progress = progress,
                isLoading = progress in 1..99,
                pageTitle = title?.takeIf { t -> t.isNotBlank() } ?: it.pageTitle,
                canGoBack = canGoBack,
                canGoForward = canGoForward
            )
        }
    }

    fun consumePendingBrowserUrl() {
        _browserUiState.update { it.copy(pendingUrl = null) }
    }

    fun toggleCurrentPageBookmark() {
        val state = _browserUiState.value
        val url = state.currentUrl
        if (url.isBlank() || state.showPortalHome) return
        viewModelScope.launch {
            prefsRepo.toggleBookmark(state.pageTitle, url)
        }
    }

    fun removeBookmark(url: String) {
        viewModelScope.launch { prefsRepo.removeBookmark(url) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { prefsRepo.clearRecentSearches() }
    }

    private fun updateAssistantMessage(
        id: String,
        text: String,
        isStreaming: Boolean,
        suggestedQuery: String? = null
    ) {
        _chatMessages.update { list ->
            list.map { msg ->
                if (msg.id == id) {
                    msg.copy(
                        text = text,
                        isStreaming = isStreaming,
                        suggestedSearchQuery = suggestedQuery ?: msg.suggestedSearchQuery
                    )
                } else msg
            }
        }
    }

    private fun removeMessageById(id: String) {
        _chatMessages.update { list -> list.filterNot { it.id == id } }
    }

    private fun resolveInputToUrl(input: String, engine: SearchEngine): String {
        return if (looksLikeUrl(input)) {
            if (input.startsWith("http://") || input.startsWith("https://")) input else "https://$input"
        } else {
            engine.buildSearchUrl(input)
        }
    }

    private fun looksLikeUrl(input: String): Boolean {
        if (input.contains(" ")) return false
        if (input.startsWith("http://") || input.startsWith("https://")) return true
        val dotIndex = input.indexOf('.')
        return dotIndex > 0 && dotIndex < input.length - 1
    }

    private fun extractSuggestedSearch(replyText: String, prompt: String, subjectName: String): String {
        val marker = "Try researching:"
        val idx = replyText.indexOf(marker, ignoreCase = true)
        if (idx >= 0) {
            val line = replyText.substring(idx + marker.length)
                .lineSequence()
                .firstOrNull()
                ?.replace("*", "")
                ?.trim()
            if (!line.isNullOrBlank()) return line.take(80)
        }
        return "$subjectName ${prompt.take(50)}".trim()
    }

    private fun scaleDownBitmap(source: Bitmap, maxDimension: Int): Bitmap {
        val width = source.width
        val height = source.height
        if (width <= maxDimension && height <= maxDimension) return source
        val ratio = width.toFloat() / height.toFloat()
        val targetWidth: Int
        val targetHeight: Int
        if (width > height) {
            targetWidth = maxDimension
            targetHeight = (maxDimension / ratio).toInt().coerceAtLeast(1)
        } else {
            targetHeight = maxDimension
            targetWidth = (maxDimension * ratio).toInt().coerceAtLeast(1)
        }
        return Bitmap.createScaledBitmap(source, targetWidth, targetHeight, true)
    }
}
