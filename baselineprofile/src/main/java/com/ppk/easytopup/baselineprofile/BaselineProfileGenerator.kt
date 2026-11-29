package com.ppk.easytopup.baselineprofile

import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Cold-startup baseline profile scaffold.
 *
 * Needs a managed/connected device. From a machine with GMD set up:
 * `./gradlew :app:generateReleaseBaselineProfile`
 *
 * On AGP 8.8.2 this module compiles and wires into `:app`; full profile
 * generation is optional for the coding test.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class BaselineProfileGenerator {

    @get:Rule
    val rule = BaselineProfileRule()

    @Test
    fun generate() {
        rule.collect(
            packageName = TARGET_PACKAGE,
            includeInStartupProfile = true,
        ) {
            startActivityAndWait()
        }
    }
}
