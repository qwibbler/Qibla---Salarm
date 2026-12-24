# System Prompt: Standalone Qibla Kotlin Android Application Implementation

> **Instructions for AI Assistant**: You are building a brand-new, standalone Kotlin Android application dedicated exclusively to **Qibla Compass Direction & Interactive Alignment**.
> You have access to an extraction package (`migration/`) containing the source code, layouts, drawables, strings, and configuration extracted from the `Salarm` application.
> Your task is to implement this standalone Kotlin app cleanly, modernly, and independently.

---

## Technology Requirements

This is a brand-new Android application built using:

- **Language**: Kotlin 
- **UI Framework**: Jetpack Compose 
- **Design System**: Material 3 
- **Build System**: Gradle with Kotlin DSL (build.gradle.kts)
- **Architecture**: Modern, lifecycle-aware Android architecture. 
- **Minimum SDK**: API 26, unless extracted dependencies require otherwise.

Important:

- Use Jetpack Compose for the entire application UI.
- Do NOT use XML layouts.
- Do NOT use traditional XML-based UI components or migrate the old layouts directly.
- Recreate all screens, dialogs, controls, and interactive elements using Kotlin Composable functions.
- Use Material 3 components and modern Compose design patterns.
- Existing Android Views may only be embedded using AndroidView when absolutely necessary, such as the OSMDroid MapView.
- Do not introduce unnecessary XML resources. Existing drawable assets may be reused where appropriate.

---

## Executive Summary & Target Goal

Build a clean, high-precision, dedicated **Qibla Compass Android Application** in Kotlin. 

The application will feature:
1. **Single-Screen or Minimal Two-Screen Navigation**: A main Qibla view with seamless switching between **Standard Compass Mode** and **Advanced Interactive Map Mode**.
2. **Qibla Direction & Bearing**: Real-time calculation of Qibla direction (bearing towards Kaaba: 21.422487° N, 39.826206° E) using the Batoul Apps Adhan library.
3. **Smooth Compass Pointer**: Real-time continuous device orientation tracking via `Sensor.TYPE_ROTATION_VECTOR` with smooth shortest-path rotational animation.
4. **Interactive OSM Map Frame**: Circular map frame powered by OpenStreetMap (`MapView`) with user marker, crosshair overlay (`QiblaGridOverlayView`), map center Qibla bearing calculation, zoom controls, and orientation adjustment tools (-180° to +180°).
5. **Location Management & Geocoding**: GPS and Network location retrieval without Google Play Services dependency, manual location selection, and reverse geocoding.
6. **Graceful Error & Permission Handling**: Clear status messages for missing location, denied permissions, uncalibrated compass, or missing hardware sensors.

---

## Extracted Source Package Structure

Below is the directory structure of the extracted files provided in `qibla_extraction/`:

```
qibla_extraction/
├── source/
│   └── com/qwibbler/salarm/
│       ├── salah/
│       │   ├── QiblaFragment.java
│       │   ├── QiblaGridOverlayView.java
│       │   ├── AndroidLocationProvider.java
│       │   ├── SalahLocationManager.java
│       │   ├── SalahUtils.java
│       │   ├── SalahSettingsDialog.java
│       │   ├── CitySearchDialogFragment.java
│       │   ├── RecentLocationsManager.java
│       │   ├── RecentLocation.java
│       │   ├── NominatimClient.java
│       │   └── SalahTimezoneUtils.java
│       ├── utils/
│       │   ├── PermissionUtils.java
│       │   ├── SdkUtils.java
│       │   ├── LogUtils.java
│       │   └── Utils.java
│       ├── uicomponents/
│       │   └── CustomDialog.java
│       ├── base/
│       │   ├── SalarmFragment.java
│       │   └── AppExecutors.java
│       └── settings/
│           ├── PreferencesKeys.java
│           └── PreferencesDefaultValues.java
├── resources/
│   ├── layout/
│   │   ├── qibla_fragment.xml
│   │   ├── salah_settings_dialog.xml
│   │   ├── salah_city_search_dialog.xml
│   │   ├── dialog_custom_layout.xml
│   │   ├── dialog_message_custom.xml
│   │   ├── dialog_title_custom.xml
│   │   ├── dialog_custom_location.xml
│   │   ├── dialog_map_picker.xml
│   │   ├── salah_city_list_item.xml
│   │   └── salah_city_header_item.xml
│   ├── drawable/
│   │   ├── compass_bg.xml
│   │   ├── qibla_needle.xml
│   │   ├── ic_my_location.xml
│   │   ├── ic_search.xml
│   │   ├── ic_map_zoom_in.xml
│   │   ├── ic_map_zoom_out.xml
│   │   ├── ic_rotate_ccw.xml
│   │   ├── ic_rotate_cw.xml
│   │   ├── ic_map_user_location.xml
│   │   ├── ic_tab_qibla_animated.xml
│   │   └── ic_tab_qibla_static.xml
│   ├── drawable-night/
│   │   └── compass_bg.xml
│   ├── animator/
│   │   └── ic_qibla_animation.xml
│   └── values/
│       ├── strings_qibla.xml
│       ├── values-ar/strings_qibla.xml
│       └── values-ur/strings_qibla.xml
├── configuration/
│   ├── AndroidManifest_qibla_snippet.xml
│   └── build.gradle.kts_dependencies_snippet.gradle
└── documentation/
    ├── FILE_INVENTORY.md
    ├── DEPENDENCY_MAP.md
    └── EXTRACTION_NOTES.md
```

