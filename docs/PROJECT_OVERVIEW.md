# Car Multimedia Dashboard App
### A Jetpack Compose Learning Project — MVVM · MVI · Navigation · Notifications · Performance

---

## Table of Contents
1. [Project Goal](#1-project-goal)
2. [Architecture at a Glance](#2-architecture-at-a-glance)
3. [Project Structure](#3-project-structure)
4. [Screens & Features](#4-screens--features)
5. [Architecture Patterns](#5-architecture-patterns)
6. [Jetpack Compose Concepts Covered](#6-jetpack-compose-concepts-covered)
7. [Notification System](#7-notification-system)
8. [Performance Techniques](#8-performance-techniques)
9. [Dependencies & Versions](#9-dependencies--versions)
10. [How to Build & Run](#10-how-to-build--run)
11. [Learning Roadmap](#11-learning-roadmap)

---

## 1. Project Goal

This project is a **hands-on reference application** built to explore and demonstrate:

| Goal | How |
|------|-----|
| Jetpack Compose UI | Four fully composed screens with Material 3 |
| State Management | StateFlow, remember, rememberSaveable, derivedStateOf |
| MVVM Pattern | Dashboard & Settings screens |
| MVI Pattern | Music Player screen with Intent → State → Effect |
| Screen Navigation | Navigation Compose with animated transitions |
| System Notifications | Two channels: media playback + car alerts |
| Performance | @Immutable, stable keys, recomposition tracing |
| Canvas Drawing | Custom speedometer gauge |
| Animations | animateFloatAsState, animateColorAsState, AnimatedVisibility |

---

## 2. Architecture at a Glance

```
┌─────────────────────────────────────────────────────────────┐
│                        UI LAYER                             │
│  DashboardScreen  MusicScreen  SettingsScreen  NotifScreen  │
└──────────┬───────────────┬──────────────────────────────────┘
           │ observes      │ sends Intent
           ▼               ▼
┌─────────────────────────────────────────────────────────────┐
│                    VIEWMODEL LAYER                          │
│                                                             │
│  DashboardViewModel (MVVM)      MusicViewModel (MVI)        │
│  └─ StateFlow<DashboardUiState> └─ StateFlow<MusicUiState>  │
│                                 └─ Channel<MusicEffect>     │
│  SettingsViewModel (MVVM)       NotificationsViewModel(MVVM)│
│  └─ StateFlow<SettingsUiState>  └─ StateFlow<NotifUiState>  │
└──────────┬──────────────────────────────────────────────────┘
           │ reads from
           ▼
┌─────────────────────────────────────────────────────────────┐
│                      DATA LAYER                             │
│  CarRepository (Flow)   MusicRepository   NotifRepository   │
│  FakeCarRepository      (in-memory list)  (in-memory list)  │
└─────────────────────────────────────────────────────────────┘
```

**Data flows in one direction only:**
- UI sends user events → ViewModel processes → emits new state → UI recomposes

---

## 3. Project Structure

```
MultimediaDashboard/
├── docs/
│   ├── PROJECT_OVERVIEW.md          ← this file
│   └── DESIGN_DOCUMENT.html         ← detailed What/Why/How PDF
│
└── app/src/main/
    ├── AndroidManifest.xml
    └── java/com/pkg/multimediadashboard/
        │
        ├── MainActivity.kt           Hosts Compose UI, creates notification
        │                             channels, requests POST_NOTIFICATIONS
        │
        ├── data/
        │   ├── model/
        │   │   ├── CarStats.kt       @Immutable data class – telemetry
        │   │   ├── Song.kt           @Immutable + formattedDuration()
        │   │   └── CarNotification.kt NotificationSeverity enum
        │   └── repository/
        │       ├── CarRepository.kt  interface + FakeCarRepository
        │       │                     emits CarStats via Flow every 1 s
        │       ├── MusicRepository.kt returns List<Song>
        │       └── NotificationRepository.kt returns List<CarNotification>
        │
        ├── navigation/
        │   ├── Screen.kt             sealed class with 4 routes
        │   └── AppNavigation.kt      NavHost + animated transitions
        │                             + Material3 NavigationBar
        │
        ├── notifications/
        │   └── CarNotificationManager.kt
        │       ├── createChannels()  music (IMPORTANCE_LOW) +
        │       │                     alert (IMPORTANCE_HIGH)
        │       ├── showMusicNotification(song)
        │       ├── dismissMusicNotification()
        │       └── showCarAlert(title, message)
        │
        ├── presentation/
        │   │
        │   ├── dashboard/            ── MVVM ──
        │   │   ├── DashboardViewModel.kt
        │   │   │   └─ StateFlow<DashboardUiState>
        │   │   │      collected from FakeCarRepository.streamCarStats()
        │   │   └── DashboardScreen.kt
        │   │       ├─ Split Row layout (speedometer | stats)
        │   │       ├─ Canvas speedometer (drawArc + tick marks)
        │   │       ├─ animateFloatAsState (smooth needle)
        │   │       ├─ derivedStateOf (gauge color by speed range)
        │   │       └─ LinearProgressIndicator (fuel, battery)
        │   │
        │   ├── music/                ── MVI ──
        │   │   ├── MusicIntent.kt    PlayPause, Next, Prev, Seek, Select, Shuffle, Repeat
        │   │   ├── MusicUiState.kt   songs, currentIndex, isPlaying, position, repeatMode
        │   │   ├── MusicEffect.kt    ShowNotification, DismissNotification, ShowToast
        │   │   ├── MusicViewModel.kt processIntent() → updates state, sends effects
        │   │   └── MusicScreen.kt
        │   │       ├─ LaunchedEffect → collects Channel<MusicEffect>
        │   │       ├─ Album art placeholder with animateColorAsState
        │   │       ├─ AnimatedVisibility play indicator
        │   │       ├─ Slider seek bar with animateFloatAsState
        │   │       └─ LazyColumn playlist with stable keys + itemsIndexed
        │   │
        │   ├── notification/         ── MVVM ──
        │   │   ├── NotificationsViewModel.kt  markAsRead, markAllRead
        │   │   └── NotificationsScreen.kt
        │   │       ├─ LazyColumn with stable keys
        │   │       ├─ AnimatedVisibility (shrink + fade exit)
        │   │       └─ animateColorAsState (read/unread state)
        │   │
        │   └── settings/             ── MVVM ──
        │       ├── SettingsViewModel.kt  toggle/set functions
        │       └── SettingsScreen.kt
        │           ├─ Switch, Slider, FilterChip (Material 3)
        │           └─ LazyColumn grouped by section
        │
        └── ui/theme/
            ├── Color.kt              Dark neon car palette
            ├── Theme.kt              Forced dark MaterialTheme
            └── Type.kt               Typography
```

---

## 4. Screens & Features

### Screen 1 — Dashboard (MVVM)
```
┌─────────────────────────────────────────────────────┐
│  CAR DASHBOARD              Tesla Model S  ENGINE ON │
├─────────────────────────┬───────────────────────────┤
│                         │  ┌──────┐ ┌──────┐        │
│       ╭─────────╮       │  │ RPM  │ │ TEMP │        │
│      ╱    120    ╲      │  │ 3600 │ │  88°C│        │
│     │   ══════   │      │  └──────┘ └──────┘        │
│      ╲           ╱      │  ┌──────┐                 │
│       ╰─────────╯       │  │ GEAR │  ▓▓▓▓▓▓░ FUEL  │
│          km/h           │  │  4   │  ▓▓▓▓▓▓▓ BATT  │
│                         │  └──────┘                 │
└─────────────────────────┴───────────────────────────┘
```
- Live telemetry from `FakeCarRepository` (Flow emits every 1 s)
- Canvas speedometer with animated arc and tick marks
- Color changes: green → yellow → red based on speed

### Screen 2 — Music Player (MVI)
```
┌─────────────────────────────────────────────────────┐
│  ┌─────────────┐                                    │
│  │  ALBUM ART  │  Midnight Drive                    │
│  │  (colored)  │  The Weeknd • After Hours          │
│  └─────────────┘  ━━━━━━━━━━━━━━━━━━━○──────       │
│                   1:23                    4:13      │
│           ⇌    ⏮    ●PLAY    ⏭    ↻             │
├─────────────────────────────────────────────────────┤
│  PLAYLIST                                           │
│  ● Midnight Drive    The Weeknd          4:13       │
│    Blinding Lights   The Weeknd          3:20       │
│    Thunder Road      Bruce Springsteen   4:55       │
│    ...                                              │
└─────────────────────────────────────────────────────┘
```
- Full MVI: Intent → ViewModel → State + Effect
- Simulated playback with auto-advance
- System notification shown when playing (via LaunchedEffect + Channel)

### Screen 3 — Car Alerts (MVVM)
- List of in-app car notifications with severity (INFO / WARNING / DANGER)
- Tap to mark as read (color animates)
- "Mark all read" action
- Stable LazyColumn keys prevent item recomposition

### Screen 4 — Settings (MVVM)
- Volume and Brightness sliders
- Speed unit toggle (KMH / MPH)
- Map theme selector (FilterChip)
- Bluetooth, Notifications, Auto-Lock toggles (Switch)

---

## 5. Architecture Patterns

### MVVM (Model – View – ViewModel)

Used in: **Dashboard**, **Settings**, **Notifications**

```
View (Composable)
    │  collectAsStateWithLifecycle()
    ▼
ViewModel
    │  StateFlow<UiState>
    ├─ MutableStateFlow.update { }
    └─ viewModelScope.launch { repository.stream().collect { } }
         │
         ▼
    Repository / Data Source
```

**Key rule:** The View never mutates state — it only reads from `StateFlow` and
calls ViewModel functions.

---

### MVI (Model – View – Intent)

Used in: **Music Player**

```
View (MusicScreen)
    │  sends: vm.processIntent(MusicIntent.PlayPause)
    ▼
ViewModel.processIntent(intent)
    │  when(intent) { is PlayPause → togglePlayPause() }
    ├─ MutableStateFlow<MusicUiState>  ← state (many-read)
    └─ Channel<MusicEffect>            ← effects (one-shot)
         │
         ▼
View collects effects via LaunchedEffect:
    ShowNotification → CarNotificationManager.showMusicNotification()
    ShowToast        → Toast.makeText(...)
    DismissNotification → notifMgr.dismissMusicNotification()
```

**Key difference from MVVM:**
- State is a **single sealed snapshot** (not many individual LiveData fields)
- **Effects** (one-shot events like toasts/notifications) are separate from state
- The `Channel` guarantees each effect is consumed **exactly once**

---

## 6. Jetpack Compose Concepts Covered

| Concept | File | What it does |
|---------|------|-------------|
| `collectAsStateWithLifecycle` | All screens | Lifecycle-aware Flow → State |
| `animateFloatAsState` | DashboardScreen, MusicScreen | Smooth value interpolation |
| `animateColorAsState` | MusicScreen, NotificationsScreen | Color cross-fade |
| `AnimatedVisibility` | MusicScreen, NotificationsScreen | Show/hide with animation |
| `Canvas + drawArc` | DashboardScreen | Custom speedometer gauge |
| `LazyColumn` with `key` | MusicScreen, NotificationsScreen, SettingsScreen | Efficient list rendering |
| `itemsIndexed` | MusicScreen playlist | Index + item in list |
| `LaunchedEffect` | MusicScreen | Collect one-shot effects |
| `remember` | MusicScreen, DashboardScreen | Cache expensive computations |
| `derivedStateOf` | DashboardScreen | Recompute only on threshold change |
| `Slider` | MusicScreen, SettingsScreen | Seek bar, volume, brightness |
| `Switch` | SettingsScreen | Toggle settings |
| `FilterChip` | SettingsScreen | Option selector |
| `NavigationBar` | AppNavigation | Bottom tab navigation |
| `NavHost` + `composable` | AppNavigation | Screen routing |
| `Scaffold` | AppNavigation | Layout with bottom bar |
| `@Immutable` | All data models | Compiler optimization hint |

---

## 7. Notification System

Two separate Android notification channels:

| Channel | ID | Importance | Used for |
|---------|----|------------|----------|
| Music Playback | `car_music_channel` | LOW (silent) | Persistent media notification while playing |
| Car Alerts | `car_alert_channel` | HIGH | Heads-up alerts (fuel, speed, etc.) |

**Flow:**
```
MusicViewModel.togglePlayPause()
    └─ sends MusicEffect.ShowNotification(song) via Channel
         └─ MusicScreen.LaunchedEffect collects it
              └─ CarNotificationManager.showMusicNotification(song)
                   └─ NotificationManagerCompat.notify(...)
```

**Permission:** `POST_NOTIFICATIONS` declared in Manifest and requested at runtime
in `MainActivity.onCreate()` using `ActivityResultContracts.RequestPermission`.

---

## 8. Performance Techniques

| Technique | Where | Benefit |
|-----------|-------|---------|
| `@Immutable` on data classes | All models | Compose skips recomposition when reference unchanged |
| Stable `key` in `LazyColumn` | Playlist, Notifications | Items are not recreated on list update |
| `derivedStateOf` | DashboardScreen | Color only recomputed when speed crosses a threshold |
| `remember(key)` | DashboardScreen | Avoids new object allocation every recomposition |
| Single `StateFlow` | All ViewModels | One state object instead of many LiveData fields |
| `Channel.BUFFERED` for effects | MusicViewModel | Effects not dropped if UI is briefly inactive |
| `animateFloatAsState` | Speedometer | Smooth 800ms tween instead of abrupt jumps |
| `viewModelScope` coroutines | All ViewModels | Automatically cancelled when ViewModel is cleared |
| `popUpTo + launchSingleTop` | AppNavigation | Prevents duplicate screen instances in back stack |

---

## 9. Dependencies & Versions

| Dependency | Version | Purpose |
|------------|---------|---------|
| AGP | 9.1.1 | Android Gradle Plugin |
| Kotlin | 2.2.10 | Language |
| Compose BOM | 2026.02.01 | Compose library versions |
| Material 3 | (BOM) | UI components |
| Material Icons Extended | (BOM) | Dashboard, MusicNote, etc. |
| Navigation Compose | 2.9.0 | Screen routing |
| Lifecycle ViewModel Compose | 2.10.0 | `viewModel()` in composables |
| Lifecycle Runtime Compose | 2.10.0 | `collectAsStateWithLifecycle` |
| Core KTX | 1.19.0 | Kotlin extensions |
| Activity Compose | 1.13.0 | `setContent {}` |

---

## 10. How to Build & Run

### Prerequisites
- Android Studio Ladybug or newer
- JDK 11+
- Android device or emulator running API 35+

### Steps
```bash
# Clone / open the project in Android Studio
# Let Gradle sync complete

# Run on device
./gradlew :app:installDebug

# Or use the Run button in Android Studio (Shift+F10)
```

### Notification Testing
1. Launch the app — it requests `POST_NOTIFICATIONS` permission
2. Go to **Music** tab → tap the **Play** button
3. Pull down the notification shade to see the media notification
4. Go to **Alerts** tab to see in-app car notifications

---

## 11. Learning Roadmap

Having completed this project, the natural next steps are:

| Next Topic | Suggested Approach |
|------------|-------------------|
| **Room Database** | Replace fake repositories with Room DAOs |
| **DataStore** | Persist Settings state across restarts |
| **Hilt / DI** | Inject repositories into ViewModels via Hilt |
| **WorkManager** | Background telemetry sync |
| **Media3 / ExoPlayer** | Real audio playback instead of simulated |
| **Android Auto** | Surface the music screen to car head unit |
| **Testing** | Unit test ViewModels with `kotlinx-coroutines-test` |
| **Compose Previews** | `@PreviewParameter` for all composables |
| **Modularization** | Split into `:feature:dashboard`, `:feature:music` modules |

---

*Generated for: Kotlin from Scratch — EP02 Car Multimedia App*
*Date: June 2026 | Model: Claude Sonnet 4.6*
