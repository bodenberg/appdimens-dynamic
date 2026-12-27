---
name: appdimens-library-workflow
description: Use this skill for any Android responsive layout or scaling question — including making apps look right on tablets, foldables, or different screen sizes — and whenever the user mentions appdimens-dynamic, sdp, hdp, wdp, ssp, DimenCache, autoResize, responsive dp/sp, or scaling strategies. Also trigger when the user wants to add the AppDimens Dynamic dependency, choose between Compose vs Views scaling, implement constraint-based resize, or convert plain dp/sp values to scaled equivalents. Also trigger for custom scaling: the user wants their own scaling strategy/config, per-device-type scaling rules (tablet, TV, watch, car), cdp/csp, scalingStrategy { }, ScalingStrategies, CustomPresets, or a scaling JSON shared across platforms. When in doubt, use this skill — it covers the full lifecycle: install, strategy selection, Compose/Kotlin/Java implementation, and resize.
---

# AppDimens Dynamic — project workflow

**Library (3.3.0):** `appdimens-dynamic` (scaled + core), `appdimens-dynamic-<strategy>`, BOM `appdimens-dynamic-bom`. See [MODULES.md](../DOCUMENTATION/MODULES.md).

**Install:** `platform("…:appdimens-dynamic-bom:3.3.0")` then the modules you need. Kotlin imports unchanged.

On release bumps, update version URLs in this file, `library-map.md`, and `reference.md` together.

**Custom strategies (`appdimens-dynamic-custom`):**
- `scalingStrategy("brand") { reference(…); curve = power(0.8f); clamp(…); on(DeviceClass.TABLET) { … } }` registers a user-defined strategy. JSON (`ScalingStrategies.loadJson` / `loadAsset`) uses the cross-platform `custom-strategy.schema.json` format.
- Compose: `16.cdp(Brand)`, `14.csp(Brand)`, `cdpPx` / `cspPx`, the no-arg `16.cdp` (scope via `ProvideScalingStrategy`, else `ScalingStrategies.default`), `Brand.dp(16)`, `Brand.explainCurrent()`. Views: `16.cdp(context, Brand)` returns **px**; also `cdpDp`, `csp`, `cspUnits`, and the Java facade `DimenCustom`.
- Simplest form, for when the user just wants to write the math: one line of typed Kotlin, autocompleted, with the same names as the text language: `CustomScaleStrategy { (width / 360f).coerceIn(0.85f, 1.8f) }` (factor, runs once per window, one multiply per value) or `scalingFormula { base * pow(sw / 360f, 0.8f) }` (final value; `base` = the value passed). Scope names: `base sw width height shortSide longSide diagonal perimeter aspectRatio ratio density fontScale`, Booleans `phone tablet desktop tv watch car vr landscape portrait multiWindow`, math `pow sqrt ln log10 exp abs round min max clamp lerp smoothstep`. Use text (`scalingFormula("base * pow(sw / 360, 0.8)")`, `16.cdp("…")`) only when the formula must live in JSON or remote config; text shaped `base * (…)` stays on the one-multiply fast path.
- Free-form formulas: `curve = expression("pow(ratio, 0.8) * (tablet ? 0.9 : 1)")` (factor) and `formula("base * pow(sw / 360, 0.7) + 2")` (per value) — text that also works in JSON (`"type": "expression"`, `"formula"`) and gives identical results on every platform. Variables: `sw width height shortSide longSide diagonal perimeter aspectRatio density fontScale`, flags `landscape portrait multiWindow phone tablet desktop tv watch car vr`, curve context `ratio axis ref refWidth refHeight`, value context `base scaled factor`.
- Presets `CustomPresets.{TABLET_FRIENDLY, COMPACT_FIRST, TV_SAFE, WEARABLE, GAME_HUD, READABLE_TEXT}`. Built-ins as parents: `BuiltInStrategies.{SCALED, POWER, LOGARITHMIC, INTERPOLATED, DIAGONAL, PERIMETER, FIXED}.extend(id) { … }`.
- Core: `CalcType.CUSTOM` + `DimenCache.buildCustomKey` (the strategy id lives in the key, so strategies never alias). Factor-only strategies cost one multiply.

