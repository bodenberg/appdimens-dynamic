# Changelog

Changes of `appdimens-dynamic`, its strategy modules (`appdimens-dynamic-<strategy>`) and the BOM, which are always released together with the same version.

The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). Dates are those of the [GitHub releases](https://github.com/bodenberg/appdimens-dynamic/releases).

## [3.3.0] — not published yet

### Added

- **`appdimens-dynamic-custom`**: your own scaling strategies, written in Kotlin, as a text formula or as JSON shared with the other AppDimens platforms. Needs the core of the same version. See [DOCUMENTATION/custom.md](DOCUMENTATION/custom.md).
- Guide for Fire TV and Fire tablets: [DOCUMENTATION/FIRE-OS.md](DOCUMENTATION/FIRE-OS.md).
- `sdpPxiaPw` and its equivalent in every strategy (`asdpPxiaPw`, `psdpPxiaPw`, …), named like the other `Px…Pw` variants.

### Deprecated

- `sdpPwiaPx` and its equivalents. They still work and return the same value; the IDE offers the replacement.

### Fixed

- Apps crashed with `NoSuchMethodError` when they used the Compose builders of a strategy module (`16.autoDp().asdp`, `16.powerDp().pwsdp`, …) or `autoResizeSquareSize`: R8 removed `@Composable` from the published AARs.
- `appdimens-dynamic-units`: `10.mm`, `.cm`, `.inch` and the rest of the Compose `DimenPhysicalUnits` were missing from the published AAR.
- Auto-resize candidates are computed as `min + i × step`. Adding the step repeatedly drifted in ranges with thousands of steps (0.095 px in the worst case measured) and could add or lose a candidate next to the maximum.
- `appdimens-dynamic-custom`: formulas and JSON documents nested without end are refused with the normal error (more than 64 levels, or 300 operators in a formula). They crashed the app with a `StackOverflowError`, which matters for strategies loaded from remote config.
- `physical-units.md` showed an import that does not exist.

## [3.2.0] - 2026-08-29

### Changed

- The library no longer decides the Compose version: the app's `compose-bom` does.
- The consumer rules silence R8's "Missing class" notes about Compose classes.
- `appdimens-missing-module-check.gradle.kts` prints the `compose-bom` version found.

### Known issues

- Compose builders of the strategy modules, `autoResizeSquareSize` and the Compose physical units do not work in this version; fixed in 3.3.0. Simple tokens (`16.sdp`, `16.asdp`) do.

## [3.1.9] - 2026-08-18

### Changed

- The cache counters `hitCount`, `missCount` and `evictionCount` are internal.

### Fixed

- With several windows, a value could be resolved against the metrics of another window.

## [3.1.8] - 2026-08-14

### Changed

- Configuration changes are detected by a listener instead of by sampling, and the scaled strategy has one specialized kernel per qualifier.

## [3.1.7] - 2026-08-09

### Added

- `getBatch` can write into an existing array; `buildKey()` is public.

### Changed

- `sdp` and `ssp` skip the cache. Each window size has its own cache. `init()` is synchronous.

### Removed

- The disk cache (DataStore).

## [3.1.6] - 2026-08-04

### Changed

- The library is split into one core artifact (with the scaled strategy), one artifact per strategy and a BOM. Packages and imports did not change; apps must add the modules they use.

## [3.1.5] - 2026-05-12

### Changed

- Names of extensions and facilitators adjusted.

## [3.1.4] - 2026-04-14

### Changed

- `DimenCache.invalidateOnConfigChange` takes only the new configuration.

## [3.1.2] - 2026-04-05

### Added

- `RotatePlain`, `ModePlain`, `QualifierPlain` and `ScreenPlain` accept a `Dp` or `TextUnit` as the alternate value.

Earlier versions, and 3.1.3: see the [releases](https://github.com/bodenberg/appdimens-dynamic/releases) page.

[3.3.0]: https://github.com/bodenberg/appdimens-dynamic/compare/3.2.0...3.3.0
[3.2.0]: https://github.com/bodenberg/appdimens-dynamic/compare/3.1.9...3.2.0
[3.1.9]: https://github.com/bodenberg/appdimens-dynamic/compare/3.1.8...3.1.9
[3.1.8]: https://github.com/bodenberg/appdimens-dynamic/compare/3.1.7...3.1.8
[3.1.7]: https://github.com/bodenberg/appdimens-dynamic/compare/3.1.6...3.1.7
[3.1.6]: https://github.com/bodenberg/appdimens-dynamic/compare/3.1.5...3.1.6
[3.1.5]: https://github.com/bodenberg/appdimens-dynamic/compare/3.1.4...3.1.5
[3.1.4]: https://github.com/bodenberg/appdimens-dynamic/compare/3.1.3...3.1.4
[3.1.2]: https://github.com/bodenberg/appdimens-dynamic/compare/3.1.1...3.1.2
