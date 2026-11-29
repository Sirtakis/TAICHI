package com.example.ui.components

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle

@Composable
fun RichFormattedText(
    markdownText: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = MaterialTheme.colorScheme.onSurface,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    val annotated = remember(markdownText, color, accentColor) {
        buildAnnotatedString {
            val lines = markdownText.replace("\r\n", "\n").split("\n")
            lines.forEachIndexed { idx, rawLine ->
                val trimmed = rawLine.trimStart()
                val formattedLine = when {
                    trimmed.startsWith("- ") -> "• ${trimmed.drop(2)}"
                    trimmed.startsWith("* ") -> "• ${trimmed.drop(2)}"
                    else -> rawLine
                }
                appendFormattedInline(formattedLine, color, accentColor)
                if (idx < lines.lastIndex) append("\n")
            }
        }
    }
    Text(
        text = annotated,
        modifier = modifier,
        style = style.copy(color = color),
    )
}

private fun androidx.compose.ui.text.AnnotatedString.Builder.appendFormattedInline(
    line: String,
    baseColor: Color,
    accentColor: Color,
) {
    var i = 0
    while (i < line.length) {
        if (i + 1 < line.length && line[i] == '*' && line[i + 1] == '*') {
            val end = line.indexOf("**", startIndex = i + 2)
            if (end != -1) {
                val inner = line.substring(i + 2, end)
                val isBreathCue = inner.contains("Einatmen", ignoreCase = true) ||
                    inner.contains("Ausatmen", ignoreCase = true)
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Bold,
                        color = if (isBreathCue) accentColor else baseColor
                    )
                ) {
                    append(inner)
                }
                i = end + 2
                continue
            }
        }
        if (line[i] == '*') {
            val end = line.indexOf('*', startIndex = i + 1)
            if (end != -1) {
                val inner = line.substring(i + 1, end)
                withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = baseColor)) {
                    append(inner)
                }
                i = end + 1
                continue
            }
        }
        append(line[i])
        i++
    }
}
