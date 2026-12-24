# Qibla Dependency & Integration Map

This document details all external libraries, internal system components, device sensors, and shared application components required to run the extracted Qibla feature independently.

---

## 1. External Library Dependencies

| Library Artifact | Purpose in Qibla Feature | Integration Details |
| :--- | :--- | :--- |
| `com.batoulapps.adhan:adhan:1.2.1` | **Qibla Bearing Calculation** | Core calculation library by Batoul Apps. `new com.batoulapps.adhan.Qibla(new Coordinates(lat, lon)).direction` calculates the exact initial compass bearing in degrees (0° to 360° relative to true North) pointing directly to the Kaaba in Mecca (21.422487° N, 39.826206° E). |
| `org.osmdroid:osmdroid-android:6.1.20` | **Interactive Map Frame** | OpenStreetMap (OSM) rendering engine for Advanced Mode. Provides `MapView`, `GeoPoint`, `Marker`, tile caching, zooming, and map rotation. |
| `com.google.android.material:material:1.14.0` | **Material Design 3 UI Components** | UI widgets including `MaterialCardView` (circular map clipping), `MaterialButton`, `FloatingActionButton`, `Slider` (orientation slider), `TextInputEditText`, and `ChipGroup`. |
| `androidx.preference:preference-ktx:1.2.1` | **Preferences Storage** | SharedPreferences handling for storing location coordinates and user preferences. |

---

## 2. Android Hardware & System Dependencies

| Hardware / System Component | Required API / Sensor | Role in Qibla Feature |
| :--- | :--- | :--- |
| **Rotation Vector Sensor** | `Sensor.TYPE_ROTATION_VECTOR` | Fuses Accelerometer + Magnetometer + Gyroscope (if available) to provide absolute device orientation relative to Magnetic / True North without gimbal lock. |
| **Sensor Manager** | `android.hardware.SensorManager` | Listens for sensor events (`onSensorChanged`) to rotate compass dial continuously. |
| **Location Manager** | `android.location.LocationManager` | Retrieves device GPS/Network position. `AndroidLocationProvider` queries `FUSED_PROVIDER` (Android 12+ / API 31+) or `GPS_PROVIDER` / `NETWORK_PROVIDER`. |
| **SharedPreferences** | `android.content.SharedPreferences` | Persistence for cached latitude (`key_salah_latitude`), longitude (`key_salah_longitude`), city name (`key_salah_city_name`), and precise location prompt dismissal flags. |

---

## 3. Decoupling Shared Salarm Components

The original `Salarm` project is a prayer alarm and Salah suite application. As a result, certain extracted classes in the original repository reference prayer time alarm managers, database DAOs, or home screen widgets. 

When porting into the new standalone Qibla application, these references **must be stubbed out or removed**.

### Summary of Decoupling Required

```
Original Salarm Component               Standalone Qibla App Replacement
----------------------------------      ------------------------------------
SalahAlarmSyncManager.recalculate... -> Remove (No prayer alarms needed)
SalahWidgetUpdateReceiver.update...  -> Remove (No prayer widgets needed)
SalahDatabase.getDatabase(...)       -> Remove or replace with Room/SharedPreferences for city search
SalarmApplication.getDefaultSh...    -> Replace with standard Context.getSharedPreferences() or PreferenceManager
SalarmFragment (base class)          -> Replace with standard androidx.fragment.app.Fragment
SettingsDAO.getGeneralFont(...)      -> Replace with standard Typeface.DEFAULT
DataModel.getDataModel(...)          -> Remove (Not needed for standalone Qibla)
```

---

## 4. Component Flow Diagram

```mermaid
flowchart TD
    A[App Launch] --> B{Location Set?}
    B -- Yes --> C[Load Lat/Lon from Prefs]
    B -- No --> D[Request GPS via AndroidLocationProvider]
    D --> E[Save Coordinates in Prefs]
    C --> F[Calculate Qibla Bearing via Adhan Library]
    E --> F
    F --> G{Mode Selected}
    G -- Standard Compass Mode --> H[Listen to Sensor.TYPE_ROTATION_VECTOR]
    H --> I[Rotate Compass Background & Needle toward Qibla Degree]
    G -- Advanced Map Mode --> J[Initialize OSM MapView centered at User Location]
    J --> K[Draw User Location Marker & QiblaGridOverlayView]
    K --> L[Calculate Qibla Degree dynamically from Map Center GeoPoint]
    L --> M[Update Needle Rotation & Distance to User Marker]
```
