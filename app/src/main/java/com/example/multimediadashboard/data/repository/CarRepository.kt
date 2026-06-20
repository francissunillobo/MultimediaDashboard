package com.pkg.multimediadashboard.data.repository

import com.pkg.multimediadashboard.data.model.CarStats
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.math.abs
import kotlin.random.Random

interface CarRepository {
    /** Emits live car telemetry every second. */
    fun streamCarStats(): Flow<CarStats>
}

class FakeCarRepository : CarRepository {

    override fun streamCarStats(): Flow<CarStats> = flow {
        var speed = 60f
        var rpm   = 2400f

        while (true) {
            // Simulate natural speed drift
            speed = (speed + Random.nextFloat() * 14f - 7f).coerceIn(0f, 220f)
            rpm   = (speed * 30f + Random.nextFloat() * 200f - 100f).coerceIn(800f, 7000f)

            emit(
                CarStats(
                    speedKmh      = speed,
                    rpm           = rpm,
                    fuelLevel     = 0.65f,
                    engineTempC   = 88f + Random.nextFloat() * 6f,
                    odometerKm    = 15_234f + speed / 3600f,
                    gear          = speedToGear(speed),
                    isEngineOn    = true,
                    batteryLevel  = 0.72f
                )
            )
            delay(1_000)
        }
    }

    private fun speedToGear(speed: Float) = when {
        speed < 15f  -> "1"
        speed < 30f  -> "2"
        speed < 55f  -> "3"
        speed < 80f  -> "4"
        speed < 120f -> "5"
        else         -> "6"
    }
}
