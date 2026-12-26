/**
 * @author Bodenberg
 * GIT: https://github.com/bodenberg/appdimens-sdps.git
 *
 * EN Kotlin/XML ExampleActivity — Core SDP + DimenSsp (§2b) + DimenScaled + DimenResize (§6, twin of Compose §5) + physical units.
 * PT ExampleActivity Kotlin/XML — SDP + DimenSsp (§2b) + DimenScaled + DimenResize (§6, equivalente ao Compose §5) + unidades físicas.
 */
package com.example.app.kotlin

import android.graphics.Typeface
import android.os.Bundle
import android.text.TextPaint
import android.util.Log
import android.util.TypedValue
import androidx.appcompat.app.AppCompatActivity
import com.appdimens.dynamic.code.DimenSdp
import com.appdimens.dynamic.code.DimenSsp
import com.appdimens.dynamic.code.scaledDp
import com.appdimens.dynamic.code.percent.DimenPercentDp
import com.appdimens.dynamic.code.power.DimenPowerDp
import com.appdimens.dynamic.code.auto.DimenAutoDp
import com.appdimens.dynamic.code.logarithmic.DimenLogarithmicDp
import com.appdimens.dynamic.code.fluid.DimenFluidDp
import com.appdimens.dynamic.code.interpolated.DimenInterpolatedDp
import com.appdimens.dynamic.code.diagonal.DimenDiagonalDp
import com.appdimens.dynamic.code.perimeter.DimenPerimeterDp
import com.appdimens.dynamic.code.fit.DimenFitDp
import com.appdimens.dynamic.code.fill.DimenFillDp
import com.appdimens.dynamic.code.density.DimenDensityDp
import com.appdimens.dynamic.code.custom.cdp
import com.appdimens.dynamic.code.custom.explain
import com.appdimens.dynamic.common.DpQualifier
import com.appdimens.dynamic.common.Orientation
import com.appdimens.dynamic.common.UiModeType
import com.appdimens.dynamic.code.units.DimenPhysicalUnits
import com.appdimens.dynamic.code.resize.DimenResize
import com.appdimens.dynamic.core.AutoResizePercentBasis
import com.appdimens.dynamic.core.resizeFixedDp
import com.appdimens.dynamic.core.resizeFixedSp
import com.appdimens.dynamic.core.resizePercentSw
import com.appdimens.dynamic.custom.ScalingStrategies
import com.example.app.databinding.ActivitySdpBinding

class ExampleActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySdpBinding

    companion object {
        private const val TAG = "AppDimensExample"
    }

    // EN Uncomment when this Activity declares android:configChanges="orientation|screenSize|density|..."
    //    in AndroidManifest.xml, so the system does NOT recreate it on configuration changes.
    //    DimenCache tracks the previous Configuration internally — just pass the new one.
    // PT Descomente quando esta Activity declarar android:configChanges="orientation|screenSize|density|..."
    //    no AndroidManifest.xml, para que o sistema NÃO a recrie em mudanças de configuração.
    //    O DimenCache rastreia a Configuration anterior internamente — basta passar a nova.
    //
    // override fun onConfigurationChanged(newConfig: android.content.res.Configuration) {
    //     super.onConfigurationChanged(newConfig)
    //     com.appdimens.dynamic.core.DimenCache.invalidateOnConfigChange(newConfig)
    // }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // EN Data Binding Setup
        // PT Configuração do Data Binding
        binding = ActivitySdpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // EN The View itself uses the calculated px values.
        // PT A própria View usa os valores calculados em px.
        val padding = DimenSdp.sdp(this, 16).toInt()
        binding.content.setPadding(padding, padding, padding, padding)
        binding.title.text = "AppDimens · Views (Kotlin)"
        binding.title.setTextSize(TypedValue.COMPLEX_UNIT_PX, DimenSsp.ssp(this, 20))
        binding.results.setTextSize(TypedValue.COMPLEX_UNIT_PX, DimenSsp.ssp(this, 12))
        binding.sampleBox.layoutParams = binding.sampleBox.layoutParams.apply {
            width = DimenSdp.sdp(this@ExampleActivity, 96).toInt()
            height = DimenSdp.sdp(this@ExampleActivity, 48).toInt()
        }

        // ╔══════════════════════════════════════════════════════════════╗
        // ║ 1. CORE FUNCTIONS — getDimensionInPx / getResourceId       ║
        // ╚══════════════════════════════════════════════════════════════╝

        // EN Get dimension value in pixels using different qualifiers.
        // PT Obtém o valor da dimensão em pixels usando diferentes qualificadores.
        val sdp25px = DimenSdp.getDimensionInPx(this, DpQualifier.SMALL_WIDTH, 25)
        val hdp25px = DimenSdp.getDimensionInPx(this, DpQualifier.HEIGHT, 25)
        val wdp25px = DimenSdp.getDimensionInPx(this, DpQualifier.WIDTH, 25)
        show("1. Core — 25.sdp=${sdp25px}px, 25.hdp=${hdp25px}px, 25.wdp=${wdp25px}px")

        // ╔══════════════════════════════════════════════════════════════╗
        // ║ 2. SHORTCUT FUNCTIONS — sdp / hdp / wdp                    ║
        // ╚══════════════════════════════════════════════════════════════╝

        // EN Quick shortcuts — equivalent to getDimensionInPx but shorter syntax.
        // PT Atalhos rápidos — equivalentes ao getDimensionInPx mas com sintaxe mais curta.
        val sdp16 = DimenSdp.sdp(this, 16)   // EN Smallest Width based / PT Baseado na menor largura
        val hdp32 = DimenSdp.hdp(this, 32)   // EN Height based / PT Baseado na altura
        val wdp100 = DimenSdp.wdp(this, 100) // EN Width based / PT Baseado na largura
        show("2. Shortcuts — sdp(16)=${sdp16}px, hdp(32)=${hdp32}px, wdp(100)=${wdp100}px")

        // ╔══════════════════════════════════════════════════════════════╗
        // ║ 2b. SCALABLE SP — DimenSsp (Compose: .ssp / .hsp / .wsp)     ║
        // ╚══════════════════════════════════════════════════════════════╝

        // EN Same scaled-sp axes as Compose; values are px for setTextSize(COMPLEX_UNIT_PX, …).
        // PT Mesmos eixos sp escalável que no Compose; retorno em px para setTextSize em px.
        val ssp16px = DimenSsp.ssp(this, 16)
        val hsp20px = DimenSsp.hsp(this, 20)
        val wsp18px = DimenSsp.wsp(this, 18)
        show("2b. SSp — ssp(16)=${ssp16px}px, hsp(20)=${hsp20px}px, wsp(18)=${wsp18px}px")

        // ╔══════════════════════════════════════════════════════════════╗
        // ║ 3. INVERTER SHORTCUTS — sdpPh / sdpLw / hdpLw / wdpLh     ║
        // ╚══════════════════════════════════════════════════════════════╝

        // EN Inverter shortcuts: orientation-aware dimension switching.
        // PT Atalhos inversores: troca de dimensão com base na orientação.

        // EN sdpPh: Smallest Width by default, but in Portrait → Height (hDP)
        // PT sdpPh: Menor largura por padrão, mas em Retrato → Altura (hDP)
        val sdpPh30 = DimenSdp.sdpPh(this, 30)
        show("3. Inverter — sdpPh(30)=${sdpPh30}px")

        // EN sdpLw: Smallest Width by default, but in Landscape → Width (wDP)
        // PT sdpLw: Menor largura por padrão, mas em Paisagem → Largura (wDP)
        val sdpLw30 = DimenSdp.sdpLw(this, 30)
        show("3. Inverter — sdpLw(30)=${sdpLw30}px")

        // EN hdpLw: Height by default, but in Landscape → Width (wDP)
        // PT hdpLw: Altura por padrão, mas em Paisagem → Largura (wDP)
        val hdpLw50 = DimenSdp.hdpLw(this, 50)
        show("3. Inverter — hdpLw(50)=${hdpLw50}px")

        // EN wdpLh: Width by default, but in Landscape → Height (hDP)
        // PT wdpLh: Largura por padrão, mas em Paisagem → Altura (hDP)
        val wdpLh50 = DimenSdp.wdpLh(this, 50)
        show("3. Inverter — wdpLh(50)=${wdpLh50}px")

        // ╔══════════════════════════════════════════════════════════════╗
        // ║ 4. FACILITATORS — sdpRotate / sdpMode / sdpQualifier       ║
        // ╚══════════════════════════════════════════════════════════════╝

        // EN sdpRotate: Use a different value when the device is in a specific orientation.
        // PT sdpRotate: Usa um valor diferente quando o dispositivo está em uma orientação específica.
        // EN Example: 30.sdp normally, but 45.sdp (via SW) when LANDSCAPE.
        // PT Exemplo: 30.sdp normalmente, mas 45.sdp (via SW) quando PAISAGEM.
        val rotateVal = DimenSdp.sdpRotate(this, 30, 45)
        show("4. Rotate — sdpRotate(30, 45)=${rotateVal}px")

        // EN sdpRotate with custom qualifier and orientation:
        // PT sdpRotate com qualificador e orientação customizados:
        // EN 60.sdp default, 40 resolved as HEIGHT in PORTRAIT.
        // PT 60.sdp padrão, 40 resolvido como ALTURA em RETRATO.
        val rotateCustom = DimenSdp.sdpRotate(this, 60, 40, DpQualifier.HEIGHT, Orientation.PORTRAIT)
        show("4. Rotate Custom — sdpRotate(60, 40, HEIGHT, PORTRAIT)=${rotateCustom}px")

        // EN sdpMode: Use a different value based on UiModeType (TV, Car, Watch, etc.)
        // PT sdpMode: Usa um valor diferente baseado no UiModeType (TV, Carro, Relógio, etc.)
        val modeVal = DimenSdp.sdpMode(this, 30, 200, UiModeType.TELEVISION)
        show("4. Mode — sdpMode(30, 200, TV)=${modeVal}px (30 default, 200 on TV)")

        // EN sdpQualifier: Use a different value when a screen metric meets a threshold.
        // PT sdpQualifier: Usa um valor diferente quando uma métrica da tela atinge um limite.
        // EN 30.sdp default, but 80.sdp when smallestScreenWidthDp >= 600
        // PT 30.sdp padrão, mas 80.sdp quando smallestScreenWidthDp >= 600
        val qualifierVal = DimenSdp.sdpQualifier(this, 30, 80, DpQualifier.SMALL_WIDTH, 600)
        show("4. Qualifier — sdpQualifier(30, 80, SW, 600)=${qualifierVal}px")

        // EN sdpScreen: Combined UiModeType + DpQualifier condition.
        // PT sdpScreen: Condição combinada UiModeType + DpQualifier.
        // EN 30.sdp default, but 150.sdp on TV with sw >= 600
        // PT 30.sdp padrão, mas 150.sdp na TV com sw >= 600
        val screenVal = DimenSdp.sdpScreen(this, 30, 150, UiModeType.TELEVISION, DpQualifier.SMALL_WIDTH, 600)
        show("4. Screen — sdpScreen(30, 150, TV, SW, 600)=${screenVal}px")

        // ╔══════════════════════════════════════════════════════════════╗
        // ║ 5. DimenScaled BUILDER — Complex Conditional Chains        ║
        // ╚══════════════════════════════════════════════════════════════╝

        // EN The DimenScaled builder: define a base value and multiple conditional overrides.
        // PT O builder DimenScaled: define um valor base e múltiplas substituições condicionais.
        val scaled = DimenSdp.scaled(100)
            // EN Priority 1: TV with smallest width >= 600 → use 250
            // PT Prioridade 1: TV com menor largura >= 600 → usar 250
            .screen(UiModeType.TELEVISION, DpQualifier.SMALL_WIDTH, 600, 250)
            // EN Priority 2: Any TV → use 500
            // PT Prioridade 2: Qualquer TV → usar 500
            .screen(UiModeType.TELEVISION, 500)
            // EN Priority 2: Foldable open → use 200
            // PT Prioridade 2: Dobrável aberto → usar 200
            .screen(UiModeType.FOLD_OPEN, 200)
            // EN Priority 3: Any device with smallest width >= 600 → use 150
            // PT Prioridade 3: Qualquer dispositivo com menor largura >= 600 → usar 150
            .screen(DpQualifier.SMALL_WIDTH, 600, 150)
            // EN Priority 4: Landscape orientation → use 120
            // PT Prioridade 4: Orientação paisagem → usar 120
            .screen(Orientation.LANDSCAPE, 120)

        // EN Resolve the final value using different qualifiers
        // PT Resolve o valor final usando diferentes qualificadores
        val scaledSdp = scaled.sdp(this)     // EN Resolves using smallest width / PT Resolve usando menor largura
        val scaledHdp = scaled.hdp(this)     // EN Resolves using height / PT Resolve usando altura
        val scaledWdp = scaled.wdp(this)     // EN Resolves using width / PT Resolve usando largura
        show("5. DimenScaled — sdp=${scaledSdp}px, hdp=${scaledHdp}px, wdp=${scaledWdp}px")

        // EN Alternative: Using Int extension scaledSdp() to start the chain
        // PT Alternativa: Usando a extensão Int scaledSdp() para iniciar a cadeia
        val scaledAlt = 80.scaledDp()
            .screen(UiModeType.TELEVISION, 300)
            .screen(DpQualifier.SMALL_WIDTH, 600, 120)
            .sdp(this)
        show("5. DimenScaled Alt — 80.scaledDp()…sdp=${scaledAlt}px")

        // ╔══════════════════════════════════════════════════════════════╗
        // ║ 6. AUTO-RESIZE (code) — DimenResize (Compose §5 equivalent) ║
        // ╚══════════════════════════════════════════════════════════════╝

        // EN Build a px range (dp / sp / % of sw|w|h) then pick largest step that fits a limit.
        // PT Constrói intervalo em px (dp/sp/% de sw|w|h) e escolhe o maior passo que cabe num limite.
        val density = resources.displayMetrics.density
        val containerPx = 120f * density
        val squareRange = DimenResize.rangePx(
            this,
            min = resizeFixedDp(16f),
            max = resizeFixedDp(100f),
            step = resizeFixedDp(4f),
        )
        val iconSidePx = DimenResize.fittingPx(squareRange) { it <= containerPx }
        show("6. Resize dp range — largest square side px=$iconSidePx (limit ${containerPx}px)")

        val textRange = DimenResize.rangePx(
            this,
            min = resizeFixedSp(10f),
            max = resizeFixedSp(22f),
            step = resizeFixedSp(2f),
        )
        val mockMaxTextWidthPx = 280f
        val textSizePx = DimenResize.fittingPx(textRange) { candidate ->
            candidate <= mockMaxTextWidthPx
        }
        show("6. Resize sp range — candidate text px=$textSizePx (mock width ${mockMaxTextWidthPx}px)")

        val mixedRange = DimenResize.rangePx(
            this,
            min = resizeFixedDp(8f),
            max = resizePercentSw(40f),
            step = resizeFixedDp(4f),
        )
        val mixedPx = DimenResize.fittingPx(mixedRange) { it <= containerPx }
        show("6. Resize mixed — max %sw… picked px=$mixedPx")

        // EN Inner box + % of inner (Compose autoResize*Percent / padding twin)
        // PT Caixa interna + % da área útil (equivalente ao Compose com padding)
        val boxWpx = 360f * density
        val boxHpx = 240f * density
        val padPx = 12f * density
        val (innerW, innerH) = DimenResize.innerMaxDimensionsPx(
            boxWpx, boxHpx, padPx, padPx, padPx, padPx,
        )
        val pctBarRange = DimenResize.rangePxPercentOfInnerBox(
            this,
            AutoResizePercentBasis.WIDTH,
            minPercent = 5,
            maxPercent = 50,
            stepDp = 2f,
            innerWidthPx = innerW,
            innerHeightPx = innerH,
        )
        val barPx = DimenResize.fittingInnerWidthPx(
            pctBarRange, boxWpx, boxHpx, padPx, padPx, padPx, padPx,
        )
        show("6. Resize % of inner width — bar px=$barPx (innerW=${innerW}px)")

        val slotSquarePx = DimenResize.fittingInnerSquareSidePx(
            squareRange, boxWpx, boxHpx, padPx, padPx, padPx, padPx,
        )
        show("6. Resize square in padded box — side px=$slotSquarePx")

        val titlePaint = TextPaint().apply {
            isAntiAlias = true
            typeface = Typeface.DEFAULT_BOLD
        }
        val titlePx = DimenResize.fittingTextSpPx(
            context = this,
            text = "Example title that scales to the inner box",
            min = resizeFixedSp(10f),
            max = resizeFixedSp(40f),
            innerWidthPx = innerW,
            innerHeightPx = innerH,
            textPaint = titlePaint,
            step = resizeFixedSp(1f),
            maxLines = 2,
        )
        show("6. Resize text (StaticLayout) — title px=$titlePx")

        val titlePercentPx = DimenResize.fittingTextSpPercentPx(
            context = this,
            text = "Percent-based title",
            basis = AutoResizePercentBasis.MIN_SIDE,
            minPercent = 4,
            maxPercent = 22,
            stepSp = 1f,
            innerWidthPx = innerW,
            innerHeightPx = innerH,
            textPaint = titlePaint,
            maxLines = 1,
        )
        show("6. Resize text % of min inner side — px=$titlePercentPx")

        // ╔══════════════════════════════════════════════════════════════╗
        // ║ 7. PHYSICAL UNITS — DimenPhysicalUnits                     ║
        // ╚══════════════════════════════════════════════════════════════╝

        // EN Convert physical units (cm, mm, inches) to dp.
        // PT Converte unidades físicas (cm, mm, polegadas) para dp.
        val dpFromCm = DimenPhysicalUnits.toDpFromCm(2.5f, resources)
        val dpFromMm = DimenPhysicalUnits.toDpFromMm(25f, resources)
        val dpFromIn = DimenPhysicalUnits.toDpFromInch(1f, resources)
        show("7. Physical — 2.5cm=${dpFromCm}dp, 25mm=${dpFromMm}dp, 1in=${dpFromIn}dp")

        // ╔══════════════════════════════════════════════════════════════╗
        // ║ 8. EVERY STRATEGY — the same 48 in each module             ║
        // ╚══════════════════════════════════════════════════════════════╝

        val everyStrategy = listOf(
            "Scaled" to DimenSdp.sdp(this, 48),
            "Percent" to DimenPercentDp.psdp(this, 48),
            "Power" to DimenPowerDp.pwsdp(this, 48),
            "Auto" to DimenAutoDp.asdp(this, 48),
            "Logarithmic" to DimenLogarithmicDp.logsdp(this, 48),
            "Fluid" to DimenFluidDp.fsdp(this, 48),
            "Interpolated" to DimenInterpolatedDp.isdp(this, 48),
            "Diagonal" to DimenDiagonalDp.dgsdp(this, 48),
            "Perimeter" to DimenPerimeterDp.prsdp(this, 48),
            "Fit" to DimenFitDp.ftsdp(this, 48),
            "Fill" to DimenFillDp.flsdp(this, 48),
            "Density" to DimenDensityDp.dsdp(this, 48),
        )
        everyStrategy.forEach { (name, px) -> show("8. $name — 48 → ${px}px") }

        // ╔══════════════════════════════════════════════════════════════╗
        // ║ 9. CUSTOM STRATEGIES — text formula and JSON               ║
        // ╚══════════════════════════════════════════════════════════════╝

        show("9. Custom formula — ${48.cdp(this, "base * pow(sw / 360, 0.8)")}px")
        // EN Registered from assets/appdimens-strategies.json in InitializeApplication.
        // PT Registrada a partir de assets/appdimens-strategies.json em InitializeApplication.
        val fromJson = ScalingStrategies.getOrThrow("sampleBrand")
        show("9. Custom JSON — ${48.cdp(this, fromJson)}px · ${fromJson.explain(this)}")
    }

    private fun show(line: String) {
        Log.d(TAG, line)
        binding.results.append(line + "\n\n")
    }
}
