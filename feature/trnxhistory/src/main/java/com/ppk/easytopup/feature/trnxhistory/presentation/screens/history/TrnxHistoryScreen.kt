package com.ppk.easytopup.feature.trnxhistory.presentation.screens.history

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.background
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ppk.easytopup.core.ui.components.AppBanner
import com.ppk.easytopup.core.ui.components.AppBannerTone
import com.ppk.easytopup.core.ui.components.AppEmptyState
import com.ppk.easytopup.core.ui.components.AppPrimaryButton
import com.ppk.easytopup.core.ui.components.AppSecondaryButton
import com.ppk.easytopup.core.ui.components.AppTopBar
import com.ppk.easytopup.core.ui.components.EtShimmerColumn
import com.ppk.easytopup.core.ui.theme.appColorScheme
import com.ppk.easytopup.core.ui.theme.appSpacing
import com.ppk.easytopup.core.ui.theme.appTypography
import com.ppk.easytopup.feature.trnxhistory.R
import com.ppk.easytopup.feature.trnxhistory.presentation.components.HistoryDateRangeDialog
import com.ppk.easytopup.feature.trnxhistory.presentation.components.HistoryFilterRow
import com.ppk.easytopup.feature.trnxhistory.presentation.components.HistorySearchField
import com.ppk.easytopup.feature.trnxhistory.presentation.components.TrnxRow
import com.ppk.easytopup.feature.trnxhistory.presentation.navigation.TrnxHistoryNavCallbacks
import com.ppk.easytopup.feature.trnxhistory.presentation.navigation.TrnxHistoryRoutes
import com.ppk.easytopup.feature.trnxhistory.presentation.states.TrnxHistoryUiState
import org.koin.androidx.compose.koinViewModel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

fun NavGraphBuilder.trnxHistoryScreen(
    modifier: Modifier = Modifier,
    onNavRoute: (TrnxHistoryNavCallbacks) -> Unit,
) {
    composable<TrnxHistoryRoutes.Root> {
        val viewModel: TrnxHistoryViewModel = koinViewModel()
        val state by viewModel.uiState.collectAsStateWithLifecycle()

        LifecycleStartEffect(viewModel) {
            viewModel.onScreenVisible()
            onStopOrDispose { }
        }

        TrnxHistoryScreen(
            state = state,
            actions = TrnxHistoryActions(
                onSearchChange = viewModel::onSearchChange,
                onClearSearch = viewModel::onClearSearch,
                onIspToggle = viewModel::onIspToggle,
                onStatusToggle = viewModel::onStatusToggle,
                onDateRangeSelected = viewModel::onDateRangeSelected,
                onSortToggle = viewModel::onSortToggle,
                onClearFilters = viewModel::onClearFilters,
                onLoadMore = viewModel::onLoadMore,
                onTrnxClick = { onNavRoute(TrnxHistoryNavCallbacks.History.ToDetail(it)) },
                onMakeTopup = { onNavRoute(TrnxHistoryNavCallbacks.History.ToTopup) },
            ),
            modifier = modifier,
        )
    }
}

data class TrnxHistoryActions(
    val onSearchChange: (String) -> Unit = {},
    val onClearSearch: () -> Unit = {},
    val onIspToggle: (String) -> Unit = {},
    val onStatusToggle: (String) -> Unit = {},
    val onDateRangeSelected: (Long?, Long?) -> Unit = { _, _ -> },
    val onSortToggle: () -> Unit = {},
    val onClearFilters: () -> Unit = {},
    val onLoadMore: () -> Unit = {},
    val onTrnxClick: (String) -> Unit = {},
    val onMakeTopup: () -> Unit = {},
)

