package plugins

import com.android.build.api.dsl.ApplicationExtension
import common.EtBuildConfig
import common.optionalReleaseSigningCredentials
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinAndroidProjectExtension

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        pluginManager.apply("com.android.application")
        pluginManager.apply("org.jetbrains.kotlin.android")

        val releaseSigning = optionalReleaseSigningCredentials()

        extensions.configure<ApplicationExtension> {
            namespace = EtBuildConfig.APPLICATION_ID
            compileSdk = EtBuildConfig.COMPILE_SDK
            defaultConfig {
                applicationId = EtBuildConfig.APPLICATION_ID
                minSdk = EtBuildConfig.MIN_SDK
                targetSdk = EtBuildConfig.TARGET_SDK
                versionCode = 1
                versionName = "1.0.0"
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
            if (releaseSigning != null) {
                val keystoreFile = releaseSigning.resolveStoreFile(rootProject)
                check(keystoreFile.isFile) {
                    "Release keystore not found at: ${keystoreFile.absolutePath}"
                }
                signingConfigs {
                    create("release") {
                        storeFile = keystoreFile
                        storePassword = releaseSigning.storePassword
                        keyAlias = releaseSigning.keyAlias
                        keyPassword = releaseSigning.keyPassword
                    }
                }
            }
            buildTypes {
                release {
                    isMinifyEnabled = true
                    proguardFiles(
                        getDefaultProguardFile("proguard-android-optimize.txt"),
                        "proguard-rules.pro",
                    )
                    if (releaseSigning != null) {
                        signingConfig = signingConfigs.getByName("release")
                    }
                }
            }
        }

        extensions.configure<KotlinAndroidProjectExtension> {
            compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
        }

        dependencies {
            "implementation"(libs.findLibrary("androidx-core-ktx").get())
            "testImplementation"(libs.findLibrary("junit").get())
        }
    }
}

private val Project.libs
    get() = extensions.getByType(org.gradle.api.artifacts.VersionCatalogsExtension::class.java)
        .named("libs")
