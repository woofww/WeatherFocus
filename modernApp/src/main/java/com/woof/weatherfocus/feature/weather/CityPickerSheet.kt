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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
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
    selectedLocationId: String?,
    favoriteIds: Set<String>,
    recentIds: List<String>,
    onSelect: (WeatherLocation) -> Unit,
    onToggleFavorite: (WeatherLocation) -> Unit,
    onCurrentLocation: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = WeatherFocusThemeTokens.colors
    val favorites = FeaturedLocations.all.filter { it.id in favoriteIds }
    val recents = recentIds
        .mapNotNull { id -> FeaturedLocations.all.firstOrNull { it.id == id } }
        .filterNot { it.id in favoriteIds }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = colors.surfaceElevated, contentColor = colors.primaryText) {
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
            LazyColumn(modifier = Modifier.fillMaxWidth().height(440.dp)) {
                if (favorites.isNotEmpty()) {
                    item { CitySectionHeader(stringResource(R.string.city_favorites)) }
                    items(favorites) { location ->
                        CityRow(location, selectedLocationId, true, onSelect, onToggleFavorite)
                    }
                }
                if (recents.isNotEmpty()) {
                    item { CitySectionHeader(stringResource(R.string.city_recent)) }
                    items(recents) { location ->
                        CityRow(location, selectedLocationId, location.id in favoriteIds, onSelect, onToggleFavorite)
                    }
                }
                item { CitySectionHeader(stringResource(R.string.city_featured)) }
                items(FeaturedLocations.all) { location ->
                    CityRow(location, selectedLocationId, location.id in favoriteIds, onSelect, onToggleFavorite)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CitySectionHeader(title: String) {
    val colors = WeatherFocusThemeTokens.colors
    Text(
        title,
        color = colors.secondaryText,
        fontSize = 12.sp,
        letterSpacing = 1.2.sp,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
    )
}

@Composable
private fun CityRow(
    location: WeatherLocation,
    selectedLocationId: String?,
    isFavorite: Boolean,
    onSelect: (WeatherLocation) -> Unit,
    onToggleFavorite: (WeatherLocation) -> Unit,
) {
    val colors = WeatherFocusThemeTokens.colors
    val selected = location.id == selectedLocationId
    val favoriteAction = if (isFavorite) {
        stringResource(R.string.city_remove_favorite)
    } else {
        stringResource(R.string.city_add_favorite)
    }
    Row(
        Modifier.fillMaxWidth().clickable { onSelect(location) }.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(7.dp).background(if (selected) colors.focus else colors.track, CircleShape))
        Spacer(Modifier.size(14.dp))
        Text(location.displayName(), modifier = Modifier.weight(1f), fontSize = 18.sp)
        Text(location.nameEn, color = colors.secondaryText, fontSize = 12.sp)
        Spacer(Modifier.size(6.dp))
        Box(
            Modifier
                .size(44.dp)
                .clickable { onToggleFavorite(location) }
                .semantics {
                    contentDescription = favoriteAction
                },
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (isFavorite) "★" else "☆",
                color = if (isFavorite) colors.energy else colors.secondaryText,
                fontSize = 22.sp,
            )
        }
    }
    HorizontalDivider(color = colors.track)
}
