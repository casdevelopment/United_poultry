package com.example.unitedpoultry.util

import android.content.Context
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.unitedpoultry.R

/**
 * In-app language switching. The choice is stored by AppCompat (see the
 * AppLocalesMetadataHolderService entry in the manifest), so it survives app restarts.
 */
object LanguageHelper {

    private const val ENGLISH = "en"
    private const val URDU = "ur"

    /** Language tag currently in use by the app: "ur" or "en". */
    fun currentLanguage(): String {
        val locales = AppCompatDelegate.getApplicationLocales()
        return if (!locales.isEmpty && locales[0]?.language == URDU) URDU else ENGLISH
    }

    /** Name of the current language, shown in its own script. */
    fun currentLanguageName(context: Context): String =
        context.getString(if (currentLanguage() == URDU) R.string.language_urdu else R.string.language_english)

    fun showLanguageDialog(context: Context) {
        val tags = arrayOf(ENGLISH, URDU)
        val names = arrayOf(
            context.getString(R.string.language_english),
            context.getString(R.string.language_urdu)
        )
        val selected = tags.indexOf(currentLanguage())

        AlertDialog.Builder(context)
            .setTitle(R.string.choose_app_language)
            .setSingleChoiceItems(names, selected) { dialog, which ->
                dialog.dismiss()
                if (which != selected) {
                    // Recreates open activities so the new language is applied right away.
                    AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(tags[which]))
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
