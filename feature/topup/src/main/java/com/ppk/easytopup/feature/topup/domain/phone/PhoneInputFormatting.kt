package com.ppk.easytopup.feature.topup.domain.phone

/** Helpers for the Topup phone field that shows a fixed `09` prefix. */
object PhoneInputFormatting {
    fun suffixForDisplay(phoneInput: String): String {
        val normalized = MyanmarPhoneNumber.normalize(phoneInput)
        return when {
            normalized.startsWith(MyanmarPhoneNumber.LOCAL_PREFIX) ->
                normalized.removePrefix(MyanmarPhoneNumber.LOCAL_PREFIX)
            else -> normalized.filter(Char::isDigit)
        }
    }

    fun fullNumberFromSuffix(suffix: String): String {
        val digits = suffix.filter(Char::isDigit)
            .take(MyanmarPhoneNumber.LOCAL_LENGTH - MyanmarPhoneNumber.LOCAL_PREFIX.length)
        return if (digits.isEmpty()) "" else MyanmarPhoneNumber.LOCAL_PREFIX + digits
    }
}
