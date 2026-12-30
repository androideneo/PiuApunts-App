package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalPiuExtras
import com.example.ui.theme.PiuTurquoise

private sealed interface FormattedBlock {
    data class Heading(val level: Int, val text: String) : FormattedBlock
    data class Paragraph(val text: String) : FormattedBlock
    data class BulletItem(val indentLevel: Int, val marker: String, val text: String) : FormattedBlock
    data class NumberedItem(val indentLevel: Int, val number: String, val text: String) : FormattedBlock
    data class MathBlock(val latex: String) : FormattedBlock
    data class CodeBlock(val language: String, val code: String) : FormattedBlock
    data class TableBlock(val headers: List<String>, val rows: List<List<String>>) : FormattedBlock
    data class QuoteBlock(val text: String) : FormattedBlock
    data object Divider : FormattedBlock
}

/**
 * Renders Catalan AI output with clean Markdown formatting (bold, italic, headings, lists,
 * tables, quotes, code blocks) and human-readable mathematical equations ($$...$$, \[...\],
 * $...$, \(...\)) converted to crisp Unicode mathematical typography.
 */
@Composable
fun AiFormattedText(
    rawText: String,
    modifier: Modifier = Modifier,
    textColor: Color = MaterialTheme.colorScheme.onSurface,
    baseStyle: TextStyle = MaterialTheme.typography.bodyMedium
) {
    val extras = LocalPiuExtras.current
    val blocks = remember(rawText) { parseMarkdownAndMath(rawText) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is FormattedBlock.Heading -> {
                    val style = when (block.level) {
                        1 -> MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                        2 -> MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        else -> MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = buildInlineFormattedText(block.text, textColor, extras.isDark),
                        style = style,
                        color = if (block.level <= 2) textColor else textColor.copy(alpha = 0.92f)
                    )
                }

                is FormattedBlock.Paragraph -> {
                    Text(
                        text = buildInlineFormattedText(block.text, textColor, extras.isDark),
                        style = baseStyle,
                        color = textColor,
                        lineHeight = (baseStyle.lineHeight.value.takeIf { it > 0 } ?: 21f).sp
                    )
                }

                is FormattedBlock.BulletItem -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = (block.indentLevel * 14).dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = if (block.indentLevel == 0) "•" else "◦",
                            style = baseStyle.copy(fontWeight = FontWeight.Bold),
                            color = PiuTurquoise,
                            modifier = Modifier.width(16.dp)
                        )
                        Text(
                            text = buildInlineFormattedText(block.text, textColor, extras.isDark),
                            style = baseStyle,
                            color = textColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                is FormattedBlock.NumberedItem -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = (block.indentLevel * 14).dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "${block.number}.",
                            style = baseStyle.copy(fontWeight = FontWeight.SemiBold),
                            color = PiuTurquoise,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(
                            text = buildInlineFormattedText(block.text, textColor, extras.isDark),
                            style = baseStyle,
                            color = textColor,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                is FormattedBlock.MathBlock -> {
                    val pretty = remember(block.latex) { latexToPrettyUnicode(block.latex) }
                    val bgColor = if (extras.isDark) Color(0xFF1F2B3E) else extras.skySoft.copy(alpha = 0.65f)
                    val borderColor = if (extras.isDark) Color(0xFF395070) else PiuTurquoise.copy(alpha = 0.35f)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = bgColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = pretty,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 17.sp,
                                    letterSpacing = 0.3.sp
                                ),
                                color = if (extras.isDark) Color(0xFFEBF3FF) else Color(0xFF16243D)
                            )
                        }
                    }
                }

                is FormattedBlock.CodeBlock -> {
                    val bg = if (extras.isDark) Color(0xFF151922) else Color(0xFFF0F2F6)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = bg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (block.language.isNotBlank()) {
                                Text(
                                    text = block.language.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                            }
                            Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                                Text(
                                    text = block.code,
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                    color = textColor
                                )
                            }
                        }
                    }
                }

                is FormattedBlock.QuoteBlock -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(extras.yellowSoft.copy(alpha = if (extras.isDark) 0.18f else 0.55f))
                            .padding(end = 10.dp, top = 8.dp, bottom = 8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(22.dp)
                                .background(extras.yellowAccent)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = buildInlineFormattedText(block.text, textColor, extras.isDark),
                            style = baseStyle.copy(fontStyle = FontStyle.Italic),
                            color = textColor
                        )
                    }
                }

                is FormattedBlock.TableBlock -> {
                    val border = MaterialTheme.colorScheme.outlineVariant
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, border, RoundedCornerShape(10.dp))
                            .horizontalScroll(rememberScrollState())
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .background(extras.turquoiseSoft.copy(alpha = if (extras.isDark) 0.25f else 0.6f))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                block.headers.forEach { h ->
                                    Text(
                                        text = buildInlineFormattedText(h, textColor, extras.isDark),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = textColor,
                                        modifier = Modifier.width(110.dp)
                                    )
                                }
                            }
                            block.rows.forEachIndexed { idx, row ->
                                if (idx > 0) HorizontalDivider(color = border.copy(alpha = 0.6f))
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    row.forEach { cell ->
                                        Text(
                                            text = buildInlineFormattedText(cell, textColor, extras.isDark),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = textColor,
                                            modifier = Modifier.width(110.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                FormattedBlock.Divider -> {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

private val HEADING_REGEX = Regex("^(#{1,4})\\s+(.+)$")
private val BULLET_REGEX = Regex("^(\\s*)([-*•])\\s+(.+)$")
private val NUMBERED_REGEX = Regex("^(\\s*)(\\d+)[.)]\\s+(.+)$")
private val DIVIDER_REGEX = Regex("^([-*_]{3,})\\s*$")

private fun parseMarkdownAndMath(raw: String): List<FormattedBlock> {
    val lines = raw.replace("\r\n", "\n").lines()
    val result = mutableListOf<FormattedBlock>()
    var i = 0

    while (i < lines.size) {
        val line = lines[i]
        val trimmed = line.trim()

        if (trimmed.isEmpty()) {
            i++
            continue
        }

        // Fenced code block ```...```
        if (trimmed.startsWith("```")) {
            val lang = trimmed.removePrefix("```").trim()
            val codeBuf = mutableListOf<String>()
            i++
            while (i < lines.size && !lines[i].trim().startsWith("```")) {
                codeBuf.add(lines[i])
                i++
            }
            if (i < lines.size) i++
            result.add(FormattedBlock.CodeBlock(lang, codeBuf.joinToString("\n")))
            continue
        }

        // Block math $$ ... $$ (single-line or multi-line)
        if (trimmed.startsWith("$$")) {
            if (trimmed.length > 2 && trimmed.endsWith("$$")) {
                val inner = trimmed.removePrefix("$$").removeSuffix("$$").trim()
                if (inner.isNotEmpty()) result.add(FormattedBlock.MathBlock(inner))
                i++
                continue
            }
            val mathBuf = mutableListOf<String>()
            val firstRest = trimmed.removePrefix("$$").trim()
            if (firstRest.isNotEmpty()) mathBuf.add(firstRest)
            i++
            while (i < lines.size && !lines[i].trim().endsWith("$$") && lines[i].trim() != "$$") {
                mathBuf.add(lines[i].trim())
                i++
            }
            if (i < lines.size) {
                val endPart = lines[i].trim().removeSuffix("$$").trim()
                if (endPart.isNotEmpty()) mathBuf.add(endPart)
                i++
            }
            if (mathBuf.isNotEmpty()) result.add(FormattedBlock.MathBlock(mathBuf.joinToString("\n")))
            continue
        }

        // Block math \[ ... \]
        if (trimmed.startsWith("\\[")) {
            if (trimmed.endsWith("\\]")) {
                val inner = trimmed.removePrefix("\\[").removeSuffix("\\]").trim()
                if (inner.isNotEmpty()) result.add(FormattedBlock.MathBlock(inner))
                i++
                continue
            }
            val mathBuf = mutableListOf<String>()
            val firstRest = trimmed.removePrefix("\\[").trim()
            if (firstRest.isNotEmpty()) mathBuf.add(firstRest)
            i++
            while (i < lines.size && !lines[i].trim().endsWith("\\]")) {
                mathBuf.add(lines[i].trim())
                i++
            }
            if (i < lines.size) {
                val endPart = lines[i].trim().removeSuffix("\\]").trim()
                if (endPart.isNotEmpty()) mathBuf.add(endPart)
                i++
            }
            if (mathBuf.isNotEmpty()) result.add(FormattedBlock.MathBlock(mathBuf.joinToString("\n")))
            continue
        }

        // Markdown table
        if (trimmed.startsWith("|") && trimmed.contains("|") && i + 1 < lines.size && lines[i + 1].trim().contains("---")) {
            val headers = trimmed.trim('|').split("|").map { it.trim() }
            i += 2 // skip separator line
            val rows = mutableListOf<List<String>>()
            while (i < lines.size && lines[i].trim().startsWith("|")) {
                rows.add(lines[i].trim().trim('|').split("|").map { it.trim() })
                i++
            }
            result.add(FormattedBlock.TableBlock(headers, rows))
            continue
        }

        // Divider
        if (DIVIDER_REGEX.matches(trimmed)) {
            result.add(FormattedBlock.Divider)
            i++
            continue
        }

        // Heading
        HEADING_REGEX.matchEntire(trimmed)?.let { m ->
            result.add(FormattedBlock.Heading(m.groupValues[1].length, m.groupValues[2].trim()))
            i++
            continue
        }

        // Blockquote
        if (trimmed.startsWith(">")) {
            val quoteText = trimmed.removePrefix(">").trim()
            result.add(FormattedBlock.QuoteBlock(quoteText))
            i++
            continue
        }

        // Bullet list item
        BULLET_REGEX.matchEntire(line)?.let { m ->
            val indent = (m.groupValues[1].length / 2).coerceAtMost(3)
            result.add(FormattedBlock.BulletItem(indent, m.groupValues[2], m.groupValues[3].trim()))
            i++
            continue
        }

        // Numbered list item
        NUMBERED_REGEX.matchEntire(line)?.let { m ->
            val indent = (m.groupValues[1].length / 2).coerceAtMost(3)
            result.add(FormattedBlock.NumberedItem(indent, m.groupValues[2], m.groupValues[3].trim()))
            i++
            continue
        }

        // Standalone single-line inline equation that occupies whole line ($...$)
        if (trimmed.startsWith("$") && trimmed.endsWith("$") && trimmed.length > 2 && trimmed.indexOf('$', 1) == trimmed.lastIndex) {
            result.add(FormattedBlock.MathBlock(trimmed.removeSurrounding("$").trim()))
            i++
            continue
        }

        // Default paragraph (also merges contiguous plain lines without breaking single line breaks)
        result.add(FormattedBlock.Paragraph(trimmed))
        i++
    }

    return result
}

private fun buildInlineFormattedText(
    input: String,
    baseColor: Color,
    isDark: Boolean
): AnnotatedString {
    val mathBg = if (isDark) Color(0xFF223047) else Color(0xFFE7F2FB)
    val mathFg = if (isDark) Color(0xFFDCEBFF) else Color(0xFF16325C)
    val codeBg = if (isDark) Color(0xFF1A202C) else Color(0xFFECEFF4)

    // Pre-convert \( ... \) inline math delimiters into $ ... $ for single-pass parsing
    val text = input
        .replace("\\(", "$")
        .replace("\\)", "$")

    return buildAnnotatedString {
        var i = 0
        while (i < text.length) {
            // Bold + italic ***...***
            if (text.startsWith("***", i)) {
                val end = text.indexOf("***", i + 3)
                if (end != -1) {
                    val inner = text.substring(i + 3, end)
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic)) {
                        append(cleanNestedMath(inner))
                    }
                    i = end + 3
                    continue
                }
            }

            // Bold **...** or __...__
            if (text.startsWith("**", i) || text.startsWith("__", i)) {
                val delim = text.substring(i, i + 2)
                val end = text.indexOf(delim, i + 2)
                if (end != -1) {
                    val inner = text.substring(i + 2, end)
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = baseColor)) {
                        append(buildInlineFormattedText(inner, baseColor, isDark))
                    }
                    i = end + 2
                    continue
                } else {
                    // During streaming, render remaining bold cleanly instead of exposing raw **
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = baseColor)) {
                        append(cleanNestedMath(text.substring(i + 2)))
                    }
                    break
                }
            }

            // Inline math $...$
            if (text[i] == '$' && (i == 0 || text[i - 1] != '\\')) {
                val end = text.indexOf('$', i + 1)
                if (end != -1 && end > i + 1) {
                    val latex = text.substring(i + 1, end)
                    // Only treat as math if it doesn't look like currency (e.g. "$5 i $10")
                    val looksLikeCurrency = latex.all { it.isDigit() || it == '.' || it == ',' } && end - i <= 6
                    if (!looksLikeCurrency) {
                        val pretty = latexToPrettyUnicode(latex)
                        withStyle(
                            SpanStyle(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Medium,
                                background = mathBg,
                                color = mathFg
                            )
                        ) {
                            append(" $pretty ")
                        }
                        i = end + 1
                        continue
                    }
                }
            }

            // Inline code `...`
            if (text[i] == '`') {
                val end = text.indexOf('`', i + 1)
                if (end != -1) {
                    val code = text.substring(i + 1, end)
                    withStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            background = codeBg,
                            color = baseColor
                        )
                    ) {
                        append(" $code ")
                    }
                    i = end + 1
                    continue
                }
            }

            // Italic *...*
            if (text[i] == '*' && i + 1 < text.length && text[i + 1] != ' ' && text[i + 1] != '*') {
                val end = text.indexOf('*', i + 1)
                if (end != -1 && text[end - 1] != ' ') {
                    val inner = text.substring(i + 1, end)
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                        append(cleanNestedMath(inner))
                    }
                    i = end + 1
                    continue
                }
            }

            append(text[i])
            i++
        }
    }
}

