package ua.edu.battleship.i18n

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale
import org.xmlpull.v1.XmlPullParser
import timber.log.Timber
import ua.edu.battleship.R
import ua.edu.battleship.settings.AppSettings

object AppLanguage {
    const val SYSTEM = ""

    private const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
    private const val LOCALE_ELEMENT = "locale"
    private const val NAME_ATTRIBUTE = "name"

    fun supportedTags(context: Context): List<String> {
        val tags = ArrayList<String>()
        val parser = context.resources.getXml(R.xml.locales_config)
        try {
            var event = parser.eventType
            while (event != XmlPullParser.END_DOCUMENT) {
                if (event == XmlPullParser.START_TAG && parser.name == LOCALE_ELEMENT) {
                    parser.getAttributeValue(ANDROID_NAMESPACE, NAME_ATTRIBUTE)?.let { tags.add(it) }
                }
                event = parser.next()
            }
        } finally {
            parser.close()
        }
        return tags
    }

    fun displayName(tag: String): String {
        val locale = Locale.forLanguageTag(tag)
        return locale.getDisplayName(locale).replaceFirstChar { it.titlecase(locale) }
    }

    fun current(context: Context): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return AppSettings(context).languageTag
        }
        val locales = context.getSystemService(LocaleManager::class.java).applicationLocales
        if (locales.isEmpty) {
            return SYSTEM
        }
        val language = locales[0].language
        return supportedTags(context).firstOrNull { Locale.forLanguageTag(it).language == language }
            ?: SYSTEM
    }

    fun select(activity: Activity, tag: String) {
        Timber.i("Language changed to '%s'", tag.ifEmpty { "system" })
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            activity.getSystemService(LocaleManager::class.java).applicationLocales =
                if (tag == SYSTEM) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(tag)
        } else {
            AppSettings(activity).languageTag = tag
            activity.recreate()
        }
    }

    fun wrap(base: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return base
        }
        val tag = AppSettings(base).languageTag
        if (tag == SYSTEM) {
            return base
        }
        val configuration = Configuration(base.resources.configuration)
        configuration.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(configuration)
    }
}
