package com.aistudio.chartmaster.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.chartmaster.data.ExampleType
import com.aistudio.chartmaster.data.VisualExampleSpec
import com.aistudio.chartmaster.ui.theme.BearishCoral
import com.aistudio.chartmaster.ui.theme.BearishCoralDark
import com.aistudio.chartmaster.ui.theme.BullishEmerald
import com.aistudio.chartmaster.ui.theme.BullishEmeraldDark
import com.aistudio.chartmaster.ui.theme.JetBrainsMono
import com.aistudio.chartmaster.ui.theme.SketchGridDark
import com.aistudio.chartmaster.ui.theme.SketchGridLight
import com.aistudio.chartmaster.ui.theme.SketchPaperDark
import com.aistudio.chartmaster.ui.theme.SketchPaperLight
import com.aistudio.chartmaster.ui.theme.SmartMoneyCyan
import com.aistudio.chartmaster.ui.theme.SmartMoneyCyanLight
import com.aistudio.chartmaster.ui.theme.StructureAmber
import com.aistudio.chartmaster.ui.theme.StructureAmberDark
import kotlin.math.abs

private data class Candle(
    val x: Float,
    val open: Float,
    val close: Float,
    val high: Float,
    val low: Float
)

private data class ExPalette(
    val paper: Color,
    val grid: Color,
    val ink: Color,
    val muted: Color,
    val bull: Color,
    val bear: Color,
    val cyan: Color,
    val amber: Color
)

private data class ExZone(val l: Float, val t: Float, val r: Float, val b: Float, val kind: String, val label: String)
private data class ExLine(val x1: Float, val y1: Float, val x2: Float, val y2: Float, val kind: String, val dashed: Boolean = false)
private data class ExCallout(val x: Float, val y: Float, val text: String, val kind: String)

private data class ExScene(
    val anchors: List<Pair<Float, Float>>,
    val candlesPerSeg: Int,
    val zones: List<ExZone>,
    val lines: List<ExLine>,
    val callouts: List<ExCallout>,
    val xStart: Float = 0.06f,
    val xEnd: Float = 0.94f,
    val wickBias: Float = 0.025f,
    val specialCandleIndex: Int? = null,
    val specialCandleStyle: String = ""
)

