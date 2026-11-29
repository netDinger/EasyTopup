package com.ppk.easytopup.core.common.session

import kotlinx.coroutines.flow.StateFlow

interface CurrentUserProvider {
    val userId: StateFlow<String?>
    val username: StateFlow<String?>
}