private fun cleanNestedMath(segment: String): String {
    val sb = StringBuilder()
    var i = 0
    while (i < segment.length) {
        if (segment[i] == '$') {
            val end = segment.indexOf('$', i + 1)
            if (end != -1 && end > i + 1) {
                sb.append(latexToPrettyUnicode(segment.substring(i + 1, end)))
                i = end + 1
                continue
            }
        }
        sb.append(segment[i])
        i++
    }
    return sb.toString()
}

private val SUPERSCRIPT_MAP = mapOf(
    '0' to '⁰', '1' to '¹', '2' to '²', '3' to '³', '4' to '⁴',
    '5' to '⁵', '6' to '⁶', '7' to '⁷', '8' to '⁸', '9' to '⁹',
    '+' to '⁺', '-' to '⁻', '=' to '⁼', '(' to '⁽', ')' to '⁾',
    'n' to 'ⁿ', 'i' to 'ⁱ', 'x' to 'ˣ', 'y' to 'ʸ'
)

private val SUBSCRIPT_MAP = mapOf(
    '0' to '₀', '1' to '₁', '2' to '₂', '3' to '₃', '4' to '₄',
    '5' to '₅', '6' to '₆', '7' to '₇', '8' to '₈', '9' to '₉',
    '+' to '₊', '-' to '₋', '=' to '₌', '(' to '₍', ')' to '₎',
    'a' to 'ₐ', 'e' to 'ₑ', 'i' to 'ᵢ', 'n' to 'ₙ', 'o' to 'ₒ',
    'r' to 'ᵣ', 's' to 'ₛ', 't' to 'ₜ', 'x' to 'ₓ'
)