**What's New in 3.3.0:**
- Module `appdimens-dynamic-custom` (above). All modules must have the same version.
- Fixed: Compose builders of the strategy modules (`16.autoDp().asdp`) and `autoResizeSquareSize` crashed with `NoSuchMethodError` in 3.2.0; `10.mm` / `.cm` / `.inch` were missing from `appdimens-dynamic-units`.
- `sdpPxiaPw` replaces `sdpPwiaPx` (deprecated, same value), in every strategy.

**What's New in 3.2.0:**
- Compose-BOM independence: Jetpack Compose is declared as `compileOnly` (runtime, ui, foundation, material3, material-core, activity-compose). The library compiles against the BOM's Compose but **never ships or pins a version** — the published AAR/POM carries no Compose constraint at all. The consumer's Compose (any version) is the single runtime, so there is no version skew and no "class/function not found" regardless of the Compose version the dev chooses.
- R8 "Missing class" notes silenced: every AAR's `consumer-rules.pro` (principal + 13 satellites) adds `-dontnote` / `-dontwarn` for `androidx.compose.{runtime,ui,foundation,animation}.**` so consumer R8 output stays clean when their Compose version differs from the one the AAR was compiled against.
- Compose BOM version reported at build time by `appdimens-missing-module-check.gradle.kts` as a `lifecycle` log line (informational only — the library does not enforce it).

**What's New in 3.1.9:**
- Atomic fast-partition slot: `metrics + partition` published as one `@Volatile` `FastPartitionSlot` — eliminates the race where a multi-window app could transiently resolve against another window's partition
- Hardened race tests: any wrong return value fails; each thread must get its own value back; new `concurrentSnapshots_neverReturnValueFromAnotherSnapshot` test
- Diagnostics counters (`hitCount`/`missCount`/`evictionCount`) moved from public `@JvmField` to `@PublishedApi internal`

**What's New in 3.1.8:**
- Event-driven config watcher (replaces sampled `validationTick`)
- Specialized kernels (`resolveSdpPx`, `resolveSdpaPx`, etc.) — zero branches
- Non-Compose fast lane (`fastMetricsForCode`) — skips ThreadLocal
- DimenMetrics eager AR computation — removes `synchronized` probe
- BenchLab module — competitor benchmark with screenshot + report export

