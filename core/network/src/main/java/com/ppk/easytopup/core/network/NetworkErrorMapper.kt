package com.ppk.easytopup.core.network

import com.ppk.easytopup.core.common.result.NetworkError
import kotlinx.serialization.SerializationException
import java.io.IOException

/** Maps local / I/O failures to [NetworkError]. Never call with a CancellationException. */
fun Throwable.toNetworkError(): NetworkError = when (this) {
    is SerializationException, is IllegalArgumentException -> NetworkError.SERIALIZATION
    is IOException -> NetworkError.NO_CONNECTION
    else -> NetworkError.UNKNOWN
}
