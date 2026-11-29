package com.ppk.easytopup.feature.topup.presentation.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ppk.easytopup.core.common.network.NetworkMonitor
import com.ppk.easytopup.core.common.operator.OperatorDisplayNames
import com.ppk.easytopup.core.common.result.DataResult
import com.ppk.easytopup.core.common.session.CurrentUserProvider
import com.ppk.easytopup.feature.topup.domain.model.IspCatalog
import com.ppk.easytopup.feature.topup.domain.model.IspCode
import com.ppk.easytopup.feature.topup.domain.usecase.CashInError
import com.ppk.easytopup.feature.topup.domain.usecase.CashInUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.ObserveCatalogUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.ObserveUserBalanceUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.RefreshUserBalanceUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.SyncCatalogUseCase
import com.ppk.easytopup.feature.topup.domain.usecase.SyncIspPrefixesUseCase
import com.ppk.easytopup.feature.topup.presentation.states.BalanceUiState
import com.ppk.easytopup.feature.topup.presentation.states.HomeUiState
import com.ppk.easytopup.feature.topup.presentation.states.IspUiModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    observeCatalog: ObserveCatalogUseCase,
    private val syncCatalog: SyncCatalogUseCase,
    private val syncIspPrefixes: SyncIspPrefixesUseCase,
    observeUserBalance: ObserveUserBalanceUseCase,
    private val refreshUserBalance: RefreshUserBalanceUseCase,
    private val cashIn: CashInUseCase,
    networkMonitor: NetworkMonitor,
    currentUser: CurrentUserProvider,
    private val clock: () -> Long = System::currentTimeMillis,
) : ViewModel() {

    private val balanceRefresh = MutableStateFlow(BalanceRefreshState())
    private val cashInState = MutableStateFlow(CashInUi())
    private var balanceRefreshJob: Job? = null
    private var lastBalanceRefreshAt = 0L

    private val catalogOnline = combine(observeCatalog(), networkMonitor.isOnline, ::Pair)

    val uiState: StateFlow<HomeUiState> = combine(
        currentUser.username,
        observeUserBalance(),
        balanceRefresh,
        cashInState,
        catalogOnline,
    ) { username, balance, refresh, cashInUi, catalogOnlinePair ->
        val (catalogs, online) = catalogOnlinePair
        HomeUiState(
            username = username,
            balance = BalanceUiState(
                balanceMmk = balance?.balanceMmk,
                isRefreshing = refresh.isRefreshing,
                isStale = refresh.lastFailed && !refresh.isRefreshing,
            ),
            isps = supportedIsps(catalogs),
            isOnline = online,
            isCashingIn = cashInUi.loading,
            cashInError = cashInUi.error,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), HomeUiState())

    init {
        syncCatalog()
        syncIspPrefixes()
        refreshBalance(force = true)
    }

    fun onScreenVisible() = refreshBalance(force = false)

    fun onDismissCashInError() = cashInState.update { it.copy(error = null) }

    fun onCashIn() {
        if (cashInState.value.loading) return
        viewModelScope.launch {
            cashInState.value = CashInUi(loading = true)
            when (val result = cashIn()) {
                is DataResult.Success -> cashInState.value = CashInUi()
                is DataResult.Error -> cashInState.value = CashInUi(error = result.error)
            }
        }
    }

    private fun refreshBalance(force: Boolean) {
        val now = clock()
        if (!force && now - lastBalanceRefreshAt < BALANCE_REFRESH_THROTTLE_MILLIS) return
        if (balanceRefreshJob?.isActive == true) return
        lastBalanceRefreshAt = now
        balanceRefreshJob = viewModelScope.launch {
            balanceRefresh.update { it.copy(isRefreshing = true) }
            val result = refreshUserBalance()
            balanceRefresh.value = BalanceRefreshState(
                isRefreshing = false,
                lastFailed = result is DataResult.Error,
            )
        }
    }

    private fun supportedIsps(catalogs: List<IspCatalog>): List<IspUiModel> =
        IspCode.entries.map { code ->
            val isp = catalogs.firstOrNull { it.isp.code == code }?.isp
            IspUiModel(
                code = code,
                displayName = OperatorDisplayNames.forCode(code.code),
                logoUrl = isp?.logoUrl,
            )
        }

    private data class BalanceRefreshState(
        val isRefreshing: Boolean = false,
        val lastFailed: Boolean = false,
    )

    private data class CashInUi(
        val loading: Boolean = false,
        val error: CashInError? = null,
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val BALANCE_REFRESH_THROTTLE_MILLIS = 10_000L
    }
}
