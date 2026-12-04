# Wijha · وجهة

**A personal, fully offline Android app that points a permanent arrow at a saved place and shows the straight-line distance — no maps, no routing services.**

**English** · [العربية](README.md)

---

## The idea

You keep a list of places (a well, a camp, a desert pasture, a store), pick one as your destination, and the arrow keeps pointing at it while the distance counts down. No maps, no account, no ads, and no `INTERNET` permission at all — the app never asks for one. It works where there is no signal, and it keeps working with the phone locked in its mount.

| Item | Value |
|---|---|
| **Package** | `com.fahad.wijha` |
| **Version** | 0.1.0 (versionCode 1) |
| **Min / Target SDK** | 26 (Android 8.0) / 35 |
| **Stack** | Kotlin + Jetpack Compose + Material 3 |
| **Architecture** | MVVM + unidirectional data flow, Hilt, Room, DataStore |
| **Build** | AGP + Gradle 8.9, JDK 17, KSP |
| **Tests** | 357 unit tests + 2 database instrumentation tests |

## Screens

| Screen | What it does |
|---|---|
| **Navigation** | Destination pill, distance as the hero, a ticked dial with a fixed gold marker and a blue needle, the instruction card (turn left / right / turn around / straight ahead), and a gold quick-save action |
| **Where to?** | The empty state: a large needle, "choose a destination", or "save my current spot" |
| **My places** | Compact rows with a drawn view of each place, filter chips, a count, import and export, and a floating add button |
| **Location details** | Type artwork, name and coordinates with copy, "guide me here" plus edit and delete tiles |
| **Add / edit** | One shared form, suggesting types already in use |
| **Quick save** | Name the place at your current position and pick its type |
| **Settings** | Grouped: appearance (theme and language with their current values), app management (places, permissions, background running), and about |
| **Language** | Follow the device, Arabic, or English |
| **Theme** | Light, dark, or follow the system |
| **Permissions** | Explains and requests precise location, background location and notifications |
| **Battery** | Opens the system screen to exempt the app from optimization |
| **About** | Version and instructions for preparing the locations file |

Import and export need no screen of their own: they open the system file picker from the locations screen and report the validation result (added, skipped, errors) in a banner above the list.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="screenshots/where-to.jpg" width="200" alt="Where to?"><br><sub>Where to?</sub></td>
    <td align="center"><img src="screenshots/navigation.jpg" width="200" alt="Navigation"><br><sub>Navigation</sub></td>
    <td align="center"><img src="screenshots/my-places.jpg" width="200" alt="My places"><br><sub>My places</sub></td>
    <td align="center"><img src="screenshots/location-details.jpg" width="200" alt="Location details"><br><sub>Location details</sub></td>
  </tr>
</table>

## How the bearing is computed

| Computation | Method |
|---|---|
| Distance | Haversine on a mean Earth radius of 6,371,008.8 m |
| Bearing | Target bearing from your fix minus the phone heading, normalized to −180…180 |
| Smoothing | Circular moving average over 5 samples, so the needle does not jump across 359° → 1° |
| Dead zone | A difference under 3° is drawn as pointing straight ahead |
| Instruction | Straight ahead up to 20°, turn left/right up to 150°, turn around beyond that |
| Compass in a car | Above 3 m/s the movement direction from GPS wins over the compass, so nearby metal cannot bend the arrow |
| Weak fixes | Any fix worse than 30 m is discarded, and the last good one stays on screen with a warning |
| Arrival | Under 20 m with acceptable accuracy: "arrived" appears, the needle freezes, one vibration notification is posted |
| Stopping | Works from the screen button and from an action inside the notification: the destination is cleared and the notification disappears at once, without waiting for a new GPS fix |
| Duplicates | Two places closer than 100 m count as the same place, warned before saving |

## Locations file (JSON)

Prepare the file on a laptop, then import it from the locations screen. Export goes the other way and writes your places to a file you choose.

```json
{
  "locations": [
    { "name": "Well", "type": "well", "latitude": 25.1234, "longitude": 46.5678 }
  ]
}
```

> The coordinates above are made up, for illustration only.

- All four fields are required: `name`, `type`, `latitude`, `longitude`.
- Decimal degrees only: latitude between −90 and 90, longitude between −180 and 180. DMS notation (24°42'49"N) and non-ASCII digits are rejected.
- `type` is free text and the type list is derived from the file itself — there is no fixed list. Recognized types (well, camp, farm…) get a colour; anything else stays neutral.
- A place that fails validation is listed with its row number and reason, and the rest of the import still goes through.

## Permissions and why

| Permission | Reason |
|---|---|
| `ACCESS_FINE_LOCATION` | Your position, the distance and the arrow |
| `ACCESS_COARSE_LOCATION` | Required alongside fine location on Android 12+ |
| `ACCESS_BACKGROUND_LOCATION` | Keeps guidance alive while the phone is locked — requested separately, after fine location |
| `FOREGROUND_SERVICE` + `FOREGROUND_SERVICE_LOCATION` | The guidance service and its ongoing notification |
| `POST_NOTIFICATIONS` | The ongoing notification and the arrival notice |
| `VIBRATE` | A single vibration on arrival |

There is no `INTERNET` permission in the manifest. Nothing leaves the device: places live in Room, settings in DataStore, and import/export touch only local files.

> ⚠️ Some phone vendors kill background services. The battery screen opens the system settings so you can exempt the app — without it the needle can freeze while the screen is off.

## Installing the APK

1. Download `wijha-release.apk` from the releases page.
2. Allow "install from unknown sources" for your file manager or browser.
3. Open the file and follow the installer.
4. Grant precise location, then notifications, then background location, then exempt the app from battery optimization.

The app is not on Google Play, so Play Protect may warn you — expected for a manual install.

## Building from source

```bash
# needs JDK 17 and Android SDK 35
echo "sdk.dir=/path/to/Android/Sdk" > local.properties
./gradlew :app:assembleDebug          # debug build
./gradlew :app:testDebugUnitTest      # 357 unit tests
./gradlew :app:assembleRelease        # release build (needs keystore.properties)
```

Signing is read from `keystore.properties` at the project root; without it the release build is left unsigned. That file, the keystore and `local.properties` are git-ignored and never committed.

## Layout

```
app/src/main/java/com/fahad/wijha/
├── core/        math (distance, bearing, arrival), models, validation, design tokens, constants
├── data/        location (Fused), compass (rotation vector), Room, DataStore, JSON read/write
├── service/     foreground guidance service — runs the same core logic behind a notification
└── ui/          screens, one ViewModel per screen, navigation, theme, strings
```

Project rules: a screen computes nothing (all math lives in `core`), every screen has its own ViewModel, and comments never explain *what* the code does — names do that.

## Status and roadmap

Phases 1–5 are done: math, models and validation; location, compass and the arrow; database, import and export; settings and permissions; then the background service and arrival notice.

- **Phase 6** — field testing on Android 13 and tuning battery use.
- Open questions: should a place be removed once reached? And should average speed and ETA be added later?

Full details in [`Doc/`](Doc): overview, architecture and stack, and data decisions plus roadmap.
