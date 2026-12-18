package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.TravelExplore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SubjectCatalog
import com.example.export.StudyNotesExporter
import com.example.localization.LocalAppStrings
import com.example.model.AcademicSubject
import com.example.model.ChatMessage
import com.example.model.GradeLevel
import com.example.model.MessageRole
import com.example.model.TeacherUiState
import com.example.model.TeachingStyle
import com.example.ui.components.subjectIconFor
import kotlinx.coroutines.launch

@Composable
fun AiTeacherScreen(
    activeSubject: AcademicSubject?,
    gradeLevel: GradeLevel,
    teachingStyle: TeachingStyle,
    messages: List<ChatMessage>,
    uiState: TeacherUiState,
    attachedBitmap: Bitmap?,
    onSelectSubject: (AcademicSubject?) -> Unit,
    onSelectTeachingStyle: (TeachingStyle) -> Unit,
    onSendPrompt: (String) -> Unit,
    onAttachImageUri: (android.net.Uri) -> Unit,
    onClearAttachedImage: () -> Unit,
    onClearConversation: () -> Unit,
    onDismissError: () -> Unit,
    onSearchInBrowser: (String) -> Unit,
    onStartQuiz: (AcademicSubject, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val coroutineScope = rememberCoroutineScope()
    var showSubjectPicker by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var exportStatusMessage by remember { mutableStateOf<String?>(null) }
    var exportStatusIsError by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAttachImageUri(uri)
        }
    }

    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val result = StudyNotesExporter.exportAsPdf(
                    context = context,
                    uri = uri,
                    messages = messages,
                    subjectName = activeSubject?.name,
                    gradeLevel = gradeLevel
                )
                exportStatusIsError = result.isFailure
                exportStatusMessage = if (result.isSuccess) {
                    "Study notes saved as PDF."
                } else {
                    result.exceptionOrNull()?.localizedMessage ?: "Failed to export PDF."
                }
            }
        }
    }

    val createTxtLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val result = StudyNotesExporter.exportAsText(
                    context = context,
                    uri = uri,
                    messages = messages,
                    subjectName = activeSubject?.name,
                    gradeLevel = gradeLevel
                )
                exportStatusIsError = result.isFailure
                exportStatusMessage = if (result.isSuccess) {
                    "Study notes saved as text file."
                } else {
                    result.exceptionOrNull()?.localizedMessage ?: "Failed to export text file."
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Teacher Studio Header
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_ai_teacher_avatar),
                            contentDescription = stringResource(R.string.cd_teacher_avatar),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                        )
                        Column {
                            Text(
                                text = strings.teacherTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${strings.gradeShortName(gradeLevel)} • ${strings.styleName(teachingStyle)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Surface(
                            onClick = { showSubjectPicker = true },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.testTag("teacher_subject_picker")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = activeSubject?.name ?: strings.allSubjectsLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Outlined.ExpandMore,
                                    contentDescription = stringResource(R.string.cd_switch_subject),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { showExportDialog = true },
                            enabled = messages.any { it.text.isNotBlank() },
                            modifier = Modifier.testTag("teacher_export_notes")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Download,
                                contentDescription = stringResource(R.string.cd_export_notes)
                            )
                        }

                        IconButton(
                            onClick = onClearConversation,
                            modifier = Modifier.testTag("teacher_new_chat")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = strings.newChat
                            )
                        }
                    }
                }

                // Teaching Style Selector Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TeachingStyle.entries.forEach { style ->
                        FilterChip(
                            selected = teachingStyle == style,
                            onClick = { onSelectTeachingStyle(style) },
                            label = { Text(strings.styleName(style), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
            }
        }

        // Export Confirmation / Status Banner
        AnimatedVisibility(visible = exportStatusMessage != null) {
            Surface(
                color = if (exportStatusIsError) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.secondaryContainer
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = if (exportStatusIsError) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.secondary
                        },
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = exportStatusMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { exportStatusMessage = null }) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Dismiss export notice",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Conversation UI delegated to ChatScreen
        ChatScreen(
            messages = messages,
            uiState = uiState,
            onSendQuery = onSendPrompt,
            modifier = Modifier.weight(1f),
            starterPrompts = activeSubject?.starterQuestions.orEmpty(),
            starterPromptsTitle = activeSubject?.let { "Try asking about ${it.name}:" },
            attachedBitmap = attachedBitmap,
            onAttachImageClick = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onClearAttachedImage = onClearAttachedImage,
            onRetryLastQuery = onSendPrompt,
            onDismissError = onDismissError,
            messageActions = { message ->
                if (message.role == MessageRole.TEACHER && !message.isStreaming && message.id != "welcome") {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val searchQuery = message.suggestedSearchQuery ?: message.subjectName ?: "Study topic"
                        AssistChip(
                            onClick = { onSearchInBrowser(searchQuery) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.TravelExplore,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(strings.researchInBrowser) }
                        )

                        if (activeSubject != null) {
                            AssistChip(
                                onClick = {
                                    onStartQuiz(
                                        activeSubject,
                                        activeSubject.topics.firstOrNull() ?: activeSubject.name
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Quiz,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(strings.quizMe) }
                            )
                        }
                    }
                }
            }
        )
    }

    if (showSubjectPicker) {
        SubjectPickerDialog(
            activeSubject = activeSubject,
            onSelect = {
                onSelectSubject(it)
                showSubjectPicker = false
            },
            onDismiss = { showSubjectPicker = false }
        )
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            title = { Text(strings.exportNotesTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = strings.exportNotesSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            showExportDialog = false
                            createPdfLauncher.launch(
                                StudyNotesExporter.buildSuggestedFileName(activeSubject?.name, "pdf")
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("export_pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PictureAsPdf,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.exportAsPdf)
                    }
                    OutlinedButton(
                        onClick = {
                            showExportDialog = false
                            createTxtLauncher.launch(
                                StudyNotesExporter.buildSuggestedFileName(activeSubject?.name, "txt")
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("export_txt_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Description,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.exportAsText)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@Composable
private fun SubjectPickerDialog(
    activeSubject: AcademicSubject?,
    onSelect: (AcademicSubject?) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.selectSubject) },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                item {
                    ListItemRow(
                        title = strings.allSubjectsLabel,
                        subtitle = strings.heroSubtitle,
                        selected = activeSubject == null,
                        onClick = { onSelect(null) }
                    )
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                }
                items(SubjectCatalog.allSubjects) { subject ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (activeSubject?.id == subject.id) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surface
                                }
                            )
                            .clickable { onSelect(subject) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = subjectIconFor(subject.iconType),
                            contentDescription = null,
                            tint = subject.category.accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = subject.name,
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = strings.categoryName(subject.category),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.close)
            }
        }
    )
}

@Composable
private fun ListItemRow(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.titleSmall)
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
