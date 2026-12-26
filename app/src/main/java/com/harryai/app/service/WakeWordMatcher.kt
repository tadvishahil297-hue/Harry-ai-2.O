package com.harryai.app.service

object WakeWordMatcher {
    private val wake = Regex(
        "(?<![\\p{L}\\p{M}])(harry|हैरी|हेरी)(?![\\p{L}\\p{M}])",
        RegexOption.IGNORE_CASE
    )

    fun command(heard: String): String? {
        if (!wake.containsMatchIn(heard)) return null
        return heard.replace(wake, " ").replace(Regex("\\s+"), " ").trim(' ', ',', '.')
    }
}