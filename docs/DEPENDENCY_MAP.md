# Qibla Dependency & Integration Map

This document details all external libraries, internal system components, device sensors, and shared application components required to run the Qibla feature independently.

---

## 1. External Library Dependencies

| Library Artifact | Purpose in Qibla Feature | Integration Details |
| :--- | :--- | :--- |
| `com.batoulapps.adhan:adhan:1.2.1` | **Qibla Bearing Calculation** | Core calculation library by Batoul Apps. `Qibla(Coordinates(lat, lon)).direction` calculates the exact initial compass bearing in degrees (0° to 360° relative to true North) pointing directly to the Kaaba in Mecca (21.422487° N, 39.826206° E). |
| `org.maplibre.gl:android-sdk:13.8.1` | **Interactive Map Frame** | MapLibre SDK for vector map rendering in Advanced Mode. Provides `MapView`, `CameraPosition`, and map styling. |
| `androidx.preference:preference-ktx:1.2.1` | **Preferences Storage** | SharedPreferences handling for storing location coordinates and user preferences. |

---

## 2. Android Hardware & System Dependencies

| Hardware / System Component | Required API / Sensor | Role in Qibla Feature |
| :--- | :--- | :--- |
| **Rotation Vector Sensor** | `Sensor.TYPE_ROTATION_VECTOR` | Fuses Accelerometer + Magnetometer + Gyroscope (if available) to provide absolute device orientation relative to Magnetic / True North. |
| **Sensor Manager** | `android.hardware.SensorManager` | Listens for sensor events (`onSensorChanged`) to rotate compass dial continuously. |
| **Location Manager** | `android.location.LocationManager` | Retrieves device GPS/Network position via `LocationManagerHelper`. |
| **SharedPreferences** | `android.content.SharedPreferences` | Persistence for cached latitude, longitude, city name, and location mode. |
