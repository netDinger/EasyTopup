package com.ppk.easytopup.core.network

/** Builds public asset URLs for ISP logos. Local builds may return null. */
fun interface StorageUrlResolver {
    fun publicUrl(bucket: String, path: String): String?
}