@Composable
fun PatternExampleCanvas(
    example: VisualExampleSpec,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 1.24f,
    showBadge: Boolean = true
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val palette = remember(isDark) {
        if (isDark) {
            ExPalette(
                paper = SketchPaperDark,
                grid = SketchGridDark,
                ink = Color(0xFFE2E8F0),
                muted = Color(0xFF94A3B8),
                bull = BullishEmerald,
                bear = BearishCoral,
                cyan = SmartMoneyCyanLight,
                amber = StructureAmber
            )
        } else {
            ExPalette(
                paper = SketchPaperLight,
                grid = SketchGridLight,
                ink = Color(0xFF1E293B),
                muted = Color(0xFF64748B),
                bull = BullishEmeraldDark,
                bear = BearishCoralDark,
                cyan = SmartMoneyCyan,
                amber = StructureAmberDark
            )
        }
    }
    val textMeasurer = rememberTextMeasurer()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio.coerceIn(0.9f, 1.65f))
            .clip(RoundedCornerShape(14.dp))
            .background(palette.paper)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .semantics {
                contentDescription = "${example.code} ${example.type.label}: ${example.title}. Educational reconstruction."
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            drawExGrid(palette.grid)
            when (example.type) {
                ExampleType.CONFIRM_FAIL -> drawConfirmFailSplit(example.renderKey, palette, textMeasurer)
                else -> {
                    val scene = buildScene(example.renderKey, example.type)
                    drawExScene(scene, palette, textMeasurer, example.renderKey.hashCode())
                }
            }
        }
        if (showBadge) {
            Surface(
                color = palette.paper.copy(alpha = 0.90f),
                shape = RoundedCornerShape(5.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
                    .border(0.75.dp, palette.muted.copy(alpha = 0.35f), RoundedCornerShape(5.dp))
            ) {
                Text(
                    text = "EDUCATIONAL RECONSTRUCTION",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                    color = palette.muted,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

private fun ExPalette.pick(kind: String): Color = when (kind) {
    "bull" -> bull
    "bear" -> bear
    "cyan" -> cyan
    "amber" -> amber
    "muted" -> muted
    else -> ink
}

private fun DrawScope.drawExGrid(color: Color) {
    for (i in 1 until 12) {
        val x = size.width * i / 12f
        drawLine(color.copy(alpha = 0.45f), Offset(x, 0f), Offset(x, size.height), 1f)
    }
    for (j in 1 until 8) {
        val y = size.height * j / 8f
        drawLine(color.copy(alpha = 0.45f), Offset(0f, y), Offset(size.width, y), 1f)
    }
}

private fun synthesizeCandles(anchors: List<Pair<Float, Float>>, stepsPerSeg: Int, seed: Int, wickAmp: Float): List<Candle> {
    if (anchors.size < 2) return emptyList()
    val result = mutableListOf<Candle>()
    var idx = 0
    for (s in 0 until anchors.lastIndex) {
        val (x0, y0) = anchors[s]
        val (x1, y1) = anchors[s + 1]
        val n = stepsPerSeg.coerceAtLeast(1)
        for (i in 0 until n) {
            val t0 = i.toFloat() / n
            val t1 = (i + 1).toFloat() / n
            val cx = x0 + (x1 - x0) * (t0 + t1) * 0.5f
            val baseOpen = y0 + (y1 - y0) * t0
            var baseClose = y0 + (y1 - y0) * t1
            // Deterministic subtle counter-step so candles look authentic, not straight stairs
            val jitter = (((idx * 37 + seed * 13) % 11) - 5) / 5f
            if (n >= 3 && i % 3 == 1) {
                baseClose = baseOpen - (baseClose - baseOpen) * 0.32f
            } else {
                baseClose += jitter * 0.008f
            }
            val hi = minOf(baseOpen, baseClose) - (0.35f + abs(jitter) * 0.7f) * wickAmp
            val lo = maxOf(baseOpen, baseClose) + (0.35f + abs(((idx * 19 + seed) % 7) - 3) / 3f * 0.7f) * wickAmp
            result.add(Candle(cx, baseOpen.coerceIn(0.08f, 0.90f), baseClose.coerceIn(0.08f, 0.90f), hi.coerceIn(0.05f, 0.92f), lo.coerceIn(0.06f, 0.94f)))
            idx++
        }
    }
    return result
}

private fun DrawScope.drawExScene(scene: ExScene, p: ExPalette, tm: TextMeasurer, seed: Int) {
    val dash = PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f)
    scene.zones.forEach { z ->
        val c = p.pick(z.kind)
        val topLeft = Offset(size.width * z.l, size.height * z.t)
        val rectSize = Size(size.width * (z.r - z.l), size.height * (z.b - z.t))
        drawRect(c.copy(alpha = 0.20f), topLeft, rectSize)
        drawRect(c.copy(alpha = 0.65f), topLeft, rectSize, style = Stroke(1.8f))
        if (z.label.isNotBlank()) {
            drawLabel(tm, z.label, z.l + 0.01f, (z.t - 0.055f).coerceAtLeast(0.01f), c, 8.5f)
        }
    }
    scene.lines.forEach { l ->
        drawLine(
            color = p.pick(l.kind),
            start = Offset(size.width * l.x1, size.height * l.y1),
            end = Offset(size.width * l.x2, size.height * l.y2),
            strokeWidth = 2.8f,
            pathEffect = if (l.dashed) dash else null,
            cap = StrokeCap.Round
        )
    }
    val candles = synthesizeCandles(scene.anchors, scene.candlesPerSeg, seed, scene.wickBias)
    val count = candles.size.coerceAtLeast(1)
    val candleWidth = ((scene.xEnd - scene.xStart) / count * 0.62f).coerceIn(0.013f, 0.036f)
    candles.forEachIndexed { idx, c ->
        val isSpecial = idx == scene.specialCandleIndex
        val drawC = if (isSpecial && scene.specialCandleStyle == "HAMMER") {
            c.copy(high = c.close - 0.01f, open = c.close + 0.025f, low = (c.close + 0.19f).coerceAtMost(0.89f))
        } else if (isSpecial && scene.specialCandleStyle == "DOJI") {
            c.copy(high = c.close - 0.008f, open = c.close + 0.005f, low = (c.close + 0.24f).coerceAtMost(0.89f))
        } else c
        val bull = drawC.close <= drawC.open
        val col = if (bull) p.bull else p.bear
        val cx = size.width * drawC.x
        drawLine(col, Offset(cx, size.height * drawC.high), Offset(cx, size.height * drawC.low), 2.2f, cap = StrokeCap.Round)
        val top = minOf(drawC.open, drawC.close) * size.height
        val h = (abs(drawC.open - drawC.close) * size.height).coerceAtLeast(3.5f)
        val w = size.width * candleWidth
        drawRect(col, Offset(cx - w / 2f, top), Size(w, h))
        if (isSpecial) {
            drawCircle(p.amber, radius = 22f, center = Offset(cx, (drawC.close + 0.07f) * size.height), style = Stroke(2.2f, pathEffect = dash))
        }
    }
    scene.callouts.forEach { tag ->
        drawLabel(tm, tag.text, tag.x, tag.y, p.pick(tag.kind), 8.8f)
    }
}

private fun DrawScope.drawConfirmFailSplit(key: String, p: ExPalette, tm: TextMeasurer) {
    val midX = size.width * 0.5f
    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
    val bullishBias = key in setOf("THREE_VALLEY", "HAMMER", "SYMMETRICAL_TRIANGLE", "DRAGONFLY_DOJI", "INV_HEAD_SHOULDERS", "FALLING_WEDGE_HAMMER", "BOS_POI_FVG")

    // Vertical divider
    drawLine(p.muted.copy(alpha = 0.45f), Offset(midX, size.height * 0.06f), Offset(midX, size.height * 0.90f), 1.6f, pathEffect = dash)

    // Left: CONFIRMED
    drawLabel(tm, "✓ CONFIRMED", 0.05f, 0.04f, p.bull, 9.5f)
    val levelY = if (bullishBias) 0.44f else 0.54f
    drawLine(p.cyan, Offset(size.width * 0.04f, size.height * levelY), Offset(size.width * 0.46f, size.height * levelY), 2.2f, pathEffect = dash)
    val confirmAnchors = if (bullishBias) {
        listOf(0.06f to 0.72f, 0.17f to 0.45f, 0.24f to 0.58f, 0.32f to 0.34f, 0.38f to 0.44f, 0.46f to 0.18f)
    } else {
        listOf(0.06f to 0.28f, 0.17f to 0.53f, 0.24f to 0.40f, 0.32f to 0.68f, 0.38f to 0.54f, 0.46f to 0.80f)
    }
    drawMiniCandles(confirmAnchors, p, 3, key.hashCode() + 3)
    drawLabel(tm, if (bullishBias) "BREAK + RETEST" else "LOSS + RETEST", 0.05f, 0.80f, p.bull, 8.2f)

    // Right: INVALIDATED / TRAP
    drawLabel(tm, "✕ INVALIDATED", 0.54f, 0.04f, p.bear, 9.5f)
    drawLine(p.amber, Offset(size.width * 0.54f, size.height * levelY), Offset(size.width * 0.96f, size.height * levelY), 2.2f, pathEffect = dash)
    val failAnchors = if (bullishBias) {
        listOf(0.56f to 0.72f, 0.66f to 0.44f, 0.73f to 0.36f, 0.80f to 0.58f, 0.88f to 0.76f, 0.94f to 0.82f)
    } else {
        listOf(0.56f to 0.28f, 0.66f to 0.54f, 0.73f to 0.63f, 0.80f to 0.40f, 0.88f to 0.22f, 0.94f to 0.17f)
    }
    drawMiniCandles(failAnchors, p, 3, key.hashCode() + 29)
    drawLabel(tm, if (bullishBias) "FAKEOUT • REJECT" else "RECLAIM • TRAP", 0.54f, 0.80f, p.bear, 8.2f)
}

private fun DrawScope.drawMiniCandles(anchors: List<Pair<Float, Float>>, p: ExPalette, steps: Int, seed: Int) {
    val candles = synthesizeCandles(anchors, steps, seed, 0.024f)
    val w = size.width * 0.017f
    candles.forEach { c ->
        val col = if (c.close <= c.open) p.bull else p.bear
        val cx = size.width * c.x
        drawLine(col, Offset(cx, size.height * c.high), Offset(cx, size.height * c.low), 2f, cap = StrokeCap.Round)
        val top = minOf(c.open, c.close) * size.height
        val h = (abs(c.open - c.close) * size.height).coerceAtLeast(3f)
        drawRect(col, Offset(cx - w / 2f, top), Size(w, h))
    }
}

private fun DrawScope.drawLabel(tm: TextMeasurer, text: String, x: Float, y: Float, color: Color, sp: Float) {
    val res = tm.measure(
        text,
        TextStyle(fontFamily = JetBrainsMono, fontWeight = FontWeight.SemiBold, fontSize = sp.sp, color = color)
    )
    val left = (size.width * x).coerceIn(0f, (size.width - res.size.width).coerceAtLeast(0f))
    val top = (size.height * y).coerceIn(0f, (size.height - res.size.height).coerceAtLeast(0f))
    drawText(res, topLeft = Offset(left, top))
}

private fun flipY(points: List<Pair<Float, Float>>) = points.map { it.first to (0.96f - it.second) }

private fun buildScene(key: String, type: ExampleType): ExScene {
    // Example B creates a legitimate distinct variation (mirrored for dual-directional patterns or structural variant)
    // Example C embeds the formation inside realistic extended surrounding price action
    val isDual = key in setOf(
        "LH_SUPPLY_RETEST", "DOUBLE_TOP_DIV", "ABCD", "SYMMETRICAL_TRIANGLE",
        "FIB_OB", "SR_FLIP", "RESISTANCE_CHANNEL", "RISING_WEDGE_CHANNEL",
        "LIQUIDITY_SWEEP_OB", "RB_IFVG_OB", "BOS_POI_FVG", "NY_LIQUIDITY_GRAB"
    )

    val base = when (key) {
        "HS_DISTRIBUTION" -> ExScene(
            anchors = listOf(0.08f to 0.78f, 0.22f to 0.38f, 0.32f to 0.56f, 0.44f to 0.18f, 0.56f to 0.56f, 0.68f to 0.42f, 0.78f to 0.57f, 0.90f to 0.84f),
            candlesPerSeg = 3,
            zones = listOf(ExZone(0.64f, 0.55f, 0.80f, 0.63f, "amber", "DIST")),
            lines = listOf(ExLine(0.14f, 0.56f, 0.90f, 0.56f, "cyan", true)),
            callouts = listOf(ExCallout(0.18f, 0.29f, "LS", "muted"), ExCallout(0.39f, 0.08f, "HEAD", "bear"), ExCallout(0.64f, 0.32f, "RS", "muted"), ExCallout(0.14f, 0.60f, "NECKLINE", "cyan"))
        )
        "THREE_BEARISH_WEDGES" -> ExScene(
            anchors = listOf(0.08f to 0.14f, 0.20f to 0.42f, 0.28f to 0.30f, 0.35f to 0.36f, 0.44f to 0.24f, 0.55f to 0.58f, 0.65f to 0.44f, 0.76f to 0.48f, 0.90f to 0.84f),
            candlesPerSeg = 3,
            zones = listOf(ExZone(0.46f, 0.40f, 0.88f, 0.47f, "bear", "SUPPLY")),
            lines = listOf(ExLine(0.18f, 0.34f, 0.46f, 0.21f, "bear"), ExLine(0.20f, 0.43f, 0.46f, 0.33f, "bear")),
            callouts = listOf(ExCallout(0.24f, 0.15f, "WEDGE", "bear"), ExCallout(0.58f, 0.63f, "LH", "amber"), ExCallout(0.79f, 0.79f, "LL", "bear"))
        )
        "LH_SUPPLY_RETEST" -> ExScene(
            anchors = listOf(0.08f to 0.18f, 0.24f to 0.42f, 0.38f to 0.31f, 0.52f to 0.62f, 0.68f to 0.38f, 0.90f to 0.84f),
            candlesPerSeg = 4,
            zones = listOf(ExZone(0.26f, 0.28f, 0.82f, 0.39f, "bear", "SUPPLY")),
            lines = listOf(ExLine(0.10f, 0.16f, 0.88f, 0.52f, "cyan", true)),
            callouts = listOf(ExCallout(0.62f, 0.20f, "LOWER HIGH", "bear"), ExCallout(0.74f, 0.76f, "EXPANSION", "bear"))
        )
        "DOUBLE_TOP_DIV" -> ExScene(
            anchors = listOf(0.08f to 0.68f, 0.26f to 0.24f, 0.42f to 0.50f, 0.58f to 0.20f, 0.72f to 0.50f, 0.90f to 0.82f),
            candlesPerSeg = 4,
            zones = listOf(ExZone(0.18f, 0.17f, 0.70f, 0.26f, "bear", "TOP ZONE")),
            lines = listOf(ExLine(0.10f, 0.50f, 0.90f, 0.50f, "cyan", true), ExLine(0.26f, 0.22f, 0.58f, 0.18f, "amber")),
            callouts = listOf(ExCallout(0.20f, 0.10f, "TOP 1", "ink"), ExCallout(0.52f, 0.08f, "TOP 2 (DIV)", "bear"), ExCallout(0.12f, 0.53f, "NECKLINE", "cyan"))
        )
        "ABCD" -> ExScene(
            anchors = listOf(0.10f to 0.78f, 0.34f to 0.28f, 0.56f to 0.56f, 0.80f to 0.18f, 0.91f to 0.42f),
            candlesPerSeg = 4,
            zones = listOf(ExZone(0.70f, 0.14f, 0.90f, 0.23f, "bear", "PRZ")),
            lines = listOf(ExLine(0.10f, 0.78f, 0.34f, 0.28f, "cyan"), ExLine(0.56f, 0.56f, 0.80f, 0.18f, "cyan"), ExLine(0.34f, 0.28f, 0.80f, 0.18f, "amber", true)),
            callouts = listOf(ExCallout(0.08f, 0.82f, "A", "ink"), ExCallout(0.32f, 0.18f, "B", "ink"), ExCallout(0.54f, 0.62f, "C", "amber"), ExCallout(0.76f, 0.06f, "D (AB=CD)", "bear"))
        )
        "THREE_VALLEY" -> ExScene(
            anchors = listOf(0.08f to 0.28f, 0.22f to 0.66f, 0.34f to 0.50f, 0.48f to 0.77f, 0.60f to 0.50f, 0.72f to 0.65f, 0.90f to 0.20f),
            candlesPerSeg = 3,
            zones = listOf(ExZone(0.12f, 0.63f, 0.86f, 0.72f, "bull", "SUPPORT RIVER")),
            lines = listOf(ExLine(0.28f, 0.50f, 0.88f, 0.50f, "cyan", true)),
            callouts = listOf(ExCallout(0.18f, 0.76f, "V1", "muted"), ExCallout(0.42f, 0.81f, "V2 SWEEP", "amber"), ExCallout(0.67f, 0.75f, "V3 (HL)", "bull"))
        )
        "HAMMER" -> ExScene(
            anchors = listOf(0.10f to 0.22f, 0.26f to 0.44f, 0.44f to 0.56f, 0.62f to 0.42f, 0.88f to 0.18f),
            candlesPerSeg = 3,
            zones = listOf(ExZone(0.10f, 0.71f, 0.88f, 0.79f, "bull", "SUPPORT")),
            lines = listOf(ExLine(0.10f, 0.16f, 0.78f, 0.56f, "cyan", true)),
            callouts = listOf(ExCallout(0.37f, 0.81f, "HAMMER WICK", "amber"), ExCallout(0.68f, 0.14f, "TL BREAK", "bull")),
            specialCandleIndex = 5,
            specialCandleStyle = "HAMMER"
        )
        "SYMMETRICAL_TRIANGLE" -> ExScene(
            anchors = listOf(0.08f to 0.72f, 0.26f to 0.22f, 0.38f to 0.64f, 0.49f to 0.34f, 0.59f to 0.56f, 0.68f to 0.43f, 0.90f to 0.18f),
            candlesPerSeg = 3,
            zones = listOf(ExZone(0.08f, 0.68f, 0.46f, 0.76f, "bull", "DEMAND")),
            lines = listOf(ExLine(0.24f, 0.22f, 0.76f, 0.47f, "bear"), ExLine(0.24f, 0.70f, 0.76f, 0.49f, "bull")),
            callouts = listOf(ExCallout(0.34f, 0.14f, "LOWER HIGHS", "bear"), ExCallout(0.70f, 0.18f, "BREAKOUT", "bull"))
        )
        "FIB_OB" -> ExScene(
            anchors = listOf(0.08f to 0.22f, 0.32f to 0.78f, 0.54f to 0.40f, 0.66f to 0.35f, 0.90f to 0.82f),
            candlesPerSeg = 4,
            zones = listOf(ExZone(0.22f, 0.30f, 0.88f, 0.41f, "cyan", "ORDER BLOCK")),
            lines = listOf(ExLine(0.16f, 0.22f, 0.90f, 0.22f, "muted", true), ExLine(0.16f, 0.50f, 0.90f, 0.50f, "amber", true), ExLine(0.16f, 0.78f, 0.90f, 0.78f, "muted", true)),
            callouts = listOf(ExCallout(0.76f, 0.44f, "0.50 EQ", "amber"), ExCallout(0.72f, 0.12f, "PREMIUM", "bear"))
        )
        "DOWNTREND_CONFLUENCE" -> ExScene(
            anchors = listOf(0.08f to 0.18f, 0.26f to 0.48f, 0.42f to 0.32f, 0.58f to 0.68f, 0.70f to 0.49f, 0.90f to 0.86f),
            candlesPerSeg = 4,
            zones = listOf(ExZone(0.20f, 0.44f, 0.84f, 0.52f, "amber", "BROKEN S/R")),
            lines = listOf(ExLine(0.08f, 0.16f, 0.88f, 0.60f, "bear")),
            callouts = listOf(ExCallout(0.56f, 0.32f, "CONFLUENCE", "amber"), ExCallout(0.78f, 0.78f, "DROP", "bear"))
        )
        "SR_FLIP" -> ExScene(
            anchors = listOf(0.08f to 0.26f, 0.22f to 0.50f, 0.34f to 0.36f, 0.52f to 0.72f, 0.68f to 0.50f, 0.90f to 0.84f),
            candlesPerSeg = 4,
            zones = listOf(ExZone(0.14f, 0.47f, 0.88f, 0.54f, "cyan", "S → R FLIP")),
            lines = listOf(ExLine(0.08f, 0.50f, 0.92f, 0.50f, "cyan", true)),
            callouts = listOf(ExCallout(0.18f, 0.57f, "SUPPORT", "bull"), ExCallout(0.62f, 0.39f, "RETEST (R)", "bear"))
        )
        "RESISTANCE_CHANNEL" -> ExScene(
            anchors = listOf(0.08f to 0.70f, 0.26f to 0.48f, 0.36f to 0.58f, 0.54f to 0.28f, 0.70f to 0.56f, 0.90f to 0.82f),
            candlesPerSeg = 4,
            zones = listOf(ExZone(0.10f, 0.20f, 0.90f, 0.30f, "bear", "RESISTANCE")),
            lines = listOf(ExLine(0.14f, 0.56f, 0.58f, 0.24f, "cyan"), ExLine(0.24f, 0.74f, 0.68f, 0.42f, "cyan")),
            callouts = listOf(ExCallout(0.56f, 0.12f, "REJECT", "bear"), ExCallout(0.68f, 0.74f, "CH BREAK", "cyan"))
        )
        "RISING_WEDGE_CHANNEL" -> ExScene(
            anchors = listOf(0.08f to 0.76f, 0.24f to 0.50f, 0.36f to 0.62f, 0.52f to 0.34f, 0.66f to 0.44f, 0.76f to 0.38f, 0.90f to 0.80f),
            candlesPerSeg = 3,
            zones = listOf(ExZone(0.58f, 0.36f, 0.86f, 0.44f, "amber", "RETEST ZONE")),
            lines = listOf(ExLine(0.12f, 0.60f, 0.66f, 0.24f, "bear"), ExLine(0.20f, 0.76f, 0.72f, 0.40f, "bear")),
            callouts = listOf(ExCallout(0.18f, 0.28f, "CHANNEL", "muted"), ExCallout(0.75f, 0.74f, "DROP", "bear"))
        )
        "LIQUIDITY_SWEEP_OB" -> ExScene(
            anchors = listOf(0.08f to 0.58f, 0.24f to 0.30f, 0.38f to 0.52f, 0.50f to 0.16f, 0.64f to 0.62f, 0.74f to 0.45f, 0.90f to 0.84f),
            candlesPerSeg = 3,
            zones = listOf(ExZone(0.32f, 0.40f, 0.88f, 0.49f, "cyan", "-BPR / OB")),
            lines = listOf(ExLine(0.12f, 0.30f, 0.74f, 0.30f, "amber", true)),
            callouts = listOf(ExCallout(0.42f, 0.06f, "BSL SWEEP", "amber"), ExCallout(0.72f, 0.78f, "DISP.", "bear"))
        )
        "DRAGONFLY_DOJI" -> ExScene(
            anchors = listOf(0.10f to 0.22f, 0.28f to 0.44f, 0.48f to 0.46f, 0.68f to 0.32f, 0.90f to 0.18f),
            candlesPerSeg = 3,
            zones = listOf(ExZone(0.12f, 0.68f, 0.88f, 0.76f, "bull", "DEMAND BASE")),
            lines = listOf(ExLine(0.24f, 0.45f, 0.76f, 0.45f, "muted", true)),
            callouts = listOf(ExCallout(0.34f, 0.14f, "OPEN=CLOSE=HIGH", "ink"), ExCallout(0.56f, 0.58f, "WICK", "bull")),
            specialCandleIndex = 6,
            specialCandleStyle = "DOJI"
        )
        "RB_IFVG_OB" -> ExScene(
            anchors = listOf(0.08f to 0.68f, 0.24f to 0.38f, 0.36f to 0.56f, 0.48f to 0.18f, 0.62f to 0.64f, 0.74f to 0.44f, 0.90f to 0.86f),
            candlesPerSeg = 3,
            zones = listOf(ExZone(0.22f, 0.18f, 0.84f, 0.26f, "bear", "-RB"), ExZone(0.48f, 0.40f, 0.88f, 0.49f, "cyan", "-IFVG / -OB")),
            lines = listOf(ExLine(0.10f, 0.56f, 0.78f, 0.56f, "amber", true)),
            callouts = listOf(ExCallout(0.12f, 0.48f, "MSS", "amber"), ExCallout(0.74f, 0.78f, "BREAK", "bear"))
        )
        "RISING_WEDGE" -> ExScene(
            anchors = listOf(0.08f to 0.78f, 0.24f to 0.56f, 0.34f to 0.68f, 0.48f to 0.38f, 0.56f to 0.48f, 0.68f to 0.24f, 0.90f to 0.82f),
            candlesPerSeg = 3,
            zones = listOf(ExZone(0.58f, 0.18f, 0.76f, 0.28f, "amber", "EXHAUST")),
            lines = listOf(ExLine(0.18f, 0.60f, 0.72f, 0.20f, "bear"), ExLine(0.26f, 0.76f, 0.74f, 0.32f, "bear")),
            callouts = listOf(ExCallout(0.18f, 0.34f, "CONVERGING", "bear"), ExCallout(0.74f, 0.74f, "DROP", "bear"))
        )
        "INV_HEAD_SHOULDERS" -> ExScene(
            anchors = listOf(0.08f to 0.24f, 0.22f to 0.64f, 0.34f to 0.44f, 0.46f to 0.82f, 0.58f to 0.44f, 0.70f to 0.60f, 0.90f to 0.18f),
            candlesPerSeg = 3,
            zones = listOf(ExZone(0.38f, 0.76f, 0.56f, 0.85f, "bull", "HEAD")),
            lines = listOf(ExLine(0.14f, 0.44f, 0.90f, 0.44f, "cyan", true)),
            callouts = listOf(ExCallout(0.18f, 0.69f, "LS", "muted"), ExCallout(0.66f, 0.66f, "RS (HL)", "bull"), ExCallout(0.14f, 0.35f, "NECKLINE", "cyan"))
        )
        "FALLING_WEDGE_HAMMER" -> ExScene(
            anchors = listOf(0.08f to 0.20f, 0.24f to 0.48f, 0.38f to 0.36f, 0.52f to 0.60f, 0.64f to 0.48f, 0.74f to 0.58f, 0.90f to 0.18f),
            candlesPerSeg = 3,
            zones = listOf(ExZone(0.56f, 0.68f, 0.82f, 0.76f, "bull", "SUPPORT")),
            lines = listOf(ExLine(0.18f, 0.24f, 0.72f, 0.52f, "bull"), ExLine(0.18f, 0.52f, 0.74f, 0.70f, "bull")),
            callouts = listOf(ExCallout(0.24f, 0.15f, "FALLING WEDGE", "bull"), ExCallout(0.66f, 0.80f, "HAMMER", "amber")),
            specialCandleIndex = 13,
            specialCandleStyle = "HAMMER"
        )
        "BOS_POI_FVG" -> ExScene(
            anchors = listOf(0.08f to 0.80f, 0.26f to 0.48f, 0.38f to 0.68f, 0.54f to 0.24f, 0.70f to 0.60f, 0.90f to 0.16f),
            candlesPerSeg = 4,
            zones = listOf(ExZone(0.20f, 0.64f, 0.86f, 0.76f, "cyan", "POI"), ExZone(0.46f, 0.48f, 0.78f, 0.57f, "amber", "FVG")),
            lines = listOf(ExLine(0.10f, 0.48f, 0.64f, 0.48f, "bull", true)),
            callouts = listOf(ExCallout(0.32f, 0.38f, "BOS", "bull"), ExCallout(0.68f, 0.12f, "TARGET", "bull"))
        )
        else -> ExScene( // NY_LIQUIDITY_GRAB
            anchors = listOf(0.08f to 0.58f, 0.24f to 0.32f, 0.36f to 0.48f, 0.48f to 0.16f, 0.64f to 0.62f, 0.76f to 0.46f, 0.90f to 0.82f),
            candlesPerSeg = 3,
            zones = listOf(ExZone(0.14f, 0.26f, 0.62f, 0.34f, "amber", "EQH / BSL"), ExZone(0.52f, 0.42f, 0.86f, 0.50f, "cyan", "IFVG / -OB")),
            lines = listOf(ExLine(0.08f, 0.32f, 0.68f, 0.32f, "amber", true)),
            callouts = listOf(ExCallout(0.42f, 0.06f, "NY SWEEP", "bear"), ExCallout(0.72f, 0.76f, "4HR SYNC", "bear"))
        )
    }

    return when (type) {
        ExampleType.BASIC -> base
        ExampleType.VARIATION -> {
            if (isDual) {
                // Legitimate opposite orientation with distinct zone/callout styling
                base.copy(
                    anchors = flipY(base.anchors),
                    zones = base.zones.map { z ->
                        val newKind = when (z.kind) {
                            "bear" -> "bull"
                            "bull" -> "bear"
                            else -> z.kind
                        }
                        z.copy(t = 0.96f - z.b, b = 0.96f - z.t, kind = newKind, label = z.label.replace("-", "+").replace("SUPPLY", "DEMAND").replace("RESISTANCE", "SUPPORT").replace("PREMIUM", "DISCOUNT"))
                    },
                    lines = base.lines.map { l ->
                        val newKind = when (l.kind) {
                            "bear" -> "bull"
                            "bull" -> "bear"
                            else -> l.kind
                        }
                        l.copy(y1 = 0.96f - l.y1, y2 = 0.96f - l.y2, kind = newKind)
                    },
                    callouts = base.callouts.map { c ->
                        val newKind = when (c.kind) {
                            "bear" -> "bull"
                            "bull" -> "bear"
                            else -> c.kind
                        }
                        c.copy(
                            y = (0.90f - c.y).coerceIn(0.06f, 0.84f),
                            kind = newKind,
                            text = c.text.replace("TOP", "BTM").replace("BSL", "SSL").replace("DROP", "RALLY").replace("LOWER", "HIGHER").replace("EQH", "EQL").replace("-", "+")
                        )
                    }
                )
            } else {
                // Genuine structural variation for single-direction patterns (steeper slope / tilted neckline / deeper sweep)
                base.copy(
                    anchors = base.anchors.mapIndexed { idx, pt ->
                        val tilt = (idx - base.anchors.size / 2) * 0.018f
                        pt.first to (pt.second + tilt).coerceIn(0.14f, 0.84f)
                    },
                    candlesPerSeg = base.candlesPerSeg + 1,
                    lines = base.lines.mapIndexed { i, l ->
                        if (i == 0) l.copy(y1 = (l.y1 - 0.06f).coerceAtLeast(0.12f), y2 = (l.y2 + 0.06f).coerceAtMost(0.84f))
                        else l
                    },
                    callouts = listOf(ExCallout(0.06f, 0.04f, "VARIATION STRUCTURE", "amber")) + base.callouts
                )
            }
        }
        ExampleType.CONTEXT -> {
            // Embed the pattern inside surrounding extended multi-swing price action
            val leadIn = listOf(0.05f to 0.56f, 0.12f to 0.44f, 0.19f to 0.58f)
            val shiftedMain = base.anchors.map { (x, y) ->
                (0.24f + x * 0.62f) to (0.10f + y * 0.78f).coerceIn(0.12f, 0.86f)
            }
            val leadOut = listOf(0.90f to (shiftedMain.last().second - 0.06f).coerceIn(0.12f, 0.84f), 0.96f to (shiftedMain.last().second + 0.04f).coerceIn(0.14f, 0.86f))
            base.copy(
                anchors = leadIn + shiftedMain + leadOut,
                candlesPerSeg = 2,
                zones = listOf(
                    ExZone(0.05f, 0.38f, 0.22f, 0.48f, "muted", "PRIOR RANGE")
                ) + base.zones.map { z ->
                    z.copy(
                        l = 0.24f + z.l * 0.62f,
                        r = 0.24f + z.r * 0.62f,
                        t = (0.10f + z.t * 0.78f).coerceIn(0.08f, 0.88f),
                        b = (0.10f + z.b * 0.78f).coerceIn(0.12f, 0.90f)
                    )
                },
                lines = base.lines.map { l ->
                    l.copy(
                        x1 = 0.24f + l.x1 * 0.62f,
                        x2 = 0.24f + l.x2 * 0.62f,
                        y1 = (0.10f + l.y1 * 0.78f).coerceIn(0.08f, 0.88f),
                        y2 = (0.10f + l.y2 * 0.78f).coerceIn(0.08f, 0.88f)
                    )
                },
                callouts = listOf(ExCallout(0.05f, 0.04f, "SURROUNDING MARKET CONTEXT", "cyan")) +
                    base.callouts.take(2).map { c ->
                        c.copy(x = (0.24f + c.x * 0.62f).coerceIn(0.06f, 0.82f), y = (0.10f + c.y * 0.78f).coerceIn(0.10f, 0.82f))
                    },
                specialCandleIndex = base.specialCandleIndex?.let { it + 4 }
            )
        }
        ExampleType.CONFIRM_FAIL -> base
    }
}