private val LATEX_COMMANDS = listOf(
    "\\leftrightarrow" to "↔",
    "\\Leftrightarrow" to "⇔",
    "\\rightarrow" to "→",
    "\\Rightarrow" to "⇒",
    "\\leftarrow" to "←",
    "\\Leftarrow" to "⇐",
    "\\approx" to "≈",
    "\\equiv" to "≡",
    "\\propto" to "∝",
    "\\times" to "×",
    "\\cdot" to "·",
    "\\div" to "÷",
    "\\pm" to "±",
    "\\mp" to "∓",
    "\\leq" to "≤",
    "\\geq" to "≥",
    "\\le" to "≤",
    "\\ge" to "≥",
    "\\neq" to "≠",
    "\\ne" to "≠",
    "\\infty" to "∞",
    "\\partial" to "∂",
    "\\nabla" to "∇",
    "\\sum" to "∑",
    "\\prod" to "∏",
    "\\int" to "∫",
    "\\forall" to "∀",
    "\\exists" to "∃",
    "\\notin" to "∉",
    "\\in" to "∈",
    "\\subset" to "⊂",
    "\\subseteq" to "⊆",
    "\\cup" to "∪",
    "\\cap" to "∩",
    "\\emptyset" to "∅",
    "\\degree" to "°",
    "\\circ" to "°",
    "\\angle" to "∠",
    "\\triangle" to "△",
    "\\perp" to "⊥",
    "\\parallel" to "∥",
    "\\therefore" to "∴",
    "\\because" to "∵",
    "\\ldots" to "…",
    "\\cdots" to "⋯",
    "\\to" to "→",
    "\\alpha" to "α",
    "\\beta" to "β",
    "\\gamma" to "γ",
    "\\delta" to "δ",
    "\\Delta" to "Δ",
    "\\epsilon" to "ε",
    "\\varepsilon" to "ε",
    "\\theta" to "θ",
    "\\lambda" to "λ",
    "\\Lambda" to "Λ",
    "\\mu" to "μ",
    "\\pi" to "π",
    "\\Pi" to "Π",
    "\\rho" to "ρ",
    "\\sigma" to "σ",
    "\\Sigma" to "Σ",
    "\\tau" to "τ",
    "\\phi" to "φ",
    "\\Phi" to "Φ",
    "\\omega" to "ω",
    "\\Omega" to "Ω",
    "\\left" to "",
    "\\right" to "",
    "\\quad" to "  ",
    "\\qquad" to "    ",
    "\\," to " ",
    "\\;" to " ",
    "\\!" to ""
)