**Authoritative GitHub docs (ref `3.3.0`):**
- [README.md](https://github.com/bodenberg/appdimens-dynamic/blob/3.3.0/README.md) — install, `AppDimensProvider`, `DimenCache` (snapshot-partitioned since 3.1.8; event-driven config watcher; specialized kernels)
- [DOCUMENTATION/MODULES.md](https://github.com/bodenberg/appdimens-dynamic/blob/3.3.0/DOCUMENTATION/MODULES.md) — Maven/Gradle graph (principal vs satellites)
- [DOCUMENTATION/README.md](https://github.com/bodenberg/appdimens-dynamic/blob/3.3.0/DOCUMENTATION/README.md) — all strategies, decision flow
- [DOCUMENTATION/COMPOSE-API-CONVENTIONS.md](https://github.com/bodenberg/appdimens-dynamic/blob/3.3.0/DOCUMENTATION/COMPOSE-API-CONVENTIONS.md) — Compose naming, facilitators, Plain chains, `code` parity
- [DOCUMENTATION/resize.md](https://github.com/bodenberg/appdimens-dynamic/blob/3.3.0/DOCUMENTATION/resize.md) — `compose.resize` / `code.resize`
- [GUIDE-FOR-BEGINNERS.md](https://github.com/bodenberg/appdimens-dynamic/blob/3.3.0/GUIDE-FOR-BEGINNERS.md) — narrative walkthrough
- [DOCUMENTATION/custom.md](https://github.com/bodenberg/appdimens-dynamic/blob/main/DOCUMENTATION/custom.md) and the [custom/](https://github.com/bodenberg/appdimens-dynamic/blob/main/DOCUMENTATION/custom/README.md) guides — custom strategies (code and text formulas, DSL, JSON, rules, presets, caching)
- [skills/custom.md](custom.md) — agent reference for custom strategies: which form to pick, cheat sheet, rules to follow, verification
- Examples: [Compose](https://github.com/bodenberg/appdimens-dynamic/blob/3.3.0/app/src/main/java/com/example/app/compose/ExampleActivity.kt) · [Kotlin Views](https://github.com/bodenberg/appdimens-dynamic/blob/3.3.0/app/src/main/java/com/example/app/kotlin/ExampleActivity.kt) · [Java](https://github.com/bodenberg/appdimens-dynamic/blob/3.3.0/app/src/main/java/com/example/app/java/ExampleActivity.java)

**Package map and strategy → doc index:** [library-map.md](library-map.md)

---

## Agent Preflight (run before any non-trivial edit)

1. Read [library-map.md](library-map.md) for package layout and strategy ↔ doc mapping.
2. For the **specific packages/symbols** you'll touch: browse [`library/`](https://github.com/bodenberg/appdimens-dynamic/tree/3.3.0/library/src/main/java/com/appdimens/dynamic) (principal) or the matching [`library-<strategy>/`](https://github.com/bodenberg/appdimens-dynamic/tree/3.3.0) satellite on GitHub at `3.3.0`, **or** use IDE "Download Sources" / "Navigate to Declaration" on the Maven artifact. For API detail, see [DOCUMENTATION/index.md](https://github.com/bodenberg/appdimens-dynamic/blob/3.3.0/DOCUMENTATION/index.md) and per-package pages under [`DOCUMENTATION/KDOC/`](https://github.com/bodenberg/appdimens-dynamic/tree/3.3.0/DOCUMENTATION/KDOC). Do not rely on memory.
3. Skim the upstream example that matches the user's stack (links above). Restrict deep reading to **relevant packages and call sites** — full module audits only when explicitly requested.

**Hard rule:** never surface `ignoreMultiWindows`, `*i`, or `*ia` suffixes to users.

---

## Docs / KDoc maintenance

When editing or auditing `DOCUMENTATION/` or `DOCUMENTATION/KDOC/`:

- **KDOC is hand-maintained** — the Dokka plugin is disabled in the build, so `DOCUMENTATION/KDOC/` is a curated Dokka snapshot. Do not regenerate it from Gradle.
- **Keep `package-list` consistent**: every `$dokka.location` entry must point to a page that exists on disk (stale entries break the index).
- **Modularization rule:** strategy-module APIs (`com.appdimens.dynamic.code.auto`, `.fluid`, `.percent`, `compose.*`, …) exist in the `library-<strategy>` satellites. Their KDOC pages are real documentation — **never prune or delete them**, even when their cross-links dangle (inherited HEAD state).
- **Only delete KDOC pages for symbols verifiably absent from ALL modules' sources.** Example (3.1.8): `ShardWrapper`, `SHARD_COUNT/MASK/SIZE/SIZE_MASK`, `CACHE_SIZE`, `keysArray`, `valueBitsArray`, `shards`, `performSave*`, `restartSaveCollectorForTest` were removed from the core and don't exist anywhere — their pages are ghosts.
- **Terminology:** since 3.1.8 the cache is **snapshot-partitioned** (per immutable `DimenMetrics` window snapshot). Never write new prose about a "shard cache"; historical mentions are only OK with an explicit `≤ 3.1.6` qualifier.

---

## Phase 0 — Interactive Baseline

Ask questions **one at a time**. Wait for the answer before moving to the next step. Skip any already answered in the conversation.

### 0.1 UI Stack

Which surface is in scope?

| Choice | Package family | Key note |
|--------|---------------|----------|
| **Jetpack Compose** | `com.appdimens.dynamic.compose.*` | `16.sdp`, `scaledDp { }`; needs `AppDimensProvider` for facilitators |
| **Kotlin (Views)** | `com.appdimens.dynamic.code.*` | `DimenSdp.sdp(context, 16)`; outputs px for layout |
| **Java (Views)** | same `code.*` entry points | see [ExampleActivity.java](https://github.com/bodenberg/appdimens-dynamic/blob/3.3.0/app/src/main/java/com/example/app/java/ExampleActivity.java) |

Record: drives imports, `AppDimensProvider` need, and whether resize runs in `compose.resize` or `code.resize`.

*→ Wait for answer, then ask 0.2.*

### 0.2 Screen Metric Qualifier (`DpQualifier`)

Which axis should `DpQualifier`-aware APIs use? (Affects `.sdpQualifier`, `.sdpScreen`, scaled `.sspRotate` vs strategy-prefixed Sp rotates such as `.asspRotate`, and their `code` mirrors.)

- **`SMALL_WIDTH` (default)** — smallest-width (swDP) baseline; correct for most phone/tablet layouts.
- **Explicit `WIDTH` / `HEIGHT` (or per-call-site mix)** — when design requires width-dp or height-dp branching. Read [COMPOSE-API-CONVENTIONS.md](https://github.com/bodenberg/appdimens-dynamic/blob/3.3.0/DOCUMENTATION/COMPOSE-API-CONVENTIONS.md) and `DpQualifier` KDoc before proposing thresholds.

Record before suggesting any `.screen`, `.qualifier`, rotate, or power-curve APIs.

*→ Wait for answer, then ask 0.3.*

### 0.3 Task Type

Disambiguate first — these are **separate** workflows:
- **Scaling strategy** = global dimension curve (`sdp`, percent, fluid, …) → Phase 1.
- **Resize** = constraint-based fit (`autoResize*`, `ResizeBound`) → Phase 3.

Ask which applies:
- **Strategy selection only** — also ask: **manual** (user picks after seeing options) or **AI-proposed** (you propose, user confirms)? Warn that automatic proposals are more error-prone on mixed form factors and resize-heavy UIs.
- **Resize only** — still complete 0.1, 0.2, and 0.4; go directly to Phase 3.
- **Both** — run Phase 1, then Phase 3.

If automatic strategy mode: confirm each major screen or module after proposing, before bulk edits.

*→ Wait for answer, then ask 0.4.*

### 0.4 Scope

Full migration (app-wide) or partial? For partial scope, list concrete paths or identifiers (files, packages, screens, composables, XML layouts, specific dimensions) before editing.

*→ Wait for answer, then ask 0.5.*

### 0.5 Acceptance Criteria

For each major screen or module, ask for plain-language criteria (e.g., "no clipped titles on foldable inner display", "comfortable padding on 10-inch tablet"). Tie every recommendation explicitly to these.

*→ Once answered, proceed to the relevant phase(s).*

---

## Phase 1 — Scaling Strategy Selection

*Run only when Phase 0.3 includes strategy selection. Skip for resize-only tasks with unchanged surrounding curves.*

### Default: Scaled

**`compose.scaled` / `code.scaled`** — recommend this first. Linear scaling around a **300 dp** reference on the chosen axis.

| Variant | Typical use |
|---------|-------------|
| `.sdp` | General spacing, padding, corner radii |
| `.hdp` | Vertical rhythm, row heights |
| `.wdp` | Width-driven columns |
| `.ssp` | Text; use `hsp`/`wsp` for axis variants |
| `.sdpa` / `.hdpa` | Very wide or tall screens where plain scaled is too aggressive or too conservative |

In **manual mode**: present this default and ask which UI areas use it. Accept "everything scaled except …" rules.  
In **automatic mode**: propose per screen, confirm before bulk edits.

### Other Strategies

Use only when requirements or QA justify leaving scaled. **Before recommending any strategy below**, read its matching doc in `DOCUMENTATION/` — see [library-map.md](library-map.md) § "Strategy → doc". Pull trade-offs from that doc, not from memory.

| Strategy | Role | Typically when | Not ideal when |
|----------|------|----------------|----------------|
| **Percent** | Literal fraction of a screen axis | Sizes must track sw/w/h directly (hero = 90% w) | Only need "design at 300 dp" feel — use scaled |
| **Power** | Sublinear growth, softer on large screens | Large phones/tablets feel "too big" with linear | Need predictable linear mapping everywhere |
| **Fluid** | Band behavior between reference widths | Strong control inside a width band | One simple curve app-wide without band tuning |
| **Auto** | Breakpoint-style blend (linear + log past threshold) | Clear "phone vs tablet" knee in the curve | Need mathematically smooth everywhere |
| **Diagonal** | Curve on a diagonal screen metric | Ultrawide / non-standard aspect emphasis | Simple portrait phone layouts |
| **Fill** | Cover-like growth vs reference ("bold") | Visual dominance on large canvas | Risk oversized touch targets without QA |
| **Fit** | Contain-like growth vs reference (conservative) | Prefer smaller on large screens | Need aggressive use of space on tablets |
| **Interpolated** | Piecewise curve between configured points | Hand-tuned points from design spec | No intermediate data — high maintenance |
| **Logarithmic** | Log-shaped curve, dampens growth | Strong dampening needed | Need linear proportional feel |
| **Perimeter** | Perimeter-style metric in formula | Designs keyed to "frame" perception | No such requirement |
| **Density** | Classic density-style scaling | Matching legacy dp-to-physical expectations | Want screen-shape-aware curves |
| **Physical units** | mm / cm / in helpers | Real-world sizing (rulers, print-like UI) | Most Material layout — use scaled instead |
| **Resize** | *(not a global curve)* Largest discrete step in [min,max] fitting constraints | Auto-fit text or boxes inside known max | Whole-screen proportional layout |
| **Custom** (`appdimens-dynamic-custom`) | Your own factor: reference frame, axis, curve, bounds, font-scale policy, rules per device class / screen range | No built-in fits after QA; one growth law shared by several apps/platforms; TV / watch / car-specific behavior; remote-config experiments | A built-in already passes QA — prefer it (less to maintain) |

### Custom strategy workflow

Use when the user asks for their own scaling or none of the rows above satisfies the acceptance criteria. Read [custom.md](https://github.com/bodenberg/appdimens-dynamic/blob/main/DOCUMENTATION/custom.md) first.

1. **Start from the closest built-in or preset** (`BuiltInStrategies.POWER.extend("x") { … }`, `CustomPresets.TABLET_FRIENDLY`, JSON `"extends"`). Change only what the acceptance criteria need.
2. **Keep a single source.** Define strategies in one place (`object AppStrategies` or an `assets/appdimens-strategies.json`). If the project has an `appdimens.config.json` listing `customStrategies`, reuse those ids and never invent new ones silently.
3. **Rules over forks.** Express device or screen differences as `on(DeviceClass.X) { … }` / `onScreen(minSmallestWidth = …) { … }` inside **one** strategy, not as separate strategies chosen with `if` at call sites.
4. **Use `cdp` / `csp`** at call sites. Put `ProvideScalingStrategy` at the screen root or set `ScalingStrategies.default` once when a whole area uses it. Views APIs return px.
5. **Value bounds only when required** (`clampValue`, e.g. minimum tap targets): they move the strategy to the cached lane. `custom { }` / `transform { }` lambdas must be pure. When the growth law does not fit any curve, write it as an `expression("…")` / `formula("…")` instead of a lambda when it must live in JSON or be shared with other platforms.
6. **Verify** with `Brand.explainCurrent()` (Compose) or `Brand.explain(context)` on a phone, a tablet and the smallest supported device. Cite the factor in your answer.

---

## Phase 2 — Implementation Rules

Apply regardless of strategy or UI stack:

1. **Strategy isolation** — `compose.<strategy>` and `code.<strategy>` do not cross-import. One strategy per calculation path.
2. **`AppDimensProvider`** — required for Compose facilitators like `.sdpMode`, `.sdpScreen`, `.sspScreen` (see README).
3. **Config churn** — since 3.1.8 no explicit invalidation is required for correctness: every resolution is keyed by the immutable per-window `DimenMetrics` snapshot, so a rotated/resized/recreated window can never read a stale value. `DimenCache.invalidateOnConfigChange` is retained as a compatibility hook only (for consumers built against ≤ 3.1.6).
4. **`code` hot paths** — prefer `Int`/`Float` receivers for sdp/hdp/wdp to avoid boxing.
5. **Nested Plain facilitators** — use `Dp`/`TextUnit` alternates in `*Plain` chains to avoid double-scaling (README + COMPOSE-API-CONVENTIONS).

---

## Phase 3 — Resize Work

*Run when the user touches `autoResize*` APIs, `ResizeBound`, `ResizeRangePx`, or `DimenResize`.*

Ask in order, waiting for each answer before continuing:

1. **Element type** — text (font size sweep, sp) or non-text component (heights, widths, square sizes, images, cards)?
2. **Constraint source** — Compose: must run inside `BoxWithConstraints` (max width/height in dp). Views/code: how is max px/dp obtained?
3. **Expected behavior** — fill to cap, shrink to fit, or prefer a size? Any min/max in dp, sp, axis percent (screen), or percent of inner box?
4. **Bounds semantics** — clarify `ResizeBound.FixedDp` / `FixedSp` / `Percent` (sw/w/h axis). For percent-in-container resize, clarify `AutoResizePercentBasis` (min/max side, width, height) and use `autoResizeTextSpPercent` (Compose) or `fittingTextSpPercentPx` (code). Remind: `resolveToPx` requires `density > 0`; invalid inputs are clamped (library KDoc).
5. **Approach check** — global proportional sizing across the screen is usually scaled/percent/fluid, not resize. Reserve resize for fit-to-container problems.

Reference: [DOCUMENTATION/resize.md](https://github.com/bodenberg/appdimens-dynamic/blob/3.3.0/DOCUMENTATION/resize.md)

---

## Phase 4 — Execution Checklist

- [ ] Agent Preflight completed for touched symbols.
- [ ] Phase 0 answered: stack, `DpQualifier` baseline, task type (strategy / resize / both), scope, acceptance criteria.
- [ ] Scaled presented as default; other strategies have matching `DOCUMENTATION/*.md` opened and trade-offs cited.
- [ ] Custom strategies: started from a built-in/preset, defined in one place, rules instead of call-site `if`s, factor verified with `explain`.
- [ ] `ignoreMultiWindows` / `*i` / `*ia` not surfaced to user.
- [ ] Docs or KDoc read for anything beyond trivial one-liners.
- [ ] Diffs are small and reviewable; aligned with upstream example patterns.
- [ ] Build / lint the touched module if available.

---

## Output Style

For every decision state: chosen strategy, package family (`compose.*` or `code.*`), axis (`sdp` vs `hdp` vs `wdp`), whether resize vs global scaling, and which acceptance criterion it satisfies. Prefer small, reviewable diffs aligned with existing project patterns.

<!-- appdimens-family:begin -->
## Other AppDimens platforms

The same token names and math exist on Android (Compose, Views, XML), Kotlin Multiplatform, iOS/macOS, Flutter, React
Native, Web, .NET, Qt, GTK, LVGL, Roku, Python/Blender and games (Unity, Unreal, Godot, C/C++). For code on another
platform, use that library's skill — every skill, plus the layout-intent decision table, installs with
`npx appdimens-skills` (https://github.com/bodenberg/appdimens-skills). Hub: https://github.com/bodenberg/appdimens.
<!-- appdimens-family:end -->
