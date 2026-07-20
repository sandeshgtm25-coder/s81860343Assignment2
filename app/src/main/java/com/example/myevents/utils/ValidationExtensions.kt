package com.example.myevents.utils

/** True when this string is non-blank, i.e. a valid "First Name" entry. */
fun String.isValidFirstName(): Boolean = this.trim().isNotEmpty()

/** True when this string matches the required Student ID format: s + 7 digits. */
fun String.isValidStudentId(): Boolean = Constants.STUDENT_ID_REGEX.matches(this.trim())

/** Converts a raw Throwable from the repository layer into a user-friendly message. */
fun Throwable.toReadableMessage(): String {
    val raw = message.orEmpty()
    return when {
        raw.contains("401") || raw.contains("403") || raw.contains("404") ->
            "Invalid login credentials"
        raw.contains("Unable to resolve host", ignoreCase = true) ||
            raw.contains("timeout", ignoreCase = true) ->
            "No internet connection. Please check your network and try again."
        else -> raw.ifBlank { "Something went wrong. Please try again." }
    }
}

/** Converts a camelCase / snake_case API property name into a readable label. */
fun String.toDisplayLabel(): String =
    this.replace(Regex("([a-z])([A-Z])"), "$1 $2")
        .replace("_", " ")
        .replaceFirstChar { it.uppercase() }