/**
 * Converts common ESO/Batxillerat LaTeX expressions into clean, readable Unicode math.
 */
fun latexToPrettyUnicode(rawLatex: String): String {
    var s = rawLatex.trim()
        .replace("\\displaystyle", "")
        .replace("\\text{", "{")
        .replace("\\mathrm{", "{")
        .replace("\\mathbf{", "{")
        .replace("\\textbf{", "{")
        .replace("\\textit{", "{")

    // Unwrap \frac{num}{den} (handles nested braces cleanly)
    s = replaceFractions(s)
    // Unwrap \sqrt[n]{x} and \sqrt{x}
    s = replaceRoots(s)

    // Replace LaTeX commands
    for ((cmd, repl) in LATEX_COMMANDS) {
        s = s.replace(cmd, repl)
    }

    // Remove remaining simple \frac-like \bar / \vec wrappers cleanly
    s = s.replace(Regex("\\\\vec\\{([^}]*)\\}"), "$1⃗")
    s = s.replace(Regex("\\\\bar\\{([^}]*)\\}"), "$1̄")

    // Replace superscripts ^{...} and ^x
    s = replaceScripts(s, '^', SUPERSCRIPT_MAP, isSuper = true)
    // Replace subscripts _{...} and _x
    s = replaceScripts(s, '_', SUBSCRIPT_MAP, isSuper = false)

    // Clean any leftover braces or stray backslashes around known words
    s = s.replace("{", "").replace("}", "")
    s = s.replace("\\", "")
    // Normalize whitespace
    s = s.replace(Regex("[ \\t]{2,}"), " ").trim()
    return s
}

