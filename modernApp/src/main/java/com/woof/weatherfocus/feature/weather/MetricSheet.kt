package com.woof.weatherfocus.feature.weather

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.woof.weatherfocus.R
import com.woof.weatherfocus.core.model.WeatherMetric
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MetricSheet(metric: WeatherMetric, onDismiss: () -> Unit) {
    val colors = WeatherFocusThemeTokens.colors
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.surfaceElevated, contentColor = colors.primaryText) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 28.dp).padding(bottom = 36.dp)) {
            Text(stringResource(R.string.metric_detail_title), color = colors.secondaryText, fontSize = 12.sp)
            Spacer(Modifier.height(18.dp))
            Text(metric.value, fontSize = 42.sp, fontWeight = FontWeight.Light)
            Text(metric.label, color = colors.secondaryText, fontSize = 16.sp)
        }
    }
}
