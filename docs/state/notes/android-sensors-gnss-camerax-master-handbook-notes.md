# Android Sensors, GNSS, CameraX & Field APIs Master Handbook — Cheat-Sheet Notes

Source: `~/workspace/user/files/android_sensors_gnss_camerax_complete_masterbook_15_xcdv.pdf`
(21 pp A4, 1,875,327 bytes, Producer pypdf, no Title/Author/date/version metadata at all).
Read 2026-12-05. Tuned for **Sovereign Atlas Engine** (GNSS + offline packs),
**Vision-Engine** (CameraX + device-camera photos), **IndiOSINT** (LocationManager
field logging), **Sovereign Tagger** (EXIF thumbnails, B2), and **Sovereign-LexiForge**
(orb sensors — mostly a gap, not a fit).

> **How this file relates to the other notes files:** this is a NEW set — the
> 28th — and the FIRST handbook coverage anywhere in Glenn's collection for
> offline GNSS track recording, compass/barometer sensor fusion, CameraX, BLE/OTG
> field hardware, and field-device QA. It is not a rewrite of anything.
> Cross-references, not repeats:
> - `~/workspace/research_notes/geo-maplibre-master-handbook-notes.md` (4 packs:
>   Coordinates/Projections/GeoJSON/KML/GPX; Offline Tiles MBTiles/PMTiles/MVT/GDAL;
>   MapLibre GL style/layers/offline; Gallery). This book's Pack 2 (GPX/GeoJSON
>   export) and Pack 6 (Haversine/bearing/MGRS/UTM) are the *capture + math* half
>   the geo book never had — the geo book starts where this one ends (rendering
>   packs on a map). The geo book's KML/MBTiles content is not repeated here.
> - `~/workspace/research_notes/kotlin-android-master-handbook-notes.md` (10-pack)
>   Pack 5 (Lifecycle/Process Death — `am kill` test, SavedStateHandle), Pack 7
>   (Scoped Storage/MediaStore/SAF/DataStore — `takePersistableUriPermission`,
>   `PickVisualMedia`), Pack 8 (Performance — StrictMode, `onTrimMemory`, LMK
>   ~600–900 MB RSS). This book's Pack 8 (permissions/MediaStore/Doze) is the
>   field-app application of Kotlin Pack 7; Pack 9's JVM replay tests are the
>   application of Kotlin Pack 9 (MainDispatcherRule, Turbine, Robolectric).
> - `~/workspace/research_notes/android-gradle-kts-ndk-16kb-master-handbook-notes.md`
>   (16 KB / NDK — NDK r27 WITH the flag or r28+ default; the broken Pack 6
>   `strtonum()` CI script). No NDK content in this book; nothing to reconcile.
> - `~/workspace/research_notes/performance-profiling-master-handbook-notes.md`
>   Pack 8 (GPU/Compose/Thermals) and Pack 4 (Memory — the 48 MB 12 MP decode
>   in this book's Pack 5 is the same OOM shape). No profiling content here.
> - `~/workspace/research_notes/android-audio-oboe-whisper-master-handbook-notes.md`
>   Pack 5 (Mic/AudioFocus/Foreground — RECORD_AUDIO, Android 14+ FGS microphone).
>   This book's Pack 1 (location FGS) and Pack 8 (FGS survival) are the *location*
>   twin of the audio book's *microphone* FGS: same 5-second startForeground rule,
>   same `dumpsys activity services` survival check, different
>   `foregroundServiceType`.

> **Who the book's examples are written for — read first.** The worked examples
> name **HuntingDog**, a fictional hunting/hiking field-companion app (5 mentions;
> GPX `creator="HuntingDog"`, `grep -i "huntingdog"` in the ADB leak checks). It
> is NOT one of Glenn's apps. But the example *coordinates are Glenn's*: Pack 9's
> test uses `fakeLoc(44.95370, -93.09000)`, Pack 9's emulator command is
> `adb emu geo fix -93.0900 44.9537 250`, and Pack 6's MGRS example
> `15T VK 9290 7788` is the MGRS encoding of 44.95370, -93.09000 (easting 492900
> → `9290`, northing 4977788 → `7788` — digits verified against the coords).
> **CORRECTION (KG + Sensors audit, 5 Dec 2026): the book's MGRS example is
> wrong by 23 m in the northing.** Recomputed twice independently (Snyder +
> Redfearn, agreeing to 0.02 m; the same code reproduces the known Eiffel
> `31U DQ 48251 11943` exactly): easting 492900.9 ✓, northing 4977811.0 (book
> says 4977788). Correct: `15T VK 92909 77811` / `15T VK 9290 7781`.
> That is St. Paul, Glenn's home ground. The guidance transfers; the app name,
> the package in the grep strings, and the ADB serial do not. Pack 9 hardcodes
> ADB serial `ZT4222BMWN` — the SAME serial the audio book's Pack 9 hardcodes.
> Substitute Glenn's actual serial and package before running anything. See §11.8.

> **Version note — the book pins nothing.** No CameraX, ExifInterface,
> core-location, or any other AndroidX version appears anywhere in the 21 pages
> (only `mil.nga:mgrs` and `org.shredzone.commons:commons-suncalc` are named by
> coordinate, and neither gets a version number). Verified live 2026-12-05:
> **CameraX current stable is 1.7.0** (Nov 18, 2026; 1.6.2 was stable Aug 26,
> 2026; 1.7.0-alpha02 notes flag a Compose compileSdk 37 / AGP 9.2.0 implication
> — re-verify the build surface before bumping). `mil.nga:mgrs` is real (NGA
> mgrs-java, MIT) — latest **2.1.3** (Apr 3, 2024).
> `org.shredzone.commons:commons-suncalc` is real (Apache 2.0) — latest **3.11**
> (Jun 11, 2024), 56.9 kB jar (the book's "~45 KB" is slightly low), Java 8+,
> Android API 26+. Vision-Engine already pins
> `androidx.exifinterface:exifinterface:1.4.1` — current and correct. See §11.1.

---

## 0. Pack map

| Pack | Title | What's inside |
|---|---|---|
| 1 | Offline GNSS & LocationManager | GPS_PROVIDER, GnssStatus lock quality, elapsedRealtimeNanos, FGS location |
| 2 | Track Recording, GPX & Battery | Spiderweb drift filter, Room WAL, adaptive polling, Locale.US GPX 1.1 |
| 3 | Compass, Barometer & Fusion | TYPE_ROTATION_VECTOR, GeomagneticField declination, sin/cos smoothing |
| 4 | CameraX Preview & Capture | ProcessCameraProvider, ImageCapture geotagging, torch/zoom, ImageAnalysis |
| 5 | EXIF, Geotagging & Thumbnails | AndroidX ExifInterface, GPS PII scrubbing, ImageDecoder 256px thumbs |
| 6 | Field Math, Grids & Solar/Lunar | Haversine, initial bearing, waypoint projection, MGRS/UTM, SunCalc |
| 7 | BLE, Wi-Fi Direct & USB OTG | Android 12+ neverForLocation, GATT queue, gatt.close(), USB Host OTG |
| 8 | Permissions, MediaStore & Doze | Fine+Coarse flow, zero-perm MediaStore IS_PENDING, Photo Picker, FGS |
| 9 | Field Testing & Device QA | JVM drift tests, GPX replay Flows, adb dumpsys leak checks, Moto G/BLU |
| 10 | Master Index & Visual Gallery | 4 blueprints, 15-row bug decoder, 3 Muse prompts & 10 golden rules |

---

## 1. Pack 1 — Offline GNSS & LocationManager

### 1.1 Pure-offline GNSS vs Play Services FusedLocation

In deep woods or airplane mode, Google's Fused Location Provider still uses the
exact same GNSS chip — but requires Play Services. Android's built-in
`LocationManager` + `GPS_PROVIDER` works 100% offline on every Android device.

```
1. GNSS Chip                  2. LocationMgr                 3. GnssStatus                  4. Flow Emit
 GPS / Galileo                  GPS_PROVIDER                  Sat Count + SNR                callbackFlow
  L1/L5 Satellites              Zero Play Deps                  Fix Quality UI               UI + Track DB
```

### 1.2 Offline LocationManager + GnssStatus wrapped in callbackFlow (Kotlin)

```kotlin
@SuppressLint("MissingPermission")
fun gpsFlow(lm: LocationManager, minTimeMs: Long = 2000L): Flow<Location> =
    callbackFlow {
        val listener = LocationListener { loc -> trySend(loc) }
        val req = LocationRequestCompat.Builder(minTimeMs)
            .setQuality(LocationRequestCompat.QUALITY_HIGH_ACCURACY)
            .setMinUpdateDistanceMeters(3f)
            .build()
        LocationManagerCompat.requestLocationUpdates(
            lm, LocationManager.GPS_PROVIDER, req, Dispatchers.IO.asExecutor(),
            listener
        )
        awaitClose { LocationManagerCompat.removeUpdates(lm, listener) }
    }
```

Register `LocationManagerCompat.registerGnssStatusCallback()` to count
`usedInFix(i)` satellites and average `cn0DbHz` signal strength — vital when
users wait for a cold-start fix under heavy tree canopy.

Tracking with the screen off requires `FOREGROUND_SERVICE_LOCATION` and
`android:foregroundServiceType="location"` started while the app is visible —
otherwise Android stops GPS updates within ~60 seconds.

→ Glenn: this is the shape Atlas already uses — `AndroidLocationSource.kt`
requests `LocationManager.GPS_PROVIDER` (`:150-151`) and
`AndroidLocationEngine.kt:190-191` does the same, and the Atlas manifest
already declares `ACCESS_FINE_LOCATION`, `FOREGROUND_SERVICE`,
`FOREGROUND_SERVICE_LOCATION`, `FOREGROUND_SERVICE_CONNECTED_DEVICE` with a
service at `foregroundServiceType="location|connectedDevice"`. What Atlas does
NOT have (verified by grep): any `GnssStatus` lock-quality UI, any
`elapsedRealtimeNanos` fix-age math, or any `callbackFlow` wrapper — the
`gpsFlow` above is the upgrade path for the existing engine, not a new engine.

→ Glenn: IndiOSINT's `SpatialLoggingEngine.kt` uses `LocationManager` directly
(`requestLocationUpdates(provider, MIN_TIME_MS, MIN_DELTA_METERS, cb, looper)`
at `:56`, `getLastKnownLocation(GPS_PROVIDER)` / `NETWORK_PROVIDER` at
`:85-86`) — and the Dec 4 Kotlin audit found **C1: GPS every 2s with no
lifecycle gate**. This pack is the fix shape for C1: wrap the listener in a
`callbackFlow` with `awaitClose { removeUpdates(...) }` and drive it from a
lifecycle-aware collector, not a bare 2 s poll.

→ Glenn: LexiForge has ZERO `LocationManager` / `GnssStatus` / `SensorManager`
hits anywhere — no location code at all. Nothing in this pack applies to the
orb except by analogy (the FGS pattern, §1.2, is the location twin of the
audio book's mic FGS).

### 1.3 Location providers & GNSS quality metrics

| Provider / Metric | Behavior | Field-companion rule |
|---|---|---|
| GPS_PROVIDER | Pure hardware GNSS (GPS/GLONASS/Galileo) | Works 100% offline; zero Play Services dependency |
| FUSED_PROVIDER (API 31+) | Platform fused (no Play Services needed) | Great balance for city + trail; falls back to GPS offline |
| loc.accuracy (meters) | 68% confidence horizontal radius | Reject fixes with accuracy > 25f (or > 50f in canyon) |
| loc.elapsedRealtimeNanos | Monotonic hardware fix timestamp | Always use for speed/age math — never wall-clock `loc.time` |
| loc.altitude (WGS84) | Ellipsoidal height (differs from MSL) | Apply geoid separation or fuse barometer for accurate elevation |
| GnssStatus.usedInFix(i) | Satellites actively solving position | Show 'Locking (3/12 sats)' until 4+ satellites give 3D fix |

### 1.4 Checking fix freshness & validating accuracy before saving

```kotlin
fun isUsableFieldFix(loc: Location, maxAgeSec: Long = 10L): Boolean {
    val ageNs = SystemClock.elapsedRealtimeNanos() - loc.elapsedRealtimeNanos
    return ageNs in 0..(maxAgeSec * 1_000_000_000L)
        && loc.hasAccuracy() && loc.accuracy <= 25f
        && loc.latitude in -90.0..90.0 && loc.longitude in -180.0..180.0
}
```

Never use `loc.time` (wall clock) to measure fix age or segment duration:
wall-clock time jumps whenever cellular/NTP syncs or timezones shift. Always
compare `loc.elapsedRealtimeNanos` against
`SystemClock.elapsedRealtimeNanos()` to detect stale cached fixes reliably.

**Call it by name:** TTFF (Time To First Fix — 1–5 s warm, 30–60 s cold
without cellular A-GPS); cn0DbHz (carrier-to-noise ratio, 30+ is strong);
WGS84 vs MSL (GPS reports ellipsoid height; Mean Sea Level requires geoid
offset); elapsedRealtimeNanos (monotonic nanosecond clock immune to
wall-clock/NTP jumps); LocationManagerCompat (AndroidX compat wrapper
unifying API 24–35 location requests); FGS Location (Android 14+ foreground
service type required for screen-off tracking).

> **Inconsistency, minor:** Pack 1 §1.3/§1.4 reject at accuracy **> 25f**,
> but Pack 2's filter defaults to **20f** and the decoder (row 2) and Prompt 1
> both say **<= 20 m**. Pick one threshold per app and write it down; the
> book uses 25 and 20 interchangeably. See §11.3.

---

## 2. Pack 2 — GPS Track Recording, Drift Filtering, GPX Export & Battery

### 2.1 Turning noisy raw GPS fixes into clean all-day tracks

When a user sits still in a blind or camp, raw GPS drifts 5–15 meters every
second — drawing an ugly 'spiderweb' and adding fake miles. Gate every point
by accuracy, minimum displacement, and implied speed.

```
1. Raw Fix                    2. Drift Gate                3. Room WAL                  4. GPX / JSON
 GPS 1–5s Tick                Acc + Dist + Spd               track_points                 Atomic Export
Noisy Under Canopy               Kill Spiderwebs              Crash-Safe Disk               Share / Recon
```

### 2.2 Stationary spiderweb filter & jump rejector (Kotlin)

```kotlin
class TrackPointFilter(private val maxAccM: Float = 20f, private val minMoveM:
    Float = 5f) {
    private var last: Location? = null
    fun accept(loc: Location): Boolean {
        if (!loc.hasAccuracy() || loc.accuracy > maxAccM) return false
        val prev = last ?: run { last = loc; return true }
        val distM = prev.distanceTo(loc)
        // Require movement larger than both minMoveM and half current accuracy radius
        if (distM < maxOf(minMoveM, loc.accuracy * 0.6f)) return false
        val dtSec = (loc.elapsedRealtimeNanos - prev.elapsedRealtimeNanos) / 1e9
        if (dtSec > 0.5 && (distM / dtSec) > 45.0) return false // Reject >100 mph GPS teleport
        last = loc; return true
    }
}
```

Adaptive sampling extends all-day field battery: poll GPS at 2–5 s intervals
while walking, step back to 15–30 s when stationary (detected via
`TYPE_SIGNIFICANT_MOTION` or 3 consecutive rejected fixes). Flush track points
incrementally to a Room `track_points` table (indexed by `trackId`,
`timestampMs`) so an OS kill loses zero trail data — never keep an 8-hour
track solely in ViewModel RAM.

### 2.3 Track recording, export formats & battery trade-offs

| Setting / Format | Recommended value | Field impact |
|---|---|---|
| Walking interval | minTime = 3000 ms, minDist = 4 m | Smooth trail curves with ~40–60% less GNSS radio duty cycle |
| Drone / vehicle mode | minTime = 1000 ms, minDist = 2 m | Captures rapid turns & recon grids accurately |
| GPX 1.1 (.gpx) | XML `<trkpt lat="..." lon="...">` | Universal standard for Garmin, Gaia, OnX, QGIS, and ATAK |
| GeoJSON (.geojson) | LineString + Point features | Native format for MapLibre GL layers & web recon viewers |
| Simplification | Ramer-Douglas-Peucker (eps = 2 m) | Cuts rendered polyline vertices 70% while preserving trail shape |
| Notification actions | Pause / Drop Pin / Stop buttons | Lets user mark a waypoint from lock screen without unlocking |

### 2.4 Streaming GPX 1.1 writer (zero OOM on 50,000-point tracks)

```kotlin
fun writeGpx(out: BufferedWriter, name: String, pts: Sequence<TrackPt>) {
    out.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<gpx version=\"1.1\" creator=\"HuntingDog\">\n")
    out.write(" <trk><name>${escapeXml(name)}</name><trkseg>\n")
    for (p in pts) {
        out.write("    <trkpt lat=\"%.6f\" lon=\"%.6f\"><ele>%.1f</ele><time>%s</time></trkpt>\n"
            .format(Locale.US, p.lat, p.lon, p.altM,
                Instant.ofEpochMilli(p.timeMs)))
    }
    out.write(" </trkseg></trk>\n</gpx>\n")
}
```

Always use `Locale.US` when formatting lat/lon coordinates! On devices set to
European locales, `"%.6f".format(lat)` prints commas (`44,953700`) instead of
dots — producing invalid GPX/GeoJSON that crashes map parsers.

**Call it by name:** GPS Spiderweb (jagged tangle of false points from
multipath drift while standing still); GPX 1.1 (standard XML interchange for
tracks/rtes/waypoints); GeoJSON (JSON geospatial format consumed directly by
MapLibre and QGIS); RDP Simplification (Ramer-Douglas-Peucker thinning of
redundant straight-line points); Locale.US Formatting (guarantees decimal
points, never commas, in exported coordinates); Multipath Error (GPS signal
bouncing off cliffs, buildings, or dense wet foliage).

→ Glenn: Atlas reads `.geojson` FeatureCollections and `.mbtiles` packs
(`LocalHistoricalAssetRepository.kt:29`) and serves tiles from a pack directory
(`MbtilesCache`) — but **no pack in this book speaks to Atlas blocker B2**,
the tile-cache vs map-repository directory split (`filesDir/offline_packs`
vs `getExternalFilesDir("mbtiles")`, verified in code at `AppServices.kt:91`
vs `AndroidOfflineMapRepository.kt:40`). The book assumes one pack directory
everywhere. Pack 2's GeoJSON export is the closest touch: a track recorded
with this filter exports as GeoJSON that Atlas's MapLibre layers can already
consume — but B2 itself needs the Atlas audit's D1/G2 decision (canonical pack
directory), not this book. See §11.5 and §13 D1.

→ Glenn: the `Locale.US` rule is the same class of bug as the KML coordinate
parsing the Atlas parser already handles leniently
(`KmlStreamingParser.kt:632–639` — splits on whitespace, splits on ',',
trims). Any GPX/GeoJSON writer built from Pack 2 must carry the same
discipline: format with `Locale.US`, parse leniently.

→ Glenn: the "cuts rendered polyline vertices 70%" figure for RDP (eps = 2 m)
is unsourced guidance, not a measurement. Verify on a real track before
quoting it.

---

## 3. Pack 3 — Compass, Magnetometer, Barometer & Sensor Fusion

### 3.1 Tilt-compensated true-north compass pipeline

Raw magnetometer + accelerometer compasses break whenever the user tilts the
phone or walks near a truck. Use Android's fused `TYPE_ROTATION_VECTOR`
(gyro+accel+mag), apply magnetic declination, and smooth across the 0°/360°
wrap.

```
1. SensorMgr                2. Rot Matrix               3. True North             4. Wrap Smooth
 ROTATION_VEC               getOrientation              GeomagneticFld             atan2(sin,cos)
 Gyro+Acc+Mag                Tilt-Comp Az                + Declination              Smooth 0/360
```

### 3.2 Tilt-compensated true-north azimuth & circular smoothing (Kotlin)

```kotlin
val rotMatrix = FloatArray(9); val orient = FloatArray(3)
var smoothSin = 0.0; var smoothCos = 1.0

fun onRotationVector(values: FloatArray, declinationDeg: Float): Float {
    SensorManager.getRotationMatrixFromVector(rotMatrix, values)
    SensorManager.getOrientation(rotMatrix, orient)
    val magDeg = (Math.toDegrees(orient[0].toDouble()) + 360.0) % 360.0
    val trueDeg = (magDeg + declinationDeg + 360.0) % 360.0
    // Circular low-pass filter (never linearly average 359 deg and 1 deg -> 180 deg!)
    val rad = Math.toRadians(trueDeg); val alpha = 0.15
    smoothSin += alpha * (sin(rad) - smoothSin)
    smoothCos += alpha * (cos(rad) - smoothCos)
    return ((Math.toDegrees(atan2(smoothSin, smoothCos)) + 360.0) %
        360.0).toFloat()
}
```

True North vs Magnetic North (`GeomagneticField`): in parts of the US/Canada,
magnetic declination exceeds 15–20°! Compute
`GeomagneticField(lat, lon, alt, System.currentTimeMillis()).declination`
once per GPS fix and add it to magnetic azimuth. Always warn on low
magnetometer accuracy: listen to `onAccuracyChanged(sensor, accuracy)` — when
accuracy is `SENSOR_STATUS_UNRELIABLE` or LOW (near metal/speakers), show a
subtle 'Figure-8 calibrate compass' badge.

### 3.3 Android field sensors & fusion reference

| Sensor / API | What it gives you | Field-app best practice |
|---|---|---|
| TYPE_ROTATION_VECTOR | 9-axis fused orientation (best compass) | Fallback to ACCELEROMETER + MAGNETIC_FIELD if no gyro |
| TYPE_PRESSURE | Barometric pressure in hPa (millibars) | Null on budget phones (check `getDefaultSensor() != null`!) |
| getAltitude(p0, p) | Converts hPa to relative elevation (m) | Calibrate p0 from GPS altitude; tracks climbs with <1 m precision |
| Storm Drop Alert | Pressure drop > 3 hPa in 3 hours | Store hourly hPa samples in Room for offline weather-front alerts |
| SENSOR_DELAY_UI | ~16 Hz sensor rate (ideal for compass) | Never use SENSOR_DELAY_FASTEST for UI — wastes CPU & battery |
| unregisterListener() | Stops sensor HAL hardware draw | ALWAYS unregister in onPause() / awaitClose! |

### 3.4 Barometric altitude calibration & graceful missing-sensor fallback

```kotlin
val baro = sensorManager.getDefaultSensor(Sensor.TYPE_PRESSURE)
if (baro != null) {
    // Sea-level pressure p0 (default 1013.25 hPa, or calibrated from known elevation):
    val altM =
        SensorManager.getAltitude(SensorManager.PRESSURE_STANDARD_ATMOSPHERE, currentHpa)
} else {
    // Budget device without barometer (e.g. BLU B160V): fall back cleanly to GPS altitude!
}
```

Never linearly average compass degrees — always smooth sin/cos! Averaging
359° and 1° linearly produces 180° (pointing South instead of North!),
causing violent needle flips when facing North. Always smooth `sin(rad)` and
`cos(rad)` and recover the angle with `atan2()`.

**Call it by name:** TYPE_ROTATION_VECTOR (hardware/OS 9-axis fused sensor
delivering smooth tilt-free orientation); Magnetic Declination (angle offset
between Magnetic North and True North at a given lat/lon); Circular Smoothing
(low-pass filtering angles via sin/cos + atan2 to avoid 360° wraps);
Barometric Trend (hPa pressure delta over 3 hours signaling incoming weather
fronts); SENSOR_DELAY_UI (power-efficient ~16 Hz update rate ideal for
compasses and gauges); remapCoordinateSystem (SensorManager helper adjusting
axes for landscape or vertical AR view).

→ Glenn: **no sensor/compass code was verified in any repo** — zero
`SensorManager` / `TYPE_ROTATION_VECTOR` / `GeomagneticField` hits in Atlas,
Vision-Engine, LexiForge, Tagger, IndiOSINT, or Pathfinder. Pack 3 is new
work everywhere it lands, not a description of anything. The BLU B160V
null-barometer fallback is written for Glenn's actual second device (the book
names it twice: decoder row 5 and §3.4). The Atlas compass HUD — a
north-up/heading-up map control driven by this pipeline — is the natural first
landing, but it does not exist today.

→ Glenn: `SENSOR_DELAY_UI` ≈ 16.7 Hz (60,000 µs delay) — the book's "~16 Hz"
checks out. The `alpha = 0.15` circular low-pass is a tuning constant, not a
measured optimum; expect to tune it per device (the BLU's magnetometer noise
floor will differ from the Moto G's).

---

## 4. Pack 4 — CameraX Architecture: Preview, ImageCapture & ImageAnalysis

### 4.1 CameraX lifecycle-bound use-case pipeline

Legacy Camera2 requires 600+ lines of fragile state machines and
device-specific workarounds. CameraX binds up to 3 use cases (Preview,
ImageCapture, ImageAnalysis) directly to a Jetpack LifecycleOwner.

```
1. Provider                 2. Bind Life                3. Use Cases                4. Control
 ProcessCamProv              bindToLifecycle              Prev + Cap + An             Zoom / Torch
 Async Singleton             Auto Open/Close              Zero Boilerplate            Tap-to-Focus
```

### 4.2 Binding CameraX Preview + ImageCapture + torch & zoom (Kotlin)

```kotlin
val provider = ProcessCameraProvider.getInstance(context).await()
val preview = Preview.Builder().build().also {
    it.surfaceProvider = previewView.surfaceProvider
}
val imageCapture = ImageCapture.Builder()
    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
    .build()

provider.unbindAll()
val camera = provider.bindToLifecycle(
    lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture
)
camera.cameraControl.enableTorch(isFlashlightOn)
camera.cameraControl.setLinearZoom(zoom01.coerceIn(0f, 1f))
```

Always close `ImageProxy` in ImageAnalysis! When using ImageAnalysis (QR
scanning, horizon level, AI vision), set `STRATEGY_KEEP_ONLY_LATEST` and
always call `imageProxy.close()` in `finally` — forgetting freezes the entire
camera pipeline after 1 frame. Dedicated single-thread executor for analysis:
never run ML/QR frame analysis on the Main thread — pass
`Executors.newSingleThreadExecutor()` to `imageAnalysis.setAnalyzer()` and
shut it down when the camera screen disposes.

### 4.3 CameraX use cases, controls & reliability reference

| CameraX API | Purpose | Best practice / gotcha |
|---|---|---|
| PreviewView / Compose | Renders hardware viewfinder surface | Use camera-compose `CameraXViewfinder` or AndroidView |
| ImageCapture | High-res JPEG photo to File or MediaStore | Pass `ImageCapture.Metadata().apply { location = fix }` for auto GPS EXIF! |
| ImageAnalysis | Real-time YUV/RGBA frames for ML/CV | Always STRATEGY_KEEP_ONLY_LATEST + imageProxy.close() |
| cameraControl.enableTorch | Hardware LED flashlight toggle | Check `camera.cameraInfo.hasFlashUnit()` first |
| setLinearZoom(0f..1f) | Smooth pinch-to-zoom slider control | Observe `cameraInfo.zoomState` for optical/digital bounds |
| FocusMeteringAction | Tap-to-focus + exposure point | Create point via `previewView.meteringPointFactory.createPoint(x, y)` |

### 4.4 Capturing a geotagged field photo directly to app storage (Kotlin)

```kotlin
val photoFile = File(context.filesDir, "field_${System.currentTimeMillis()}.jpg")
val metadata = ImageCapture.Metadata().apply { location = currentGpsFix }
val opts =
    ImageCapture.OutputFileOptions.Builder(photoFile).setMetadata(metadata).build()

imageCapture.takePicture(opts, ioExecutor, object :
    ImageCapture.OnImageSavedCallback {
    override fun onImageSaved(out: ImageCapture.OutputFileResults) { /* index & thumb */ }
    override fun onError(exc: ImageCaptureException) { /* report cleanly */ }
})
```

Always guard `bindToLifecycle()` inside try/catch for missing cameras:
Chromebooks, emulators, and some rugged devices lack a front or back camera
(or have a camera locked by MDM policy). Always wrap `bindToLifecycle()` in
try/catch and verify `provider.hasCamera(selector)`.

**Call it by name:** ProcessCameraProvider (singleton lifecycle manager
coordinating Android camera hardware); ImageCapture.Metadata (struct injecting
GPS location & mirroring directly into JPEG EXIF); STRATEGY_KEEP_ONLY_LATEST
(backpressure mode dropping old frames so ML analysis never lags);
ImageProxy.close() (mandatory call releasing the native camera buffer back to
the HAL); FocusMeteringAction (CameraX API implementing tap-to-focus and
auto-exposure metering); CameraXViewfinder (native Jetpack Compose viewfinder
artifact, `androidx.camera:camera-compose`).

→ Glenn: **zero CameraX hits anywhere in Vision-Engine** — no
`ProcessCameraProvider`, no `ImageCapture`, no `camera-core`/`camera-camera2`
dependency in any `.kt`, `.dart`, `.gradle.kts`, or `.toml` in the repo.
Vision-Engine today is a renamer + viewer over device-camera photos; CameraX
capture is entirely new scope. The book's Pack 4 is the spec for it — but
note the scope question: Vision's G2 remaining item is the **real-shot
read-only smoke** on Glenn's side (the renamer must prove itself against real
device shots without mutating them). A CameraX capture screen is a new
feature, not the G2 smoke. Do not let Pack 4 quietly expand G2. See §13 D2.

→ Glenn: the Tagger's camera path is Flutter's `camera` plugin, which
resolves CameraX under the hood on Android (`camera_android_camerax` is the
endorsed implementation since camera 0.11.0) — the book's native CameraX
guidance does not apply directly to the Tagger's Dart side. Verify the
resolved CameraX version with `./gradlew app:dependencies` before assuming
any CameraX behavior in the Tagger.

→ Glenn: the book states the classic "up to 3 use cases" limit. Treat it as
the safe default; newer CameraX versions relax the bound on capable devices
— verify against the 1.7.0 release notes before designing a 4-use-case
pipeline (Preview + Capture + Analysis + VideoCapture).

---

## 5. Pack 5 — EXIF Metadata, GPS Geotagging, Privacy Scrubbing & Thumbnails

### 5.1 Safe EXIF read/write, privacy scrub & thumbnail pipeline

Raw smartphone JPEGs are 12–50 MP (50+ MB decoded bitmaps!) and contain exact
home GPS coordinates + camera serials. Use ExifInterface for metadata and
inSampleSize decoding for fast, low-RAM thumbnails.

```
1. ExifInterface             2. Rotate / Scrub             3. Subsample                   4. Disk Cache
 Read Lat/Lon/Rot               Strip GPS PII                 inSampleSize                  256px WebP/JPG
Zero Full Decode              Safe Share Copy              Low-RAM Thumb                   Smooth Grid UI
```

### 5.2 Reading/writing GPS EXIF & scrubbing sensitive tags (AndroidX ExifInterface)

```kotlin
// 1. Read GPS & Orientation without decoding the 12 MP bitmap:
val exif = ExifInterface(photoFile)
val latLong: DoubleArray? = exif.latLong           // [lat, lon] or null
val rotationDeg = exif.rotationDegrees             // 0, 90, 180, or 270!

// 2. Scrub ALL location & device PII from an exported share copy:
fun scrubExifForSharing(exportCopy: File) {
    val e = ExifInterface(exportCopy)
    val sensitive = listOf(
        ExifInterface.TAG_GPS_LATITUDE, ExifInterface.TAG_GPS_LONGITUDE,
        ExifInterface.TAG_GPS_ALTITUDE, ExifInterface.TAG_GPS_TIMESTAMP,
        ExifInterface.TAG_MAKE, ExifInterface.TAG_MODEL,
        ExifInterface.TAG_DATETIME_ORIGINAL
    )
    sensitive.forEach { e.setAttribute(it, null) }
    e.saveAttributes() // Writes cleanly in place without re-compressing JPEG!
}
```

Always respect `exif.rotationDegrees` on thumbnails: many Android phones save
portrait photos as landscape pixels with `TAG_ORIENTATION = 6` (90°).
Ignoring `exif.rotationDegrees` renders sideways thumbnails in your gallery!
Never decode full 4000×3000 bitmaps for a 200 px card: decoding a single
12 MP JPEG into ARGB_8888 consumes 48 MB of RAM! Use
`ImageDecoder.setTargetSize(256, 256)` (API 28+) or `BitmapFactory` with
`inSampleSize` to use <250 KB.

### 5.3 EXIF & thumbnail engineering cheat sheet

| API / Tag | Purpose | Gotcha / best practice |
|---|---|---|
| androidx.exifinterface | Modern EXIF parser (JPG, PNG, WebP, HEIF) | Never use legacy android.media.ExifInterface (buggy on streams) |
| exif.setGpsInfo(loc) | Writes lat, lon, alt, ref & UTC timestamp | Call saveAttributes() afterward; works on File or seekable FD |
| exif.latLong | Returns DoubleArray(2) in signed deg | Handles N/S/E/W hemisphere signs automatically (unlike raw DMS tags) |
| ImageDecoder (API 28+) | Auto-rotates EXIF + downsamples in 1 call | Preferred modern API for thumbnails on Android 9–16 |
| ContentResolver.loadThumbnail | Fetches OS-cached MediaStore thumbnail | Instant gallery grids on API 29+ without opening full images |
| Scrub on Copy | Strip GPS/Model before sharing | Never strip user's original field photo — always scrub an export copy! |

### 5.4 Memory-safe, auto-oriented 256 px thumbnail generator (API 28+)

```kotlin
fun generateThumbnail(srcFile: File, maxPx: Int = 256): Bitmap {
    val src = ImageDecoder.createSource(srcFile)
    return ImageDecoder.decodeBitmap(src) { decoder, info, _ ->
        val scale = maxOf(info.size.width, info.size.height).toFloat() / maxPx
        if (scale > 1f) {
            decoder.setTargetSize((info.size.width / scale).toInt(),
                (info.size.height / scale).toInt())
        }
    } // ImageDecoder automatically applies EXIF orientation!
}
```

Never call `saveAttributes()` on a read-only Content URI InputStream:
`ExifInterface(inputStream)` is read-only. To write or scrub EXIF on a
gallery URI, copy the file to app cache (or open a seekable
`ParcelFileDescriptor` in "rw" mode) and call `saveAttributes()` there.

**Call it by name:** ExifInterface (AndroidX library reading/writing
JPEG/WebP/HEIF metadata without re-encoding); rotationDegrees (helper
returning 0/90/180/270° clockwise rotation needed to display upright);
inSampleSize (power-of-2 subsampling factor preventing OOM when decoding huge
photos); PII Scrubbing (removing GPS coordinates, timestamps, and camera
serials from shared copies); loadThumbnail (ContentResolver API returning
OS-cached MediaStore thumbnails instantly).

→ Glenn: **this pack speaks directly to the Tagger B2 and the Vision B2, and
it refines B2 in the Tagger.** Verified in code: the Tagger HAS an EXIF
rotation helper — `ExifOrientation.kt` (transform table for all 8 orientation
values, with a unit test) and `StorageBridge.kt:applyExifRotation()` (Matrix
rotate/flip) — and the full-photo path always applies it
(`loadPhoto`, `:367-368`). But the grid path does not: the grid calls
`StorageClient.loadPhotoThumbnail(photo.uri, size: 256)`
(`photos_screen.dart:120`) → `StorageBridge.loadPhotoThumbnail` (`:346`),
which FIRST tries `contentResolver.loadThumbnail(uri, Size(edge, edge), null)`
(`:352`) — the OS-cached MediaStore thumbnail, with NO explicit rotation —
and only falls back to `decodeSampled` + `applyExifRotation` (`:356`) when the
OS thumbnail is null. So the audit's "grid thumbnails never EXIF-corrected"
is precise about the primary path, not the whole app: the rotation helper
exists and is wired on the decode/fallback path; the grid's primary
OS-thumbnail path applies no explicit rotation. And the book's §5.3 presents
`loadThumbnail` as the instant-grid answer WITHOUT warning that its
orientation depends on the MediaStore thumbnailer. The remaining B2 work is
forcing rotation on the `loadThumbnail` path (or dropping `loadThumbnail` for
the grid and using the decode path) — not writing a rotation helper. See
§11.4 and §13 D3.

→ Glenn: **the book contradicts the Tagger's current code on the ExifInterface
import.** The book says never use legacy `android.media.ExifInterface`
("buggy on streams"); the Tagger's `StorageBridge.kt` imports exactly that
(`import android.media.ExifInterface`). Vision-Engine is already correct:
`ExifReader.kt`, `ExifOps.kt` (both modules) import
`androidx.exifinterface.media.ExifInterface`, pinned at
`androidx.exifinterface:exifinterface:1.4.1` in both `build.gradle.kts` files.
The Tagger's import is the thing to change, not Vision's.

→ Glenn: Vision's `ExifReader.kt` records `TAG_ORIENTATION` into a `MetaField`
with provenance and warnings (`orientationField`, `:42-53`, `:83-86`) — it
*reads* orientation as metadata. It does not rotate pixels and no thumbnail
path in Vision was verified to apply it. The book's §5.4
(`ImageDecoder` auto-rotate) is the fix shape for Vision's B2: the renamer
indexes orientation, the thumbnailer must apply it. The Python side is
stdlib-only frozen reference truth — the EXIF fix belongs in the Kotlin
`ExifReader`/`ExifOps` layer, not the scripts.

→ Glenn: the 48 MB figure checks out arithmetically (4000×3000×4 bytes =
48,000,000). The scrub list in §5.2 is a good default, but note it strips
`TAG_DATETIME_ORIGINAL` — for Vision-Engine, capture date is load-bearing
(the renamer keys off it), so a Vision scrubber must NOT strip the date from
working copies; scrub export copies only, exactly as the book says.

---

## 6. Pack 6 — Offline Field Math: Haversine, Bearing, MGRS/UTM & Solar/Lunar

### 6.1 Pure-math offline geospatial engine

Backcountry, hunting, and drone recon apps cannot rely on web
weather/geocoding APIs. Keep all distance, bearing, grid conversion, and
astronomical twilight math in pure deterministic Kotlin.

```
1. WGS84 Fix                   2. Geodesy                 3. Grid Format               4. Ephemeris
 lat / lon / alt                 Haversine + Brg             DMS / UTM / MGRS              Sun / MoonCalc
GPS Coordinate                Dist & Heading               Radio / Recon                Legal Light UI
```

### 6.2 Haversine distance (meters) & initial true bearing (0–360°) in Kotlin

```kotlin
object FieldGeoMath {
    private const val EARTH_R_M = 6_371_008.8

    fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double):
        Double {
        val dLat = Math.toRadians(lat2 - lat1); val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) + cos(Math.toRadians(lat1)) *
            cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return 2.0 * EARTH_R_M * atan2(sqrt(a), sqrt(1.0 - a))
    }

    fun initialBearingDeg(lat1: Double, lon1: Double, lat2: Double, lon2: Double):
        Double {
        val p1 = Math.toRadians(lat1); val p2 = Math.toRadians(lat2); val dl =
            Math.toRadians(lon2 - lon1)
        val y = sin(dl) * cos(p2)
        val x = cos(p1) * sin(p2) - sin(p1) * cos(p2) * cos(dl)
        return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
    }
}
```

Coordinate formats field users actually read: support toggling display between
Decimal Degrees (44.95370, -93.09000), DMS (44°57'13"N), and UTM / MGRS
(15T VK 9290 7788) for radio callouts and search-and-rescue. Offline sunrise,
civil twilight & moon phase: use pure-JVM Commons SunCalc
(`org.shredzone.commons:commons-suncalc`, ~45 KB, zero network) to compute
exact legal shooting light (30 min before sunrise / after sunset), golden
hour, and lunar illumination offline.

### 6.3 Field geospatial & astronomical reference

| Calculation | Formula / Library | Field-app use case |
|---|---|---|
| Haversine | Spherical great-circle formula | Fast waypoint distance (<0.5% error); ideal for hiking/hunting |
| Initial Bearing | atan2(sin(dl)*cos(p2), ...) | Drives live 'Point-to-Waypoint' arrow on compass HUD |
| Destination Point | Project (lat, lon, brg, distM) | Drops a remote pin via laser rangefinder + phone compass! |
| MGRS / UTM | mil.nga:mgrs (NGA open-source) | 10-digit tactical 1 m grid for recon, drones & SAR |
| SunCalc / Twilight | commons-suncalc (offline JVM) | Civil twilight, sunrise/sunset, legal hunting light countdown |
| Wind / Scent Cone | Polygon sector from wind direction | Overlays downwind scent corridor around treestand pins |

### 6.4 Projecting a remote waypoint from compass bearing + rangefinder distance

```kotlin
// Drop a pin 350 meters away at 062° True without walking there:
fun projectWaypoint(latDeg: Double, lonDeg: Double, bearingDeg: Double, distM:
    Double): Pair<Double, Double> {
    val ang = distM / 6_371_008.8; val brg = Math.toRadians(bearingDeg)
    val p1 = Math.toRadians(latDeg); val l1 = Math.toRadians(lonDeg)
    val p2 = asin(sin(p1) * cos(ang) + cos(p1) * sin(ang) * cos(brg))
    val l2 = l1 + atan2(sin(brg) * sin(ang) * cos(p1), cos(ang) - sin(p1) *
        sin(p2))
    return Math.toDegrees(p2) to ((Math.toDegrees(l2) + 540.0) % 360.0 - 180.0)
}
```

Always store coordinates internally in WGS84 decimal degrees (Double). Never
store DMS strings or MGRS text as your primary database columns! Store exact
IEEE-754 Double latitude/longitude in Room/SQLite and format to DMS, UTM, or
MGRS strictly in the UI layer.

**Call it by name:** Haversine (great-circle distance formula between two
WGS84 lat/lon points); MGRS (Military Grid Reference System dividing Earth
into meter-accurate squares); Civil Twilight (Sun 6° below horizon — basis for
legal outdoor/hunting light windows); Waypoint Projection (computing remote
target lat/lon from observer fix + bearing + distance); WGS84 (global GPS
coordinate datum used by Android, GPX, GeoJSON, and MapLibre); SunCalc
(zero-network astronomical library computing sun/moon angles & phases).

→ Glenn: this pack is pure deterministic Kotlin with zero Android dependencies
— it is JVM-unit-testable on day one (the same shape as the perf book's
`test_rhyme_index_lookup` and this book's Pack 9 drift test). The Atlas fit
is the strongest in the whole book after Pack 1: Haversine + bearing drive a
compass HUD and waypoint projection on the map; MGRS/UTM is a display format
Atlas does not have today; SunCalc is new. The "store WGS84 Double, format in
the UI" rule is the same discipline as the geo book's coordinate handling and
the KML parser's lenient parse — one canonical representation, formatting at
the edge.

→ Glenn: the MGRS example `15T VK 9290 7788` is Glenn's own coordinates
(44.95370, -93.09000) — verified in the header note. The library coordinates
are real and verified live: `mil.nga:mgrs` 2.1.3 (MIT, Apr 3, 2024),
`org.shredzone.commons:commons-suncalc` 3.11 (Apache 2.0, Jun 11, 2024). The
book names neither version — pin 2.1.3 and 3.11 if adopted. Upstream SunCalc
accuracy is about a minute (per the library's own docs) — the book does not
state an accuracy; do not promise second-level legal-light precision.

→ Glenn: the wind/scent-cone row has no home in any repo — hunting-specific,
skip it. The `EARTH_R_M = 6_371_008.8` constant is the IUGG mean Earth radius;
the "<0.5% error" Haversine claim is correct for the spherical approximation.

---

## 7. Pack 7 — Field Connectivity: BLE Sensors, Wi-Fi Direct & USB OTG

### 7.1 Android 12+ BLE & USB OTG hardware integration

Modern Android split Bluetooth permissions away from Location. Declaring
`neverForLocation` on `BLUETOOTH_SCAN` lets your app talk to BLE rangefinders,
weather meters, or drone telemetry without demanding GPS permission.

```
1. Perms                      2. Discover                   3. Connect                     4. Stream
 BT_SCAN / USB                 ScanFilter UUID                 GattCallback                 Notify -> Flow
neverForLoc                  Low-Power Scan                  1 Op Queue                  Auto Reconnect
```

### 7.2 Android 12+ BLE permissions & low-power service-UUID scan (Kotlin)

```xml
<!-- AndroidManifest.xml (API 31+): no Location needed for BLE sensors! -->
<uses-permission android:name="android.permission.BLUETOOTH_SCAN"
                 android:usesPermissionFlags="neverForLocation" />
<uses-permission android:name="android.permission.BLUETOOTH_CONNECT" />
```

```kotlin
// Filtered BLE scan (NEVER scan continuously without a timeout or ScanFilter!)
val filter =
    ScanFilter.Builder().setServiceUuid(ParcelUuid(ENV_SENSING_UUID)).build()
val settings = ScanSettings.Builder()
    .setScanMode(ScanSettings.SCAN_MODE_LOW_POWER).build()
bluetoothLeScanner.startScan(listOf(filter), settings, scanCallback)
```

The #1 Android BLE bug: overlapping GATT ops. Android's `BluetoothGatt`
silently drops concurrent `readCharacteristic()` or `writeCharacteristic()`
calls! Always serialize GATT commands through a single-slot queue waiting for
each callback before issuing the next. USB OTG host mode (thermal / SDR /
serial dongles): declare
`<uses-feature android:name="android.hardware.usb.host" android:required="false" />`,
request temporary permission via `UsbManager.requestPermission()`, and handle
`ACTION_USB_DEVICE_DETACHED` cleanly.

### 7.3 Field hardware connectivity reference

| Protocol / API | Best for | Critical Android rule |
|---|---|---|
| BLE GATT | Weather meters, rangefinders, dog collars | Serialize ops 1-at-a-time; call gatt.close() on disconnect! |
| BLE Scan Timeout | Stop scan after 10–15 seconds | Android throttles apps starting >5 scans in 30 seconds |
| USB OTG Serial | External RTK GPS, Meshtastic, LoRa | Use usb-serial-for-android; always mark feature required=false |
| Wi-Fi Direct / Nearby | Peer-to-peer offline map/pin sharing | Zero cell towers needed; ideal for hunting-party waypoint sync |
| neverForLocation | Android 12+ BLE scan flag | Removes scary Location prompt when talking to non-beacon sensors |
| MTU Negotiation | gatt.requestMtu(247) | Boosts BLE packet payload from 20 B -> 244 B for fast telemetry |

### 7.4 USB OTG permission & detach cleanup pattern (Kotlin)

```kotlin
val usbMgr = context.getSystemService(Context.USB_SERVICE) as UsbManager
val device = usbMgr.deviceList.values.firstOrNull { it.vendorId == TARGET_VID }
if (device != null && !usbMgr.hasPermission(device)) {
    val pi = PendingIntent.getBroadcast(
        context, 0, Intent(ACTION_USB_PERM), PendingIntent.FLAG_IMMUTABLE
    )
    usbMgr.requestPermission(device, pi)
}
```

Always call `gatt.close()` after disconnect — never leak GATT slots. Android
limits the entire system to ~32 concurrent BLE GATT client handles. Forgetting
`gatt.close()` inside `onConnectionStateChange(STATE_DISCONNECTED)` leaks a
handle until Bluetooth is toggled off/on.

**Call it by name:** neverForLocation (manifest flag freeing Android 12+ BLE
apps from Location permission); GATT Queue (sequential command queue preventing
Android from silently dropping BLE ops); Scan Throttling (Android OS limit
blocking more than 5 BLE scans per 30-second window); USB Host (OTG) (mode
where Android phone acts as USB host powering serial/camera dongles); MTU
(Maximum Transmission Unit — negotiate up to 247 bytes for faster BLE
streams); gatt.close() (mandatory cleanup releasing Android's finite system
BLE client slots).

→ Glenn: **Pack 7 names Meshtastic as a USB OTG serial use case — and says
nothing about licensing.** Atlas's distribution blocker is Meshtastic
licensing (issue #16): the atlas cannot ship with Meshtastic integration
until the licensing question is settled. The book gives the wiring
(`usb-serial-for-android`, `required=false`, detach handling) and zero words
on the license. Do not let the wiring imply the blocker is cleared. See
§11.6.

→ Glenn: the GATT discipline (single-slot queue, `gatt.close()` on
disconnect) is directly relevant to IndiOSINT's mesh work — the Dec 4 audit
found SEC-H1 (hardcoded Wi-Fi Aware PSK in binary), SEC-H2 (cleartext LAN
Ollama + hardcoded bearer token), and SEC-H4 (reversible identity code
broadcast over mesh), all still being reconciled. The BLE half of this pack
is a hygiene checklist for that code, not a new feature. No BLE/GATT code was
verified in Atlas, Vision, Tagger, LexiForge, or Pathfinder.

→ Glenn: the "~32 concurrent BLE GATT client handles" figure is the commonly
cited Bluedroid system-wide limit — approximately right, not re-verified
against a device. The ">5 scans in 30 seconds" throttle is real Android
behavior (since Android 7). Wi-Fi Direct / Nearby peer-to-peer map/pin
sharing has NO home in any repo — no fit anywhere, skip it.

---

## 8. Pack 8 — Android 14–16 Permissions, Scoped Storage & Background Survival

### 8.1 Modern Android permission & scoped storage flow

Android 14–16 enforces strict runtime privacy: users can grant Approximate
instead of Precise location, Selected Photos instead of full gallery, and Play
Store rejects apps requesting background location without an in-app rationale.

```
1. Fine/Coarse               2. Bg Location               3. MediaStore              4. WorkManager
 Ask Together                2-Step Dialog                 IS_PENDING=1               Offline Queue
Handle Approx                Show Rationale               Zero Write Perm             Survives Doze
```

### 8.2 Saving field photos/exports via MediaStore (zero storage permissions!)

```kotlin
fun savePhotoToGallery(ctx: Context, srcFile: File, displayName: String): Uri {
    val cv = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        put(MediaStore.Images.Media.RELATIVE_PATH,
            "${Environment.DIRECTORY_PICTURES}/HuntingDog")
        put(MediaStore.Images.Media.IS_PENDING, 1)   // Atomic: hidden until write finishes
    }
    val uri =
        ctx.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv)!!
    ctx.contentResolver.openOutputStream(uri)!!.use { out ->
        srcFile.inputStream().use { it.copyTo(out) } }
    cv.clear(); cv.put(MediaStore.Images.Media.IS_PENDING, 0)
    ctx.contentResolver.update(uri, cv, null, null)
    return uri
}
```

Never request `WRITE_EXTERNAL_STORAGE` on API 29+. Writing to MediaStore
(Pictures, Downloads, Documents) or SAF (`ACTION_CREATE_DOCUMENT`) needs zero
storage permissions on Android 10–16 — eliminating a major Play Store review
rejection trigger. Request Fine + Coarse together, Background separately:
Android 12+ requires requesting `ACCESS_FINE_LOCATION` and
`ACCESS_COARSE_LOCATION` in the same prompt. Never bundle
`ACCESS_BACKGROUND_LOCATION` in that first call — Android silently denies all
three!

### 8.3 Android 14–16 permission & background survival matrix

| Permission / API | Modern rule (API 34–36) | Fallback / best practice |
|---|---|---|
| FINE + COARSE | Must be requested together in 1 dialog | If user picks Coarse, show gentle banner to upgrade for GPS tracks |
| BACKGROUND_LOCATION | Separate 2nd step -> opens OS Settings | Often unnecessary if you use a visible location FGS! |
| POST_NOTIFICATIONS | Runtime permission on Android 13+ | Required so your active GPS tracking notification is visible |
| MediaStore + IS_PENDING | Zero-permission atomic media writes | Works cleanly across Android 10–16 without legacy storage flags |
| Photo Picker | PickVisualMedia() system sheet | Zero gallery permissions needed to pick photos for tagging/recon |
| Doze & OEM Killers | FGS survives; WorkManager defers | Use FGS for live GPS tracks; WorkManager for deferred uploads |

### 8.4 Handling approximate vs precise location gracefully (Kotlin)

```kotlin
val locLauncher = rememberLauncherForActivityResult(
    ActivityResultContracts.RequestMultiplePermissions()
) { grants ->
    val fine = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
    val coarse = grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    when {
        fine -> startPreciseGpsTracking()
        coarse -> showUpgradeToPreciseBanner()   // User chose "Approximate"
        else -> showPermissionDeniedState()
    }
}
```

Prefer a foreground service over `ACCESS_BACKGROUND_LOCATION` whenever
possible. Google Play requires a video review and strict justification for
`ACCESS_BACKGROUND_LOCATION`. If your user explicitly taps 'Start Track' while
the app is open, a location Foreground Service tracks reliably with the screen
off — without needing background location approval!

**Call it by name:** IS_PENDING (MediaStore flag hiding half-written files
from Gallery until complete); Photo Picker (Android privacy sheet letting
users select photos with zero permissions); Scoped Storage (Android 10+ model
isolating app files without broad SD-card access); Approximate Location
(Android 12+ user option degrading GPS to ~2 km accuracy); SAF (Storage
Access Framework letting users export GPX/ZIP to any folder); Doze Mode
(deep-sleep battery state deferring background alarms and network jobs).

→ Glenn: this pack is the field-app application of Kotlin Pack 7 (Scoped
Storage/MediaStore/SAF/DataStore). Atlas already has the FGS location
plumbing (§1.2) — the permission flow (§8.4) is the missing half: no
fine/coarse upgrade banner and no background-location rationale were verified
in Atlas. IndiOSINT is the sharper fit: the Dec 4 Kotlin audit found the
manifest is a 3-activity shell (11 activities + 2 services silently cut,
FGS/WAKE_LOCK/POST_NOTIFICATIONS/MANAGE_EXTERNAL_STORAGE/Bluetooth
permissions missing while code depends on them). Pack 8's matrix is the
checklist for rebuilding that manifest — the permissions the code already
needs, declared properly.

→ Glenn: the MediaStore `IS_PENDING` pattern (§8.2) is the zero-permission
save path for Vision-Engine exports and Tagger photo exports alike. Note the
`RELATIVE_PATH` in the example is `Pictures/HuntingDog` — substitute the real
app folder. The "never request WRITE_EXTERNAL_STORAGE on API 29+" rule is
already the law everywhere in Glenn's apps; the book adds the decoder row 13
consequence (Play rejects the legacy permission).

---

## 9. Pack 9 — Field-Companion Testing: Mock GPS, Sensor Replay & Device QA

### 9.1 Four-stage field-companion verification pipeline

You can't hike into the woods on every PR! Decouple hardware listeners behind
pure Kotlin interfaces so JVM tests replay recorded GPX/sensor streams in
milliseconds, while ADB mock-GPS validates live UI on hardware.

```
1. Pure Math                 2. Replay Stream              3. ADB Mock GPS               4. Dual Device
 Haversine/Drift                Fake GPX Flow                 emu geo / Mock                Moto G + BLU
JVM Unit Tests                 Zero Hardware                 Live Map HUD                  Canopy & Batt
```

### 9.2 Deterministic JVM test for TrackPointFilter & EXIF scrubbing (Kotlin)

```kotlin
@Test fun `drift filter rejects stationary spiderweb and teleports`() {
    val filter = TrackPointFilter(maxAccM = 20f, minMoveM = 5f)
    val t0 = 1_000_000_000L
    assertTrue(filter.accept(fakeLoc(44.95370, -93.09000, acc = 6f, elapsedNs =
        t0)))
    // 2m stationary jitter -> rejected
    assertFalse(filter.accept(fakeLoc(44.95371, -93.09001, acc = 8f, elapsedNs =
        t0 + 3_000_000_000L)))
    // 10km instant GPS teleport in 2 seconds -> rejected
    assertFalse(filter.accept(fakeLoc(45.05000, -93.09000, acc = 5f, elapsedNs =
        t0 + 5_000_000_000L)))
    // Real 15m walk in 10 seconds -> accepted
    assertTrue(filter.accept(fakeLoc(44.95384, -93.09000, acc = 6f, elapsedNs = t0
        + 10_000_000_000L)))
}
```

Wrap hardware APIs behind Flow interfaces: inject `interface LocationSource {
fun fixes(): Flow<FieldFix> }` and `interface CompassSource` into ViewModels.
Production uses LocationManager / SensorManager; tests replay canned GPX
trails deterministically. Dual-device physical smoke (Moto G 2025 + BLU
B160V): verify every field release on both Android 16 (Moto G 2025) and
budget hardware (BLU B160V): confirm graceful missing-barometer fallback,
CameraX open/close without crash, and screen-off FGS survival for 10+
minutes.

### 9.3 Field-companion QA commands & pre-release verification

| Tool / Check | Exact command / test | What it proves |
|---|---|---|
| Emulator Mock GPS | `adb emu geo fix -93.0900 44.9537 250` | Feeds deterministic lat/lon/alt into Android emulator |
| Dump Active Sensors | `adb shell dumpsys sensorservice` | Verifies zero leaked sensor listeners after app pauses! |
| Dump Active GPS | `adb shell dumpsys location` | Confirms GPS listener stops cleanly when tracking stops |
| FGS Survival Check | `adb shell dumpsys activity services <pkg>` | Proves location FGS stays alive with screen locked |
| Battery Drain Audit | `adb shell dumpsys batterystats` | Catches runaway wake locks or stuck SENSOR_DELAY_FASTEST |
| SHA-Pinned CI | Pin GH Actions to 40-char commit SHA | Runs JVM geodesy, GPX, EXIF & Robolectric tests on every PR |

### 9.4 Checking for leaked GPS or sensor listeners via ADB (zero battery drain)

```bash
# 1. Background the app (Home button), wait 5s, then verify ZERO lingering listeners:
adb -s ZT4222BMWN shell dumpsys sensorservice | grep -i "huntingdog"
adb -s ZT4222BMWN shell dumpsys location | grep -i "huntingdog"

# 2. Simulate Doze mode to verify FGS survives and WorkManager resumes cleanly:
adb -s ZT4222BMWN shell dumpsys deviceidle force-idle
```

Always run the ADB sensor & location leak check before release. A single
forgotten `unregisterListener()` or unclosed LocationListener drains a
hunter's phone battery in 3 hours in the field. Running `dumpsys
sensorservice` and `dumpsys location` after backgrounding catches leaks
instantly.

**Call it by name:** dumpsys sensorservice (ADB tool listing every active
hardware sensor registration); dumpsys location (ADB tool showing active
GPS/Fused listeners and last known fixes); force-idle (ADB command forcing
Android Doze mode to test background survival); adb emu geo fix (CLI command
injecting mock lon/lat/alt coordinates into an emulator); GPX Replay (feeding
recorded GPX coordinates into a fake Flow for deterministic tests);
Missing-Sensor Fallback (graceful UI/logic degradation when budget phones
lack gyro/barometer).

→ Glenn: **this pack IS the Vision-Engine G2 test shape.** G2's remaining
item is the real-shot read-only smoke on Glenn's side; Pack 9's four stages
are the full shape around it — JVM drift/EXIF tests (stage 1), GPX replay
Flows (stage 2), ADB mock GPS on the live UI (stage 3), and the dual-device
physical smoke on Moto G 2025 + BLU B160V (stage 4: missing-barometer
fallback, CameraX open/close without crash, screen-off FGS survival 10+
minutes). The book's stage 4 names Glenn's two actual devices. The G2 smoke
itself is still Glenn-side — this pack does not run it, it specifies it.

→ Glenn: the same four stages are the test shape for IndiOSINT's C1 (GPS
every 2s, no lifecycle gate): a JVM replay test proves the gate, `dumpsys
location` after backgrounding proves the listener actually stops. And the
SHA-pinned CI row matches Glenn's recorded decision (full 40-char SHA pins).
Substitute Glenn's serial and package for `ZT4222BMWN` / `huntingdog` in
every command — both are the book's placeholders, not his devices.

→ Glenn: "Moto G (2025) on Android 16" — same caveat as the audio book: the
Moto G (2025) launched on Android 15; Android 16 is the delivered upgrade
per Motorola (own user guide "based on Android 16", security support through
Dec 2027). Unverified on Glenn's device — check before citing it.

---

## 10. Pack 10 — Master Index & Visual Gallery

### 10.1 Four field-companion blueprints

- **A. Offline GNSS & GPX Tracks** (Packs 1–2): LocationManager +
  GnssStatus, drift gate, Room WAL, `Locale.US` GPX export. Stream
  GPS_PROVIDER + GnssStatus, reject stationary spiderwebs, persist to Room
  WAL, export Locale.US GPX.
- **B. True-North Compass & Baro** (Packs 3, 6): `TYPE_ROTATION_VECTOR` +
  `GeomagneticField`, sin/cos LPF, barometer. Fuse rotation vector +
  declination, smooth via sin/cos, run offline Haversine/SunCalc math.
- **C. CameraX, EXIF & Thumbnails** (Packs 4–5): CameraX + ExifInterface +
  ImageDecoder, 256 px thumb. Bind Preview/ImageCapture to lifecycle, scrub
  GPS PII on export copies, decode 256 px auto-rotated thumbs.
- **D. BLE/OTG, Scoped Storage & QA** (Packs 7–9): BLE/OTG + MediaStore + ADB
  QA. Serialize BLE GATT ops, save via zero-perm MediaStore, replay GPX in
  JVM tests, audit leaks via ADB.

### 10.2 Top 10 golden rules

1. Offline LocationMgr: use LocationManagerCompat + GPS_PROVIDER for
   zero-Play-Services GNSS. 2. Monotonic timestamps: use
   `elapsedRealtimeNanos` for fix age/speed — never wall-clock `loc.time`.
3. Gate before saving: filter accuracy, min displacement & teleport speed
   before Room WAL insert. 4. Smooth sin/cos: never linearly average degrees;
   add `GeomagneticField` declination. 5. Null-check sensors: always check
   `getDefaultSensor() != null` for barometer/gyro fallbacks. 6. Close
   ImageProxy: always close CameraX ImageProxy in `finally` +
   KEEP_ONLY_LATEST. 7. Subsample + rotate: use ImageDecoder (256 px) for
   thumbs; scrub EXIF on export copies. 8. Locale.US coords: store WGS84
   Double in DB; format GPX/GeoJSON with Locale.US. 9. Zero storage perms:
   save photos via MediaStore + IS_PENDING; queue BLE GATT ops 1-by-1.
10. Audit leaks via ADB: check `dumpsys sensorservice` & `dumpsys location`
    after backgrounding.

### 10.3 15-row bug decoder (condensed — full table in the PDF, pp. 2–3)

1. GPS stops 60 s after screen locks → missing Android 14+ location FGS
   declaration → declare `foregroundServiceType="location"`, start while
   foreground. 2. Ugly GPS spiderweb while sitting → saved raw fixes without
   gate → filter accuracy <= 20 m, dist >= max(5 m, 0.6*acc), speed < 45 m/s.
3. Compass flips 180° facing North → linearly averaged 359° and 1° → smooth
   sin(rad) and cos(rad) separately, recover via atan2(). 4. Compass off by
   15° vs paper map → displayed Magnetic North → add
   `GeomagneticField(lat, lon, alt, now).declination`. 5. Crash on budget
   phone (BLU B160V) → assumed barometer/gyro exists → null-check
   `getDefaultSensor(TYPE_PRESSURE)`, fall back to GPS altitude. 6. CameraX
   freezes after 1 frame → forgot `imageProxy.close()` in ImageAnalysis →
   always close in `finally` + KEEP_ONLY_LATEST. 7. Gallery thumbnails render
   sideways → ignored JPEG `TAG_ORIENTATION` → ImageDecoder (auto-rotates) or
   rotate by `exif.rotationDegrees`. 8. OOM crash scrolling photo grid →
   decoded full 12 MP bitmaps (~48 MB each) → downsample to 256 px via
   `ImageDecoder.setTargetSize()` or `inSampleSize`. 9. Shared photo leaks
   home GPS → shared raw camera file without EXIF scrub → copy to export file
   and null out GPS/Make/Model via ExifInterface. 10. Exported GPX fails in
   QGIS/Garmin → formatted lat/lon with non-US decimal comma → always pass
   `Locale.US` to `String.format()`. 11. BLE commands silently ignored →
   fired overlapping GATT read/write ops → serialize all BluetoothGatt ops
   through a single-slot async queue. 12. BLE stops connecting after retries
   → forgot `gatt.close()`, leaking OS GATT slots → always call `gatt.close()`
   in STATE_DISCONNECTED callback. 13. Play rejects storage permission →
   requested legacy `WRITE_EXTERNAL_STORAGE` → MediaStore with IS_PENDING=1 or
   Photo Picker (zero perms!). 14. Location permission silently denied →
   requested BACKGROUND_LOCATION in 1st prompt → request FINE+COARSE together
   first; prefer FGS over background perm. 15. Phone battery drains in 3 hours
   → leaked sensor/GPS listener after background → unregister in
   onPause/awaitClose; verify with `dumpsys sensorservice`.

### 10.4 Copy-ready Muse prompts

- **Prompt 1 — Offline GNSS Track Recorder + Drift Filter + GPX 1.1 Export:**
  Build an offline LocationManagerCompat GPS tracker backed by an Android
  14–16 `foregroundServiceType="location"` service. Filter fixes using
  `elapsedRealtimeNanos`, accuracy <= 20 m, minimum movement >=
  max(5 m, 0.6*acc), and teleport rejection; persist to Room WAL; export
  streaming GPX 1.1 with Locale.US; add deterministic JVM unit tests.
- **Prompt 2 — CameraX Geotagged Capture + EXIF Privacy Scrubber + 256 px
  Thumbs:** Implement a CameraX capture screen (ProcessCameraProvider +
  ImageCapture.Metadata location) with AndroidX ExifInterface GPS reading, an
  export-copy PII/GPS scrubber (never mutating originals), and an ImageDecoder
  256 px auto-oriented thumbnail generator saving to MediaStore with
  IS_PENDING=1 (zero storage permissions).
- **Prompt 3 — True-North Tilt-Compensated Compass + Missing-Sensor Guard:**
  Create a tilt-compensated true-north compass using TYPE_ROTATION_VECTOR,
  GeomagneticField declination, and circular sin/cos low-pass smoothing (zero
  359→1 degree wrap bugs). Add barometer pressure-trend support with graceful
  null fallback for devices without TYPE_PRESSURE, and unregister all
  listeners cleanly in awaitClose.

→ Glenn: decoder rows 7–8 are the Tagger B2 / Vision B2 rows (sideways
thumbnails, OOM grid) — see §5 and §11.4. Decoder row 5 is the BLU B160V
row. Decoder row 1 is the Atlas FGS row (Atlas already declares the FGS —
the row is a check, not a fix, for Atlas). Prompt 1 is the pre-written
IndiOSINT C1 work order (lifecycle-gated GPS tracker + drift filter + GPX).
Prompt 2 is the pre-written Vision B2 + CameraX work order. Prompt 3 is the
pre-written Atlas compass work order.

---

## 11. Corrections, gaps & caveats

### 11.1 No version pins anywhere — verified live, 2026-12-05

The book names zero AndroidX versions. Verified current: **CameraX 1.7.0
stable** (Nov 18, 2026; camera-core / camera-camera2 / camera-compose all
1.7.0; 1.6.2 was stable Aug 26, 2026). Use 1.7.0 for any new Vision camera
work and re-verify the surface — the 1.7.0-alpha02 notes flag a Compose
compileSdk 37 / AGP 9.2.0 implication. `mil.nga:mgrs` latest **2.1.3**
(Apr 3, 2024, MIT). `org.shredzone.commons:commons-suncalc` latest **3.11**
(Jun 11, 2024, Apache 2.0, 56.9 kB jar — the book's "~45 KB" is slightly
low). Vision already pins `androidx.exifinterface:exifinterface:1.4.1` —
current and correct. No `core-location` (LocationManagerCompat /
LocationRequestCompat) version is given either; those APIs need
`androidx.core:core` 1.12+.

### 11.2 API names verified real

`LocationManager.GPS_PROVIDER` / `FUSED_PROVIDER` (API 31+ — correct);
`LocationManagerCompat` / `LocationRequestCompat` (AndroidX core);
`GnssStatus.usedInFix()` / `getCn0DbHz()`; `Location.getElapsedRealtimeNanos()`;
`SensorManager.getAltitude()` / `getRotationMatrixFromVector()` /
`getOrientation()` / `PRESSURE_STANDARD_ATMOSPHERE`; `GeomagneticField`
+ `declination`; `ProcessCameraProvider` / `bindToLifecycle` /
`ImageCapture.Metadata` / `STRATEGY_KEEP_ONLY_LATEST` /
`FocusMeteringAction` / `CameraXViewfinder` (`androidx.camera:camera-compose`);
`ExifInterface.latLong` / `rotationDegrees` / `setGpsInfo()` (AndroidX);
`ImageDecoder.createSource` / `setTargetSize()` (API 28+);
`ContentResolver.loadThumbnail` (API 29+); `BLUETOOTH_SCAN` +
`neverForLocation` (API 31+); `UsbManager.requestPermission()` +
`ACTION_USB_DEVICE_DETACHED`; `PickVisualMedia()`; `IS_PENDING`;
`adb emu geo fix`, `dumpsys sensorservice`, `dumpsys location`,
`dumpsys deviceidle force-idle`, `dumpsys activity services`. Nothing in the
API surface failed verification. `SENSOR_DELAY_UI` ≈ 16.7 Hz (book: "~16 Hz"
— correct). 12 MP ARGB_8888 = 48 MB (book's figure — correct arithmetic).
Earth radius 6,371,008.8 m (IUGG mean radius — correct). MGRS example
`15T VK 9290 7788` does NOT check out against 44.95370, -93.09000 —
**CORRECTION (KG + Sensors audit, 5 Dec 2026): the book's northing is wrong
by 23 m.** Recomputed twice independently (Snyder + Redfearn, agreeing to
0.02 m; the same code reproduces the known Eiffel `31U DQ 48251 11943`
exactly): easting 492900.9 ✓, northing 4977811.0 (book says 4977788).
Correct: `15T VK 92909 77811` / `15T VK 9290 7781`.

### 11.3 Internal inconsistency: the accuracy threshold is 25f in one place, 20f in two others

Pack 1 §1.3/§1.4 reject at accuracy **> 25f**; Pack 2's `TrackPointFilter`
defaults to **maxAccM = 20f**; decoder row 2 and Prompt 1 both say
**<= 20 m**. Minor, but pick one threshold per app and write it down — the
book uses 25 and 20 interchangeably. (The 45 m/s teleport cap and the
`max(5 m, 0.6*acc)` displacement rule are consistent everywhere.)

### 11.4 Tagger B2 refined — the rotation helper exists; the grid's primary path skips it

The audit's "grid thumbnails never EXIF-corrected" is precise about the
primary path, not the whole app. `ExifOrientation.kt` (all 8 orientation
values, unit-tested) + `StorageBridge.applyExifRotation()` exist and the
full-photo path always applies them (`loadPhoto`, `:367-368`). The grid
(`photos_screen.dart:120` → `loadPhotoThumbnail`, `:346`) tries the OS-cached
`loadThumbnail` FIRST (`:352`, no explicit rotation) and only falls back to
decode + rotate (`:356`) when it is null. The book's §5.3 presents
`loadThumbnail` as the instant-grid answer without warning that its
orientation depends on the MediaStore thumbnailer. The remaining B2 work is
forcing rotation on the `loadThumbnail` path (or dropping `loadThumbnail` for
the grid and using the decode path) — not writing a rotation helper.

### 11.5 No pack speaks to Atlas blocker B2

The book assumes one pack directory everywhere. Atlas's B2 — the tile cache
reads `filesDir/offline_packs` (`AppServices.kt:91`,
`MbtilesCache(File(appContext.filesDir, PACK_JOURNAL_DIR))`) while the map
repository lists `getExternalFilesDir("mbtiles")`
(`AndroidOfflineMapRepository.kt:40`) — is untouched by every pack. Pack 2's
GeoJSON export is the closest touch (Atlas can already consume GeoJSON
layers). B2 needs the Atlas audit's G2 decision (canonical pack directory),
not this book.

### 11.6 Pack 7 names Meshtastic and says nothing about licensing

"USB OTG Serial — External RTK GPS, **Meshtastic**, LoRa — use
usb-serial-for-android" (§7.3). Atlas issue #16 (Meshtastic licensing) is the
distribution blocker: the wiring in this pack does not clear it, and the book
gives zero licensing guidance. Do not let the wiring imply the blocker is
cleared.

### 11.7 The book contradicts the Tagger's ExifInterface import

The book says never use legacy `android.media.ExifInterface` ("buggy on
streams"). The Tagger's `StorageBridge.kt` imports exactly that. Vision is
already correct (AndroidX `exifinterface:1.4.1` in both modules). The
Tagger's import is the thing to change.

### 11.8 Placeholders to substitute before copying anything

- ADB serial `ZT4222BMWN` (Pack 9, three commands) — the same serial the
  audio book's Pack 9 hardcodes. Substitute Glenn's actual serial.
- App name/package `HuntingDog` / `huntingdog` (GPX creator, grep strings,
  MediaStore `RELATIVE_PATH`) — fictional. Substitute the real package.
- "Moto G (2025) on Android 16" (Pack 9) — launched Android 15; Android 16
  is the delivered upgrade per Motorola. Unverified on Glenn's device.
- "Android 14–16" throughout — the book's API range; Atlas targets SDK 35,
  IndiOSINT targets SDK 35, LexiForge targets SDK 35, Tagger compileSdk 36.
  The API 36 / 1 Feb 2027 Play deadline (from the Gradle book) is never
  named here.

### 11.9 Unsourced figures (guidance, not measurements)

"3–5 s warm / 30–60 s cold" TTFF; "40–60% less GNSS radio duty cycle"
(walking interval); "cuts rendered polyline vertices 70%" (RDP eps = 2 m);
"pressure drop > 3 hPa in 3 hours" storm rule; "drains a hunter's phone
battery in 3 hours" (leaked listener); "~32 concurrent BLE GATT client
handles" (commonly cited Bluedroid limit, not re-verified); "15–20°"
declination in parts of US/Canada (true as a range, unsourced). The
`alpha = 0.15` circular low-pass and the 45 m/s teleport cap are tuning
constants, not measured optima.

### 11.10 What the book does not cover

No CameraX VideoCapture (photo-only); no ML Kit / barcode scanning; no
Camera2 fallback path; no HDR / Ultra HDR; no geoid-separation
implementation (Pack 1 names it, no code); no RTK / NTRIP corrections; no
offline map tile rendering (MapLibre) — the GeoJSON note in Pack 2 is the
only MapLibre touch; no B2-style directory discussion (§11.5); no
Meshtastic licensing (§11.6); no version pins for any AndroidX artifact
(§11.1); SunCalc accuracy (~1 min per upstream docs) unstated; no
JankStats/FrameMetrics (still no source in any set); no Flutter/Dart camera
guidance (the Tagger's camera plugin path is out of scope).

### 11.11 Layout scrambling (reconstructed, flag if a quote looks off)

Worst in the Pack 10 gallery and 15-row decoder (two-column interleave,
reconstructed row by row); Pack 1 §1.2 GnssStatus paragraph wraps
mid-identifier (`registerGnssStat usCallback`); Pack 4 §4.2 provider snippet
wraps mid-call; Pack 6 §6.2 Haversine wraps mid-expression (reconstructed
against the standard formula — the `atan2(sqrt(a), sqrt(1-a))` form is
correct); Pack 7 §7.4 USB snippet wraps mid-statement. All code blocks in
this file were reconstructed against the real API names; verify against a
compiler before pasting into a repo.

---

## 12. Per-repo fit

| Pack | Atlas | Vision | IndiOSINT | Tagger | LexiForge | Others |
|---|---|---|---|---|---|---|
| 1 GNSS/LocationManager | **First** — GPS_PROVIDER engine exists; add GnssStatus UI, elapsedRealtimeNanos age math, callbackFlow | — | **Second** — C1 fix shape (lifecycle-gate the 2 s poll) | — | — (no location code) | Pathfinder: none (zero hits) |
| 2 Track/GPX/Battery | **First** — drift filter + GPX/GeoJSON export; GeoJSON already consumable | Light (GPX replay for tests) | **Second** — field logging tracks | — | — | — |
| 3 Compass/Baro/Fusion | **First** — compass HUD (new work; no sensor code verified anywhere) | — | Light (bearing for parcels) | — | Light (orb tilt? no code) | — |
| 4 CameraX | — | **First, essentially alone** — CameraX is entirely new for Vision | — | Light (Flutter plugin resolves CameraX underneath; native guidance N/A) | — | — |
| 5 EXIF/Thumbs | Light (geotagged photos — no photo code verified) | **First** — B2 fix shape (ImageDecoder auto-rotate) | — | **Second** — B2 refined (§11.4); legacy ExifInterface import to fix (§11.7) | — | — |
| 6 Field Math | **First** — Haversine/bearing/MGRS/UTM/SunCalc, pure-Kotlin, JVM-testable | — | **Second** — parcel/bearing math | — | — | — |
| 7 BLE/OTG | Third — OTG/Meshtastic wiring (licensing #16 NOT cleared, §11.6) | — | **Second** — GATT discipline for mesh code (SEC-H1/H2/H4 context) | — | — | Wi-Fi Direct/Nearby: no home anywhere |
| 8 Permissions/MediaStore | **First** — FGS declared; permission flow + MediaStore export missing | Light (MediaStore save) | **Second** — manifest rebuild checklist (3-activity shell audit finding) | Light (Photo Picker/MediaStore) | Light (FGS pattern for orb mic — cross-ref audio Pack 5) | — |
| 9 Testing/QA | **Second** — dumpsys leak checks | **First** — G2 test shape (JVM + replay + dual-device smoke) | **Second** — C1 gate test | Light | Light | — |
| 10 Gallery | All fitted repos | All fitted repos | All fitted repos | All fitted repos | — | — |

**No pack fits nothing.** Narrowest: Pack 7 Wi-Fi Direct/Nearby (no home in
any repo), Pack 6 wind/scent cone (no home), Pack 3 compass (no current code
anywhere — new work wherever it lands). **Pathfinder has no fit** — zero
LocationManager/GnssStatus/MapLibre hits; do not place the book there.
**LexiForge has almost no fit** — zero location/sensor/CameraX/EXIF code; the
only touch is the FGS pattern by analogy. **The vault, TCS, and Recovery have
no fit** — do not place the book there.

---

## 13. Decisions for Glenn (not decided)

- **D1 — Atlas canonical pack directory (B2).** The book assumes one pack
  dir; Atlas has two (`filesDir/offline_packs` vs
  `getExternalFilesDir("mbtiles")`). This is the Atlas audit's G2 decision,
  restated: which directory is canonical. Nothing in this book answers it.
- **D2 — Vision CameraX capture: new scope or not.** Pack 4 is a full
  capture-screen spec. Vision's G2 is the real-shot read-only smoke — a
  capture screen is a new feature, not the smoke. Glenn's call whether CameraX
  capture is in scope at all.
- **D3 — Tagger B2: force rotation on the `loadThumbnail` grid path, or drop
  `loadThumbnail` for the grid and use the decode path.** The rotation helper
  already exists; the decision is which path the grid takes. Plus the
  `android.media.ExifInterface` → AndroidX import swap (§11.7).
- **D4 — IndiOSINT C1: lifecycle-gate the 2 s GPS poll.** Packs 1–2 + Prompt 1
  are the fix shape (`callbackFlow` + `awaitClose`, drift filter, JVM replay
  test). Build decision is Glenn's (reconciliation in flight).
- **D5 — Atlas MGRS/UTM + SunCalc adoption.** New deps (`mil.nga:mgrs` 2.1.3,
  `commons-suncalc` 3.11) for the compass HUD / waypoint display. Pure-Kotlin,
  JVM-testable, no Android permissions — the cheapest new capability in the
  book.
- **D6 — CameraX pin 1.7.0** for any new Vision camera work (stable Nov 18,
  2026; re-verify the build surface — compileSdk 37 / AGP 9.2.0 implication
  in the 1.7.0-alpha notes).
