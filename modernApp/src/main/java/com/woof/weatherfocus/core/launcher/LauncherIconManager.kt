package com.woof.weatherfocus.core.launcher

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

enum class LauncherIcon(val aliasClassName: String) {
    Focus("com.woof.weatherfocus.launcher.FocusIcon"),
    Solar("com.woof.weatherfocus.launcher.SolarIcon"),
    Mono("com.woof.weatherfocus.launcher.MonoIcon"),
}

class LauncherIconManager(private val context: Context) {
    fun activate(icon: LauncherIcon) {
        LauncherIcon.entries.forEach { candidate ->
            context.packageManager.setComponentEnabledSetting(
                ComponentName(context, candidate.aliasClassName),
                if (candidate == icon) PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                else PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP,
            )
        }
    }
}
