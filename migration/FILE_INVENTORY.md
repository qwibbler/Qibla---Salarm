# Qibla Extraction File Inventory

This document lists every file extracted from the **Salarm** repository for building an independent standalone Qibla Kotlin Android Application.

---

## 1. Source Files (`source/`)

| Relative Path | Original Class / File | Purpose & Role |
| :--- | :--- | :--- |
| `com/qwibbler/salarm/salah/QiblaFragment.java` | `QiblaFragment` | Main Qibla UI screen. Implements sensor orientation listener (`TYPE_ROTATION_VECTOR`), standard compass needle animation, advanced OpenStreetMap mode, degree markers (-180° to +180°), zoom/orientation controls, and location permission request flows. |
| `com/qwibbler/salarm/salah/QiblaGridOverlayView.java` | `QiblaGridOverlayView` | Custom Android `View` overlay for the interactive map in Advanced Mode. Draws crosshairs and grid lines to aid in accurate map-based alignment. |
| `com/qwibbler/salarm/salah/AndroidLocationProvider.java` | `AndroidLocationProvider` | Framework location helper using `LocationManager` (GPS, Network, and Fused Provider on API 31+). Obtains last known location or requests single fresh update without requiring Google Play Services. |
| `com/qwibbler/salarm/salah/SalahLocationManager.java` | `SalahLocationManager` | Manages location modes (GPS / Manual), triggers GPS updates, and updates coordinates in SharedPreferences. |
| `com/qwibbler/salarm/salah/SalahUtils.java` | `SalahUtils` | Provides `getCoordinates(Context)` for loading saved lat/long, `calculateDistance()` for Haversine distance calculations between coordinates, and reverse geocoding utilities. |
| `com/qwibbler/salarm/salah/SalahSettingsDialog.java` | `SalahSettingsDialog` | Bottom sheet dialog allowing manual selection of city/location, timezone picker, recent locations, and triggering current GPS location update. |
| `com/qwibbler/salarm/salah/CitySearchDialogFragment.java` | `CitySearchDialogFragment` | Search dialog for finding offline/built-in cities or querying Nominatim online reverse geocoding to set target location. |
| `com/qwibbler/salarm/salah/RecentLocationsManager.java` | `RecentLocationsManager` | Utility class for storing and retrieving recent location searches in SharedPreferences. |
| `com/qwibbler/salarm/salah/RecentLocation.java` | `RecentLocation` | Data class representing a saved location (city name, latitude, longitude, timezone ID). |
| `com/qwibbler/salarm/salah/NominatimClient.java` | `NominatimClient` | Online HTTP client for OpenStreetMap Nominatim reverse geocoding (latitude/longitude to city/province/country). |
| `com/qwibbler/salarm/salah/SalahTimezoneUtils.java` | `SalahTimezoneUtils` | Timezone helper for guessing timezones from location names and resolving canonical timezone IDs. |
| `com/qwibbler/salarm/utils/PermissionUtils.java` | `PermissionUtils` | Standard permission check helper (`isFineLocationGranted`, `isCoarseLocationGranted`, `getLocationPermissionState`). |
| `com/qwibbler/salarm/utils/SdkUtils.java` | `SdkUtils` | Android SDK version check utilities (API 23 through API 37 checks). |
| `com/qwibbler/salarm/utils/LogUtils.java` | `LogUtils` | App-wide logging wrapper around `android.util.Log`. |
| `com/qwibbler/salarm/utils/Utils.java` | `Utils` | Helper utilities for Fragment transactions (`showDialogFragment`), soft keyboard dismissal, and thread checks. |
| `com/qwibbler/salarm/uicomponents/CustomDialog.java` | `CustomDialog` | Builder for customized Material alert dialogs used for precise location prompt and settings dialogs. |
| `com/qwibbler/salarm/base/SalarmFragment.java` | `SalarmFragment` | Abstract base fragment providing tab and FAB hooks. In a standalone Qibla app, can be replaced by standard `Fragment`. |
| `com/qwibbler/salarm/base/AppExecutors.java` | `AppExecutors` | Background thread executor for network and disk I/O tasks. |
| `com/qwibbler/salarm/settings/PreferencesKeys.java` | `PreferencesKeys` | String constants for SharedPreferences keys (e.g. `key_salah_latitude`, `key_salah_longitude`, `key_qibla_map_coarse_dismissed`). |
| `com/qwibbler/salarm/settings/PreferencesDefaultValues.java` | `PreferencesDefaultValues` | Default values for SharedPreferences. |

