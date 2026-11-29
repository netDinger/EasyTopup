package com.ppk.easytopup.core.common.operator

/**
 * Single source for operator labels shown in UI.
 * Backend/storage codes stay stable (e.g. `U9`); display uses these names.
 */
object OperatorDisplayNames {
    const val MPT = "MPT"
    const val ATOM = "ATOM"
    const val U9 = "U9"
    const val MYTEL = "Mytel"

    fun forCode(code: String): String = when (code.trim().uppercase()) {
        "MPT" -> MPT
        "ATOM" -> ATOM
        "OOREDOO" -> U9
        "MYTEL" -> MYTEL
        else -> code
    }
}
