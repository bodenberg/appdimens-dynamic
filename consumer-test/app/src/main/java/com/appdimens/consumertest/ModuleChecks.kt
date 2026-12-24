/**
 * EN Calls the public composables of every module the way an app does: properties, functions and builders.
 *    A `@Composable` the AAR lost makes the compiler emit a call without the Composer, which crashes here.
 * PT Chama os composables públicos de cada módulo como um app faz: propriedades, funções e builders.
 */
@file:Suppress("DEPRECATION") // The old names must keep working.

package com.appdimens.consumertest

import android.util.TypedValue
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.appdimens.dynamic.common.DpQualifier
import com.appdimens.dynamic.common.UnitType
import com.appdimens.dynamic.compose.DimenPhysicalUnits.cm
import com.appdimens.dynamic.compose.DimenPhysicalUnits.inch
import com.appdimens.dynamic.compose.DimenPhysicalUnits.mm
import com.appdimens.dynamic.compose.DimenPhysicalUnits.radius
import com.appdimens.dynamic.compose.auto.asdp
import com.appdimens.dynamic.compose.auto.asdpPwiaPx
import com.appdimens.dynamic.compose.auto.asdpPxiaPw
import com.appdimens.dynamic.compose.auto.asdpRotate
import com.appdimens.dynamic.compose.auto.assp
import com.appdimens.dynamic.compose.auto.asspRotate
import com.appdimens.dynamic.compose.auto.autoDp
import com.appdimens.dynamic.compose.auto.autoSp
import com.appdimens.dynamic.compose.auto.toDynamicAutoDp
import com.appdimens.dynamic.compose.custom.ProvideScalingStrategy
import com.appdimens.dynamic.compose.custom.cdp
import com.appdimens.dynamic.compose.custom.cdpPx
import com.appdimens.dynamic.compose.custom.csp
import com.appdimens.dynamic.compose.custom.scaledBy
import com.appdimens.dynamic.compose.density.densityDp
import com.appdimens.dynamic.compose.density.densitySp
import com.appdimens.dynamic.compose.density.dsdp
import com.appdimens.dynamic.compose.density.dsdpPwiaPx
import com.appdimens.dynamic.compose.density.dsdpPxiaPw
import com.appdimens.dynamic.compose.density.dsdpRotate
import com.appdimens.dynamic.compose.density.dssp
import com.appdimens.dynamic.compose.density.dsspRotate
import com.appdimens.dynamic.compose.density.toDynamicDensityDp
import com.appdimens.dynamic.compose.diagonal.dgsdp
import com.appdimens.dynamic.compose.diagonal.dgsdpPwiaPx
import com.appdimens.dynamic.compose.diagonal.dgsdpPxiaPw
import com.appdimens.dynamic.compose.diagonal.dgsdpRotate
import com.appdimens.dynamic.compose.diagonal.dgssp
import com.appdimens.dynamic.compose.diagonal.dgsspRotate
import com.appdimens.dynamic.compose.diagonal.diagonalDp
import com.appdimens.dynamic.compose.diagonal.diagonalSp
import com.appdimens.dynamic.compose.diagonal.toDynamicDiagonalDp
import com.appdimens.dynamic.compose.fill.fillDp
import com.appdimens.dynamic.compose.fill.fillSp
import com.appdimens.dynamic.compose.fill.flsdp
import com.appdimens.dynamic.compose.fill.flsdpPwiaPx
import com.appdimens.dynamic.compose.fill.flsdpPxiaPw
import com.appdimens.dynamic.compose.fill.flsdpRotate
import com.appdimens.dynamic.compose.fill.flssp
import com.appdimens.dynamic.compose.fill.flsspRotate
import com.appdimens.dynamic.compose.fill.toDynamicFillDp
import com.appdimens.dynamic.compose.fit.fitDp
import com.appdimens.dynamic.compose.fit.fitSp
import com.appdimens.dynamic.compose.fit.ftsdp
import com.appdimens.dynamic.compose.fit.ftsdpPwiaPx
import com.appdimens.dynamic.compose.fit.ftsdpPxiaPw
import com.appdimens.dynamic.compose.fit.ftsdpRotate
import com.appdimens.dynamic.compose.fit.ftssp
import com.appdimens.dynamic.compose.fit.ftsspRotate
import com.appdimens.dynamic.compose.fit.toDynamicFitDp
import com.appdimens.dynamic.compose.fluid.fluidDp
import com.appdimens.dynamic.compose.fluid.fluidSp
import com.appdimens.dynamic.compose.fluid.fsdp
import com.appdimens.dynamic.compose.fluid.fsdpPwiaPx
import com.appdimens.dynamic.compose.fluid.fsdpPxiaPw
import com.appdimens.dynamic.compose.fluid.fsdpRotate
import com.appdimens.dynamic.compose.fluid.fssp
import com.appdimens.dynamic.compose.fluid.fsspRotate
import com.appdimens.dynamic.compose.fluid.toDynamicFluidDp
import com.appdimens.dynamic.compose.interpolated.interpolatedDp
import com.appdimens.dynamic.compose.interpolated.interpolatedSp
import com.appdimens.dynamic.compose.interpolated.isdp
import com.appdimens.dynamic.compose.interpolated.isdpPwiaPx
import com.appdimens.dynamic.compose.interpolated.isdpPxiaPw
import com.appdimens.dynamic.compose.interpolated.isdpRotate
import com.appdimens.dynamic.compose.interpolated.issp
import com.appdimens.dynamic.compose.interpolated.isspRotate
import com.appdimens.dynamic.compose.interpolated.toDynamicInterpolatedDp
import com.appdimens.dynamic.compose.logarithmic.logarithmicDp
import com.appdimens.dynamic.compose.logarithmic.logarithmicSp
import com.appdimens.dynamic.compose.logarithmic.logsdp
import com.appdimens.dynamic.compose.logarithmic.logsdpPwiaPx
import com.appdimens.dynamic.compose.logarithmic.logsdpPxiaPw
import com.appdimens.dynamic.compose.logarithmic.logsdpRotate
import com.appdimens.dynamic.compose.logarithmic.logssp
import com.appdimens.dynamic.compose.logarithmic.logsspRotate
import com.appdimens.dynamic.compose.logarithmic.toDynamicLogarithmicDp
import com.appdimens.dynamic.compose.percent.percentDp
import com.appdimens.dynamic.compose.percent.percentSp
import com.appdimens.dynamic.compose.percent.psdp
import com.appdimens.dynamic.compose.percent.psdpPwiaPx
import com.appdimens.dynamic.compose.percent.psdpPxiaPw
import com.appdimens.dynamic.compose.percent.psdpRotate
import com.appdimens.dynamic.compose.percent.pssp
import com.appdimens.dynamic.compose.percent.psspRotate
import com.appdimens.dynamic.compose.percent.toDynamicPercentDp
import com.appdimens.dynamic.compose.perimeter.perimeterDp
import com.appdimens.dynamic.compose.perimeter.perimeterSp
import com.appdimens.dynamic.compose.perimeter.prsdp
import com.appdimens.dynamic.compose.perimeter.prsdpPwiaPx
import com.appdimens.dynamic.compose.perimeter.prsdpPxiaPw
import com.appdimens.dynamic.compose.perimeter.prsdpRotate
import com.appdimens.dynamic.compose.perimeter.prssp
import com.appdimens.dynamic.compose.perimeter.prsspRotate
import com.appdimens.dynamic.compose.perimeter.toDynamicPerimeterDp
import com.appdimens.dynamic.compose.power.powerDp
import com.appdimens.dynamic.compose.power.powerSp
import com.appdimens.dynamic.compose.power.pwsdp
import com.appdimens.dynamic.compose.power.pwsdpPwiaPx
import com.appdimens.dynamic.compose.power.pwsdpPxiaPw
import com.appdimens.dynamic.compose.power.pwsdpRotate
import com.appdimens.dynamic.compose.power.pwssp
import com.appdimens.dynamic.compose.power.pwsspRotate
import com.appdimens.dynamic.compose.power.toDynamicPowerDp
import com.appdimens.dynamic.compose.resize.autoResizeSquareSize
import com.appdimens.dynamic.compose.resize.autoResizeWidthSize
import com.appdimens.dynamic.compose.scaledDp
import com.appdimens.dynamic.compose.scaledSp
import com.appdimens.dynamic.compose.sdp
import com.appdimens.dynamic.compose.sdpPwiaPx
import com.appdimens.dynamic.compose.sdpPxiaPw
import com.appdimens.dynamic.compose.sdpRotate
import com.appdimens.dynamic.compose.ssp
import com.appdimens.dynamic.compose.sspRotate
import com.appdimens.dynamic.compose.toDynamicScaledDp
import com.appdimens.dynamic.custom.ScalingStrategies

