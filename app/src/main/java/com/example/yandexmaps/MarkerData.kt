package com.example.yandexmaps

import com.yandex.mapkit.geometry.Point


data class MarkerData(
    val point: Point,
    val title: String? = null
)