package com.pocketcode.app

import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.graphics.Typeface

object SyntaxHighlighter {

    // Colors
    private val KEYWORD_COLOR = 0xFF569CD6   // Blue
    private val STRING_COLOR = 0xFFCE9178    // Orange
    private val COMMENT_COLOR = #FF6A9955    // Green
    private val NUMBER_COLOR = 0xFFB5CEA8    // Light green
    private val FUNCTION_COLOR = 0xFFDCDCAA  // Light orange
    private val TYPE_COLOR = 0xFF4EC9B0      // Teal
    private val TAG_COLOR = 0xFF569CD6       // Blue
    private val ATTRIBUTE_COLOR = 0xFF9CDCFE // Light blue

    // JavaScript keywords
    private val JS_KEYWORDS = listOf(
        "abstract", "arguments", "await", "boolean", "break", "byte", "case", "catch",
        "char", "class", "const", "continue", "const", "debugger", "default", "delete",
        "do", "double", "else", "enum", "eval", "export", "extends", "false", "final",
        "finally", "float", "for", "function", "goto", "if", "implements", "import",
        "in", "instanceof", "int", "interface", "is", "let", "long", "native", "new",
        "null", "null", "package", "private", "protected", "public", "return", "short",
        "static", "super", "switch", "synchronized", "this", "throw", "throws", "transient",
        "true", "try", "typeof", "var", "void", "volatile", "while", "with", "yield"
    )

    // Python keywords
    private val PY_KEYWORDS = listOf(
        "False", "None", "True", "and", "as", "assert", "async", "await", "break",
        "class", "continue", "def", "del", "elif", "else", "except", "False",
        "finally", "for", "from", "global", "if", "import", "in", "is", "lambda",
        "nonlocal", "not", "None", "or", "pass", "raise", "return", "True", "try",
        "while", "with", "yield"
    )

    // HTML tags
    private val HTML_TAGS = listOf(
        "html", "head", "body", "div", "span", "p", "a", "img", "link", "script",
        "style", "ul", "ol", "li", "table", "tr", "td", "th", "form", "input",
        "button", "select", "option", "textarea", "h1", "h2", "h3", "h4", "h5", "h6",
        "meta", "title", "base", "meta", "nav", "header", "footer", "section",
        "article", "aside", "figure", "figcaption", "main", "mark", "time",
        "data", "dl", "dt", "dd", "menu", "menuitem", "summary", "details", "dialog",
        "canvas", "svg", "audio", "video", "source", "track", "map", "area",
        "address", "bdo", "cite", "code", "dfn", "em", "i", "kbd", "mark", "q",
        "rp", "rt", "ruby", "s", "samp", "small", "sub", "sup", "time", "u",
        "var", "wbr", "abbr", "blockquote", "center", "del", "ins"
    )

    // CSS properties
    private val CSS_PROPERTIES = listOf(
        "color", "background-color", "background", "font-size", "font-family", "font-weight",
        "margin", "padding", "border", "border-radius", "width", "height", "display",
        "flex", "flex-direction", "justify-content", "align-items", "position", "top",
        "left", "right", "bottom", "z-index", "opacity", "text-align", "text-decoration",
        "line-height", "letter-spacing", "transform", "transition", "animation",
        "cursor", "overflow", "visibility", "box-shadow", "text-transform", "white-space",
        "word-wrap", "border", "border-color", "border-style", "border-width"
    )

    // HTML attributes
    private val HTML_ATTRIBUTES = listOf(
        "class", "id", "style", "title", "lang", "dir", "hidden", "tabindex",
        "accesskey", "contenteditable", "spellcheck", "draggable",
        "href", "target", "download", "rel", "hreflang", "type", "ping", "referrerpolicy",
        "src", "alt", "width", "height", "loading", "decoding", "sizes", "srcset", "usemap", "ismap",
        "name", "value", "placeholder", "required", "readonly", "disabled", "checked",
        "maxlength", "min", "max", "step", "pattern", "autocomplete", "autofocus",
        "list", "multiple", "size", "type", "method", "action", "enctype", "target",
        "novalidate", "autocomplete", "name", "cols", "rows", "wrap", "autofocus",
        "spellcheck", "checked", "selected", "disabled", "multiple", "size"
    )