---

## 2. Resources (`resources/`)

| Relative Path | Purpose |
| :--- | :--- |
| `layout/qibla_fragment.xml` | Primary layout for the Qibla screen including compass rose, needle, OSM map frame, overlay grid, degree markers, and bottom buttons. |
| `layout/salah_settings_dialog.xml` | Bottom sheet layout for location configuration, timezone selection, and recent locations chips. |
| `layout/salah_city_search_dialog.xml` | Layout for city search dialog with search query input and result list. |
| `layout/dialog_custom_layout.xml` | Custom container layout used by `CustomDialog`. |
| `layout/dialog_message_custom.xml` | Custom dialog message body view. |
| `layout/dialog_title_custom.xml` | Custom dialog title bar with icon and text. |
| `layout/dialog_custom_location.xml` | Layout for custom manual lat/long input dialog. |
| `layout/dialog_map_picker.xml` | Layout for manual location map picker dialog. |
| `layout/salah_city_list_item.xml` | Item view layout for city search result entries. |
| `layout/salah_city_header_item.xml` | Section header layout in city selection list. |
| `drawable/compass_bg.xml` | Vector drawable of the circular compass dial / rose background. |
| `drawable-night/compass_bg.xml` | Dark mode theme variant of the compass rose background. |
| `drawable/qibla_needle.xml` | Vector drawable for the Qibla compass pointer needle (pointing towards Kaaba direction). |
| `drawable/ic_my_location.xml` | Vector icon for "Return to My Location" FAB. |
| `drawable/ic_search.xml` | Search / magnifier vector icon. |
| `drawable/ic_map_zoom_in.xml` | Vector icon for zooming in map view. |
| `drawable/ic_map_zoom_out.xml` | Vector icon for zooming out map view. |
| `drawable/ic_rotate_ccw.xml` | Vector icon for counter-clockwise orientation rotation button. |
| `drawable/ic_rotate_cw.xml` | Vector icon for clockwise orientation rotation button. |
| `drawable/ic_map_user_location.xml` | Vector pin icon for user location marker on OSM map. |
| `drawable/ic_tab_qibla_animated.xml` | Animated vector drawable for Qibla tab icon. |
| `drawable/ic_tab_qibla_static.xml` | Vector drawable for Qibla tab icon. |
| `animator/ic_qibla_animation.xml` | Animator spec for tab icon animation. |
| `values/strings_qibla.xml` | English string resources for Qibla screen, calibration tips, and precise location prompt. |
| `values-ar/strings_qibla.xml` | Arabic string translations for Qibla feature. |
| `values-ur/strings_qibla.xml` | Urdu string translations for Qibla feature. |

---

## 3. Configuration (`configuration/`)

| Relative Path | Purpose |
| :--- | :--- |
| `AndroidManifest_qibla_snippet.xml` | Manifest declaration snippet containing permissions (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`, `INTERNET`, `ACCESS_NETWORK_STATE`), sensor feature tags, and single activity entry. |
| `build.gradle.kts_dependencies_snippet.gradle` | Gradle dependencies block including `com.batoulapps.adhan:adhan:1.2.1` and `org.osmdroid:osmdroid-android:6.1.20`. |

---

## 4. Documentation & Instructions (`qibla_extraction/`)

| Relative Path | Purpose |
| :--- | :--- |
| `FILE_INVENTORY.md` | (This file) Detailed inventory of extracted files. |
| `DEPENDENCY_MAP.md` | Structural dependency mapping and decoupled application dependencies. |
| `EXTRACTION_NOTES.md` | Known limitations, decoupled code points, and implementation assumptions. |
| `QIBLA_APP_IMPLEMENTATION_PROMPT.md` | Comprehensive self-contained prompt to give an AI coding assistant in a new repository. |
