package ua.edu.battleship.settings

import android.content.Context
import android.content.SharedPreferences
import ua.edu.battleship.game.Difficulty

class AppSettings(context: Context) {
    private val preferences: SharedPreferences =
        context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    var difficulty: Difficulty
        get() {
            val saved = preferences.getString(KEY_DIFFICULTY, null)
            return Difficulty.entries.firstOrNull { it.name == saved } ?: Difficulty.NORMAL
        }
        set(value) = preferences.edit().putString(KEY_DIFFICULTY, value.name).apply()

    var languageTag: String
        get() = preferences.getString(KEY_LANGUAGE, null).orEmpty()
        set(value) = preferences.edit().putString(KEY_LANGUAGE, value).apply()

    private companion object {
        const val FILE_NAME = "settings"
        const val KEY_DIFFICULTY = "difficulty"
        const val KEY_LANGUAGE = "language"
    }
}
