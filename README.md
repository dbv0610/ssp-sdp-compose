# SDP SSP — Scalable Size Units for Compose

Screen-size-aware `dp` and `sp` units for Jetpack Compose and Compose Multiplatform, **tuned for Material 3 and multi-window apps**.
Values match the M3 Design Kit in Figma (Android Compact frame 412×917) on every phone, while tablets, foldables and desktop windows get *more layout*, not *bigger components*, as Material 3 recommends.

---

## Modules

| Module | Maven coordinate | Targets |
|---|---|---|
| `library` | `com.sdp.ssp:kmp` | Android · iOS · JVM · WasmJs |
| `library-android` | `com.sdp.ssp:android` | Android only |

---

## Setup

### 1. Add JitPack repository

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

### 2. Add dependency

**Compose Multiplatform** (Android · iOS · JVM · Wasm):
```kotlin
// build.gradle.kts
implementation("com.github.dbv0610.ssp-sdp-compose:android:kmp:<version>")
```

**Android only:**
```kotlin
implementation("com.github.dbv0610.ssp-sdp-compose:android:<version>")
```

> Replace `<version>` with the latest release tag from the [releases page](https://github.com/dbv0610/sdp-ssp-compose/releases).

---

## Usage — nothing to set up

Write the number you read in Figma. That's it.

```kotlin
Modifier.padding(16.Sdp)          // non-composable: usable anywhere
Modifier.size(120.sdp, 48.sdp)    // composable
Text("Hi", fontSize = 14.ssp)     // composable, respects the user's font size
Text("Hi", fontSize = 14.Ssp)     // non-composable, respects the user's font size
```

No `SDPConfig` call, no theme, no initializer: the library maps every value to
the current window automatically.

### Automatic Material 3 Figma frame mapping

The M3 Design Kit has one frame per window size class. Each value is mapped from
the frame of the class the current window belongs to, using the window's
smallest side `sw` (so rotating a phone does not change sizes):

| Window `sw` | M3 class | Figma frame used | `16.Sdp` on… |
|---|---|---|---|
| < 600 | Compact | **412 × 917** | 360 → 15 · 384 → 15.5 · 393 → 15.5 · **412 → 16** · 480 → 18.5 |
| 600 – 839 | Medium | **700 × 840** | 600 → 15 · 673 (foldable) → 15.5 · **700 → 16** · 800 → 16.5 |
| ≥ 840 | Expanded | **1280 × 800** | **800+ → 16** · 1000 → 16.5 |

```
sw < ref    scale = 1 − (1 − sw / ref) × 0.5
sw ≥ ref    scale = sw / ref                    phones only, up to sw 480
beyond      growth damped: × 0.1 per extra dp   (tablets: from their frame)
layout = round(value × scale, 0.5dp)
text   = value × clamp(scale, 0.9, 1.3) sp    (× the user's font size)
```

Material 3 changes the **layout** between classes (navigation rail, two panes),
so on tablets you write the values of the Medium/Expanded frames. If your design
only has the phone frame, see [Configuration](#configuration).

### APIs

| API | Composable? | Per window, live on resize | Notes |
|---|---|---|---|
| `Int/Float/Double.sdp` | ✓ | ✓ | layout `Dp` |
| `Int/Float/Double.ssp` | ✓ | ✓ | text `sp`, respects font size |
| `Int/Float/Double.Sdp` | ✗ (Android) | ✓ follows the current activity | layout `Dp` |
| `Int/Float/Double.Ssp` | ✗ (Android) | ✓ follows the current activity | text `sp`, respects font size |
| `Int/Float/Double.RSsp` | ✗ (Android) | ✓ | **Deprecated**: ignores the user's font size (accessibility). Use `Ssp` |
| `Number.getSdp(context)` / `getSsp(context)` | ✗ (Android) | exact for that context's window | returns `Float` |
| `TextStyle.scaled()`, `Typography.scaled()` | ✓ | ✓ | scales fontSize + lineHeight + letterSpacing |
| `SdpMaterialTheme { }` | ✓ | ✓ | optional, `MaterialTheme` with mapped typography |
| `ScaledMaterialTypography { }` | ✓ | ✓ | optional, maps the typography of the theme you already have |

`Sdp`/`sdp` and `Ssp`/`ssp` give the same values; the capitalised ones are not
`@Composable`, so they also work in default parameters, plain classes and drawing code.

### Typography (optional)

Text that you size yourself with `.ssp` / `.Ssp` needs nothing else. Only the
`MaterialTheme.typography.*` styles need a hook, and you choose where:

```kotlin
// a) You have no theme yet
SdpMaterialTheme(colorScheme = myColors) { App() }

// b) You already have your own theme: add .scaled() to its typography
MaterialTheme(colorScheme = AppColors, shapes = AppShapes, typography = AppTypography.scaled()) { App() }

// c) You can't / don't want to touch the theme: wrap the content inside it
AppTheme {
    ScaledMaterialTypography { App() }   // keeps colors/shapes, never scales twice
}

// d) Your own design system (no MaterialTheme): size styles with ssp or scaled()
val title = AppTextStyles.title.scaled()
```

---

## Multi-window, foldables and multiple displays

- **Split screen, freeform / desktop windowing, fold/unfold, external displays**:
  every API reads the size of the window, not of the physical display, and
  updates live: `sdp`/`ssp` through `LocalConfiguration`; `Sdp`/`Ssp` through
  the current activity's configuration (snapshot state, so composables that
  read them recompose even if the activity handles configuration changes itself).
- **Rotation** does not change sizes (`smallestScreenWidthDp`).
- **Two activities of your app visible at once** (two windows or two displays):
  `Sdp`/`Ssp` hold one value per process and follow the last resumed activity.
  Use `sdp`/`ssp` or `getSdp(activity)` in that case; they are exact per window.
- Layout adaptation stays your job: pair with M3 adaptive
  (`currentWindowAdaptiveInfo()`, `NavigationSuiteScaffold`, `ListDetailPaneScaffold`).

---

## Android only — `com.sdp.ssp:android`

Package: **`com.sdp.ssp.android`**: the same `Sdp`, `Ssp`, `RSsp`, `getSdp`,
`getSsp` and `SDPConfig` as the `kmp` module, without the Compose Multiplatform
dependency, plus the screen utilities below.

### Exact per-window values outside Compose

```kotlin
import com.sdp.ssp.android.getSdp
import com.sdp.ssp.android.getSsp

val layoutDp = 120.getSdp(activity)  // Float, dp
val textSp   = 14.getSsp(activity)   // Float, sp
```

### Screen utilities

```kotlin
import com.sdp.ssp.android.*

// Composable
val widthDp  : Dp   = getScreenWidthInDp()
val heightDp : Dp   = getScreenHeightInDp()
val widthPx  : Int  = getScreenWidthInPx()
val heightPx : Int  = getScreenHeightInPx()
val sizePx          = getScreenSize()          // android.util.Size

// Unit conversions (Composable)
val px  : Float = 16.dp.toPx()
val dp1 : Dp    = 48.pxToDp()                 // Int receiver
val dp2 : Dp    = 48f.pxToDp()                // Float receiver

// Non-Composable
val diagonal : Double = getScreenSizeInInches(context)
val statusBar: Int    = context.statusBarHeight
val navBar   : Int    = context.navigationBarHeight
```

---


---

## Configuration

**Optional.** The defaults are the Material 3 mapping above. Call once, e.g. in
`Application.onCreate`; values are Compose state, so changes recompose.

```kotlin
// The design only has the phone frame: one reference for every window size
SDPConfig.setScalingRatio(412.0)

// Your Figma frames are not the M3 kit sizes (smallest side of each frame)
SDPConfig.setDesignFrames(compactDp = 360.0, mediumDp = 700.0, expandedDp = 800.0)

SDPConfig.setSmallScreenRate(0.5)         // 1.0 = proportional, 0.0 = never shrink
SDPConfig.setLargeScreenRate(0.1)         // 1.0 = proportional, 0.0 = never grow
SDPConfig.setLargeScreenBreakpoint(480.0) // grow linearly up to this sw (default: end of the class)
SDPConfig.setTextScaleRange(0.9, 1.3)     // clamp for text
SDPConfig.setRoundingStep(0.5)            // layout rounding in dp, 0 = off

SDPConfig.setLegacyIntuitScaling(true)    // Sdp/RSsp/Ssp exactly like intuit/sdp (n × sw / 300)
SDPConfig.useLinearScaling(360.0)         // fully proportional from one width (not M3)
SDPConfig.useMaterial3Defaults()          // back to the defaults after changing them
```

### Migrating from 1.x

2.0 maps sizes to the M3 Figma frames by default. `Sdp`/`Ssp`/`RSsp` used to
follow intuit/sdp (×1.2 on 360dp phones, ×2–2.6 on tablets). To keep the old
values: `SDPConfig.setLegacyIntuitScaling(true)` for `Sdp`/`Ssp`/`RSsp`, and
`SDPConfig.useLinearScaling(360.0)` for `sdp`/`ssp`.

**`Ssp` and `RSsp` swapped names**: `Ssp` now respects the user's font size
(it was `RSsp`), and `RSsp` is the deprecated one that ignores it (it was `Ssp`).
Replace `RSsp` with `Ssp` in your code; old `Ssp` calls now get a deprecation
warning with a quick-fix.

---

## IDE plugin — inline computed values

The repo ships an IntelliJ/Android Studio plugin (`idea-plugin/`) that renders the
computed value right at the call site as an inlay hint:

```kotlin
Modifier.padding(16.Sdp)        // shown as: 16.Sdp 412 ×1 → 16dp
Text("Hi", fontSize = 14.ssp)   // shown as: 14.ssp 412 ×1 → 14sp
```

Build and install:

1. `./gradlew -p idea-plugin buildPlugin`
2. In Android Studio: **Settings | Plugins | ⚙ | Install Plugin from Disk…** and pick
   `idea-plugin/build/distributions/sdp-ssp-inlay-hints-<version>.zip`
3. **Settings | Tools | SDP/SSP Hints**: device width (default **412dp**) and a mirror of
   your `SDPConfig` values (defaults = Material 3 frame mapping), so the hints match your app.

---

## Platform support

| Platform | `com.sdp.ssp:kmp` | `com.sdp.ssp:android` |
|---|---|---|
| Android | ✓ | ✓ |
| iOS arm64 | ✓ | — |
| iOS Simulator arm64 | ✓ | — |
| JVM Desktop | ✓ | — |
| Wasm (browser) | ✓ | — |

### Compatibility

Built with the latest tooling, published with the **lowest** dependency versions
the code needs, so it never forces your app to upgrade:

| | `com.sdp.ssp:android` | `com.sdp.ssp:kmp` |
|---|---|---|
| Runs on (minSdk) | Android 7.0 (API 24)+ | Android 7.0 (API 24)+ |
| Your app's compileSdk | 34+ | 34+ |
| Jetpack Compose / Compose Multiplatform | 1.7+ | 1.7+ |
| Your app's Kotlin | **2.1+** | 2.4+ (Kotlin/Native and Wasm klibs need it) |

If your app already uses a newer Compose, Gradle simply resolves to your version.

**Built with:** Kotlin 2.4.21, AGP 9.1.1, Gradle 9.3.1, Compose Multiplatform plugin 1.13.0, JDK 21.

## XML resources (same `library-android` artifact as Compose)

`library-android` bundles XML dimens with the same names as Intuit's [sdp](https://github.com/intuit/sdp) / [ssp](https://github.com/intuit/ssp)
(`@dimen/_16sdp`, `@dimen/_minus4sdp`, `@dimen/_14ssp`), but the values follow the same **Material 3 scaling as
Compose** (see `SDPConfig`): `@dimen/_16sdp` == `16.Sdp`, `@dimen/_14ssp` == `14.Ssp` (default settings).
Each `values-sw<N>dp` bucket is computed for the middle of its range; `values/` (sw < 320, which Android's CDD does not allow) is computed for sw320. These XML values are
fixed at build time and do not follow `SDPConfig` changes. For the old Intuit values (`n × sw / 300`) use
`SDPConfig.setLegacyIntuitScaling(true)` for code, and keep the previous XML release.

| M3 class    | Width        | Buckets bundled                                              |
|-------------|--------------|--------------------------------------------------------------|
| Compact     | < 600dp      | `sw320dp` … `sw480dp` every 5dp, then `sw510dp`, `540`, `570` |
| Medium      | 600–839dp    | `sw600dp` … `sw820dp` every 20dp                              |
| Expanded    | 840–1199dp   | `sw840dp` … `sw1170dp` every 30dp                             |
| Large       | 1200–1599dp  | `sw1200dp` … `sw1590dp` every 30dp                            |
| Extra-large | ≥ 1600dp     | `sw1600dp`                                                    |

Buckets are dense where the scale changes fastest (phones 320–480dp) and sparse elsewhere, so common devices
(320, 344, 360, 384, 393, 411/412, 427, 480, foldables 673, tablets 600/753/800/840) land within 0.5dp of the Compose value.

Regenerate with `python3 scripts/generate_xml_dimens.py` (writes into `library-android/src/main/res`).

## Classic Views (code, no Compose)

Lowercase properties return **pixels** with the same scaling as `12.Sdp` / `14.Ssp`:

```kotlin
import com.sdp.ssp.android.*

view.updateLayoutParams<ViewGroup.MarginLayoutParams> { topMargin = 12.sdp }   // Int px
view.setPadding(16.sdp, 8.sdp, 16.sdp, 8.sdp)
val radius = 8.sdpF                                                            // Float px
textView.setSspSize(14)                                                        // or setTextSize(COMPLEX_UNIT_PX, 14.ssp)
```

They are read when called; re-apply them after a configuration change.
