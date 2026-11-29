package com.ppk.easytopup.core.ui.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.platform.LocalConfiguration

enum class DeviceWidthClass {
    Compact,
    Medium,
    Expanded,
    Large,
    ExtraLarge,
}

@Immutable
data class DeviceType(
    val widthClass: DeviceWidthClass,
    val widthDp: Int,
    val heightDp: Int,
)

fun getDeviceType(widthDp: Int, heightDp: Int): DeviceType {
    val widthClass = when {
        widthDp < 600 -> DeviceWidthClass.Compact
        widthDp < 840 -> DeviceWidthClass.Medium
        widthDp < 1200 -> DeviceWidthClass.Expanded
        widthDp < 1600 -> DeviceWidthClass.Large
        else -> DeviceWidthClass.ExtraLarge
    }
    return DeviceType(widthClass = widthClass, widthDp = widthDp, heightDp = heightDp)
}

@Composable
fun getDeviceType(): DeviceType {
    val configuration = LocalConfiguration.current
    return getDeviceType(
        widthDp = configuration.screenWidthDp.coerceAtLeast(1),
        heightDp = configuration.screenHeightDp.coerceAtLeast(1),
    )
}
