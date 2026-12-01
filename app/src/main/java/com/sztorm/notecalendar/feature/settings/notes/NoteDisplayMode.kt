package com.sztorm.notecalendar.feature.settings.notes

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.sztorm.notecalendar.R

enum class NoteDisplayMode { PlainText, Markdown }

@Composable
@ReadOnlyComposable
fun NoteDisplayMode.getLocalizedName() = when (this) {
    NoteDisplayMode.PlainText -> stringResource(R.string.Settings_Notes_DisplayMode_PlainText)
    NoteDisplayMode.Markdown -> "Markdown"
}

@Composable
@ReadOnlyComposable
fun NoteDisplayMode.getLocalizedSummary() = when (this) {
    NoteDisplayMode.PlainText -> null
    NoteDisplayMode.Markdown -> stringResource(R.string.Settings_Notes_DisplayMode_Markdown_Summary)
}