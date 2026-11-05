package com.example.memories.feature.feature_firebase.domain.model

/**
 * Handle rules: 3–20 characters of lowercase letters, digits, `.` and `_`, not starting or ending
 * with `.`. Handles are used as Firestore document ids in `usernames/`, so these rules also keep
 * them id-safe.
 */
object UsernameValidator {

    const val MIN_LENGTH = 3
    const val MAX_LENGTH = 20

    private val ALLOWED = Regex("^[a-z0-9._]+$")

    /** Lowercases and drops spaces, so typing "Tanmay V" becomes "tanmayv". */
    fun normalize(input: String): String = input.lowercase().filterNot(Char::isWhitespace)

    /** Null when [handle] is valid, otherwise a message to show under the field. */
    fun validate(handle: String): String? = when {
        handle.length < MIN_LENGTH -> "Use at least $MIN_LENGTH characters"
        handle.length > MAX_LENGTH -> "Use at most $MAX_LENGTH characters"
        !ALLOWED.matches(handle) -> "Use only letters, numbers, . and _"
        handle.startsWith('.') || handle.endsWith('.') -> "Can't start or end with ."
        else -> null
    }

    fun isValid(handle: String): Boolean = validate(handle) == null
}