@Composable
fun TrnxHistoryScreen(
    state: TrnxHistoryUiState,
    actions: TrnxHistoryActions,
    modifier: Modifier = Modifier,
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    val spacing = MaterialTheme.appSpacing
    val colors = MaterialTheme.appColorScheme

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .imePadding(),
    ) {
        AppTopBar(title = stringResource(R.string.history_title))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = spacing.screenHorizontal),
                verticalArrangement = Arrangement.spacedBy(spacing.small),
            ) {
                HistorySearchField(
                    value = state.filters.search,
                    onValueChange = actions.onSearchChange,
                    onClear = actions.onClearSearch,
                )
                HistoryFilterRow(
                    filters = state.filters,
                    onDateClick = { showDatePicker = true },
                    onIspToggle = actions.onIspToggle,
                    onStatusToggle = actions.onStatusToggle,
                    onSortToggle = actions.onSortToggle,
                    onClearFilters = actions.onClearFilters,
                )
                AnimatedVisibility(visible = state.showSyncWarning) {
                    AppBanner(
                        message = stringResource(
                            if (state.isOnline) R.string.history_sync_failed else R.string.history_offline,
                        ),
                        tone = AppBannerTone.Warning,
                    )
                }
            }
            AnimatedVisibility(visible = state.isSyncing && state.items.isNotEmpty()) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacing.screenHorizontal, vertical = spacing.extraSmall),
                )
            }
            HistoryContent(state = state, actions = actions, modifier = Modifier.weight(1f))
        }
    }

    if (showDatePicker) {
        HistoryDateRangeDialog(
            initialStartUtcMillis = state.filters.selectedStartUtcMillis,
            initialEndUtcMillis = state.filters.selectedEndUtcMillis,
            onApply = { start, end ->
                actions.onDateRangeSelected(start, end)
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false },
        )
    }
}

@Composable
private fun HistoryContent(
    state: TrnxHistoryUiState,
    actions: TrnxHistoryActions,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val firstId = state.items.firstOrNull()?.id
    LaunchedEffect(state.filters) { listState.scrollToItem(0) }
    LaunchedEffect(firstId) {
        if (listState.firstVisibleItemIndex <= 1) listState.animateScrollToItem(0)
    }
    LaunchedEffect(listState, state.canLoadMore, state.isLoadingMore, state.items.size) {
        if (!state.canLoadMore || state.isLoadingMore || state.items.isEmpty()) return@LaunchedEffect
        snapshotFlow {
            val layoutInfo = listState.layoutInfo
            val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            val total = layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 2
        }
            .distinctUntilChanged()
            .filter { it }
            .collect { actions.onLoadMore() }
    }
    when {
        state.items.isEmpty() && (state.isSyncing || state.isInitialLoad) -> Box(
            modifier = modifier
                .fillMaxSize()
                .padding(MaterialTheme.appSpacing.screenHorizontal),
        ) {
            EtShimmerColumn(lines = 6, modifier = Modifier.padding(top = MaterialTheme.appSpacing.large))
        }
        state.items.isEmpty() -> Box(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = MaterialTheme.appSpacing.screenHorizontal),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.appSpacing.medium),
                modifier = Modifier.padding(top = MaterialTheme.appSpacing.extraHuge),
            ) {
                if (state.filters.hasFilters) {
                    AppEmptyState(
                        icon = com.ppk.easytopup.core.ui.icons.AppIcons.Search,
                        title = stringResource(R.string.history_no_results_title),
                        message = stringResource(R.string.history_no_results_message),
                        actionLabel = stringResource(R.string.history_clear_filters),
                        onAction = actions.onClearFilters,
                    )
                } else {
                    AppEmptyState(
                        icon = com.ppk.easytopup.core.ui.icons.AppIcons.Receipt,
                        title = stringResource(R.string.history_empty_title),
                        message = stringResource(R.string.history_empty_message),
                        actionLabel = stringResource(R.string.history_empty_action),
                        onAction = actions.onMakeTopup,
                    )
                }
            }
        }
        else -> LazyColumn(
            state = listState,
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = MaterialTheme.appSpacing.screenHorizontal,
                end = MaterialTheme.appSpacing.screenHorizontal,
                top = MaterialTheme.appSpacing.medium,
                bottom = MaterialTheme.appSpacing.bottomNavigationClearance,
            ),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.appSpacing.medium),
        ) {
            items(items = state.items, key = { it.id }) { trnx ->
                TrnxRow(
                    trnx = trnx,
                    onClick = { actions.onTrnxClick(trnx.id) },
                    modifier = Modifier.animateItem(),
                )
            }
            item(key = "footer") {
                HistoryFooter(state = state, onLoadMore = actions.onLoadMore)
            }
        }
    }
}

@Composable
private fun HistoryFooter(
    state: TrnxHistoryUiState,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when {
            state.isLoadingMore -> Row(
                modifier = Modifier.padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            }
            state.canLoadMore -> AppSecondaryButton(
                text = stringResource(R.string.history_load_more),
                onClick = onLoadMore,
            )
        }
    }
}
