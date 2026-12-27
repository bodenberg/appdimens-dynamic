# Mathematics and Calculus — AppDimens Dynamic

> [!NOTE]
> Formal reference for geometry mapping against `android.content.res.Configuration`.
> **Related:** [PRD](PRD.md) · [PDR](PDR.md) · [Resize](resize.md) · [MODULES](MODULES.md)
>

This document establishes the geometric algorithms parsing system UI inputs to logical device dimensions, mapping exact equations translated natively into `AppDimens Dynamic` (`compose.<strategy>` and `code.<strategy>`).

---

## 1. Axioms & Mathematical Nomenclature

Consistent parameter inputs establish standard behavior across all dimension computations:

| Algebraic Symbol | Definition & Behavior Matrix |
|:---:|:---|
| $$b$$ | Base scalar value provided by the application natively (usually constrained to standard dp or sp). |
| $$d$$ | Effective target axis constraint (width vs height) validated post-rotation logic via `DimenCalculationPlumbing`. |
| $$w, h$$ | `screenWidthDp` and `screenHeightDp` of the current window (not of the physical display). |
| $$s_{min}, s_{max}$$ | Mathematical limits: Shorter/Longer boundary conditions in `dp` extracted universally. |
| $$sw$$ | The `smallestScreenWidthDp` threshold in device orientation logic. |
| $$\rho$$ | System Aspect Ratio: $$\rho = s_{max} / s_{min}$$ (Guarded against computational Zero). |
| $$r_{AR}$$ | Standardized Aspect Ratio normalized against the native base. $$r_{AR} = \rho / 1.78$$ |
| $$L_{AR}$$ | Logarithmic normalizer representing device stretch: $$L_{AR} = \ln(r_{AR})$$ |
| $$k$$ | Aspect-ratio sensitivity: the default $$k_{def} = 0.08 / 30 \approx 0.0026667$$, or the value passed as `customSensitivityK`. |
| $$\iota_{adj}$$ | Adjustment scale $$0.10 / 30 = 1/300$$ (`DimenCache.ADJUSTMENT_SCALE`). |

---

## 2. Hardcoded Core Mathematical Constants

```kotlin
// Referencing com/appdimens/dynamic/core/DesignScaleConstants.kt
const val BASE_WIDTH_DP = 300f 
const val BASE_HEIGHT_DP = 533f 
const val REFERENCE_ASPECT_RATIO = 1.78f 
```

**Geometric Corollaries:**
- $$Base\ Diagonal = \sqrt{300^2 + 533^2} \approx 611.63\text{dp}$$ (the code uses `BASE_DIAGONAL_DP = 611.6305f`)
- $$Base\ Perimeter = 300 + 533 = 833\text{dp}$$
- $$Scale\ Factor (\iota) = 1 / 300 \approx 0.0033333334$$

---

## 3. Global Precomputation Matrix

Since **3.1.8** the source of truth is the immutable **`DimenMetrics`** window snapshot, built once per window/configuration change (screen size, smallest width, density, font scale, orientation, ui mode, multi-window). Derived factors are computed once when the snapshot is created; satellite strategy scales are derived lazily from `DimenCache.currentMetrics` at resolution time. `DimenCache.updateFactors()` and `StrategyFactorRegistry` remain as source-compatibility hooks only.

```mermaid
journey
  title High-Frequency Computation Caching Pattern
  section 1. Trigger
    Window / Configuration Shift : 5: Android System
    DimenMetrics Snapshot : 4: DimenCache
  section 2. Pre-calculation Phase
    Shared metrics (scale / AR / density) : 3: DimenMetrics
    Strategy scales (if AAR present) : 2: currentMetrics
  section 3. State Preservation
    Partition by snapshot into atomic cache : 1: AppDimens Plumbing
```

### Shared factors derived in `DimenMetrics` (principal)

1. **Linear Limit:** `scale` $$= sw \cdot \iota$$
2. **Normalized Multiplier:** `defaultScaledAspectRatioMultiplier` $$=  1 + (sw - 300) \cdot (\iota_{adj} + k_{def} \cdot L_{AR})$$
3. **Aspect helper:** `defaultAspectRatioMultiplier` $$= 1 + k_{def} \cdot L_{AR}$$
4. **Density Override:** `density` $$= densityDpi / 160f$$

### Satellite strategy scales (derived from the window snapshot)

