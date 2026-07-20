package com.example.myevents.utils

object Constants {
    const val BASE_URL = "https://nit3213api.onrender.com/"

    /** First Name + Student ID pair are stored under these preference keys. */
    const val PREFS_NAME = "assignment2_prefs"
    const val KEY_FIRST_NAME = "key_first_name"
    const val KEY_STUDENT_ID = "key_student_id"

    /** Keypass of the currently signed-in session; presence means "logged in". */
    const val KEY_KEYPASS = "key_keypass"

    /** Regex enforced on the Student ID field: lowercase 's' followed by exactly 7 digits. */
    val STUDENT_ID_REGEX = Regex("^s\\d{7}$")

    /** Intent extra keys. */
    const val EXTRA_KEYPASS = "extra_keypass"
    const val EXTRA_ENTITY = "extra_entity"

    /**
     * When true, the Dashboard shows the curated events bundled in [SAMPLE_EVENTS_ASSET]
     * instead of calling GET /dashboard/{keypass} — login still authenticates against the
     * real API either way. Set to false to show the live API's dashboard response again
     * (e.g. for assignment grading against the real endpoint).
     */
    const val USE_BUNDLED_SAMPLE_EVENTS = true
    const val SAMPLE_EVENTS_ASSET = "sample_events.json"
}
