package com.sztorm.notecalendar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.DefaultMarkdownTypography
import com.mikepenz.markdown.model.MarkdownTypography

@Composable
fun scaledMarkdownTypography(
    fontScale: Float,
    lineHeightScale: Float,
): MarkdownTypography {
    fun TextStyle.scaled() = this.copy(
        fontSize = this.fontSize * fontScale,
        lineHeight = this.lineHeight * lineHeightScale
    )

    val text = MaterialTheme.typography.bodyLarge.scaled()

    return DefaultMarkdownTypography(
        h1 = MaterialTheme.typography.displayLarge.scaled(),
        h2 = MaterialTheme.typography.displayMedium.scaled(),
        h3 = MaterialTheme.typography.displaySmall.scaled(),
        h4 = MaterialTheme.typography.headlineMedium.scaled(),
        h5 = MaterialTheme.typography.headlineSmall.scaled(),
        h6 = MaterialTheme.typography.titleLarge.scaled(),
        text = text,
        code = MaterialTheme.typography.bodyMedium
            .copy(fontFamily = FontFamily.Monospace)
            .scaled(),
        inlineCode = text
            .copy(fontFamily = FontFamily.Monospace)
            .scaled(),
        quote = (MaterialTheme.typography.bodyMedium + SpanStyle(fontStyle = FontStyle.Italic))
            .scaled(),
        paragraph = MaterialTheme.typography.bodyLarge.scaled(),
        ordered = MaterialTheme.typography.bodyLarge.scaled(),
        bullet = MaterialTheme.typography.bodyLarge.scaled(),
        list = MaterialTheme.typography.bodyLarge.scaled(),
        textLink = TextLinkStyles(
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold,
                textDecoration = TextDecoration.Underline
            ).scaled()
                .toSpanStyle()
        ),
        table = text,
    )
}

@Composable
fun tooltipMarkdownTypography() = markdownTypography(
    text = MaterialTheme.typography.bodyMedium,
    paragraph = MaterialTheme.typography.bodyMedium
)