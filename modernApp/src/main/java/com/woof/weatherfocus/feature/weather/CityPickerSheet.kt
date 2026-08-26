package com.woof.weatherfocus.feature.weather

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.woof.weatherfocus.R
import com.woof.weatherfocus.core.model.FeaturedLocations
import com.woof.weatherfocus.core.model.WeatherLocation
import com.woof.weatherfocus.ui.theme.WeatherFocusThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CityPickerSheet(
    selectedName: String,
    onSelect: (WeatherLocation) -> Unit,
    onCurrentLocation: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = WeatherFocusThemeTokens.colors
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.surface, contentColor = colors.primaryText) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
            Text(stringResource(R.string.city_picker_title), fontSize = 28.sp, fontWeight = FontWeight.Light)
            Text(stringResource(R.string.city_picker_hint), color = colors.secondaryText)
            Spacer(Modifier.height(20.dp))
            Row(
                Modifier.fillMaxWidth().clickable {
                    onCurrentLocation()
                    onDismiss()
                }.padding(vertical = 15.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(9.dp).background(colors.focus, CircleShape))
                Spacer(Modifier.size(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.current_location), fontSize = 18.sp)
                    Text(stringResource(R.string.current_location_hint), color = colors.secondaryText, fontSize = 12.sp)
                }
            }
            HorizontalDivider(color = colors.track)
            LazyColumn(modifier = Modifier.fillMaxWidth().height(420.dp)) {
                items(FeaturedLocations.all) { location ->
                    val displayName = location.displayName()
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            onSelect(location)
                            onDismiss()
                        }.padding(vertical = 15.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.size(7.dp).background(if (displayName == selectedName) colors.focus else colors.track, CircleShape))
                        Spacer(Modifier.size(14.dp))
                        Text(displayName, modifier = Modifier.weight(1f), fontSize = 18.sp)
                        Text(location.nameEn, color = colors.secondaryText, fontSize = 12.sp)
                    }
                    HorizontalDivider(color = colors.track)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
