package io.github.bartechlab.mda.driver

import io.appium.java_client.android.AndroidDriver
import io.appium.java_client.android.options.UiAutomator2Options
import io.github.bartechlab.mda.config.Config
import java.time.Duration

/** Builds the capabilities and opens an Appium session. */
object DriverFactory {
    // A cold emulator, for example in CI, needs more than the 20-second defaults to install
    // the UiAutomator2 server and to start the app for the first time.
    private val deviceSetupTimeout = Duration.ofSeconds(120)

    fun create(): AndroidDriver {
        // Neither noReset nor fullReset is set, so Appium applies its default reset:
        // app data is cleared and the app restarted for every session, without reinstalling the APK.
        val options = UiAutomator2Options()
            .setApp(Config.appPath)
            // The launcher activity is a splash screen that closes itself; the session is ready on the main one.
            .setAppWaitActivity("${Config.APP_PACKAGE}.view.activities.MainActivity")
            .setAppWaitDuration(deviceSetupTimeout)
            .setUiautomator2ServerInstallTimeout(deviceSetupTimeout)
            .setUiautomator2ServerLaunchTimeout(deviceSetupTimeout)
            .setAdbExecTimeout(deviceSetupTimeout)
            .setDisableWindowAnimation(true)
            .setNewCommandTimeout(Duration.ofSeconds(60))

        if (Config.deviceUdid != null) options.setUdid(Config.deviceUdid)
        if (Config.avdName != null) options.setAvd(Config.avdName)

        return AndroidDriver(Config.appiumUrl, options)
    }
}
