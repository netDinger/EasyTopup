package com.ppk.easytopup.feature.topup.presentation

import androidx.annotation.DrawableRes
import com.ppk.easytopup.feature.topup.R
import com.ppk.easytopup.feature.topup.domain.model.IspCode

@DrawableRes
fun ispLogoRes(code: IspCode): Int = when (code) {
    IspCode.MPT -> R.drawable.ic_mpt
    IspCode.ATOM -> R.drawable.ic_atom
    IspCode.OOREDOO -> R.drawable.ic_u_nine
    IspCode.MYTEL -> R.drawable.ic_mytel
}
