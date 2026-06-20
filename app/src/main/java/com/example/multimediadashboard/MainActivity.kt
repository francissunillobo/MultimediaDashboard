package com.pkg.multimediadashboard

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.pkg.multimediadashboard.navigation.AppNavigation
import com.pkg.multimediadashboard.notifications.CarNotificationManager
import com.pkg.multimediadashboard.ui.theme.MultimediaDashboardTheme

/**
 * Single-activity entry point.
 *
 * Responsibilities:
 *  1. Enable edge-to-edge display (immersive car dashboard feel)
 *  2. Create notification channels on first launch
 *  3. Request POST_NOTIFICATIONS permission (required on Android 13 / API 33+)
 *  4. Host the Compose UI via [AppNavigation]
 */
class MainActivity : ComponentActivity() {

    // Lazy init ensures CarNotificationManager is created only after the Activity context is ready.
    // It registers notification channels (required on API 26+) via createChannels() in onCreate.
    private val notifManager by lazy { CarNotificationManager(this) }

    // Permission request launcher (Jetpack Activity Result API)
    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            // Silently accepted or denied – the app works either way.
            // A production app would explain why the permission is needed if denied.
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Create notification channels (safe to call on every launch)
        notifManager.createChannels()

        // Request POST_NOTIFICATIONS on Android 13+ (minSdk 35 → always required)
        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            MultimediaDashboardTheme {
                // AppNavigation owns the NavHost + bottom bar.
                // All screen composables live inside it.
                AppNavigation()
            }
        }
    }
}


