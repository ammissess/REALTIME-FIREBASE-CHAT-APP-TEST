package com.example.chatapprealtime.feature.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.mapbox.geojson.Point
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState

@Composable
fun MapScreen(
    lat: Double,
    lng: Double,
    label: String
) {
    val point = Point.fromLngLat(lng, lat)

    val viewportState = rememberMapViewportState {
        setCameraOptions {
            center(point)
            zoom(14.0)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MapboxMap(
            modifier = Modifier.fillMaxSize(),
            mapViewportState = viewportState
        )

        Text(
            text = label,
            modifier = Modifier
                .statusBarsPadding()
                .padding(16.dp)
        )
    }
}