private fun extractBracedGroup(text: String, startIndex: Int): Pair<String, Int>? {
    if (startIndex >= text.length || text[startIndex] != '{') return null
    var depth = 0
    for (i in startIndex until text.length) {
        if (text[i] == '{') depth++
        else if (text[i] == '}') {
            depth--
            if (depth == 0) {
                return text.substring(startIndex + 1, i) to (i + 1)
            }
        }
    }
    return null
}

private fun replaceFractions(input: String): String {
    var current = input
    var guard = 0
    while ((current.contains("\\frac") || current.contains("\\dfrac")) && guard < 12) {
        guard++
        val token = if (current.contains("\\dfrac")) "\\dfrac" else "\\frac"
        val idx = current.indexOf(token)
        var cursor = idx + token.length
        while (cursor < current.length && current[cursor] == ' ') cursor++
        val numGroup = extractBracedGroup(current, cursor) ?: break
        var nextCursor = numGroup.second
        while (nextCursor < current.length && current[nextCursor] == ' ') nextCursor++
        val denGroup = extractBracedGroup(current, nextCursor) ?: break
        val num = numGroup.first.trim()
        val den = denGroup.first.trim()
        val numFormatted = if (num.length <= 2 && !num.contains(' ')) num else "($num)"
        val denFormatted = if (den.length <= 2 && !den.contains(' ')) den else "($den)"
        current = current.substring(0, idx) + "$numFormatted / $denFormatted" + current.substring(denGroup.second)
    }
    return current
}

