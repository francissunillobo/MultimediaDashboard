package com.pkg.multimediadashboard.data.model

import androidx.compose.runtime.Immutable

/**
 * Pure data model – no Android / Compose dependencies.
 *
 * @Immutable tells the Compose compiler every property is stable so it can
 * skip recomposition when the reference hasn't changed.
 */
@Immutable
data class CarStats(
    val speedKmh: Float       = 0f,    // 0 – 220 km/h
    val rpm: Float            = 800f,  // idle ~800
    val fuelLevel: Float      = 0.65f, // 0.0 – 1.0
    val engineTempC: Float    = 90f,   // normal 80-105 °C
    val odometerKm: Float     = 15_234f,
    val gear: String          = "P",
    val isEngineOn: Boolean   = false,
    val batteryLevel: Float   = 0.72f  // 0.0 – 1.0 (EV/hybrid)
)
