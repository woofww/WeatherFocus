package com.woof.weatherfocus.feature.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.woof.weatherfocus.R
import com.woof.weatherfocus.core.launcher.LauncherIcon
import com.woof.weatherfocus.core.settings.LanguageSetting
import com.woof.weatherfocus.core.settings.TemperatureUnit
import com.woof.weatherfocus.feature.weather.WeatherSettings
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeStyle
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    settings: WeatherSettings,
    onThemeSelected: (WeatherFocusThemeStyle) -> Unit,
    onTemperatureUnitSelected: (TemperatureUnit) -> Unit,
    onLanguageSelected: (LanguageSetting) -> Unit,
    onLauncherIconSelected: (LauncherIcon) -> Unit,
    onShowDailyDatesChanged: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = WeatherFocusThemeTokens.colors
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated,
        contentColor = colors.primaryText,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 44.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item {
                Text(
                    stringResource(R.string.settings_title),
                    color = colors.primaryText,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Light,
                )
            }
            item {
                Column {
                    SectionTitle(stringResource(R.string.theme_title))
                    Spacer(Modifier.height(12.dp))
                    ThemeSelector(settings.theme, onThemeSelected)
                }
            }
            item {
                Column {
                    SectionTitle(stringResource(R.string.temperature_unit_title))
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SelectableOption(
                            label = stringResource(R.string.unit_celsius),
                            selected = settings.temperatureUnit == TemperatureUnit.Celsius,
                            onClick = { onTemperatureUnitSelected(TemperatureUnit.Celsius) },
                            modifier = Modifier.weight(1f),
                        )
                        SelectableOption(
                            label = stringResource(R.string.unit_fahrenheit),
                            selected = settings.temperatureUnit == TemperatureUnit.Fahrenheit,
                            onClick = { onTemperatureUnitSelected(TemperatureUnit.Fahrenheit) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            item {
                Column {
                    SectionTitle(stringResource(R.string.language_title))
                    Spacer(Modifier.height(12.dp))
                    LanguageSetting.entries.forEach { language ->
                        SelectableOption(
                            label = languageLabel(language),
                            selected = settings.language == language,
                            onClick = { onLanguageSelected(language) },
                        )
                    }
                }
            }
            item {
                Column {
                    SectionTitle(stringResource(R.string.app_icon_title))
                    Spacer(Modifier.height(12.dp))
                    LauncherIcon.entries.forEach { icon ->
                        SelectableOption(
                            label = iconLabel(icon),
                            selected = settings.launcherIcon == icon,
                            onClick = { onLauncherIconSelected(icon) },
                            preview = { LauncherPreview(icon) },
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(stringResource(R.string.app_icon_hint), color = colors.secondaryText, fontSize = 12.sp)
                }
            }
            item {
                DateDisplaySetting(settings.showDailyDates, onShowDailyDatesChanged)
            }
            item {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primaryText),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.settings_done), color = colors.background)
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    val colors = WeatherFocusThemeTokens.colors
    Text(title, color = colors.secondaryText, fontSize = 12.sp, letterSpacing = 1.2.sp)
}

@Composable
private fun SelectableOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    preview: (@Composable () -> Unit)? = null,
) {
    val colors = WeatherFocusThemeTokens.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) colors.track else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (preview != null) {
            Box(Modifier.size(30.dp), contentAlignment = Alignment.Center) { preview() }
            Spacer(Modifier.width(12.dp))
        }
        Text(
            label,
            color = if (selected) colors.primaryText else colors.secondaryText,
            fontSize = 16.sp,
            modifier = Modifier.weight(1f),
        )
        Box(Modifier.size(8.dp).background(if (selected) colors.focus else colors.track, CircleShape))
    }
}

@Composable
private fun ThemeSelector(selected: WeatherFocusThemeStyle, onSelect: (WeatherFocusThemeStyle) -> Unit) {
    val colors = WeatherFocusThemeTokens.colors
    Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
        WeatherFocusThemeStyle.entries.forEach { style ->
            val label = when (style) {
                WeatherFocusThemeStyle.Focus -> stringResource(R.string.theme_focus)
                WeatherFocusThemeStyle.Paper -> stringResource(R.string.theme_paper)
                WeatherFocusThemeStyle.Atmosphere -> stringResource(R.string.theme_atmosphere)
            }
            Column(Modifier.clickable { onSelect(style) }, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(38.dp).background(themePreviewColor(style), CircleShape)) {
                    if (style == selected) Box(Modifier.align(Alignment.Center).size(8.dp).background(colors.focus, CircleShape))
                }
                Spacer(Modifier.height(7.dp))
                Text(label, color = if (style == selected) colors.primaryText else colors.secondaryText, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun DateDisplaySetting(showDates: Boolean, onChanged: (Boolean) -> Unit) {
    val colors = WeatherFocusThemeTokens.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.daily_date_setting), color = colors.primaryText)
            Text(stringResource(R.string.daily_date_setting_hint), color = colors.secondaryText, fontSize = 12.sp)
        }
        Switch(checked = showDates, onCheckedChange = onChanged)
    }
}

@Composable
private fun languageLabel(language: LanguageSetting): String = when (language) {
    LanguageSetting.FollowSystem -> stringResource(R.string.language_follow_system)
    LanguageSetting.SimplifiedChinese -> stringResource(R.string.language_chinese)
    LanguageSetting.English -> stringResource(R.string.language_english)
}

@Composable
private fun iconLabel(icon: LauncherIcon): String = when (icon) {
    LauncherIcon.Focus -> stringResource(R.string.app_icon_focus)
    LauncherIcon.Solar -> stringResource(R.string.app_icon_solar)
    LauncherIcon.Mono -> stringResource(R.string.app_icon_mono)
}

@Composable
private fun LauncherPreview(icon: LauncherIcon) {
    Canvas(Modifier.size(26.dp)) {
        val background = when (icon) {
            LauncherIcon.Focus -> Color(0xFF10100F)
            LauncherIcon.Solar -> Color(0xFFF2F0E9)
            LauncherIcon.Mono -> Color(0xFFF1F0EA)
        }
        val ring = when (icon) {
            LauncherIcon.Focus -> Color(0xFFF1F0EA)
            LauncherIcon.Solar -> Color(0xFF171715)
            LauncherIcon.Mono -> Color(0xFF171715)
        }
        val dot = when (icon) {
            LauncherIcon.Focus -> Color(0xFFE44C3B)
            LauncherIcon.Solar -> Color(0xFFCC8A13)
            LauncherIcon.Mono -> Color(0xFF171715)
        }
        val radius = size.minDimension / 2f
        drawCircle(background, radius)
        drawCircle(ring, radius * .62f, style = Stroke(radius * .14f))
        drawCircle(dot, radius * .18f)
    }
}

private fun themePreviewColor(style: WeatherFocusThemeStyle) = when (style) {
    WeatherFocusThemeStyle.Focus -> Color(0xFF10100F)
    WeatherFocusThemeStyle.Paper -> Color(0xFFF2F0E9)
    WeatherFocusThemeStyle.Atmosphere -> Color(0xFF1A3242)
}
