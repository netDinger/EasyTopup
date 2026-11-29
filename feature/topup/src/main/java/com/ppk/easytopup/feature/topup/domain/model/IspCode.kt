package com.ppk.easytopup.feature.topup.domain.model

import com.ppk.easytopup.core.common.operator.OperatorDisplayNames
import kotlinx.serialization.Serializable

/** Operators supported by this app. [code] matches backend `isp.code`. */
@Serializable
enum class IspCode(val code: String, val fallbackDisplayName: String) {
    MPT("MPT", OperatorDisplayNames.MPT),
    ATOM("ATOM", OperatorDisplayNames.ATOM),
    OOREDOO("OOREDOO", OperatorDisplayNames.U9),
    MYTEL("MYTEL", OperatorDisplayNames.MYTEL),
    ;

    companion object {
        fun fromCode(code: String): IspCode? = entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
    }
}
