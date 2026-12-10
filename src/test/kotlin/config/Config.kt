package io.github.bartechlab.mda.config

import java.io.File
import java.net.URI
import java.net.URL
import java.time.Duration

/**
 * The single place for everything that differs between machines.
 * Each value has a default that works for a local emulator and can be overridden by an environment variable.
 */
object Config {
    /** Application id of the app under test. */
    const val APP_PACKAGE = "com.saucelabs.mydemoapp.android"

    /** Appium server address. */
    val appiumUrl: URL = URI(env("APPIUM_URL") ?: "http://127.0.0.1:4723").toURL()

    /** APK under test. A relative path is resolved against the project directory. */
    val appPath: String = File(env("APP_PATH") ?: "apps/my-demo-app.apk").absolutePath

    /** Serial of the device to use, as printed by `adb devices`. Unset: the only connected device. */
    val deviceUdid: String? = env("DEVICE_UDID")

    /** Name of an emulator (AVD) that Appium starts when it is not running yet. Unset: use a running device. */
    val avdName: String? = env("AVD_NAME")

    /** Maximum time for each explicit wait. */
    val waitTimeout: Duration = Duration.ofSeconds(seconds("WAIT_TIMEOUT_SECONDS", default = 10))

    /** Where screenshots and page sources of failed tests are written. */
    val failureDir: File = File(env("FAILURE_DIR") ?: "build/reports/failures")

    private fun env(name: String): String? = System.getenv(name)?.takeIf { it.isNotBlank() }

    private fun seconds(name: String, default: Long): Long {
        val value = env(name) ?: return default
        return value.toLongOrNull() ?: error("$name must be a whole number of seconds, but is '$value'")
    }
}
