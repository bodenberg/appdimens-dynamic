/**
 * EN Cards of the sample: JSON strategies, every strategy side by side, physical units, font size,
 * window/orientation and the View twins.
 * PT Cartões do exemplo: estratégias em JSON, todas as estratégias lado a lado, unidades físicas,
 * tamanho da fonte, janela/orientação e os equivalentes em Views.
 */
package com.example.app.compose

import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.appdimens.dynamic.common.UnitType
import com.appdimens.dynamic.compose.DimenPhysicalUnits.cm
import com.appdimens.dynamic.compose.DimenPhysicalUnits.convertInchToMm
import com.appdimens.dynamic.compose.DimenPhysicalUnits.inch
import com.appdimens.dynamic.compose.DimenPhysicalUnits.mm
import com.appdimens.dynamic.compose.DimenPhysicalUnits.radius
import com.appdimens.dynamic.compose.custom.cdp
import com.appdimens.dynamic.compose.custom.csp
import com.appdimens.dynamic.compose.custom.explainCurrent
import com.appdimens.dynamic.compose.sdp
import com.appdimens.dynamic.compose.sdpPw
import com.appdimens.dynamic.compose.sdpPxiaPw
import com.appdimens.dynamic.compose.sdpRotate
import com.appdimens.dynamic.compose.sdpi
import com.appdimens.dynamic.compose.sem
import com.appdimens.dynamic.compose.ssp
import com.appdimens.dynamic.core.findActivity
import com.appdimens.dynamic.custom.ScalingStrategies
import java.util.Locale

/** EN Strategies loaded from `assets/appdimens-strategies.json`. PT Estratégias carregadas do JSON. */
@Composable
fun CustomJsonExampleCard() {
    val brand = ScalingStrategies.getOrThrow("sampleBrand")
    val text = ScalingStrategies.getOrThrow("sampleText")
    val hud = ScalingStrategies.getOrThrow("sampleHud")
    FeatureCard("Custom strategies from JSON", Color(0xFFEDE7F6)) {
        ValueBar("sampleBrand", 48.cdp(brand))
        ValueBar("sampleHud", 48.cdp(hud))
        Text("sampleText · 16.csp", fontSize = 16.csp(text))
        Text(brand.explainCurrent(), style = MaterialTheme.typography.bodySmall)
    }
}

/** EN The same 48 in the 12 strategies. PT O mesmo 48 nas 12 estratégias. */
@Composable
fun StrategyComparisonCard() {
    FeatureCard("48 in every strategy", Color(0xFFE0F7FA)) {
        DemoCalcStrategy.entries.forEach { strategy ->
            CompositionLocalProvider(LocalDemoCalcStrategy provides strategy) {
                ValueBar(strategy.labelEn, 48.demoSwDp)
            }
        }
    }
}

/** EN Real-world sizes, independent of the strategy. PT Tamanhos reais, independentes da estratégia. */
@Composable
fun PhysicalUnitsCard() {
    FeatureCard("Physical units", Color(0xFFFFF8E1)) {
        ValueBar("10.mm", 10.mm.dp)
        ValueBar("2.cm", 2.cm.dp)
        ValueBar("1.inch", 1.inch.dp)
        ValueBar("48 mm diameter → radius", 48f.radius(UnitType.MM).dp)
        Text("1 inch = ${format(convertInchToMm(1f))} mm", style = MaterialTheme.typography.bodySmall)
    }
}

/**
 * EN `ssp` follows the font size chosen in the system, `sem` ignores it and `csp` obeys the
 * strategy (here it follows up to 1.3×).
 * PT `ssp` segue o tamanho de fonte do sistema, `sem` ignora e `csp` obedece à estratégia (aqui
 * segue até 1,3×).
 */
@Composable
fun FontScaleCard() {
    val context = LocalContext.current
    FeatureCard("System font size", Color(0xFFFCE4EC)) {
        Text(
            "Font scale: ${format(LocalConfiguration.current.fontScale)}",
            modifier = Modifier.testTag("fontScale")
        )
        TextSample("16.ssp (follows)", "ssp", 16.ssp)
        TextSample("16.sem (ignores)", "sem", 16.sem)
        TextSample("16.csp (up to 1.3×)", "csp", 16.csp(ScalingStrategies.getOrThrow("sampleBrand")))
        OutlinedButton(onClick = { context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) }) {
            Text("Change it in the system settings")
        }
    }
}

/** EN Values recalculated when the window or the orientation changes. PT Valores recalculados na mudança. */
@Composable
fun WindowCard() {
    val configuration = LocalConfiguration.current
    val activity = LocalContext.current.findActivity()
    val landscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    FeatureCard("Rotate, fold or split the screen", Color(0xFFE8EAF6)) {
        Text(
            "${if (landscape) "Landscape" else "Portrait"} · ${configuration.screenWidthDp} × " +
                "${configuration.screenHeightDp} dp · sw ${configuration.smallestScreenWidthDp} dp · " +
                "split screen: ${if (activity?.isInMultiWindowMode == true) "yes" else "no"}",
            modifier = Modifier.testTag("window")
        )
        ValueBar("48.sdp", 48.sdp)
        ValueBar("48.sdpi (original size in split screen)", 48.sdpi)
        ValueBar("48.sdpPw (uses the width in portrait)", 48.sdpPw)
        ValueBar("48.sdpRotate(96) (96 in landscape)", 48.sdpRotate(96), tag = "rotate")
        Text("48.sdpPxiaPw = ${format(48.sdpPxiaPw)} px", style = MaterialTheme.typography.bodySmall)
        // EN Large screens may ignore this request; rotate the device there.
        // PT Telas grandes podem ignorar este pedido; nelas, gire o aparelho.
        OutlinedButton(
            onClick = {
                activity?.requestedOrientation =
                    if (landscape) ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                    else ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            }
        ) { Text(if (landscape) "Turn to portrait" else "Turn to landscape") }
    }
}

/** EN Same features for XML/View apps. PT Os mesmos recursos para apps XML/View. */
@Composable
fun ViewSystemCard() {
    val context = LocalContext.current
    FeatureCard("The same features in code", Color(0xFFF1F8E9)) {
        OutlinedButton(
            onClick = { context.startActivity(Intent(context, com.example.app.kotlin.ExampleActivity::class.java)) }
        ) { Text("Open the Kotlin screen") }
        OutlinedButton(
            onClick = { context.startActivity(Intent(context, com.example.app.java.ExampleActivity::class.java)) }
        ) { Text("Open the Java screen") }
    }
}

@Composable
private fun FeatureCard(title: String, color: Color, content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.demoSwDp),
            verticalArrangement = Arrangement.spacedBy(10.demoSwDp)
        ) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

/** EN Label, value and a bar with that exact width. PT Nome, valor e uma barra com essa largura. */
@Composable
private fun ValueBar(label: String, size: Dp, tag: String = label) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            Text(
                "${format(size.value)} dp",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("value:$tag")
            )
        }
        Box(
            Modifier
                .width(size)
                .height(8.dp)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp))
        )
    }
}

@Composable
private fun TextSample(label: String, tag: String, size: TextUnit) {
    val px = with(LocalDensity.current) { size.toPx() }
    Text("$label = ${format(px)} px", fontSize = size, modifier = Modifier.testTag("text:$tag"))
}

private fun format(value: Float): String = String.format(Locale.ROOT, "%.1f", value)
