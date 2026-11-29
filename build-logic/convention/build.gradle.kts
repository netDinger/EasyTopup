plugins {
    `kotlin-dsl`
}

group = "com.ppk.easytopup.buildlogic"

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "easytopup.android.application"
            implementationClass = "plugins.AndroidApplicationConventionPlugin"
        }
        register("androidApplicationCompose") {
            id = "easytopup.android.application.compose"
            implementationClass = "plugins.AndroidApplicationComposeConventionPlugin"
        }
        register("androidLibrary") {
            id = "easytopup.android.library"
            implementationClass = "plugins.AndroidLibraryConventionPlugin"
        }
        register("androidLibraryCompose") {
            id = "easytopup.android.library.compose"
            implementationClass = "plugins.AndroidLibraryComposeConventionPlugin"
        }
    }
}
