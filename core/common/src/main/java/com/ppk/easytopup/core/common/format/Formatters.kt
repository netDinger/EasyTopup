package com.ppk.easytopup.core.common.format

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatKyat(amountMmk: Long): String = "${formatGrouped(amountMmk)} Ks"

fun formatGrouped(value: Long): String =
    NumberFormat.getIntegerInstance(Locale.US).format(value)

/** Whole part for "500,000" when rendering "500,000.00 Ks". */
fun formatKyatWhole(amountMmk: Long): String = formatGrouped(amountMmk)

const val KYAT_DECIMAL_SUFFIX: String = ".00"

fun formatDataAllowance(megabytes: Int): String {
    if (megabytes >= 1024 && megabytes % 1024 == 0) {
        val gb = megabytes / 1024
        return if (gb == 1) "1 GB" else "$gb GB"
    }
    return if (megabytes == 1) "1 MB" else "$megabytes MB"
}

fun formatValidity(days: Int): String = if (days == 1) "1 Day" else "$days Days"

/** `11 Nov 2026, 2:24 PM` in the device time zone. */
fun formatDateTime(epochMillis: Long, locale: Locale = Locale.getDefault()): String =
    SimpleDateFormat("d MMM yyyy, h:mm a", locale).format(Date(epochMillis))

/** `11 Nov 2026` in the device time zone. */
fun formatDate(epochMillis: Long, locale: Locale = Locale.getDefault()): String =
    SimpleDateFormat("d MMM yyyy", locale).format(Date(epochMillis))
