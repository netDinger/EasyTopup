package com.ppk.easytopup.feature.trnxhistory.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ppk.easytopup.core.common.format.formatDate
import com.ppk.easytopup.core.common.format.formatDateTime
import com.ppk.easytopup.core.ui.R as UiR
import com.ppk.easytopup.core.common.format.formatKyat
import com.ppk.easytopup.core.common.format.formatValidity
import com.ppk.easytopup.core.common.operator.OperatorDisplayNames
import com.ppk.easytopup.core.ui.theme.appColorScheme
import com.ppk.easytopup.core.ui.theme.appShapes
import com.ppk.easytopup.core.ui.theme.appSpacing
import com.ppk.easytopup.core.ui.theme.appTypography
import com.ppk.easytopup.feature.trnxhistory.R
import com.ppk.easytopup.feature.trnxhistory.presentation.model.HistoryFilterState
import com.ppk.easytopup.feature.trnxhistory.presentation.model.HistoryIspFilter
import com.ppk.easytopup.feature.trnxhistory.presentation.model.HistoryStatusFilter
import com.ppk.easytopup.shared.trnx.domain.model.PlanKind
import com.ppk.easytopup.shared.trnx.domain.model.Trnx
import com.ppk.easytopup.shared.trnx.domain.model.TrnxSortOrder
import com.ppk.easytopup.shared.trnx.domain.model.TrnxStatus
import java.util.TimeZone

@Composable
internal fun HistorySearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = stringResource(R.string.history_search_placeholder),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        leadingIcon = {
            Icon(
                Icons.Default.Search,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        },
        trailingIcon = if (value.isNotEmpty()) {
            {
                IconButton(onClick = onClear) {
                    Icon(
                        Icons.Default.Clear,
                        contentDescription = stringResource(R.string.history_clear_search),
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
        } else {
            null
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
internal fun HistoryFilterRow(
    filters: HistoryFilterState,
    onDateClick: () -> Unit,
    onIspToggle: (String) -> Unit,
    onStatusToggle: (String) -> Unit,
    onSortToggle: () -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val dateRange = filters.toQuery().dateRange
        FilterChip(
            selected = dateRange != null,
            onClick = onDateClick,
            label = {
                Text(
                    dateRange?.let {
                        stringResource(
                            R.string.history_filter_date_range,
                            formatDate(it.startMillis),
                            formatDate(it.endMillisExclusive - 1),
                        )
                    } ?: stringResource(R.string.history_filter_date),
                )
            },
            leadingIcon = { Icon(Icons.Default.CalendarMonth, contentDescription = null) },
        )
        OperatorFilterDropdown(
            selected = filters.ispCodes,
            onToggle = onIspToggle,
        )
        StatusFilterDropdown(
            selected = filters.statuses,
            onToggle = onStatusToggle,
        )
        FilterChip(
            selected = filters.sortOrder == TrnxSortOrder.OLDEST_FIRST,
            onClick = onSortToggle,
            label = {
                Text(
                    stringResource(
                        when (filters.sortOrder) {
                            TrnxSortOrder.NEWEST_FIRST -> R.string.history_sort_newest
                            TrnxSortOrder.OLDEST_FIRST -> R.string.history_sort_oldest
                        },
                    ),
                )
            },
            leadingIcon = { Icon(Icons.Default.SwapVert, contentDescription = null) },
        )
        if (filters.hasFilters) {
            TextButton(onClick = onClearFilters) {
                Text(stringResource(R.string.history_clear_filters))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HistoryDateRangeDialog(
    initialStartUtcMillis: Long?,
    initialEndUtcMillis: Long?,
    onApply: (Long?, Long?) -> Unit,
    onDismiss: () -> Unit,
) {
    val todayUtc = System.currentTimeMillis().let { it + TimeZone.getDefault().getOffset(it) }
    val state = rememberDateRangePickerState(
        initialSelectedStartDateMillis = initialStartUtcMillis,
        initialSelectedEndDateMillis = initialEndUtcMillis,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= todayUtc
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = { onApply(state.selectedStartDateMillis, state.selectedEndDateMillis) },
                enabled = state.selectedStartDateMillis != null,
            ) { Text(stringResource(R.string.history_date_picker_apply)) }
        },
        dismissButton = {
            Row {
                TextButton(onClick = { onApply(null, null) }) {
                    Text(stringResource(R.string.history_date_picker_clear))
                }
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.history_date_picker_cancel))
                }
            }
        },
    ) {
        DateRangePicker(
            state = state,
            title = {
                Text(
                    text = stringResource(R.string.history_date_picker_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 24.dp, top = 16.dp),
                )
            },
            showModeToggle = false,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
internal fun TrnxRow(
    trnx: Trnx,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.appColorScheme
    val shape = RoundedCornerShape(12.dp)
    val operatorName = OperatorDisplayNames.forCode(trnx.ispCode)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(colors.surface)
            .border(1.dp, colors.outlineVariant, shape)
            .clickable(onClick = onClick)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = trnx.phoneNumber,
                style = MaterialTheme.appTypography.titleSmall,
                color = colors.contentPrimary,
            )
            Text(
                text = "$operatorName · ${trnx.planTitle()}",
                style = MaterialTheme.appTypography.bodySmall,
                color = colors.contentSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = formatDateTime(trnx.createdAtMillis),
                style = MaterialTheme.appTypography.labelSmall,
                color = colors.contentSecondary,
            )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = formatKyat(trnx.amountMmk),
                style = MaterialTheme.appTypography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = colors.contentPrimary,
            )
            StatusChip(status = trnx.status)
        }
    }
}

@Composable
private fun OperatorFilterDropdown(
    selected: Set<String>,
    onToggle: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = selected.isNotEmpty(),
            onClick = { expanded = true },
            label = {
                Text(
                    if (selected.isEmpty()) {
                        stringResource(R.string.history_filter_operator)
                    } else {
                        stringResource(R.string.history_filter_operator_selected, selected.size)
                    },
                )
            },
            trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = null) },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            HistoryIspFilter.entries.forEach { operator ->
                val checked = operator.code in selected
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Text(
                                text = operator.label,
                                color = MaterialTheme.appColorScheme.contentPrimary,
                                modifier = Modifier.padding(start = 4.dp),
                            )
                        }
                    },
                    onClick = { onToggle(operator.code) },
                )
            }
        }
    }
}

