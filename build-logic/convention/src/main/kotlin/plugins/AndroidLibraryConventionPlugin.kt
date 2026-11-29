package plugins

import com.android.build.api.dsl.LibraryExtension
import common.EtBuildConfig
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) = with(target) {
        // AGP 9+ provides built-in Kotlin — do not apply org.jetbrains.kotlin.android.
        pluginManager.apply("com.android.library")

        extensions.configure<LibraryExtension> {
            namespace = "com.ppk.easytopup." + path.removePrefix(":").replace(':', '.')
            compileSdk = EtBuildConfig.COMPILE_SDK
            defaultConfig {
                minSdk = EtBuildConfig.MIN_SDK
                testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
            compileOptions {
                sourceCompatibility = JavaVersion.VERSION_17
                targetCompatibility = JavaVersion.VERSION_17
            }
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
