package com.example.i18n

import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val regionLabel: String,
    val isRtl: Boolean = false
) {
    ENGLISH("en", "English", "English", "Global"),
    HINDI("hi", "हिन्दी", "Hindi", "India"),
    BENGALI("bn", "বাংলা", "Bengali", "India / BD"),
    MARATHI("mr", "मराठी", "Marathi", "India"),
    TAMIL("ta", "தமிழ்", "Tamil", "India"),
    TELUGU("te", "తెలుగు", "Telugu", "India"),
    GUJARATI("gu", "ગુજરાતી", "Gujarati", "India"),
    KANNADA("kn", "ಕನ್ನಡ", "Kannada", "India"),
    MALAYALAM("ml", "മലയാളം", "Malayalam", "India"),
    PUNJABI("pa", "ਪੰਜਾਬੀ", "Punjabi", "India"),
    URDU("ur", "اردو", "Urdu", "South Asia", isRtl = true),
    SPANISH("es", "Español", "Spanish", "Europe / Americas"),
    FRENCH("fr", "Français", "French", "Europe / Africa"),
    GERMAN("de", "Deutsch", "German", "Europe"),
    PORTUGUESE("pt", "Português", "Portuguese", "Europe / Brazil"),
    ARABIC("ar", "العربية", "Arabic", "Middle East", isRtl = true),
    JAPANESE("ja", "日本語", "Japanese", "Japan"),
    KOREAN("ko", "한국어", "Korean", "Korea"),
    CHINESE("zh", "中文", "Chinese", "China"),
    RUSSIAN("ru", "Русский", "Russian", "Eastern Europe"),
    ITALIAN("it", "Italiano", "Italian", "Italy"),
    TURKISH("tr", "Türkçe", "Turkish", "Turkey"),
    INDONESIAN("id", "Bahasa Indonesia", "Indonesian", "Indonesia"),
    THAI("th", "ไทย", "Thai", "Thailand");

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: ENGLISH
        }
    }
}

val LocalAppStrings = staticCompositionLocalOf { englishStrings() }
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }
