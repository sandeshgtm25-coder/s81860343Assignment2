package com.example.myevents.utils

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Thin wrapper around SharedPreferences that persists the last successful
 * login's First Name and Student ID so the Login screen can auto-fill them
 * on the next launch.
 */
@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(Constants.PREFS_NAME, Context.MODE_PRIVATE)

    fun saveLastLogin(firstName: String, studentId: String) {
        prefs.edit()
            .putString(Constants.KEY_FIRST_NAME, firstName)
            .putString(Constants.KEY_STUDENT_ID, studentId)
            .apply()
    }

    fun getLastFirstName(): String = prefs.getString(Constants.KEY_FIRST_NAME, "") ?: ""

    fun getLastStudentId(): String = prefs.getString(Constants.KEY_STUDENT_ID, "") ?: ""

    /** Persists the keypass so the user stays signed in across app restarts. */
    fun saveKeypass(keypass: String) {
        prefs.edit().putString(Constants.KEY_KEYPASS, keypass).apply()
    }

    fun getKeypass(): String = prefs.getString(Constants.KEY_KEYPASS, "") ?: ""

    fun isLoggedIn(): Boolean = getKeypass().isNotEmpty()

    /** Clears the active session (keypass) on logout, keeping name/ID for prefill. */
    fun clearSession() {
        prefs.edit().remove(Constants.KEY_KEYPASS).apply()
    }
}