private fun replaceRoots(input: String): String {
    var current = input
    var guard = 0
    while (current.contains("\\sqrt") && guard < 10) {
        guard++
        val idx = current.indexOf("\\sqrt")
        var cursor = idx + 5
        var degreePrefix = ""
        if (cursor < current.length && current[cursor] == '[') {
            val endBracket = current.indexOf(']', cursor + 1)
            if (endBracket != -1) {
                val deg = current.substring(cursor + 1, endBracket).trim()
                degreePrefix = when (deg) {
                    "3" -> "∛"
                    "4" -> "∜"
                    else -> deg.map { SUPERSCRIPT_MAP[it] ?: it }.joinToString("") + "√"
                }
                cursor = endBracket + 1
            }
        }
        while (cursor < current.length && current[cursor] == ' ') cursor++
        val innerGroup = extractBracedGroup(current, cursor)
        if (innerGroup != null) {
            val inner = innerGroup.first.trim()
            val symbol = degreePrefix.ifEmpty { "√" }
            val formatted = if (inner.length <= 1) "$symbol$inner" else "$symbol($inner)"
            current = current.substring(0, idx) + formatted + current.substring(innerGroup.second)
        } else {
            current = current.substring(0, idx) + "√" + current.substring(cursor)
        }
    }
    return current
}

private fun replaceScripts(
    input: String,
    marker: Char,
    map: Map<Char, Char>,
    isSuper: Boolean
): String {
    val sb = StringBuilder()
    var i = 0
    while (i < input.length) {
        if (input[i] == marker && i + 1 < input.length) {
            if (input[i + 1] == '{') {
                val grp = extractBracedGroup(input, i + 1)
                if (grp != null) {
                    val content = grp.first.trim()
                    if (content.all { it in map || it == ' ' }) {
                        sb.append(content.map { map[it] ?: it }.joinToString(""))
                    } else {
                        sb.append(if (isSuper) "^($content)" else "_($content)")
                    }
                    i = grp.second
                    continue
                }
            } else {
                val ch = input[i + 1]
                val mapped = map[ch]
                if (mapped != null) {
                    sb.append(mapped)
                    i += 2
                    continue
                }
            }
        }
        sb.append(input[i])
        i++
    }
    return sb.toString()
}
