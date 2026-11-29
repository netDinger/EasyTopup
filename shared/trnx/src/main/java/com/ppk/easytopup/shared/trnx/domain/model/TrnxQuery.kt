package com.ppk.easytopup.shared.trnx.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class TrnxSortOrder { NEWEST_FIRST, OLDEST_FIRST }

/** Inclusive start, exclusive end, both epoch millis. */
data class DateRange(
    val startMillis: Long,
    val endMillisExclusive: Long,
) {
    init {
        require(endMillisExclusive > startMillis) { "Date range end must be after its start." }
    }
}

/**
 * Combined history search / filter / sort. Applied identically to the Room cache and to the
 * server query (`list_my_trnx`), so pagination of a filtered view never needs the full history locally.
 */
data class TrnxQuery(
    val search: String = "",
    val ispCodes: Set<String> = emptySet(),
    /** Storage values: SUCCESS | PENDING | FAILED. Empty = all statuses. */
    val statuses: Set<String> = emptySet(),
    val dateRange: DateRange? = null,
    val sortOrder: TrnxSortOrder = TrnxSortOrder.NEWEST_FIRST,
) {
    val normalizedSearch: String = normalizeSearch(search)

    val hasFilters: Boolean
        get() = normalizedSearch.isNotEmpty() ||
            ispCodes.isNotEmpty() ||
            statuses.isNotEmpty() ||
            dateRange != null

    companion object {
        const val PAGE_SIZE = 10

        fun normalizeSearch(raw: String): String = raw.trim()
            .lowercase()
            .filter { it.isDigit() || it in 'a'..'f' || it == '-' }
    }
}
