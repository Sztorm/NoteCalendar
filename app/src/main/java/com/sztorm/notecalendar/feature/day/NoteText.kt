package com.sztorm.notecalendar.feature.day

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.TextUnit
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownColor
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.MarkdownColors
import com.mikepenz.markdown.model.MarkdownTypography
import com.mikepenz.markdown.model.rememberMarkdownState
import com.sztorm.notecalendar.feature.settings.notes.NoteDisplayMode

@Composable
fun NoteText(
    text: TextFieldValue,
    onTextChange: (TextFieldValue) -> Unit,
    displayMode: NoteDisplayMode,
    readOnly: Boolean,
    modifier: Modifier = Modifier,
    markdownTextScrollState: ScrollState? = rememberScrollState(),
    fontSize: TextUnit = MaterialTheme.typography.bodyLarge.fontSize,
    lineHeight: TextUnit = MaterialTheme.typography.bodyLarge.lineHeight,
    markdownTypography: MarkdownTypography = markdownTypography(),
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    cursorColor: Color = MaterialTheme.colorScheme.secondary,
    markdownColors: MarkdownColors = markdownColor()
) {
    if (!readOnly || displayMode == NoteDisplayMode.PlainText) {
        BasicTextField(
            value = text,
            onValueChange = onTextChange,
            readOnly = readOnly,
            textStyle = TextStyle(
                color = textColor,
                fontSize = fontSize,
                lineHeight = lineHeight
            ),
            cursorBrush = SolidColor(cursorColor),
            modifier = modifier
        )
    } else {
        Markdown(
            markdownState = rememberMarkdownState(
                content = text.text,
                lookupLinks = false
            ),
            colors = markdownColors,
            typography = markdownTypography,
            modifier =
                if (markdownTextScrollState == null) modifier
                else modifier.verticalScroll(markdownTextScrollState)
        )
    }
}