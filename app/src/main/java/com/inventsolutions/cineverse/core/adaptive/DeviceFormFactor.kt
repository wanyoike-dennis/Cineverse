package com.inventsolutions.cineverse.core.adaptive

import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext

enum class DeviceFormFactor {
    PHONE,
    TABLET,
    TV
}

@Composable
fun rememberDeviceFormFactor(): DeviceFormFactor {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    return rememberDeviceFormFactor(
        context = context,
        screenWidthDp = configuration.screenWidthDp,
        uiMode = configuration.uiMode
    )
}

internal fun rememberDeviceFormFactor(
    context: Context,
    screenWidthDp: Int,
    uiMode: Int
): DeviceFormFactor {
    val isTelevision = (uiMode and Configuration.UI_MODE_TYPE_MASK) ==
        Configuration.UI_MODE_TYPE_TELEVISION ||
        context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)

    return when {
        isTelevision -> DeviceFormFactor.TV
        screenWidthDp >= 600 -> DeviceFormFactor.TABLET
        else -> DeviceFormFactor.PHONE
    }
}
