package com.woof.weatherfocus.core.settings

import java.util.Locale

enum class LanguageSetting {
    FollowSystem,
    SimplifiedChinese,
    English,
    ;

    fun locale(): Locale? = when (this) {
        FollowSystem -> null
        SimplifiedChinese -> Locale.SIMPLIFIED_CHINESE
        English -> Locale.ENGLISH
    }

    /** QWeather language tag that matches this setting. */
    fun qweatherLang(): String = when (this) {
        FollowSystem ->
            if (Locale.getDefault().language == Locale.CHINESE.language) "zh-hans" else "en"
        SimplifiedChinese -> "zh-hans"
        English -> "en"
    }
}