| Factor | Module | Formula (default SW path) |
|--------|--------|---------------------------|
| `PowerFactors.scale` | `appdimens-dynamic-power` | $$(sw / 300)^{0.75}$$ |
| `LogarithmicFactors.scale` | `appdimens-dynamic-logarithmic` | piecewise $$\ln$$ on $$sw$$ |
| `DiagonalFactors.scale` | `appdimens-dynamic-diagonal` | diagonal / base diagonal |
| `PerimeterFactors.scale` | `appdimens-dynamic-perimeter` | $$(s_{min}+s_{max}) / 833$$ |
| `InterpolatedFactors.scale` | `appdimens-dynamic-interpolated` | blend of base and linear |

---

## 4. Fundamental Dimension Engine Routines

Algorithms dictate absolute dimension translations based on injected strategy vectors. With the `i` suffix (`ignoreMultiWindows`), a value resolved while the app is in multi-window is returned **unscaled**, before any formula below.

### 4.1 The Scaled Engine Default (Linear Translation)
Function path: `DimenCache.calculateRawScaling(baseValue, applyAspectRatio)`

*   **Aspect Ratio (OFF):** 
    $$Output = b \cdot (d \cdot \iota)$$
*   **Aspect Ratio (ON + NO Custom Sensitivity):**
    $$Output = b \cdot \left[1 + (d - 300) \cdot (\iota_{adj} + k_{def} \cdot L_{AR})\right]$$
*   **Aspect Ratio (ON + Injection \(k\)):**
    $$Output = b \cdot \left[1 + (d - 300) \cdot (\iota_{adj} + k \cdot L_{AR})\right]$$

For `sdp` / `ssp` the axis is $$d = sw$$ and the bracket with $$k_{def}$$ is the precomputed `defaultScaledAspectRatioMultiplier`. `hdp` reads $$h$$, `wdp` reads $$w$$, and an inverter (`Ph`, `Lw`, …) can replace the axis in one orientation.

### 4.2 Comprehensive Strategy Formulas

> [!TIP]
> The engine prefers direct multiplies against precomputed shared or satellite factors on default paths; non-default qualifiers may evaluate formulas inline.

| Strategy Class | Mathematical Formalization | Base Operational Logic |
|:---|:---|:---|
| **Percent** (`psdp`…) | $$Output = b \cdot d \cdot \iota$$ | Same factor as Scaled, `a` suffix included. |
| **Percent** (`space*`) | $$Output = \frac{p}{100} \cdot d$$ | A literal percentage $$p$$ of the window; no reference frame and no aspect ratio. |
| **Auto** | $$d \le 480:\ b \cdot d \cdot \iota$$ <br> $$d > 480:\ b \cdot \left(1.6 + 0.4 \ln\left(1 + \frac{d - 480}{300}\right)\right)$$ | Linear on phones, logarithmic growth on tablets and TVs. |
| **Power** | $$Output = b \cdot (d / 300)^{0.75}$$ | Sublinear progression; dimensions expand at reduced magnitudes mitigating ultra-large bounds overlap. |
| **Fluid** | $$Output = b \cdot \left(0.8 + 0.4 \cdot t\right),\ t = \frac{d - 320}{448}$$ limited to $$[0, 1]$$ | From 0.8 b at 320 dp or less to 1.2 b at 768 dp or more. |
| **Interpolated** | $$Output = b \cdot \left(1 + (d \cdot \iota - 1) \cdot 0.5\right)$$ | Halfway between the base and Scaled. |
| **Logarithmic** | $$Output = b \cdot \left(1 + 0.4 \cdot \ln(d / 300)\right)$$ | High damping factor pushing text limits safely regardless of tablet geometry bounds. |
| **Diagonal** | $$Output = b \cdot \left(\frac{\sqrt{s_{min}^2 + s_{max}^2}}{611.6305}\right)$$ | Diagonal of the window over the reference diagonal. |
| **Perimeter** | $$Output = b \cdot \frac{s_{min} + s_{max}}{833}$$ | Sum of both sides over the reference sum. |
| **Fill & Fit** | $$Fill = b \cdot \max(r_w, r_h)$$ <br> $$Fit = b \cdot \min(r_w, r_h)$$ | $$r_w = s_{min} / 300$$ and $$r_h = s_{max} / 533$$: cover and contain. |
| **Density** | $$Output = b \cdot densityDpi / 160$$ | Follows the density bucket, not the size of the window. |

**Aspect ratio (`a`) in the other strategies.** Scaled and the Percent tokens use the additive form of §4.1. Every other strategy multiplies its result by $$1 + k \cdot L_{AR}$$; Fill, Fit, Diagonal and Perimeter included.

