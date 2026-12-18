package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.SubjectCatalog
import com.example.localization.AppStrings
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalAppStrings
import com.example.localization.stringsFor
import com.example.model.AcademicSubject
import com.example.model.BookmarkItem
import com.example.model.ChatMessage
import com.example.model.ExamAttemptResult
import com.example.model.ExamUiState
import com.example.model.GradeLevel
import com.example.model.QuizUiState
import com.example.model.SearchEngine
import com.example.model.StudentAccount
import com.example.model.SubjectCategory
import com.example.model.TeacherUiState
import com.example.model.TeachingStyle
import com.example.ui.components.LanguagePickerDialog
import com.example.ui.components.ProfileDialog
import com.example.ui.screens.AiTeacherScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ExamCenterScreen
import com.example.ui.screens.ExamResultScreen
import com.example.ui.screens.InAppBrowserScreen
import com.example.ui.screens.LiveExamScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SubjectDetailScreen
import com.example.ui.screens.SubjectsHomeScreen

private data class NavDestinationItem(
    val tab: MainTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private fun buildMainDestinations(strings: AppStrings) = listOf(
    NavDestinationItem(
        tab = MainTab.SUBJECTS,
        label = strings.navSubjects,
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_tab_subjects"
    ),
    NavDestinationItem(
        tab = MainTab.TEACHER,
        label = strings.navTeacher,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_tab_teacher"
    ),
    NavDestinationItem(
        tab = MainTab.EXAMS,
        label = strings.navExams,
        selectedIcon = Icons.Filled.Assignment,
        unselectedIcon = Icons.Outlined.Assignment,
        testTag = "nav_tab_exams"
    ),
    NavDestinationItem(
        tab = MainTab.BROWSER,
        label = strings.navBrowser,
        selectedIcon = Icons.Filled.TravelExplore,
        unselectedIcon = Icons.Outlined.TravelExplore,
        testTag = "nav_tab_browser"
    )
)

@Composable
fun ScholarApp(
    viewModel: ScholarViewModel = viewModel()
) {
    val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
    val strings = remember(appLanguage) { stringsFor(appLanguage) }
    val layoutDirection = if (appLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val accountUiState by viewModel.accountUiState.collectAsStateWithLifecycle()
    val authBusy by viewModel.authBusy.collectAsStateWithLifecycle()
    val authErrorCode by viewModel.authErrorCode.collectAsStateWithLifecycle()

    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val subjectSearchQuery by viewModel.subjectSearchQuery.collectAsStateWithLifecycle()
    val detailSubject by viewModel.detailSubject.collectAsStateWithLifecycle()

    val gradeLevel by viewModel.gradeLevel.collectAsStateWithLifecycle()
    val exploredSubjects by viewModel.exploredSubjects.collectAsStateWithLifecycle()

    val activeTeacherSubject by viewModel.activeTeacherSubject.collectAsStateWithLifecycle()
    val teachingStyle by viewModel.teachingStyle.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val teacherUiState by viewModel.teacherUiState.collectAsStateWithLifecycle()
    val attachedBitmap by viewModel.attachedImage.collectAsStateWithLifecycle()

    val quizUiState by viewModel.quizUiState.collectAsStateWithLifecycle()
    val examUiState by viewModel.examUiState.collectAsStateWithLifecycle()
    val examHistory by viewModel.examHistory.collectAsStateWithLifecycle()

    val browserUiState by viewModel.browserUiState.collectAsStateWithLifecycle()
    val searchEngine by viewModel.searchEngine.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }

    val mainDestinations = remember(strings) { buildMainDestinations(strings) }
    val averageExamScore = remember(examHistory) {
        if (examHistory.isEmpty()) 0 else examHistory.map { it.percentage }.average().toInt()
    }

    CompositionLocalProvider(
        LocalAppLanguage provides appLanguage,
        LocalAppStrings provides strings,
        LocalLayoutDirection provides layoutDirection
    ) {
        val activeAccount = when (val acctState = accountUiState) {
            AccountUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
                return@CompositionLocalProvider
            }
            AccountUiState.SignedOut -> {
                AuthScreen(
                    currentLanguage = appLanguage,
                    isBusy = authBusy,
                    errorCode = authErrorCode,
                    onSelectLanguage = viewModel::setAppLanguage,
                    onSignIn = viewModel::signIn,
                    onSignUp = viewModel::signUp,
                    onClearError = viewModel::clearAuthError
                )
                return@CompositionLocalProvider
            }
            is AccountUiState.SignedIn -> acctState.account
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            when {
                examUiState is ExamUiState.Result -> {
                    val resultState = examUiState as ExamUiState.Result
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        ExamResultScreen(
                            attempt = resultState.attempt,
                            isGeneratingFeedback = resultState.isGeneratingFeedback,
                            feedbackError = resultState.feedbackError,
                            onGenerateAiFeedback = viewModel::generateAiFeedbackForCurrentResult,
                            onSaveStudentFeedback = viewModel::saveStudentFeedback,
                            onExplainMistakesWithAi = {
                                val subj = SubjectCatalog.findById(resultState.attempt.subjectId)
                                viewModel.openTeacherWithTopic(
                                    subject = subj,
                                    prompt = "I scored ${resultState.attempt.correctCount}/${resultState.attempt.totalCount} (${resultState.attempt.percentage}%) on my ${resultState.attempt.subjectName} exam about ${resultState.attempt.topic}. Please explain the key concepts I missed and give me a study plan."
                                )
                            },
                            onRetakeExam = {
                                val subj = SubjectCatalog.findById(resultState.attempt.subjectId)
                                    ?: SubjectCatalog.allSubjects.first()
                                viewModel.startExam(
                                    subject = subj,
                                    topic = resultState.attempt.topic,
                                    questionCount = resultState.attempt.totalCount.coerceIn(5, 15),
                                    durationMinutes = (resultState.attempt.durationSeconds / 60).coerceAtLeast(0)
                                )
                            },
                            onBackToExams = viewModel::dismissExam
                        )
                    }
                }
                examUiState !is ExamUiState.Idle -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        LiveExamScreen(
                            state = examUiState,
                            onSelectAnswer = viewModel::selectExamAnswer,
                            onNavigateQuestion = viewModel::navigateExamQuestion,
                            onToggleFlag = viewModel::toggleExamFlag,
                            onSubmitExam = viewModel::submitExam,
                            onRetryGenerate = viewModel::startExam,
                            onDismiss = viewModel::dismissExam
                        )
                    }
                }
                quizUiState !is QuizUiState.Idle -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        QuizScreen(
                            quizState = quizUiState,
                            onSelectAnswer = viewModel::selectQuizAnswer,
                            onAdvance = viewModel::advanceQuiz,
                            onRetryQuiz = viewModel::startQuiz,
                            onDismiss = viewModel::dismissQuiz,
                            onReviewWithAi = { subject, prompt ->
                                viewModel.dismissQuiz()
                                viewModel.openTeacherWithTopic(subject, prompt)
                            },
                            onResearchInBrowser = { query ->
                                viewModel.submitOmnibox(query)
                            }
                        )
                    }
                }
                detailSubject != null -> {
                    val subject = detailSubject!!
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        SubjectDetailScreen(
                            subject = subject,
                            onBack = viewModel::closeSubjectDetail,
                            onLearnWithAi = { subj, prompt ->
                                viewModel.openTeacherWithTopic(subj, prompt)
                            },
                            onStartQuiz = viewModel::startQuiz,
                            onStartExam = { subj, topic ->
                                viewModel.startExam(subj, topic, questionCount = 5, durationMinutes = 10)
                            },
                            onSearchTopicInBrowser = { query ->
                                viewModel.submitOmnibox(query)
                            },
                            onOpenResearchSite = { url ->
                                viewModel.openUrlInBrowser(url)
                            }
                        )
                    }
                }
                useNavigationRail -> {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.safeDrawing)
                    ) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Spacer(modifier = Modifier.weight(1f))
                            mainDestinations.forEach { dest ->
                                val selected = currentTab == dest.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label, maxLines = 1) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                        }

                        MainTabContent(
                            account = activeAccount,
                            currentTab = currentTab,
                            selectedCategory = selectedCategory,
                            subjectSearchQuery = subjectSearchQuery,
                            gradeLevel = gradeLevel,
                            exploredSubjects = exploredSubjects,
                            activeTeacherSubject = activeTeacherSubject,
                            teachingStyle = teachingStyle,
                            chatMessages = chatMessages,
                            teacherUiState = teacherUiState,
                            attachedBitmap = attachedBitmap,
                            examHistory = examHistory,
                            averageExamScore = averageExamScore,
                            browserUiState = browserUiState,
                            searchEngine = searchEngine,
                            bookmarks = bookmarks,
                            recentSearches = recentSearches,
                            onOpenLanguagePicker = { showLanguageDialog = true },
                            onOpenProfile = { showProfileDialog = true },
                            viewModel = viewModel,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                else -> {
                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                mainDestinations.forEach { dest ->
                                    val selected = currentTab == dest.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = { Text(dest.label, maxLines = 1) },
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        MainTabContent(
                            account = activeAccount,
                            currentTab = currentTab,
                            selectedCategory = selectedCategory,
                            subjectSearchQuery = subjectSearchQuery,
                            gradeLevel = gradeLevel,
                            exploredSubjects = exploredSubjects,
                            activeTeacherSubject = activeTeacherSubject,
                            teachingStyle = teachingStyle,
                            chatMessages = chatMessages,
                            teacherUiState = teacherUiState,
                            attachedBitmap = attachedBitmap,
                            examHistory = examHistory,
                            averageExamScore = averageExamScore,
                            browserUiState = browserUiState,
                            searchEngine = searchEngine,
                            bookmarks = bookmarks,
                            recentSearches = recentSearches,
                            onOpenLanguagePicker = { showLanguageDialog = true },
                            onOpenProfile = { showProfileDialog = true },
                            viewModel = viewModel,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        )
                    }
                }
            }
        }

        if (showLanguageDialog) {
            LanguagePickerDialog(
                currentLanguage = appLanguage,
                onSelectLanguage = viewModel::setAppLanguage,
                onDismiss = { showLanguageDialog = false }
            )
        }

        if (showProfileDialog) {
            ProfileDialog(
                account = activeAccount,
                currentLanguage = appLanguage,
                examsTaken = examHistory.size,
                averageScore = averageExamScore,
                exploredCount = exploredSubjects.size,
                onSelectLanguage = viewModel::setAppLanguage,
                onSignOut = viewModel::signOut,
                onDismiss = { showProfileDialog = false }
            )
        }
    }
}

