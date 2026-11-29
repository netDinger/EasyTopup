package com.ppk.easytopup.core.common.coroutines

import kotlinx.coroutines.delay

/** Demo delay so Room-backed calls show loading */
const val LOCAL_API_DELAY_MS: Long = 1_000L

suspend fun artificialApiDelay(ms: Long = LOCAL_API_DELAY_MS) {
    delay(ms)
}
