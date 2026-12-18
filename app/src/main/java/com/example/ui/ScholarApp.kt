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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.QuizUiState
import com.example.ui.screens.AiTeacherScreen
import com.example.ui.screens.InAppBrowserScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SubjectDetailScreen
import com.example.ui.screens.SubjectsHomeScreen

private data class NavDestinationItem(
    val tab: MainTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val mainDestinations = listOf(
    NavDestinationItem(
        tab = MainTab.SUBJECTS,
        labelRes = R.string.nav_subjects,
        selectedIcon = Icons.Filled.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_tab_subjects"
    ),
    NavDestinationItem(
        tab = MainTab.TEACHER,
        labelRes = R.string.nav_teacher,
        selectedIcon = Icons.Filled.AutoAwesome,
        unselectedIcon = Icons.Outlined.AutoAwesome,
        testTag = "nav_tab_teacher"
    ),
    NavDestinationItem(
        tab = MainTab.BROWSER,
        labelRes = R.string.nav_browser,
        selectedIcon = Icons.Filled.TravelExplore,
        unselectedIcon = Icons.Outlined.TravelExplore,
        testTag = "nav_tab_browser"
    )
)

@Composable
fun ScholarApp(
    viewModel: ScholarViewModel = viewModel()
) {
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

    val browserUiState by viewModel.browserUiState.collectAsStateWithLifecycle()
    val searchEngine by viewModel.searchEngine.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val recentSearches by viewModel.recentSearches.collectAsStateWithLifecycle()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        when {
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
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    MainTabContent(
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
                        browserUiState = browserUiState,
                        searchEngine = searchEngine,
                        bookmarks = bookmarks,
                        recentSearches = recentSearches,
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
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    MainTabContent(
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
                        browserUiState = browserUiState,
                        searchEngine = searchEngine,
                        bookmarks = bookmarks,
                        recentSearches = recentSearches,
                        viewModel = viewModel,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
private fun MainTabContent(
    currentTab: MainTab,
    selectedCategory: com.example.model.SubjectCategory?,
    subjectSearchQuery: String,
    gradeLevel: com.example.model.GradeLevel,
    exploredSubjects: Set<String>,
    activeTeacherSubject: com.example.model.AcademicSubject?,
    teachingStyle: com.example.model.TeachingStyle,
    chatMessages: List<com.example.model.ChatMessage>,
    teacherUiState: com.example.model.TeacherUiState,
    attachedBitmap: android.graphics.Bitmap?,
    browserUiState: BrowserUiState,
    searchEngine: com.example.model.SearchEngine,
    bookmarks: List<com.example.model.BookmarkItem>,
    recentSearches: List<String>,
    viewModel: ScholarViewModel,
    modifier: Modifier = Modifier
) {
    when (currentTab) {
        MainTab.SUBJECTS -> {
            SubjectsHomeScreen(
                selectedCategory = selectedCategory,
                searchQuery = subjectSearchQuery,
                gradeLevel = gradeLevel,
                exploredSubjectIds = exploredSubjects,
                onCategorySelected = viewModel::selectCategory,
                onSearchQueryChange = viewModel::updateSubjectSearch,
                onGradeLevelSelected = viewModel::setGradeLevel,
                onSubjectClick = viewModel::openSubjectDetail,
                onOpenTeacher = { viewModel.selectTab(MainTab.TEACHER) },
                onOpenBrowser = { viewModel.selectTab(MainTab.BROWSER) },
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
