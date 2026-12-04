package org.isoron.uhabits.utils

import android.content.Context
import androidx.preference.PreferenceManager

object DeveloperProfile {
    const val KEY = "enableTestProfile"

    fun isEnabled(context: Context): Boolean =
        PreferenceManager.getDefaultSharedPreferences(context).getBoolean(KEY, false)
}
