package com.ppk.easytopup.feature.topup.domain.phone

import com.ppk.easytopup.feature.topup.domain.model.IspCode

data class IspPrefix(
    val prefix: String,
    val isp: IspCode,
)

class IspPrefixTable(prefixes: List<IspPrefix>) {
    private val byLengthDescending = prefixes.sortedByDescending { it.prefix.length }

    fun match(localNumber: String): IspCode? =
        byLengthDescending.firstOrNull { localNumber.startsWith(it.prefix) }?.isp

    companion object {
        val Default = IspPrefixTable(
            buildList {
                addRange(20..25, IspCode.MPT)
                addRange(260..268, IspCode.MPT)
                addRange(40..45, IspCode.MPT)
                addRange(47..47, IspCode.MPT)
                addRange(49..49, IspCode.MPT)
                addRange(50..56, IspCode.MPT)
                addRange(73..73, IspCode.MPT)
                addRange(83..89, IspCode.MPT)
                addRange(91..91, IspCode.MPT)
                addRange(75..79, IspCode.ATOM)
                addRange(95..97, IspCode.OOREDOO)
                addRange(68..69, IspCode.MYTEL)
            },
        )

        private fun MutableList<IspPrefix>.addRange(range: IntRange, isp: IspCode) {
            range.forEach { add(IspPrefix(prefix = "09$it", isp = isp)) }
        }
    }
}

fun resolvePrefixTable(
    roomPrefixes: List<IspPrefix>,
    fallback: IspPrefixTable = IspPrefixTable.Default,
): IspPrefixTable =
    if (roomPrefixes.isNotEmpty()) IspPrefixTable(roomPrefixes) else fallback
