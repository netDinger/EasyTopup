package com.ppk.easytopup.feature.trnxhistory.presentation.model

import com.ppk.easytopup.core.common.operator.OperatorDisplayNames
import com.ppk.easytopup.shared.trnx.domain.model.DateRange
import com.ppk.easytopup.shared.trnx.domain.model.TrnxQuery
import com.ppk.easytopup.shared.trnx.domain.model.TrnxSortOrder
import kotlinx.serialization.Serializable
import java.util.Calendar
import java.util.TimeZone

/** Operators offered as history filters; codes match backend `isp.code`. */
enum class HistoryIspFilter(val code: String, val label: String) {
    MPT("MPT", OperatorDisplayNames.MPT),
    ATOM("ATOM", OperatorDisplayNames.ATOM),
    OOREDOO("OOREDOO", OperatorDisplayNames.U9),
    MYTEL("MYTEL", OperatorDisplayNames.MYTEL),
}

/** Status chips for filtering history (SUCCESS / FAIL / ALL). */
enum class HistoryStatusFilter(val storage: String) {
    SUCCESS("SUCCESS"),
    PENDING("PENDING"),
    FAILED("FAILED"),
}

/**
 * History filter selection, persisted across rotation / process death.
 * [selectedStartUtcMillis] / [selectedEndUtcMillis] are the raw date-picker values (UTC midnight).
 */
@Serializable
data class HistoryFilterState(
    val search: String = "",
    val ispCodes: Set<String> = emptySet(),
    val statuses: Set<String> = emptySet(),
    val selectedStartUtcMillis: Long? = null,
    val selectedEndUtcMillis: Long? = null,
    val sortOrder: TrnxSortOrder = TrnxSortOrder.NEWEST_FIRST,
) {
    val hasFilters: Boolean
        get() = search.isNotBlank() ||
            ispCodes.isNotEmpty() ||
            statuses.isNotEmpty() ||
            selectedStartUtcMillis != null

    fun toQuery(timeZone: TimeZone = TimeZone.getDefault()) = TrnxQuery(
        search = search,
        ispCodes = ispCodes,
        statuses = statuses,
        dateRange = DatePickerRange.toLocalDayRange(selectedStartUtcMillis, selectedEndUtcMillis, timeZone),
        sortOrder = sortOrder,
    )
}

object DatePickerRange {
    private const val MILLIS_PER_DAY = 24L * 60 * 60 * 1000

    /**
     * Material date pickers return UTC-midnight millis for the chosen calendar days. Converts the
     * inclusive day range to [start of first day, start of the day after the last day) in the
     * device time zone, so "11 Nov – 11 Nov" covers that whole local day.
     */
    fun toLocalDayRange(startUtcMillis: Long?, endUtcMillis: Long?, timeZone: TimeZone): DateRange? {
        if (startUtcMillis == null) return null
        val endDay = endUtcMillis ?: startUtcMillis
        val start = localMidnight(startUtcMillis, timeZone)
        val endExclusive = localMidnight(endDay + MILLIS_PER_DAY, timeZone)
        return if (endExclusive > start) DateRange(start, endExclusive) else null
    }

    private fun localMidnight(utcDayMillis: Long, timeZone: TimeZone): Long {
        val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = utcDayMillis }
        return Calendar.getInstance(timeZone).apply {
            clear()
            set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
        }.timeInMillis
    }
}
