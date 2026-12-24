# Qibla Extraction Implementation Notes & Caveats

This document outlines key technical notes, known limitations, and implementation guidelines for building the standalone Qibla Kotlin Android Application.

---

## 1. Key Implementation Notes

### A. Qibla Bearing Calculation
- The Qibla bearing is calculated using Great Circle geometry provided by the Adhan library (`com.batoulapps.adhan.Qibla`).
- The formula relies on true North coordinates of Kaaba in Mecca: **21.422487° N, 39.826206° E**.
- Bearing is returned in degrees (0°..360°) clockwise from true North.

### B. Compass Sensor vs. Sensor Fallback
- Standard mode relies on `Sensor.TYPE_ROTATION_VECTOR`.
- `SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)` and `SensorManager.getOrientation(rotationMatrix, orientation)` compute the azimuth in radians, converted to degrees.
- If a device lacks `TYPE_ROTATION_VECTOR`, `Sensor.TYPE_MAGNETIC_FIELD` combined with `Sensor.TYPE_ACCELEROMETER` can be used as a fallback.
- The UI gracefully notifies the user if compass sensors are unavailable (`R.string.qibla_sensors_unavailable`).

### C. Smooth Needle & Compass Rotation
- `getShortestAngleDelta(float currentRotation, float targetAngle)` calculates the minimal rotational delta to prevent the needle or compass rose from making full 360-degree spins when crossing the 0° / 360° border.
- Animations use `mQiblaNeedle.animate().rotation(...).setDuration(150).start()`.

### D. OpenStreetMap (OSMDroid) Configuration
- In Advanced Map mode, OSMDroid downloads map tiles over HTTP/HTTPS.
- OSMDroid **requires** a custom User-Agent string set before layout inflation:
  ```kotlin
  org.osmdroid.config.Configuration.getInstance().userAgentValue = requireContext().packageName
  ```
- Ensure internet permission (`android.permission.INTERNET`) is declared in `AndroidManifest.xml`.

### E. Location Permissions & Behavior
- `ACCESS_FINE_LOCATION` is recommended for high accuracy map alignment.
- `ACCESS_COARSE_LOCATION` is acceptable for basic city-level Qibla direction calculation (~111 km precision at equator, which introduces negligible error in Qibla bearing).
- When coarse location is active in Advanced Mode, a prompt dialog (`CustomDialog`) suggests upgrading to fine location for map centering accuracy.

---

## 2. Decoupled Shared Dependencies to Remove/Adapt

When creating the new standalone Kotlin application, clean up references to original `Salarm` infrastructure:

1. **`SalarmApplication`**: Replace `SalarmApplication.getDefaultSharedPreferences(context)` with `PreferenceManager.getDefaultSharedPreferences(context)`.
2. **`SalahAlarmSyncManager` & `SalahWidgetUpdateReceiver`**: Remove references inside `SalahLocationManager` and `SalahUtils`.
3. **`SalarmFragment`**: Remove inheritance from `SalarmFragment`. Make `QiblaFragment` extend `androidx.fragment.app.Fragment` (or convert directly to a Jetpack Compose screen / Activity).
4. **`SettingsDAO` & `DataModel`**: Remove calls to Room database / DAO for font loading and city lists. For city search, either use Nominatim online reverse geocoding or a local bundled JSON/SQLite city list.
5. **Theme & Styling**: Replace custom `Salarm` theme attributes (`?attr/colorOnSurface`, etc.) with standard Material 3 theme attributes (`com.google.android.material.R.attr.colorOnSurface`).

---

## 3. Recommended Modernization (Kotlin & Jetpack Compose)

While the extracted source files in `source/` are original Java implementations from `Salarm`, the new project should be written in **Kotlin**. 

Developers or AI assistants implementing the new app can:
- Automatically convert Java source files to Kotlin (`.kt`).
- Optionally replace XML layouts with **Jetpack Compose** (`Canvas`, `AndroidView` for OSM `MapView`, and Compose State management).
- Use `StateFlow` / `ViewModel` to handle location state, sensor readings, and mode switching.
