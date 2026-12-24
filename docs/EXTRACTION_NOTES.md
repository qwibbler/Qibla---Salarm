# Qibla Architecture Notes

This document outlines key technical notes and architectural guidelines for the standalone Qibla Kotlin Android Application.

---

## 1. Key Implementation Notes

### A. Qibla Bearing Calculation
- Calculated using Great Circle geometry provided by Batoul Apps Adhan library (`com.batoulapps.adhan.Qibla`).
- Relies on Kaaba coordinates in Mecca: **21.422487° N, 39.826206° E**.

### B. Compass Sensors
- Standard mode relies on `Sensor.TYPE_ROTATION_VECTOR`.
- Fallbacks to `Sensor.TYPE_MAGNETIC_FIELD` combined with `Sensor.TYPE_ACCELEROMETER` if `TYPE_ROTATION_VECTOR` is unavailable.
- UI displays rationale if compass sensors are unavailable.

### C. Map Engine
- Interactive Map Mode uses **MapLibre SDK** (`org.maplibre.gl:android-sdk:13.8.1`).
- Initialized in `MainActivity` via `MapLibre.getInstance(applicationContext)`.
