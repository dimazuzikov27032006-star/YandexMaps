package com.example.yandexmaps

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yandex.mapkit.geometry.Point
import kotlinx.coroutines.launch

class MapViewModel : ViewModel() {

    var markers by mutableStateOf<List<MarkerData>>(emptyList())
        private set

    var isSearching by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    /** Точка, куда нужно переместить камеру после поиска */
    var cameraTarget by mutableStateOf<Point?>(null)
        private set

    fun addMarker(point: Point) {
        markers = markers + MarkerData(point)
    }

    fun clearMarkers() {
        markers = emptyList()
        errorMessage = null
    }

    fun onCameraMoved() {
        cameraTarget = null
    }

    fun searchAndAddMarker(query: String) {
        if (query.isBlank()) return
        isSearching = true
        errorMessage = null

        viewModelScope.launch {
            val result = GeocoderService.searchAddress(query)
            if (result != null) {
                val (point, title) = result
                markers = markers + MarkerData(point, title)
                cameraTarget = point
            } else {
                errorMessage = "Адрес или город не найден"
            }
            isSearching = false
        }
    }

    fun getLastTwoDistance(): Double? {
        if (markers.size < 2) return null
        val p1 = markers[markers.size - 2].point
        val p2 = markers.last().point
        return haversineMeters(p1, p2)
    }

    private fun haversineMeters(p1: Point, p2: Point): Double {
        val R = 6371000.0
        val lat1 = Math.toRadians(p1.latitude)
        val lat2 = Math.toRadians(p2.latitude)
        val dLat = lat2 - lat1
        val dLon = Math.toRadians(p2.longitude - p1.longitude)

        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(lat1) * Math.cos(lat2) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
        return R * c
    }
}
