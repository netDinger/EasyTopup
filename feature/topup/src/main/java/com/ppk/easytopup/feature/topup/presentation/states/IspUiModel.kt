package com.ppk.easytopup.feature.topup.presentation.states

import com.ppk.easytopup.feature.topup.domain.model.IspCode

data class IspUiModel(
    val code: IspCode,
    val displayName: String,
    val logoUrl: String?,
)
