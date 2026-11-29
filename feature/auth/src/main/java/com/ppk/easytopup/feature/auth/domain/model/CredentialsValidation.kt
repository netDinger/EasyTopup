package com.ppk.easytopup.feature.auth.domain.model

enum class PhoneValidation { VALID, EMPTY, INVALID }

enum class PasswordValidation { VALID, EMPTY, TOO_SHORT }

enum class PasswordConfirmationValidation { VALID, EMPTY, MISMATCH }

enum class UsernameValidation { VALID, EMPTY, INVALID }

/** Client-side checks before local Room auth. */
object CredentialsValidator {

    const val MIN_PASSWORD_LENGTH = 6
    const val MIN_USERNAME_LENGTH = 3
    const val MAX_USERNAME_LENGTH = 24
    const val LOCAL_PHONE_LENGTH = 11
    const val LOCAL_PHONE_PREFIX = "09"

    /** Letters, digits, underscore, and space only — no special characters. */
    private val USERNAME_PATTERN = Regex("^[A-Za-z0-9_ ]+$")
    private const val MYANMAR_DIGIT_ZERO = '\u1040'
    private const val MYANMAR_DIGIT_NINE = '\u1049'
    private val PHONE_SEPARATORS = setOf(' ', '-', '(', ')', '.', '\u00A0')

    fun normalizeUsername(username: String): String = username.trim().replace(Regex("\\s+"), " ")

    /** Normalize Myanmar mobiles to local `09…` digits (handles +959 / separators / Myanmar digits). */
    fun normalizePhone(raw: String): String {
        val compact = buildString(raw.length) {
            raw.trim().forEach { char ->
                when {
                    char in PHONE_SEPARATORS -> Unit
                    char in MYANMAR_DIGIT_ZERO..MYANMAR_DIGIT_NINE ->
                        append('0' + (char - MYANMAR_DIGIT_ZERO))
                    else -> append(char)
                }
            }
        }
        return when {
            compact.startsWith("+959") -> "0" + compact.removePrefix("+95")
            compact.startsWith("00959") -> "0" + compact.removePrefix("0095")
            compact.startsWith("959") && compact.length > LOCAL_PHONE_LENGTH - 2 ->
                "0" + compact.removePrefix("95")
            else -> compact
        }
    }

    fun validatePhone(raw: String): PhoneValidation {
        val normalized = normalizePhone(raw)
        return when {
            normalized.isEmpty() -> PhoneValidation.EMPTY
            !normalized.all(Char::isDigit) -> PhoneValidation.INVALID
            !normalized.startsWith(LOCAL_PHONE_PREFIX) -> PhoneValidation.INVALID
            normalized.length != LOCAL_PHONE_LENGTH -> PhoneValidation.INVALID
            else -> PhoneValidation.VALID
        }
    }

    fun validateUsername(username: String): UsernameValidation {
        val normalized = normalizeUsername(username)
        return when {
            normalized.isEmpty() -> UsernameValidation.EMPTY
            normalized.length < MIN_USERNAME_LENGTH -> UsernameValidation.INVALID
            normalized.length > MAX_USERNAME_LENGTH -> UsernameValidation.INVALID
            !USERNAME_PATTERN.matches(normalized) -> UsernameValidation.INVALID
            else -> UsernameValidation.VALID
        }
    }

    fun validatePassword(password: String): PasswordValidation = when {
        password.isEmpty() -> PasswordValidation.EMPTY
        password.length < MIN_PASSWORD_LENGTH -> PasswordValidation.TOO_SHORT
        else -> PasswordValidation.VALID
    }

    fun validateConfirmation(password: String, confirmation: String): PasswordConfirmationValidation =
        when {
            confirmation.isEmpty() -> PasswordConfirmationValidation.EMPTY
            password != confirmation -> PasswordConfirmationValidation.MISMATCH
            else -> PasswordConfirmationValidation.VALID
        }
}