class Check(val name: String, val expected: Float, val actual: Float) {
    // Every value here is a real size, so 0 or NaN is a failure too.
    val ok get() = actual > 0f && kotlin.math.abs(actual - expected) <= 0.01f * expected
}

private fun same(name: String, expected: Dp, actual: Dp) = Check(name, expected.value, actual.value)
private fun same(name: String, expected: TextUnit, actual: TextUnit) = Check(name, expected.value, actual.value)

private val doubled = ScalingStrategies.formula("base * 2")

/** Runs the checks of one module; [report] receives them once they are known. */
@Composable
fun ModuleChecks(module: String, report: (List<Check>) -> Unit) = when (module) {
    "resize" -> ResizeChecks(report)
    "custom" -> CustomChecks(report)
    else -> report(tokenChecks(module))
}

@Composable
private fun tokenChecks(module: String): List<Check> = when (module) {
    "scaled" -> listOf(
        same("sdpRotate()", 16.sdp, 16.sdpRotate(16)),
        Check("sdpPxiaPw", 16.sdpPwiaPx, 16.sdpPxiaPw),
        same("toDynamicScaledDp()", 16.sdp, 16.toDynamicScaledDp(DpQualifier.SMALL_WIDTH)),
        same("scaledDp().sdp", 16.sdp, 16.scaledDp().sdp),
        same("sspRotate()", 16.ssp, 16.sspRotate(16)),
        same("scaledSp().ssp", 16.ssp, 16.scaledSp().ssp),
    )
    "auto" -> listOf(
        same("asdpRotate()", 16.asdp, 16.asdpRotate(16)),
        Check("asdpPxiaPw", 16.asdpPwiaPx, 16.asdpPxiaPw),
        same("toDynamicAutoDp()", 16.asdp, 16.toDynamicAutoDp(DpQualifier.SMALL_WIDTH)),
        same("autoDp().asdp", 16.asdp, 16.autoDp().asdp),
        same("asspRotate()", 16.assp, 16.asspRotate(16)),
        same("autoSp().assp", 16.assp, 16.autoSp().assp),
    )
    "density" -> listOf(
        same("dsdpRotate()", 16.dsdp, 16.dsdpRotate(16)),
        Check("dsdpPxiaPw", 16.dsdpPwiaPx, 16.dsdpPxiaPw),
        same("toDynamicDensityDp()", 16.dsdp, 16.toDynamicDensityDp(DpQualifier.SMALL_WIDTH)),
        same("densityDp().dsdp", 16.dsdp, 16.densityDp().dsdp),
        same("dsspRotate()", 16.dssp, 16.dsspRotate(16)),
        same("densitySp().dssp", 16.dssp, 16.densitySp().dssp),
    )
    "diagonal" -> listOf(
        same("dgsdpRotate()", 16.dgsdp, 16.dgsdpRotate(16)),
        Check("dgsdpPxiaPw", 16.dgsdpPwiaPx, 16.dgsdpPxiaPw),
        same("toDynamicDiagonalDp()", 16.dgsdp, 16.toDynamicDiagonalDp(DpQualifier.SMALL_WIDTH)),
        same("diagonalDp().dgsdp", 16.dgsdp, 16.diagonalDp().dgsdp),
        same("dgsspRotate()", 16.dgssp, 16.dgsspRotate(16)),
        same("diagonalSp().dgssp", 16.dgssp, 16.diagonalSp().dgssp),
    )
    "fill" -> listOf(
        same("flsdpRotate()", 16.flsdp, 16.flsdpRotate(16)),
        Check("flsdpPxiaPw", 16.flsdpPwiaPx, 16.flsdpPxiaPw),
        same("toDynamicFillDp()", 16.flsdp, 16.toDynamicFillDp(DpQualifier.SMALL_WIDTH)),
        same("fillDp().flsdp", 16.flsdp, 16.fillDp().flsdp),
        same("flsspRotate()", 16.flssp, 16.flsspRotate(16)),
        same("fillSp().flssp", 16.flssp, 16.fillSp().flssp),
    )
    "fit" -> listOf(
        same("ftsdpRotate()", 16.ftsdp, 16.ftsdpRotate(16)),
        Check("ftsdpPxiaPw", 16.ftsdpPwiaPx, 16.ftsdpPxiaPw),
        same("toDynamicFitDp()", 16.ftsdp, 16.toDynamicFitDp(DpQualifier.SMALL_WIDTH)),
        same("fitDp().ftsdp", 16.ftsdp, 16.fitDp().ftsdp),
        same("ftsspRotate()", 16.ftssp, 16.ftsspRotate(16)),
        same("fitSp().ftssp", 16.ftssp, 16.fitSp().ftssp),
    )
    "fluid" -> listOf(
        same("fsdpRotate()", 16.fsdp, 16.fsdpRotate(16)),
        Check("fsdpPxiaPw", 16.fsdpPwiaPx, 16.fsdpPxiaPw),
        same("toDynamicFluidDp()", 16.fsdp, 16.toDynamicFluidDp(DpQualifier.SMALL_WIDTH)),
        same("fluidDp().fsdp", 16.fsdp, 16.fluidDp().fsdp),
        same("fsspRotate()", 16.fssp, 16.fsspRotate(16)),
        same("fluidSp().fssp", 16.fssp, 16.fluidSp().fssp),
    )
    "interpolated" -> listOf(
        same("isdpRotate()", 16.isdp, 16.isdpRotate(16)),
        Check("isdpPxiaPw", 16.isdpPwiaPx, 16.isdpPxiaPw),
        same("toDynamicInterpolatedDp()", 16.isdp, 16.toDynamicInterpolatedDp(DpQualifier.SMALL_WIDTH)),
        same("interpolatedDp().isdp", 16.isdp, 16.interpolatedDp().isdp),
        same("isspRotate()", 16.issp, 16.isspRotate(16)),
        same("interpolatedSp().issp", 16.issp, 16.interpolatedSp().issp),
    )
    "logarithmic" -> listOf(
        same("logsdpRotate()", 16.logsdp, 16.logsdpRotate(16)),
        Check("logsdpPxiaPw", 16.logsdpPwiaPx, 16.logsdpPxiaPw),
        same("toDynamicLogarithmicDp()", 16.logsdp, 16.toDynamicLogarithmicDp(DpQualifier.SMALL_WIDTH)),
        same("logarithmicDp().logsdp", 16.logsdp, 16.logarithmicDp().logsdp),
        same("logsspRotate()", 16.logssp, 16.logsspRotate(16)),
        same("logarithmicSp().logssp", 16.logssp, 16.logarithmicSp().logssp),
    )
    "percent" -> listOf(
        same("psdpRotate()", 16.psdp, 16.psdpRotate(16)),
        Check("psdpPxiaPw", 16.psdpPwiaPx, 16.psdpPxiaPw),
        same("toDynamicPercentDp()", 16.psdp, 16.toDynamicPercentDp(DpQualifier.SMALL_WIDTH)),
        same("percentDp().psdp", 16.psdp, 16.percentDp().psdp),
        same("psspRotate()", 16.pssp, 16.psspRotate(16)),
        same("percentSp().pssp", 16.pssp, 16.percentSp().pssp),
    )
    "perimeter" -> listOf(
        same("prsdpRotate()", 16.prsdp, 16.prsdpRotate(16)),
        Check("prsdpPxiaPw", 16.prsdpPwiaPx, 16.prsdpPxiaPw),
        same("toDynamicPerimeterDp()", 16.prsdp, 16.toDynamicPerimeterDp(DpQualifier.SMALL_WIDTH)),
        same("perimeterDp().prsdp", 16.prsdp, 16.perimeterDp().prsdp),
        same("prsspRotate()", 16.prssp, 16.prsspRotate(16)),
        same("perimeterSp().prssp", 16.prssp, 16.perimeterSp().prssp),
    )
    "power" -> listOf(
        same("pwsdpRotate()", 16.pwsdp, 16.pwsdpRotate(16)),
        Check("pwsdpPxiaPw", 16.pwsdpPwiaPx, 16.pwsdpPxiaPw),
        same("toDynamicPowerDp()", 16.pwsdp, 16.toDynamicPowerDp(DpQualifier.SMALL_WIDTH)),
        same("powerDp().pwsdp", 16.pwsdp, 16.powerDp().pwsdp),
        same("pwsspRotate()", 16.pwssp, 16.pwsspRotate(16)),
        same("powerSp().pwssp", 16.pwssp, 16.powerSp().pwssp),
    )
    "units" -> {
        val metrics = LocalContext.current.resources.displayMetrics
        fun dp(unit: Int, value: Float) = TypedValue.applyDimension(unit, value, metrics) / metrics.density
        listOf(
            Check("10.mm", dp(TypedValue.COMPLEX_UNIT_MM, 10f), 10.mm),
            Check("2.5f.cm", dp(TypedValue.COMPLEX_UNIT_MM, 25f), 2.5f.cm),
            Check("1f.inch", dp(TypedValue.COMPLEX_UNIT_IN, 1f), 1f.inch),
            Check("radius(MM)", dp(TypedValue.COMPLEX_UNIT_MM, 24f), 48f.radius(UnitType.MM)),
        )
    }
    else -> error("unknown module $module")
}