    fun highlight(text: String, fileType: String): SpannableStringBuilder {
        val spannable = SpannableStringBuilder(text)

        when (fileType.lowercase()) {
            "js", "ts", "jsx", "tsx" -> {
                highlightKeywords(spannable, text, JS_KEYWORDS, KEYWORD_COLOR)
                highlightStrings(spannable, text, STRING_COLOR)
                highlightComments(spannable, text, COMMENT_COLOR)
                highlightNumbers(spannable, text, NUMBER_COLOR)
                highlightFunctions(spannable, text, FUNCTION_COLOR)
            }
            "py" -> {
                highlightKeywords(spannable, text, PY_KEYWORDS, KEYWORD_COLOR)
                highlightStrings(spannable, text, STRING_COLOR)
                highlightComments(spannable, text, COMMENT_COLOR)
                highlightNumbers(spannable, text, NUMBER_COLOR)
                highlightFunctions(spannable, text, FUNCTION_COLOR)
            }
            "html", "htm" -> {
                highlightHtmlTags(spannable, text, TAG_COLOR)
                highlightHtmlAttributes(spannable, text, ATTRIBUTE_COLOR)
                highlightStrings(spannable, text, STRING_COLOR)
                highlightComments(spannable, text, COMMENT_COLOR)
            }
            "css" -> {
                highlightCssProperties(spannable, text, KEYWORD_COLOR)
                highlightStrings(spannable, text, STRING_COLOR)
                highlightComments(spannable, text, COMMENT_COLOR)
                highlightNumbers(spannable, text, NUMBER_COLOR)
            }
            "json" -> {
                highlightJsonKeys(spannable, text, KEYWORD_COLOR)
                highlightStrings(spannable, text, STRING_COLOR)
                highlightNumbers(spannable, text, NUMBER_COLOR)
            }
            else -> {
                // Plain text - no highlighting
            }
        }

        return spannable
    }

    private fun highlightKeywords(spannable: SpannableStringBuilder, text: String, keywords: List<String>, color: Int) {
        for (keyword in keywords) {
            val pattern = java.util.regex.Pattern.compile("\\b$keyword\\b")
            val matcher = pattern.matcher(text)
            while (matcher.find()) {
                spannable.setSpan(ForegroundColorSpan(color), matcher.start(), matcher.end(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
    }

    private fun highlightStrings(spannable: SpannableStringBuilder, text: String, color: Int) {
        val pattern = java.util.regex.Pattern.compile("(\"[^\"]*\"|'[^']*')")
        val matcher = pattern.matcher(text)
        while (matcher.find()) {
            spannable.setSpan(ForegroundColorSpan(color), matcher.start(), matcher.end(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    private fun highlightComments(spannable: SpannableStringBuilder, text: String, color: Int) {
        // Single line comments
        val commentPattern = java.util.regex.Pattern.compile("//[^\n]*|#.*")
        val matcher = commentPattern.matcher(text)
        while (matcher.find()) {
            spannable.setSpan(ForegroundColorSpan(color), matcher.start(), matcher.end(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        // Block comments
        val blockPattern = java.util.regex.Pattern.compile("/\\*[\\s\\S]*?\\*/")
        val blockMatcher = blockPattern.matcher(text)
        while (blockMatcher.find()) {
            spannable.setSpan(ForegroundColorSpan(color), blockMatcher.start(), blockMatcher.end(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    private fun highlightNumbers(spannable: SpannableStringBuilder, text: String, color: Int) {
        val numberPattern = java.util.regex.Pattern.compile("\\b[0-9]+(\\.[0-9]+)?\\b")
        val matcher = numberPattern.matcher(text)
        while (matcher.find()) {
            spannable.setSpan(ForegroundColorSpan(color), matcher.start(), matcher.end(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    private fun highlightFunctions(spannable: SpannableStringBuilder, text: String, color: Int) {
        val funcPattern = java.util.regex.Pattern.compile("(\\w+)\\s*\\(")
        val matcher = funcPattern.matcher(text)
        while (matcher.find()) {
            val name = matcher.group(1)
            // Check if it's a known keyword, if so don't highlight as function
            if (!JS_KEYWORDS.contains(name) && !PY_KEYWORDS.contains(name)) {
                spannable.setSpan(ForegroundColorSpan(color), matcher.start(), matcher.start() + name.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
    }

    private fun highlightHtmlTags(spannable: SpannableStringBuilder, text: String, color: Int) {
        val tagPattern = java.util.regex.Pattern.compile("</?([a-zA-Z][a-zA-Z0-9]*)[^>]*>")
        val matcher = tagPattern.matcher(text)
        while (matcher.find()) {
            val tagName = matcher.group(1).toLowerCase()
            if (HTML_TAGS.contains(tagName)) {
                spannable.setSpan(ForegroundColorSpan(color), matcher.start(), matcher.end(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
    }

    private fun highlightHtmlAttributes(spannable: SpannableStringBuilder, text: String, color: Int) {
        val attrPattern = java.util.regex.Pattern.compile("(\\w+)=\"")
        val matcher = attrPattern.matcher(text)
        while (matcher.find()) {
            spannable.setSpan(ForegroundColorSpan(color), matcher.start(1), matcher.end(1), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    private fun highlightCssProperties(spannable: SpannableStringBuilder, text: String, color: Int) {
        val pattern = java.util.regex.Pattern.compile("([\\w-]+)\\s*:")
        val matcher = pattern.matcher(text)
        while (matcher.find()) {
            val prop = matcher.group(1).toLowerCase()
            if (CSS_PROPERTIES.contains(prop)) {
                spannable.setSpan(ForegroundColorSpan(color), matcher.start(1), matcher.end(1), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
    }

    private fun highlightJsonKeys(spannable: SpannableStringBuilder, text: String, color: Int) {
        val pattern = java.util.regex.Pattern.compile("\"([^\"]+)\"\\s*:")
        val matcher = pattern.matcher(text)
        while (matcher.find()) {
            spannable.setSpan(ForegroundColorSpan(color), matcher.start(1), matcher.end(1), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }
}