### 4.3 Custom Strategies (`appdimens-dynamic-custom`)

A user-defined strategy evaluates, **once per window snapshot**:

$$r = \frac{A(\text{window})}{A(\text{reference})}, \qquad A \in \{sw,\ w,\ h,\ \min,\ \max,\ \sqrt{w^2+h^2},\ w+h\}$$

$$F = \operatorname{clamp}\Big(c(r)\cdot m \cdot \big(1 + k\,\ln(\tfrac{AR}{1.78})\big)^{[ar]},\ F_{min},\ F_{max}\Big)$$

$$Output = T\Big(\operatorname{clamp}_{|\cdot|}\big(b \cdot F,\ V_{min},\ V_{max}\big)\Big)$$

| Curve $c(r)$ | Formula | Built-in equivalent (reference 300×533, axis `sw`) |
|:---|:---|:---|
| linear | $r$ | Scaled (`sdp`) |
| power(e) | $r^{e}$ | Power with $e = 0.75$ |
| logarithmic(k) | $1 + k\ln r$ | Logarithmic with $k = 0.4$ (both branches of the built-in reduce to this) |
| interpolated(t) | $1 + (r-1)\,t$ | Interpolated with $t = 0.5$ |
| constant(f) | $f$ | plain dp when $f = 1$ |
| breakpoints | piecewise-linear over the absolute axis value $A(\text{window})$ | Fluid-like bands |
| expression | $E(r, \text{window})$ — any user formula written as text | Free-form; evaluated once per window |

A per-value **formula** $F(b, s, f, \text{window})$ (where $s$ is the clamped $b \cdot f$) may replace the final step: $\text{dp} = F(b, \text{clampValue}(b \cdot f), f, \text{window})$. Expressions are evaluated in 64-bit floating point and rounded to `Float` at the end.

The rest of the formula works as follows:
- **Rules.** Matching rules apply in declaration order before evaluation. Ranges are $[min, max)$.
- **Crossed bounds.** If combined rules cross the factor bounds, $F_{max}$ wins.
- **Value bounds.** $V_{min}/V_{max}$ apply to the magnitude, so negative offsets mirror positive ones, and $0$ stays $0$.
- **Hook.** $T$ is the optional pure per-value hook.
- **Text.** $sp_{dp} = Output \cdot \phi(fontScale)$, with $\phi \in \{\text{follow}: s,\ \text{ignore}: 1,\ \text{clamp}(M): \min(s, M)\}$.

Parity with the built-in modules is asserted by `CustomParityWithCoreTest` against `DimenMetrics` (tolerance $10^{-5}$–$10^{-6}$). Cross-platform parity uses `custom-strategy-fixture.json` (relative tolerance $10^{-4}$).

---

## 5. Constraint Injection Geometry (Resize Subsystem)

The resize model calculates optimal dimension capacity isolated inherently from scaling curves, driven by explicit spatial boundaries.

**Subsystem Mathematics (`ResizeMath.kt`)**
1. **Linear Candidate Creation:** Generating isolated step parameters defining bounds:
    $$C = \{ Min, Min+Step, Min+2\cdot Step \dots Max \}$$
    $$Max$$ is always a candidate, even when the step does not land on it. At most 4096 candidates are kept: with a very small step, what lies beyond them ($$Max$$ included) is dropped. A reversed range is swapped, and $$Step \le 0$$ leaves only $$Min$$.
2. **Binary Search Analysis:** Operates $\mathcal{O}(\log n)$ tests querying an injected boolean Lambda against geometric constraints returning the largest candidate that fits, or `0` when none does.
3. **Data Integrity:** Employs physical conversion filters evaluating natively: `require(density > 0)`, shifting values dynamically prior to geometric validation.

---

## 6. Precision Diagnostics & Output Evaluation

AppDimens is designed entirely on **IEEE 754 32-bit floats (`Float`)**, acknowledging minuscule mathematical deviations natively in standard testing. Validation of curves explicitly applies acceptable `< 0.05` deltas ensuring visual integrity without overtaxing memory buses with `Double` precision arrays.

Explicit module verification operates via `./gradlew :library:testDebugUnitTest` plus per-satellite formula tests (`:library-percent:testDebugUnitTest`, `:library-auto:testDebugUnitTest`, `:library-diagonal:testDebugUnitTest`, `:library-custom:testDebugUnitTest`, …) executing deterministic parameter inputs into each module’s `*FormulasTest`.
