package com.pkg.multimediadashboard.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pkg.multimediadashboard.ui.theme.CarBackground
import com.pkg.multimediadashboard.ui.theme.CarCyan
import com.pkg.multimediadashboard.ui.theme.CarGreen
import com.pkg.multimediadashboard.ui.theme.CarMuted
import com.pkg.multimediadashboard.ui.theme.CarOnBackground
import com.pkg.multimediadashboard.ui.theme.CarSurface

// ── Screen ────────────────────────────────────────────────────────────────────

/**
 * Settings Screen – MVVM.
 *
 * Compose features demonstrated:
 *  - LazyColumn for scrollable settings list
 *  - Switch, Slider, FilterChip – Material3 components
 *  - Grouping composables into sections for readability
 */
@Composable
fun SettingsScreen(
    paddingValues: PaddingValues,
    vm: SettingsViewModel = viewModel()
) {
    val state by vm.uiState.collectAsStateWithLifecycle()

    LazyColumn(
        modifier       = Modifier
            .fillMaxSize()
            .background(CarBackground)
            .padding(paddingValues),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionHeader("AUDIO") }
        item {
            SliderSettingRow(
                label    = "Volume",
                value    = state.volume,
                onChange = vm::setVolume
            )
        }

        item { SectionHeader("DISPLAY") }
        item {
            SliderSettingRow(
                label    = "Brightness",
                value    = state.brightness,
                onChange = vm::setBrightness
            )
        }

        item { SectionHeader("UNITS") }
        item {
            ChipSettingRow(
                label    = "Speed Unit",
                options  = SpeedUnit.entries.map { it.name },
                selected = state.speedUnit.name,
                onSelect = { vm.setSpeedUnit(SpeedUnit.valueOf(it)) }
            )
        }

        item { SectionHeader("MAP") }
        item {
            ChipSettingRow(
                label    = "Map Theme",
                options  = MapTheme.entries.map { it.name },
                selected = state.mapTheme.name,
                onSelect = { vm.setMapTheme(MapTheme.valueOf(it)) }
            )
        }

        item { SectionHeader("CONNECTIVITY") }
        item {
            ToggleSettingRow(
                label    = "Bluetooth",
                subtext  = if (state.bluetoothEnabled) "Connected" else "Disconnected",
                checked  = state.bluetoothEnabled,
                onToggle = vm::toggleBluetooth
            )
        }

        item { SectionHeader("SYSTEM") }
        item {
            ToggleSettingRow(
                label    = "Notifications",
                subtext  = "Car alerts and media notifications",
                checked  = state.isNotificationsEnabled,
                onToggle = vm::toggleNotifications
            )
        }
        item {
            ToggleSettingRow(
                label    = "Auto Lock",
                subtext  = "Lock screen after 60 s of inactivity",
                checked  = state.isAutoLockEnabled,
                onToggle = vm::toggleAutoLock
            )
        }
    }
}

// ── Section composables ───────────────────────────────────────────────────────

@Composable
private fun SectionHeader(title: String) {
    Text(
        text       = title,
        color      = CarCyan,
        fontSize   = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier   = Modifier.padding(top = 8.dp, bottom = 2.dp)
    )
}

@Composable
private fun ToggleSettingRow(
    label: String,
    subtext: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CarSurface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label,   color = CarOnBackground, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(subtext, color = CarMuted,        fontSize = 11.sp)
        }
        Switch(
            checked         = checked,
            onCheckedChange = { onToggle() },
            colors          = SwitchDefaults.colors(
                checkedThumbColor  = CarBackground,
                checkedTrackColor  = CarGreen
            )
        )
    }
}

@Composable
private fun SliderSettingRow(
    label: String,
    value: Float,
    onChange: (Float) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CarSurface)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = CarOnBackground, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text("${(value * 100).toInt()}%", color = CarCyan, fontSize = 13.sp)
        }
        Slider(
            value         = value,
            onValueChange = onChange,
            colors        = SliderDefaults.colors(
                thumbColor         = CarCyan,
                activeTrackColor   = CarCyan,
                inactiveTrackColor = CarMuted.copy(alpha = 0.3f)
            )
        )
    }
}

@Composable
private fun ChipSettingRow(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CarSurface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, color = CarOnBackground, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { option ->
                FilterChip(
                    selected = option == selected,
                    onClick  = { onSelect(option) },
                    label    = { Text(option, fontSize = 12.sp) },
                    colors   = FilterChipDefaults.filterChipColors(
                        selectedContainerColor    = CarCyan,
                        selectedLabelColor        = CarBackground,
                        containerColor            = CarBackground,
                        labelColor                = CarMuted
                    )
                )
            }
        }
    }
}
