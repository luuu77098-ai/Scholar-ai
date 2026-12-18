package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Biotech
import androidx.compose.material.icons.outlined.Brush
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.HistoryEdu
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.model.SubjectIconType
import com.example.ui.theme.MonoFontFamily

fun subjectIconFor(type: SubjectIconType): ImageVector = when (type) {
    SubjectIconType.MATH -> Icons.Outlined.Calculate
    SubjectIconType.PHYSICS -> Icons.Outlined.AutoAwesome
    SubjectIconType.CHEMISTRY -> Icons.Outlined.Science
    SubjectIconType.BIOLOGY -> Icons.Outlined.Biotech
    SubjectIconType.COMPUTER_SCIENCE -> Icons.Outlined.Code
    SubjectIconType.ASTRONOMY -> Icons.Outlined.RocketLaunch
    SubjectIconType.HISTORY -> Icons.Outlined.HistoryEdu
    SubjectIconType.GEOGRAPHY -> Icons.Outlined.Public
    SubjectIconType.LITERATURE -> Icons.Outlined.MenuBook
    SubjectIconType.PHILOSOPHY -> Icons.Outlined.Lightbulb
    SubjectIconType.ECONOMICS -> Icons.Outlined.ShowChart
    SubjectIconType.PSYCHOLOGY -> Icons.Outlined.Psychology
    SubjectIconType.CIVICS -> Icons.Outlined.Gavel
    SubjectIconType.LANGUAGE_SPANISH,
    SubjectIconType.LANGUAGE_FRENCH,
    SubjectIconType.LANGUAGE_MANDARIN,
    SubjectIconType.LANGUAGE_JAPANESE,
    SubjectIconType.LANGUAGE_BENGALI,
    SubjectIconType.LANGUAGE_URDU,
    SubjectIconType.LANGUAGE_PERSIAN,
    SubjectIconType.ARABIC_LANGUAGE -> Icons.Outlined.Translate
    SubjectIconType.ENGLISH_RHETORIC,
    SubjectIconType.ARABIC_GRAMMAR -> Icons.Outlined.EditNote
    SubjectIconType.ARABIC_RHETORIC -> Icons.Outlined.Lightbulb
    SubjectIconType.ARABIC_LITERATURE -> Icons.Outlined.MenuBook
    SubjectIconType.ARABIC_CALLIGRAPHY -> Icons.Outlined.Brush
    SubjectIconType.QURAN_TAJWEED -> Icons.Outlined.AutoStories
    SubjectIconType.ISLAMIC_STUDIES -> Icons.Outlined.AccountBalance
    SubjectIconType.ARAB_HISTORY -> Icons.Outlined.HistoryEdu
    SubjectIconType.ARABIC_DIALECTS -> Icons.Outlined.Forum
    SubjectIconType.MUSIC -> Icons.Outlined.MusicNote
    SubjectIconType.ART_HISTORY -> Icons.Outlined.Palette
    SubjectIconType.FINANCE -> Icons.Outlined.AttachMoney
}

@Composable
fun FormattedStudyText(
    text: String,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    codeBackgroundColor: Color = MaterialTheme.colorScheme.surfaceVariant,
    modifier: Modifier = Modifier
) {
    val lines = remember(text) { text.lines() }
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        lines.forEach { rawLine ->
            val trimmed = rawLine.trim()
            when {
                trimmed.isEmpty() -> {
                    Spacer(modifier = Modifier.padding(top = 2.dp))
                }
                trimmed.startsWith("### ") -> {
                    Text(
                        text = parseInlineStyles(trimmed.removePrefix("### ").trim(), codeBackgroundColor),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                trimmed.startsWith("## ") -> {
                    Text(
                        text = parseInlineStyles(trimmed.removePrefix("## ").trim(), codeBackgroundColor),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                trimmed.startsWith("# ") -> {
                    Text(
                        text = parseInlineStyles(trimmed.removePrefix("# ").trim(), codeBackgroundColor),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "•",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = parseInlineStyles(trimmed.drop(2).trim(), codeBackgroundColor),
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor
                        )
                    }
                }
                else -> {
                    Text(
                        text = parseInlineStyles(rawLine, codeBackgroundColor),
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor
                    )
                }
            }
        }
    }
}

private fun parseInlineStyles(input: String, codeBg: Color): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        while (i < input.length) {
            when {
                input.startsWith("**", i) -> {
                    val end = input.indexOf("**", i + 2)
                    if (end > i + 2) {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(input.substring(i + 2, end))
                        }
                        i = end + 2
                    } else {
                        append("**")
                        i += 2
                    }
                }
                input[i] == '`' -> {
                    val end = input.indexOf('`', i + 1)
                    if (end > i + 1) {
                        withStyle(
                            SpanStyle(
                                fontFamily = MonoFontFamily,
                                background = codeBg
                            )
                        ) {
                            append(" ${input.substring(i + 1, end)} ")
                        }
                        i = end + 1
                    } else {
                        append('`')
                        i += 1
                    }
                }
                else -> {
                    append(input[i])
                    i += 1
                }
            }
        }
    }
}