@Composable
private fun ResizeChecks(report: (List<Check>) -> Unit) {
    BoxWithConstraints(Modifier.size(100.dp, 60.dp)) {
        report(
            listOf(
                same("autoResizeSquareSize(Dp)", 60.dp, autoResizeSquareSize(20.dp, 200.dp, 1.dp)),
                same("autoResizeSquareSize(Number)", 60.dp, autoResizeSquareSize(20, 200, 1)),
                same("autoResizeWidthSize(Dp)", 100.dp, autoResizeWidthSize(20.dp, 200.dp, 1.dp)),
            )
        )
    }
}

@Composable
private fun CustomChecks(report: (List<Check>) -> Unit) {
    val density = LocalDensity.current.density
    ProvideScalingStrategy(doubled) {
        report(
            listOf(
                same("cdp", 32.dp, 16.cdp),
                same("cdp(strategy)", 32.dp, 16.cdp(doubled)),
                same("cdp(formula)", 32.dp, 16.cdp("base * 2")),
                same("csp(strategy)", 32.sp, 16.csp(doubled)),
                Check("cdpPx(strategy)", 32f * density, 16.cdpPx(doubled)),
                same("scaledBy(strategy)", 32.dp, 16.dp.scaledBy(doubled)),
            )
        )
    }
}
