package com.example.turnaplast_izmeno_vodija

import android.content.Context

object SharedPreferencesUtil {

    private const val PREFS_NAME = "MyPrefs"
    private const val KEY_CURRENT_USER = "CURRENT_USER"

    fun saveCurrentUser(context: Context, username: String) {
        val sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putString(KEY_CURRENT_USER, username)
        editor.apply()
    }

    fun getCurrentUsername(context: Context): String? {
        val sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return sharedPreferences.getString(KEY_CURRENT_USER, null)
    }
}