package com.ppk.easytopup.feature.topup.data.local

import android.content.Context
import com.ppk.easytopup.feature.topup.data.remote.response.IspDto
import com.ppk.easytopup.feature.topup.data.remote.response.IspPrefixDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
internal data class DefaultCatalogFile(
    @SerialName("default_balance_mmk") val defaultBalanceMmk: Long = 500_000,
    @SerialName("isps") val isps: List<IspDto> = emptyList(),
    @SerialName("isp_prefixes") val ispPrefixes: List<IspPrefixDto> = emptyList(),
)

/** Loads bundled `default.json` (ISP catalog + prefixes) for offline / Myanmar builds. */
internal class DefaultCatalogLoader(
    private val context: Context,
    private val json: Json = Json { ignoreUnknownKeys = true },
) {
    fun load(): DefaultCatalogFile {
        val text = context.assets.open(ASSET_NAME).bufferedReader().use { it.readText() }
        return json.decodeFromString(DefaultCatalogFile.serializer(), text)
    }

    private companion object {
        const val ASSET_NAME = "default.json"
    }
}
