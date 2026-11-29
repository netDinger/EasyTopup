plugins {
    alias(libs.plugins.easytopup.android.application.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.baselineprofile)
}

android {
    buildFeatures {
        buildConfig = true
    }
    ksp {
        arg("room.schemaLocation", "$projectDir/schemas")
    }
}


dependencies {
    implementation(projects.core.common)
    implementation(projects.core.ui)
    implementation(projects.core.prefs)
    implementation(projects.core.network)
    implementation(projects.shared.trnx)
    implementation(projects.feature.auth)
    implementation(projects.feature.topup)
    implementation(projects.feature.trnxhistory)
    implementation(projects.feature.profile)
    baselineProfile(projects.baselineprofile)

    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.appcompat)
    implementation(libs.koin.android)
    implementation(libs.koin.androidx.compose)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.timber)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.sqlcipher.android)
    implementation("androidx.sqlite:sqlite-ktx:2.4.0")
}
