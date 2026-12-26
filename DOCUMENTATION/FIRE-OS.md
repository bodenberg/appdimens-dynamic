# Fire OS: Fire TV and Fire tablets

Fire OS is based on Android, so this library is the Fire OS version of AppDimens: same artifacts, same code, no extra dependency.
It does not use Google Play services, which Fire devices do not have.

| Fire OS | Android API level | AppDimens (`minSdk` 24) |
|---|---|---|
| 16 | 35–36 | yes |
| 14 | 31–34 | yes |
| 8 | 29–30 | yes |
| 7 | 28 | yes |
| 6 | 25 | yes |
| 5 | 22 | no: below `minSdk` |

API levels from Amazon's [Fire TV device page](https://developer.amazon.com/docs/device-specs/identify-fire-tv-devices.html).
Status: this follows from Amazon's documentation and the library's `minSdk`; it has not been run on a physical Fire device.

## Fire TV

Fire TV draws interfaces at [960 × 540 dp](https://developer.amazon.com/docs/fire-tv/display-and-layout) for both canvases, and
reports the `television` UI mode:

| Canvas | Density | `16.sdp` | On screen |
|---|---|---|---|
| 1920 × 1080 px | `xhdpi` (320) | 28.8 dp | 57.6 px |
| 1280 × 720 px | `tvdpi` (213) | 28.8 dp | 38.3 px |

Both are 5.3 % of the height, so one layout serves both. For 10-foot sizes, give TVs their own value:

```kotlin
Text("Continue watching", fontSize = 18.sspMode(14, UiModeType.TELEVISION))

val tile = 90.scaledDp()
    .screen(UiModeType.TELEVISION, 80)
    .sdp
```

Avoid checks such as `densityDpi >= 320`: they fail on the 720p canvas. Use the facilitators or `sw540dp` resources.

## Fire tablets

They behave like any Android tablet, split screen included. Nothing to configure.

## Vega OS is not Fire OS

Newer Fire TV devices run Vega OS, which is not Android and does not install APKs. Apps for it are written in React Native for Vega:
use [appdimens-react-native](https://github.com/bodenberg/appdimens-react-native).

[Back to the documentation](README.md)
