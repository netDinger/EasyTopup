package com.ppk.easytopup.core.common.result

/** Marker for every error carried by [DataResult.Error]. */
interface DataError

enum class NetworkError : DataError {
    NO_CONNECTION,
    TIMEOUT,
    SERIALIZATION,
    UNKNOWN,
}

enum class LocalError : DataError {
    NO_ACTIVE_SESSION,
    UNKNOWN,
}
