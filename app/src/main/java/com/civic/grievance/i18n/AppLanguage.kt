package com.civic.grievance.i18n

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

enum class AppLanguage(
    val code: String,
    val displayName: String
) {
    ENGLISH("en", "English"),
    KANNADA("kn", "ಕನ್ನಡ");

    companion object {
        fun fromCode(code: String?): AppLanguage {
            return entries.firstOrNull { it.code == code } ?: ENGLISH
        }
    }
}

object LanguagePreferences {
    private const val PREFS_NAME = "civicconnect_language_prefs"
    private const val KEY_CITIZEN_LANGUAGE = "citizen_language"

    fun getLanguage(context: Context): AppLanguage {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return AppLanguage.fromCode(prefs.getString(KEY_CITIZEN_LANGUAGE, AppLanguage.ENGLISH.code))
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_CITIZEN_LANGUAGE, language.code).apply()
    }
}

val LocalCitizenLanguage = staticCompositionLocalOf { AppLanguage.ENGLISH }
val LocalCitizenStrings = staticCompositionLocalOf<CitizenStrings> { EnglishCitizenStrings }

@Composable
fun citizenStrings(): CitizenStrings = LocalCitizenStrings.current

fun stringsFor(language: AppLanguage): CitizenStrings {
    return when (language) {
        AppLanguage.ENGLISH -> EnglishCitizenStrings
        AppLanguage.KANNADA -> KannadaCitizenStrings
    }
}
