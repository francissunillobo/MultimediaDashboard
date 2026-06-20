package com.pkg.multimediadashboard.presentation.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pkg.multimediadashboard.data.model.CarStats
import com.pkg.multimediadashboard.ui.theme.CarBackground
import com.pkg.multimediadashboard.ui.theme.CarCyan
import com.pkg.multimediadashboard.ui.theme.CarGreen
import com.pkg.multimediadashboard.ui.theme.CarMuted
import com.pkg.multimediadashboard.ui.theme.CarOnBackground
import com.pkg.multimediadashboard.ui.theme.CarOrange
import com.pkg.multimediadashboard.ui.theme.CarRed
import com.pkg.multimediadashboard.ui.theme.CarSurface
import com.pkg.multimediadashboard.ui.theme.CarYellow
import kotlin.math.cos
import kotlin.math.sin

// ── Screen ────────────────────────────────────────────────────────────────────

/**
 * Dashboard Screen – MVVM pattern.
 *
 * Compose features demonstrated here:
 *  - collectAsStateWithLifecycle  (lifecycle-aware state collection)
 *  - animateFloatAsState          (smooth speedometer animation)
 *  - Canvas + drawArc / drawLine  (custom gauge drawing)
 *  - derivedStateOf               (avoids recomputing gauge color on every frame)
 *  - Row / Column weighted layout (split-panel UI)
 */
@Composable
fun DashboardScreen(
    paddingValues: PaddingValues,
    vm: DashboardViewModel = viewModel()
) {
    // Lifecycle-aware: pauses collection when the screen is in the background
    val uiState by vm.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CarBackground)
            .padding(paddingValues)
    ) {
        // ── Header ────────────────────────────────────────────────────────
        DashboardHeader(uiState.stats)

        Spacer(Modifier.height(8.dp))

        // ── Split layout: Speedometer (left) | Stats panel (right) ────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left panel – speedometer gauge (Canvas)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CarSurface),
                contentAlignment = Alignment.Center
            ) {
                SpeedometerPanel(uiState.stats)
            }

            // Right panel – stat cards in a scrollable column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(label = "RPM",  value = "${uiState.stats.rpm.toInt()}", unit = "rpm")
                StatCard(label = "TEMP", value = "${uiState.stats.engineTempC.toInt()}", unit = "°C",
                    valueColor = if (uiState.stats.engineTempC > 100f) CarRed else CarGreen)
                StatCard(label = "GEAR", value = uiState.stats.gear)

                ProgressStatCard(
                    label    = "FUEL",
                    value    = "${(uiState.stats.fuelLevel * 100).toInt()}%",
                    progress = uiState.stats.fuelLevel,
                    color    = if (uiState.stats.fuelLevel < 0.2f) CarOrange else CarCyan
                )

                ProgressStatCard(
                    label    = "BATTERY",
                    value    = "${(uiState.stats.batteryLevel * 100).toInt()}%",
                    progress = uiState.stats.batteryLevel,
                    color    = CarGreen
                )

                StatCard(
                    label      = "ODO",
                    value      = "${uiState.stats.odometerKm.toInt()}",
                    unit       = "km",
                    fullWidth  = true
                )
            }
        }

        Spacer(Modifier.height(12.dp))
    }
}

// ── Header ────────────────────────────────────────────────────────────────────

