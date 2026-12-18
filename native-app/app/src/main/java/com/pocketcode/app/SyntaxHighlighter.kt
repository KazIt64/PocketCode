package com.pocketcode.app

object SyntaxHighlighter {
    fun highlight(text: String, kind: String): String {
        return when (lang(kind)) {
            "js", "ts", "jsx", "tsx" -> highlightJs(text)
            "py" -> highlightPython(text)
            "html", "htm" -> highlightHtml(text)
            "css" -> highlightCss(text)
            "json" -> highlightJson(text)
            else -> text
        }
    }

    private fun lang(kind: String): String {
        return when (kind) {
            "js", "ts", "jsx", "tsx" -> "js"
            "py" -> "py"
            "html", "htm" -> "html"
            "css" -> "css"
            "json" -> "json"
            "java" -> "java"
            "kt" -> "kt"
            "c", "h", "cpp", "cc", "hpp", "cs" -> "c"
            "rs" -> "rs"
            "go" -> "go"
            "php" -> "php"
            "sql" -> "sql"
            "yaml", "yml" -> "yaml"
            "xml", "xml" -> "xml"
            else -> "txt"
        }
    }

    private fun highlightJs(text: String): CharSequence {
        // Simple keyword highlighting
        val keywords = listOf("function", "var", "let", "const", "return", "if", "else", "for", "while", "do", "switch", "case", "break", "continue", "return", "try", "catch", "finally", "throw", "new", "class", "this", "super", "async", "await", "export", "import")
        return highlightKeywords(text, keywords, "#569CD6")
    }

    private fun highlightPython(text: String): CharSequence {
        val keywords = listOf("def", "class", "if", "else", "elif", "for", "while", "try", "except", "finally", "with", "return", "import", "from", "as", "lambda", "yield", "async", "await")
        return highlightKeywords(text, keywords, "#569CD6")
    }

    private fun highlightHtml(text: String): CharSequence {
        val result = SpannableStringBuilder(text)
        // Highlight tags
        val tagPattern = Regex("<[/]?([a-zA-Z][a-zA-Z0-9]*)[^>]*>")
        val matcher = tagPattern.matcher(text)
        while (matcher.find()) {
            result.setSpan(android.text.style.ForegroundColorSpan(0xFF569CD6), matcher.start(), matcher.end(), android.text.Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        return result
    }

    private fun highlightCss(text: String): CharSequence {
        val result = SpannableStringBuilder(text)
        // Properties
        val propPattern = java.util.regex.Pattern.compile("([\\w-]+)\\s*:")
        val matcher = propPattern.matcher(text)
        while (matcher.find()) {
            spannable.setSpan(ForegroundColorSpan(0xFFC586C0), matcher.start(1), matcher.end(1), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        // Values
        val valuePattern = java.util.regex.Pattern.compile(":\\s*([^;]+)")
        val valueMatcher = valuePattern.matcher(text)
        while (valueMatcher.find()) {
            spannable.setSpan(ForegroundColorSpan(0xFFCE9178), valueMatcher.start(1), valueMatcher.end(1), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        return spannable
    }

    private fun highlightJson(text: String): CharSequence {
        val spannable = SpannableStringBuilder(text)
        // Keys
        val keyPattern = java.util.regex.Pattern.compile("\"([^\"]+)\"\\s*:")
        val keyMatcher = keyPattern.matcher(text)
        while (keyMatcher.find()) {
            spannable.setSpan(ForegroundColorSpan(0xFF9CDCFE), keyMatcher.start(1), keyMatcher.end(1), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        // Strings
        val strPattern = java.util.regex.Pattern.compile("\"[^\"]*\"")
        val strMatcher = strPattern.matcher(text)
        while (strMatcher.find()) {
            spannable.setSpan(ForegroundColorSpan(0xFFCE9178), strMatcher.start(), strMatcher.end(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        return spannable
    }

    private fun highlightKeywords(text: String, keywords: List<String>, color: Int): SpannableStringBuilder {
        val spannable = SpannableStringBuilder(text)
        for (kw in keywords) {
            val pattern = java.util.regex.Pattern.compile("\\b$kw\\b")
            val matcher = pattern.matcher(text)
            while (matcher.find()) {
                spannable.setSpan(android.text.style.ForegroundColorSpan(color), matcher.start(), matcher.end(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        return spannable
    }

    private fun highlightStrings(spannable: SpannableStringBuilder, text: String, color: Int) {
        val pattern = java.util.regex.Pattern.compile("\"[^\"]*\"")
        val matcher = pattern.matcher(text)
        while (matcher.find()) {
            spannable.setSpan(ForegroundColorSpan(color), matcher.start(), matcher.end(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }

    private fun highlightNumbers(spannable: SpannableStringBuilder, text: String, color: Int) {
        val pattern = java.util.regex.Pattern.compile("\\b[0-9]+(\\.[0-9]+)?\\b")
        val matcher = pattern.matcher(text)
        while (matcher.find()) {
            spannable.setSpan(ForegroundColorSpan(color), matcher.start(), matcher.end(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
    }