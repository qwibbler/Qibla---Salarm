# Qibla File Inventory & Structure

This document lists the core application architecture and components of the standalone Qibla Kotlin Android Application.

---

## 1. App Source Code (`app/src/main/java/com/qwibbler/qibla/`)

| File Path | Purpose & Role |
| :--- | :--- |
| `data/QiblaUtils.kt` | Calculations for Qibla bearing (Adhan library), Haversine distance to Kaaba, shortest rotational angle delta, and location preferences saving/loading. |
| `data/LocationManagerHelper.kt` | Framework location manager retrieving GPS/Network/Fused position without Google Play Services dependency. |
| `data/QiblaSensorManager.kt` | Sensor listener for `Sensor.TYPE_ROTATION_VECTOR` (with accelerometer + magnetometer fallback), emitting azimuth state via `StateFlow`. |
| `data/NominatimClient.kt` | HTTP client for OpenStreetMap Nominatim reverse geocoding and city search. |
| `data/RecentLocationsManager.kt` | Recent search location history storage in SharedPreferences. |
| `ui/QiblaViewModel.kt` | Central ViewModel holding reactive `QiblaUiState` for mode switching, sensor readings, and location settings. |
| `ui/QiblaScreen.kt` | Main Compose screen supporting Standard Compass Mode (dial background + needle pointer) and Advanced Map Mode (MapLibre `MapView` + crosshairs overlay). |
| `ui/QiblaLocationSettingsDialog.kt` | Compose `ModalBottomSheet` and manual Lat/Lon entry dialog. |
| `ui/CitySearchDialog.kt` | Compose dialog for online city searching via Nominatim. |
| `MainActivity.kt` | App entry point initializing MapLibre Native SDK, requesting permissions, and hosting `QiblaScreen`. |

---

## 2. Resources (`app/src/main/res/`)

| Path | Purpose |
| :--- | :--- |
| `drawable/compass_bg.xml` | Vector drawable for circular compass dial background (day mode). |
| `drawable-night/compass_bg.xml` | Dark mode theme variant of compass rose background. |
| `drawable/qibla_needle.xml` | Vector drawable for Qibla pointer needle pointing toward Kaaba. |
| `drawable/ic_my_location.xml` | Vector icon for "Return to My Location" FAB. |
| `drawable/ic_map_user_location.xml` | User location pin marker. |
| `values/strings.xml` | English string resources. |
| `values-ar/strings.xml` | Arabic string translations. |
| `values-ur/strings.xml` | Urdu string translations. |