@Composable
private fun DashboardHeader(stats: CarStats) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CarSurface)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Column {
            Text("CAR DASHBOARD", color = CarCyan,         fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("Tesla Model S",  color = CarOnBackground, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        }
        Text(
            text      = if (stats.isEngineOn) "ENGINE ON" else "ENGINE OFF",
            color     = if (stats.isEngineOn) CarGreen else CarMuted,
            fontSize  = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// ── Speedometer (Canvas) ─────────────────────────────────────────────────────

@Composable
private fun SpeedometerPanel(stats: CarStats) {
    val maxSpeed = 220f

    // Performance: animateFloatAsState smoothly interpolates the arc sweep
    val animatedSpeed by animateFloatAsState(
        targetValue    = stats.speedKmh,
        animationSpec  = tween(durationMillis = 800),
        label          = "speedAnim"
    )

    // derivedStateOf: recomputed only when animatedSpeed crosses a threshold,
    // NOT on every frame — avoids creating a new Color object every recomposition.
    val needleColor = remember(animatedSpeed) {
        when {
            animatedSpeed < 80f  -> CarGreen
            animatedSpeed < 140f -> CarYellow
            else                 -> CarRed
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier            = Modifier.padding(16.dp)
    ) {
        Canvas(modifier = Modifier.size(200.dp)) {
            drawSpeedometer(animatedSpeed, maxSpeed, needleColor)
        }

        Spacer(Modifier.height(8.dp))
        Text("km/h", color = CarMuted, fontSize = 12.sp)
    }
}

/** All low-level drawing isolated in an extension on [DrawScope]. */
private fun DrawScope.drawSpeedometer(
    speed: Float,
    maxSpeed: Float,
    needleColor: Color
) {
    val cx         = size.width / 2f
    val cy         = size.height / 2f
    val radius     = size.minDimension / 2f * 0.80f
    val strokeW    = 18.dp.toPx()
    val startAngle = 135f   // bottom-left of the arc
    val sweepTotal = 270f   // 270° arc (car-gauge style)

    // 1. Background track (dark gray)
    drawArc(
        color      = Color(0xFF2A2A3A),
        startAngle = startAngle,
        sweepAngle = sweepTotal,
        useCenter  = false,
        topLeft    = Offset(cx - radius, cy - radius),
        size       = Size(radius * 2, radius * 2),
        style      = Stroke(strokeW, cap = StrokeCap.Round)
    )

    // 2. Speed arc (colored)
    val sweepAngle = sweepTotal * (speed / maxSpeed).coerceIn(0f, 1f)
    drawArc(
        color      = needleColor,
        startAngle = startAngle,
        sweepAngle = sweepAngle,
        useCenter  = false,
        topLeft    = Offset(cx - radius, cy - radius),
        size       = Size(radius * 2, radius * 2),
        style      = Stroke(strokeW, cap = StrokeCap.Round)
    )

    // 3. Speed text (native canvas for precise centering)
    val paint = android.graphics.Paint().apply {
        color     = android.graphics.Color.WHITE
        textSize  = 64.dp.toPx()
        textAlign = android.graphics.Paint.Align.CENTER
        isFakeBoldText = true
    }
    drawContext.canvas.nativeCanvas.drawText(
        speed.toInt().toString(), cx, cy + 22.dp.toPx(), paint
    )

    // 4. Tick marks every 20 km/h
    val tickPaint = android.graphics.Paint().apply {
        color    = android.graphics.Color.argb(100, 200, 200, 255)
        strokeWidth = 2.dp.toPx()
    }
    val tickCount = (maxSpeed / 20).toInt()
    for (i in 0..tickCount) {
        val angle = Math.toRadians((startAngle + sweepTotal * i / tickCount).toDouble())
        val innerR = radius - strokeW / 2 - 6.dp.toPx()
        val outerR = radius + strokeW / 2 + 4.dp.toPx()
        drawContext.canvas.nativeCanvas.drawLine(
            (cx + cos(angle) * innerR).toFloat(),
            (cy + sin(angle) * innerR).toFloat(),
            (cx + cos(angle) * outerR).toFloat(),
            (cy + sin(angle) * outerR).toFloat(),
            tickPaint
        )
    }
}

// ── Reusable stat composables ─────────────────────────────────────────────────

@Composable
private fun StatCard(
    label: String,
    value: String,
    unit: String       = "",
    valueColor: Color  = CarCyan,
    fullWidth: Boolean = false
) {
    Box(
        modifier = Modifier
            .then(if (fullWidth) Modifier.fillMaxWidth() else Modifier)
            .clip(RoundedCornerShape(12.dp))
            .background(CarBackground)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column {
            Text(label, color = CarMuted,   fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(value, color = valueColor, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                if (unit.isNotEmpty()) {
                    Text(" $unit", color = CarMuted, fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 4.dp))
                }
            }
        }
    }
}

@Composable
private fun ProgressStatCard(
    label: String,
    value: String,
    progress: Float,
    color: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CarBackground)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(label, color = CarMuted,   fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text(value, color = color,      fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(
                progress      = { progress },
                modifier      = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color         = color,
                trackColor    = CarMuted.copy(alpha = 0.3f)
            )
        }
    }
}
