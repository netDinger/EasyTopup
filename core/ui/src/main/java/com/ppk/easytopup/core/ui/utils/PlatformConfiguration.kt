package com.ppk.easytopup.core.ui.utils

import android.content.res.Resources

object PlatformConfiguration {
    private val resources = Resources.getSystem()

    val screenWidthDp: Int
        get() = (resources.displayMetrics.widthPixels / resources.displayMetrics.density).toInt()

    val screenHeightDp: Int
        get() = (resources.displayMetrics.heightPixels / resources.displayMetrics.density).toInt()

    val fontScale: Float
        get() = resources.configuration.fontScale
}