---

## File Purpose & Business Logic Map

| File | Primary Business Logic & Purpose |
| :--- | :--- |
| **`QiblaFragment.java`** | Core Qibla UI controller. Manages standard compass mode vs advanced map mode, sensor listener registration, needle rotation math (`getShortestAngleDelta`), degree slider, map view listeners, and precise location prompt. Convert to Kotlin (`QiblaFragment.kt` or `QiblaScreen.kt`). |
| **`QiblaGridOverlayView.java`** | Custom view overlay (`QiblaGridOverlayView.kt`). Draws precision crosshairs and grid lines on top of the circular `MapView`. |
| **`AndroidLocationProvider.java`** | Framework `LocationManager` provider (`AndroidLocationProvider.kt`). Requests single update or best last-known location across `FUSED_PROVIDER` (API 31+), `GPS_PROVIDER`, or `NETWORK_PROVIDER`. |
| **`SalahLocationManager.java`** | Location state manager (`QiblaLocationManager.kt`). Stores lat/lon in preferences and handles location mode updates. *(Note: Remove references to prayer alarm sync and widget receivers)*. |
| **`SalahUtils.java`** | Utility functions (`QiblaUtils.kt`). Provides `getCoordinates()` for reading lat/lon from preferences, `calculateDistance()` for Haversine distance calculations, and reverse geocoding helpers. |
| **`SalahSettingsDialog.java`** | Location settings bottom sheet (`QiblaLocationSettingsDialog.kt`). Allows setting current GPS location, picking manual location, or selecting recent cities. |
| **`CitySearchDialogFragment.java`** | Search dialog for finding cities via Nominatim reverse geocoding or built-in list. |
| **`CustomDialog.java`** | Material alert dialog builder for location prompts. |
| **`PermissionUtils.java`** | Utility functions checking `ACCESS_FINE_LOCATION` and `ACCESS_COARSE_LOCATION`. |
| **`SdkUtils.java`** | Android SDK version safety checks. |

---

## Required Gradle Dependencies (`build.gradle.kts`)

Include these dependencies in your new app module's `build.gradle.kts`:

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.qiblacompass" // Replace with your desired package name
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.qiblacompass"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        viewBinding = true
        // If using Jetpack Compose:
        // compose = true
    }
}

dependencies {
    // AndroidX & Material Design
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.14.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.activity:activity-ktx:1.10.0")
    implementation("androidx.fragment:fragment-ktx:1.8.5")

    // Qibla Direction Calculation (Adhan Library by Batoul Apps)
    implementation("com.batoulapps.adhan:adhan:1.2.1")

    // Interactive Map View (OpenStreetMap / OSMDroid)
    implementation("org.osmdroid:osmdroid-android:6.1.20")

    // Preferences Storage
    implementation("androidx.preference:preference-ktx:1.2.1")
}
```

---

## Required Manifest Permissions & Configuration (`AndroidManifest.xml`)

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- Location & Network Permissions -->
    <uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
    <uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />

    <!-- Optional Hardware Features -->
    <uses-feature android:name="android.hardware.sensor.compass" android:required="false" />
    <uses-feature android:name="android.hardware.sensor.accelerometer" android:required="false" />
    <uses-feature android:name="android.hardware.location.gps" android:required="false" />

    <application
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="Qibla Compass"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.Material3.DayNight.NoActionBar">

        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustPan">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

    </application>

</manifest>
```