@Composable
private fun MainTabContent(
    account: StudentAccount,
    currentTab: MainTab,
    selectedCategory: SubjectCategory?,
    subjectSearchQuery: String,
    gradeLevel: GradeLevel,
    exploredSubjects: Set<String>,
    activeTeacherSubject: AcademicSubject?,
    teachingStyle: TeachingStyle,
    chatMessages: List<ChatMessage>,
    teacherUiState: TeacherUiState,
    attachedBitmap: android.graphics.Bitmap?,
    examHistory: List<ExamAttemptResult>,
    averageExamScore: Int,
    browserUiState: BrowserUiState,
    searchEngine: SearchEngine,
    bookmarks: List<BookmarkItem>,
    recentSearches: List<String>,
    onOpenLanguagePicker: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: ScholarViewModel,
    modifier: Modifier = Modifier
) {
    when (currentTab) {
        MainTab.SUBJECTS -> {
            SubjectsHomeScreen(
                account = account,
                selectedCategory = selectedCategory,
                searchQuery = subjectSearchQuery,
                gradeLevel = gradeLevel,
                exploredSubjectIds = exploredSubjects,
                examsTakenCount = examHistory.size,
                averageExamScore = averageExamScore,
                onCategorySelected = viewModel::selectCategory,
                onSearchQueryChange = viewModel::updateSubjectSearch,
                onGradeLevelSelected = viewModel::setGradeLevel,
                onSubjectClick = viewModel::openSubjectDetail,
                onOpenTeacher = { viewModel.selectTab(MainTab.TEACHER) },
                onOpenExams = { viewModel.selectTab(MainTab.EXAMS) },
                onOpenBrowser = { viewModel.selectTab(MainTab.BROWSER) },
                onOpenLanguagePicker = onOpenLanguagePicker,
                onOpenProfile = onOpenProfile,
                onSearchInBrowser = { query -> viewModel.submitOmnibox(query) },
                onAskTeacherDirect = { query -> viewModel.openTeacherWithTopic(null, query) },
                modifier = modifier
            )
        }
        MainTab.TEACHER -> {
            AiTeacherScreen(
                activeSubject = activeTeacherSubject,
                gradeLevel = gradeLevel,
                teachingStyle = teachingStyle,
                messages = chatMessages,
                uiState = teacherUiState,
                attachedBitmap = attachedBitmap,
                onSelectSubject = viewModel::setActiveTeacherSubject,
                onSelectTeachingStyle = viewModel::setTeachingStyle,
                onSendPrompt = viewModel::sendTeacherPrompt,
                onAttachImageUri = viewModel::attachImageFromUri,
                onClearAttachedImage = viewModel::clearAttachedImage,
                onClearConversation = viewModel::clearConversation,
                onDismissError = viewModel::clearTeacherError,
                onSearchInBrowser = { query -> viewModel.submitOmnibox(query) },
                onStartQuiz = viewModel::startQuiz,
                modifier = modifier
            )
        }
        MainTab.EXAMS -> {
            ExamCenterScreen(
                examHistory = examHistory,
                gradeLevel = gradeLevel,
                defaultSubject = activeTeacherSubject ?: SubjectCatalog.allSubjects.first(),
                onStartExam = viewModel::startExam,
                onOpenPastResult = viewModel::openPastExamResult,
                modifier = modifier
            )
        }
        MainTab.BROWSER -> {
            InAppBrowserScreen(
                browserState = browserUiState,
                searchEngine = searchEngine,
                bookmarks = bookmarks,
                recentSearches = recentSearches,
                onSelectSearchEngine = viewModel::setSearchEngine,
                onOmniboxChange = viewModel::updateOmniboxDraft,
                onSubmitOmnibox = { input -> viewModel.submitOmnibox(input) },
                onOpenUrl = viewModel::openUrlInBrowser,
                onShowPortalHome = viewModel::showBrowserPortalHome,
                onToggleBookmark = viewModel::toggleCurrentPageBookmark,
                onRemoveBookmark = viewModel::removeBookmark,
                onClearRecentSearches = viewModel::clearRecentSearches,
                onWebPageStarted = viewModel::onWebPageStarted,
                onWebPageFinished = viewModel::onWebPageFinished,
                onWebProgressChanged = viewModel::onWebProgressChanged,
                onConsumePendingUrl = viewModel::consumePendingBrowserUrl,
                onExplainPageWithAi = viewModel::explainBrowserPageWithAi,
                modifier = modifier
            )
        }
    }
}