@Composable
private fun StatusFilterDropdown(
    selected: Set<String>,
    onToggle: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        FilterChip(
            selected = selected.isNotEmpty(),
            onClick = { expanded = true },
            label = {
                Text(
                    if (selected.isEmpty()) {
                        stringResource(R.string.history_filter_status)
                    } else {
                        stringResource(R.string.history_filter_status_selected, selected.size)
                    },
                )
            },
            trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, contentDescription = null) },
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            HistoryStatusFilter.entries.forEach { status ->
                val checked = status.storage in selected
                DropdownMenuItem(
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Text(
                                text = stringResource(
                                    when (status) {
                                        HistoryStatusFilter.SUCCESS -> R.string.history_filter_status_success
                                        HistoryStatusFilter.PENDING -> R.string.history_filter_status_pending
                                        HistoryStatusFilter.FAILED -> R.string.history_filter_status_failed
                                    },
                                ),
                                color = MaterialTheme.appColorScheme.contentPrimary,
                                modifier = Modifier.padding(start = 4.dp),
                            )
                        }
                    },
                    onClick = { onToggle(status.storage) },
                )
            }
        }
    }
}

@Composable
internal fun StatusChip(status: TrnxStatus) {
    val colors = MaterialTheme.appColorScheme
    val spacing = MaterialTheme.appSpacing
    val (label, container, content) = when (status) {
        TrnxStatus.Success -> Triple(
            stringResource(UiR.string.ds_receipt_status_success),
            colors.success.copy(alpha = 0.16f),
            colors.success,
        )
        TrnxStatus.Pending -> Triple(
            stringResource(UiR.string.ds_receipt_status_pending),
            colors.warning.copy(alpha = 0.16f),
            colors.warning,
        )
        TrnxStatus.Failed -> Triple(
            stringResource(UiR.string.ds_receipt_status_failed),
            colors.error.copy(alpha = 0.16f),
            colors.error,
        )
    }
    Text(
        text = label,
        style = MaterialTheme.appTypography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
        color = content,
        modifier = Modifier
            .clip(MaterialTheme.appShapes.pill)
            .background(container)
            .padding(horizontal = spacing.small, vertical = spacing.extraExtraSmall),
    )
}

@Composable
internal fun Trnx.planTitle(): String = when (planKind) {
    PlanKind.Denomination -> stringResource(R.string.history_item_denomination, formatKyat(amountMmk))
    PlanKind.CustomAmount -> stringResource(R.string.history_item_custom)
    PlanKind.DataPackage -> planName
}

@Composable
internal fun Trnx.validityLabel(): String? = validityDays?.let { formatValidity(it) }