---

## Step-by-Step Implementation Instructions

### Step 1: Initialize New Project & Package Structure
1. Create a clean Kotlin project in Android Studio (e.g. package `com.example.qiblacompass`).
2. Add the Gradle dependencies and Manifest permissions shown above.
3. Copy all extracted drawables (`compass_bg.xml`, `qibla_needle.xml`, etc.), layouts, and string resources into your app's `src/main/res/` folder.

### Step 2: Adapt & Convert Source Code to Idiomatic Kotlin
1. Convert the Java classes from `qibla_extraction/source/` into clean, idiomatic Kotlin code (`.kt`).
2. Update all imports from `com.qwibbler.salarm` to your new package name (`com.example.qiblacompass`).
3. **Decouple Application Dependencies**:
   - In `SalahLocationManager.kt` / `SalahUtils.kt`, remove calls to `SalahAlarmSyncManager` and `SalahWidgetUpdateReceiver`.
   - Replace `SalarmApplication.getDefaultSharedPreferences(context)` with `PreferenceManager.getDefaultSharedPreferences(context)`.
   - Replace `SalarmFragment` with standard `androidx.fragment.app.Fragment` (or build directly as a single Activity / Jetpack Compose screen).

### Step 3: Verify Core Qibla Business Logic
1. **Adhan Calculation**:
   Ensure Qibla direction is computed as follows:
   ```kotlin
   import com.batoulapps.adhan.Coordinates
   import com.batoulapps.adhan.Qibla

   val coordinates = Coordinates(latitude, longitude)
   val qiblaBearingDegrees = Qibla(coordinates).direction // Returns bearing in degrees relative to True North
   ```
2. **Sensor Listening**:
   Register `Sensor.TYPE_ROTATION_VECTOR` with `SensorManager.SENSOR_DELAY_UI`. Compute azimuth angle in degrees:
   ```kotlin
   val rotationMatrix = FloatArray(9)
   SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
   val orientation = FloatArray(3)
   SensorManager.getOrientation(rotationMatrix, orientation)
   val azimuthDegrees = Math.toDegrees(orientation[0].toDouble()).toFloat()
   ```
3. **Shortest Angle Delta Animation**:
   Use `getShortestAngleDelta()` to smoothly rotate the needle without 360° flip artifacts:
   ```kotlin
   fun getShortestAngleDelta(currentRotation: Float, targetAngle: Float): Float {
       var diff = (targetAngle - currentRotation) % 360f
       if (diff > 180f) diff -= 360f
       else if (diff < -180f) diff += 360f
       return diff
   }
   ```

### Step 4: Map & OSMDroid Configuration
1. Initialize OSMDroid User-Agent in `onCreate` / `onCreateView`:
   ```kotlin
   org.osmdroid.config.Configuration.getInstance().userAgentValue = requireContext().packageName
   ```
2. Setup `MapView` in Advanced Mode with `TileSourceFactory.MAPNIK`, multi-touch controls, and user marker overlay.

### Step 5: Build Main UI Container
1. Implement `MainActivity` hosting `QiblaFragment` (or a direct Compose screen `QiblaScreen`).
2. Ensure top action bar or bottom buttons allow quick access to:
   - **Mode Switch**: Toggle between Standard Compass and Advanced Map Mode.
   - **Set Location**: Open `QiblaLocationSettingsDialog`.
   - **Degree Display & Slider**: Show numerical bearing in degrees and allow map orientation adjustments.

---

## Verification & Testing Checklist

- [ ] **Build Verification**: Project compiles without missing imports, broken resources, or unresolved symbols.
- [ ] **Qibla Direction Accuracy**: Verify that coordinates for London (~51.5074, -0.1278) yield ~118.9° Qibla bearing; New York (~40.7128, -74.0060) yields ~58.5° Qibla bearing; Mecca yields 0°.
- [ ] **Sensor Rotation**: Verify that rotating the device turns the compass needle smoothly towards Qibla direction.
- [ ] **Advanced Map Overlay**: Verify that the circular map frame displays OpenStreetMap tiles, user location marker, and grid overlay.
- [ ] **Location Permissions**: Test location permission grant and fallback flow when location permissions are denied.
- [ ] **Offline / Sensor Fallback**: Verify clear messaging when GPS is disabled or hardware compass sensors are unavailable.
