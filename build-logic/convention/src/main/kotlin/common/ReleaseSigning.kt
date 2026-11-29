package common

import org.gradle.api.Project
import java.io.File
import java.util.Properties

/** Keys written to root `local.properties` (local + CI). */
object ReleaseSigningKeys {
    const val KEYSTORE = "RELEASE_KEYSTORE"
    const val KEYSTORE_PASSWORD = "RELEASE_KEYSTORE_PASSWORD"
    const val KEY_ALIAS = "RELEASE_KEY_ALIAS"
    const val KEY_PASSWORD = "RELEASE_KEY_PASSWORD"
}

data class ReleaseSigningCredentials(
    val storeFilePath: String,
    val storePassword: String,
    val keyAlias: String,
    val keyPassword: String,
) {
    fun resolveStoreFile(rootProject: Project): File {
        val candidate = File(storeFilePath.trim())
        return if (candidate.isAbsolute) candidate else rootProject.file(storeFilePath.trim())
    }
}

/**
 * Optional release signing from root `local.properties`.
 * Debug builds work without these keys; CI / assembleRelease should provide them.
 */
fun Project.optionalReleaseSigningCredentials(): ReleaseSigningCredentials? {
    val propsFile = rootProject.layout.projectDirectory.file("local.properties").asFile
    if (!propsFile.exists()) return null

    val properties = Properties()
    propsFile.inputStream().use { properties.load(it) }

    fun prop(key: String): String? = properties.getProperty(key)?.trim()?.takeIf { it.isNotEmpty() }

    val store = prop(ReleaseSigningKeys.KEYSTORE) ?: return null
    val storePassword = prop(ReleaseSigningKeys.KEYSTORE_PASSWORD) ?: return null
    val keyAlias = prop(ReleaseSigningKeys.KEY_ALIAS) ?: return null
    val keyPassword = prop(ReleaseSigningKeys.KEY_PASSWORD) ?: return null

    return ReleaseSigningCredentials(store, storePassword, keyAlias, keyPassword)
}
