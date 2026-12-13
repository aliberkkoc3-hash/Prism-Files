package com.prismfiles.app.backend

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import com.prismfiles.app.ui.PrismTheme

object SyntaxHighlighter {
    private val keywords = setOf(
        "fun", "val", "var", "class", "object", "interface", "if", "else", "when",
        "for", "while", "return", "import", "package", "true", "false", "null",
        "def", "print", "from", "as", "try", "catch", "except", "async", "await",
        "function", "const", "let", "echo", "fi", "then", "do", "done", "public", "private"
    )

    fun highlight(code: String): AnnotatedString = buildAnnotatedString {
        append(code)

        // 1. Yorum satırları (// veya #)
        Regex("(//.*|#.*)").findAll(code).forEach { match ->
            addStyle(SpanStyle(color = PrismTheme.TextDim), match.range.first, match.range.last + 1)
        }

        // 2. String ifadeler ("..." veya '...')
        Regex("(\".*?\"|'.*?')").findAll(code).forEach { match ->
            addStyle(SpanStyle(color = PrismTheme.NeonGreen), match.range.first, match.range.last + 1)
        }

        // 3. Sayılar
        Regex("\\b\\d+(\\.\\d+)?\\b").findAll(code).forEach { match ->
            addStyle(SpanStyle(color = PrismTheme.NeonAmber), match.range.first, match.range.last + 1)
        }

        // 4. Anahtar Kelimeler (Keywords)
        Regex("\\b[a-zA-Z_]+\\b").findAll(code).forEach { match ->
            if (match.value in keywords) {
                addStyle(
                    SpanStyle(color = PrismTheme.NeonPink, fontWeight = FontWeight.Bold),
                    match.range.first,
                    match.range.last + 1
                )
            }
        }

        // 5. Fonksiyon çağrıları (kelime() )
        Regex("\\b([a-zA-Z_][a-zA-Z0-9_]*)\\s*(?=\\()").findAll(code).forEach { match ->
            if (match.value !in keywords) {
                addStyle(SpanStyle(color = PrismTheme.NeonCyan), match.range.first, match.range.last + 1)
            }
        }
    }
}
