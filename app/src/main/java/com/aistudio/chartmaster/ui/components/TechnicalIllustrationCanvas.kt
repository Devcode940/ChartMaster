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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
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

private data class SketchPalette(
    val paper: Color,
    val grid: Color,
    val ink: Color,
    val mutedInk: Color,
    val bull: Color,
    val bear: Color,
    val cyan: Color,
    val amber: Color
)

/**
 * Clean hand-drawn-style blueprint technical illustration for each textbook lesson.
 * Adapts to Dark and Light themes and never invents numeric price levels.
 */
@Composable
fun TechnicalIllustrationPlate(
    illustrationType: String,
    title: String,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 1.18f
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val palette = remember(isDark) {
        if (isDark) {
            SketchPalette(
                paper = SketchPaperDark,
                grid = SketchGridDark,
                ink = Color(0xFFE2E8F0),
                mutedInk = Color(0xFF94A3B8),
                bull = BullishEmerald,
                bear = BearishCoral,
                cyan = SmartMoneyCyanLight,
                amber = StructureAmber
            )
        } else {
            SketchPalette(
                paper = SketchPaperLight,
                grid = SketchGridLight,
                ink = Color(0xFF1E293B),
                mutedInk = Color(0xFF64748B),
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
            .aspectRatio(aspectRatio.coerceIn(0.85f, 1.6f))
            .clip(RoundedCornerShape(14.dp))
            .background(palette.paper)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
            .semantics {
                contentDescription = "Technical diagram illustration for $title"
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            drawBlueprintGrid(palette.grid)
            when (illustrationType) {
                "HS_DISTRIBUTION" -> drawHsDistribution(palette, textMeasurer)
                "THREE_BEARISH_WEDGES" -> drawThreeBearishWedges(palette, textMeasurer)
                "LH_SUPPLY_RETEST" -> drawLhSupplyRetest(palette, textMeasurer)
                "DOUBLE_TOP_DIV" -> drawDoubleTopDiv(palette, textMeasurer)
                "ABCD" -> drawAbcdPattern(palette, textMeasurer)
                "THREE_VALLEY" -> drawThreeValley(palette, textMeasurer)
                "HAMMER" -> drawHammer(palette, textMeasurer)
                "SYMMETRICAL_TRIANGLE" -> drawSymmetricalTriangle(palette, textMeasurer)
                "FIB_OB" -> drawFibOb(palette, textMeasurer)
                "DOWNTREND_CONFLUENCE" -> drawDowntrendConfluence(palette, textMeasurer)
                "SR_FLIP" -> drawSrFlip(palette, textMeasurer)
                "RESISTANCE_CHANNEL" -> drawResistanceChannel(palette, textMeasurer)
                "RISING_WEDGE_CHANNEL" -> drawRisingWedgeChannel(palette, textMeasurer)
                "LIQUIDITY_SWEEP_OB" -> drawLiquiditySweepOb(palette, textMeasurer)
                "DRAGONFLY_DOJI" -> drawDragonflyDoji(palette, textMeasurer)
                "RB_IFVG_OB" -> drawRbIfvgOb(palette, textMeasurer)
                "RISING_WEDGE" -> drawRisingWedge(palette, textMeasurer)
                "INV_HEAD_SHOULDERS" -> drawInvHeadShoulders(palette, textMeasurer)
                "FALLING_WEDGE_HAMMER" -> drawFallingWedgeHammer(palette, textMeasurer)
                "BOS_POI_FVG" -> drawBosPoiFvg(palette, textMeasurer)
                "NY_LIQUIDITY_GRAB" -> drawNyLiquidityGrab(palette, textMeasurer)
                else -> drawSrFlip(palette, textMeasurer)
            }
        }
        Text(
            text = "TECHNICAL SCHEMATIC",
            style = MaterialTheme.typography.labelSmall,
            color = palette.mutedInk.copy(alpha = 0.78f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun ZoomableIllustrationPlate(
    illustrationType: String,
    title: String,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 1.18f,
    onOpenFullscreen: (() -> Unit)? = null
) {
    ZoomPanContainer(
        resetKey = illustrationType,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio.coerceIn(0.85f, 1.6f))
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
        maxScale = 4.5f,
        labelHint = "Schematic • Pinch or +/- to zoom",
        onOpenFullscreen = onOpenFullscreen
    ) {
        TechnicalIllustrationPlate(
            illustrationType = illustrationType,
            title = title,
            aspectRatio = aspectRatio,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun FullscreenIllustrationDialog(
    illustrationType: String,
    title: String,
    imageId: String,
    onDismiss: () -> Unit
) {
    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        androidx.activity.compose.BackHandler(onBack = onDismiss)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF070A0F))
        ) {
            ZoomPanContainer(
                resetKey = "${illustrationType}_fs",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 64.dp, bottom = 16.dp, start = 12.dp, end = 12.dp),
                maxScale = 5f,
                labelHint = "Pinch, double-tap, or +/- to inspect annotations"
            ) {
                TechnicalIllustrationPlate(
                    illustrationType = illustrationType,
                    title = title,
                    aspectRatio = 1.1f,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color(0xCC070A0F))
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$imageId • TECHNICAL SCHEMATIC",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF34D399)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
                androidx.compose.material3.IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close fullscreen schematic viewer",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

private fun DrawScope.pt(x: Float, y: Float) = Offset(size.width * x, size.height * y)

private val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)

private fun DrawScope.drawBlueprintGrid(gridColor: Color) {
    val cols = 10
    val rows = 8
    for (i in 1 until cols) {
        val x = size.width * i / cols
        drawLine(gridColor.copy(alpha = 0.55f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
    }
    for (j in 1 until rows) {
        val y = size.height * j / rows
        drawLine(gridColor.copy(alpha = 0.55f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
    }
}

private fun DrawScope.drawPoly(points: List<Pair<Float, Float>>, color: Color, strokeWidth: Float = 5.5f) {
    if (points.size < 2) return
    val path = Path().apply {
        moveTo(size.width * points[0].first, size.height * points[0].second)
        for (i in 1 until points.size) {
            lineTo(size.width * points[i].first, size.height * points[i].second)
        }
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawZone(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    fill: Color,
    border: Color
) {
    val x = size.width * left
    val y = size.height * top
    val w = size.width * (right - left)
    val h = size.height * (bottom - top)
    drawRect(fill.copy(alpha = 0.22f), Offset(x, y), Size(w, h))
    drawRect(border.copy(alpha = 0.72f), Offset(x, y), Size(w, h), style = Stroke(2f))
}

private fun DrawScope.drawDashLine(x1: Float, y1: Float, x2: Float, y2: Float, color: Color, stroke: Float = 3f) {
    drawLine(
        color = color,
        start = pt(x1, y1),
        end = pt(x2, y2),
        strokeWidth = stroke,
        pathEffect = dashEffect,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawArrow(x1: Float, y1: Float, x2: Float, y2: Float, color: Color, stroke: Float = 4f) {
    val start = pt(x1, y1)
    val end = pt(x2, y2)
    drawLine(color, start, end, strokeWidth = stroke, cap = StrokeCap.Round)
    val angle = kotlin.math.atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
    val len = 14f
    val a1 = Offset(
        end.x - (len * kotlin.math.cos(angle - 0.5)).toFloat(),
        end.y - (len * kotlin.math.sin(angle - 0.5)).toFloat()
    )
    val a2 = Offset(
        end.x - (len * kotlin.math.cos(angle + 0.5)).toFloat(),
        end.y - (len * kotlin.math.sin(angle + 0.5)).toFloat()
    )
    drawLine(color, end, a1, strokeWidth = stroke, cap = StrokeCap.Round)
    drawLine(color, end, a2, strokeWidth = stroke, cap = StrokeCap.Round)
}

private fun DrawScope.drawCandle(
    x: Float,
    high: Float,
    low: Float,
    open: Float,
    close: Float,
    bullColor: Color,
    bearColor: Color,
    widthFraction: Float = 0.048f
) {
    val isBull = close < open // smaller Y is higher on canvas
    val color = if (isBull) bullColor else bearColor
    val cx = size.width * x
    drawLine(color, Offset(cx, size.height * high), Offset(cx, size.height * low), strokeWidth = 3.5f, cap = StrokeCap.Round)
    val top = minOf(open, close) * size.height
    val h = (kotlin.math.abs(open - close) * size.height).coerceAtLeast(4f)
    val w = size.width * widthFraction
    drawRect(color, Offset(cx - w / 2f, top), Size(w, h))
}

private fun DrawScope.drawTag(
    measurer: TextMeasurer,
    text: String,
    x: Float,
    y: Float,
    color: Color,
    sizeSp: Float = 9.5f
) {
    val style = TextStyle(
        fontFamily = JetBrainsMono,
        fontWeight = FontWeight.SemiBold,
        fontSize = sizeSp.sp,
        color = color
    )
    val result = measurer.measure(text, style)
    val left = (size.width * x).coerceIn(0f, (size.width - result.size.width).coerceAtLeast(0f))
    val top = (size.height * y).coerceIn(0f, (size.height - result.size.height).coerceAtLeast(0f))
    drawText(result, topLeft = Offset(left, top))
}

private fun DrawScope.drawDot(x: Float, y: Float, color: Color, radius: Float = 6.5f) {
    drawCircle(color, radius = radius, center = pt(x, y))
}

private fun DrawScope.drawHsDistribution(p: SketchPalette, tm: TextMeasurer) {
    drawDashLine(0.14f, 0.56f, 0.90f, 0.56f, p.cyan)
    drawZone(0.57f, 0.56f, 0.80f, 0.67f, p.bull, p.bull)
    drawPoly(
        listOf(
            0.06f to 0.84f, 0.19f to 0.40f, 0.28f to 0.56f,
            0.39f to 0.19f, 0.50f to 0.56f, 0.59f to 0.42f,
            0.63f to 0.64f, 0.68f to 0.57f, 0.72f to 0.65f, 0.77f to 0.58f,
            0.80f to 0.67f, 0.90f to 0.88f
        ),
        p.ink
    )
    drawArrow(0.82f, 0.70f, 0.91f, 0.86f, p.bear)
    drawTag(tm, "LS", 0.16f, 0.31f, p.mutedInk)
    drawTag(tm, "HEAD", 0.34f, 0.10f, p.bear)
    drawTag(tm, "RS", 0.56f, 0.33f, p.mutedInk)
    drawTag(tm, "NECKLINE", 0.13f, 0.59f, p.cyan)
    drawTag(tm, "DISTRIBUTION", 0.56f, 0.48f, p.bull)
    drawTag(tm, "BREAKDOWN", 0.66f, 0.74f, p.bear)
}

private fun DrawScope.drawThreeBearishWedges(p: SketchPalette, tm: TextMeasurer) {
    drawZone(0.28f, 0.38f, 0.92f, 0.46f, p.bull, p.bull)
    // Wedge 1
    drawLine(p.bear, pt(0.10f, 0.28f), pt(0.28f, 0.18f), 3f)
    drawLine(p.bear, pt(0.15f, 0.34f), pt(0.28f, 0.26f), 3f)
    // Wedge 2
    drawLine(p.bear, pt(0.41f, 0.59f), pt(0.55f, 0.48f), 3f)
    drawLine(p.bear, pt(0.44f, 0.64f), pt(0.56f, 0.54f), 3f)
    // Wedge 3
    drawLine(p.bear, pt(0.67f, 0.76f), pt(0.80f, 0.66f), 3f)
    drawLine(p.bear, pt(0.70f, 0.81f), pt(0.81f, 0.72f), 3f)
    drawPoly(
        listOf(
            0.05f to 0.12f, 0.15f to 0.33f, 0.21f to 0.23f, 0.26f to 0.26f,
            0.35f to 0.45f, 0.43f to 0.63f, 0.50f to 0.52f, 0.56f to 0.55f,
            0.66f to 0.79f, 0.74f to 0.70f, 0.81f to 0.72f, 0.92f to 0.90f
        ),
        p.ink
    )
    drawArrow(0.28f, 0.30f, 0.33f, 0.42f, p.bear, 3.5f)
    drawArrow(0.56f, 0.57f, 0.62f, 0.72f, p.bear, 3.5f)
    drawArrow(0.82f, 0.74f, 0.90f, 0.88f, p.bear, 3.5f)
    drawTag(tm, "WEDGE 1", 0.08f, 0.11f, p.bear)
    drawTag(tm, "SUPPLY", 0.72f, 0.30f, p.bull)
    drawTag(tm, "WEDGE 2 (LH)", 0.38f, 0.47f, p.mutedInk)
    drawTag(tm, "WEDGE 3 (LH)", 0.63f, 0.60f, p.mutedInk)
}

private fun DrawScope.drawLhSupplyRetest(p: SketchPalette, tm: TextMeasurer) {
    drawZone(0.10f, 0.30f, 0.86f, 0.40f, p.bear, p.bear)
    drawLine(p.cyan, pt(0.14f, 0.14f), pt(0.86f, 0.58f), 3f, pathEffect = dashEffect)
    drawPoly(
        listOf(
            0.08f to 0.16f, 0.22f to 0.36f, 0.34f to 0.28f,
            0.46f to 0.54f, 0.60f to 0.36f, 0.72f to 0.68f,
            0.80f to 0.56f, 0.92f to 0.86f
        ),
        p.ink
    )
    drawDot(0.60f, 0.36f, p.bear, 8f)
    drawArrow(0.64f, 0.44f, 0.74f, 0.66f, p.bear)
    drawTag(tm, "SUPPLY ZONE", 0.12f, 0.21f, p.bear)
    drawTag(tm, "LOWER HIGH", 0.54f, 0.20f, p.bear)
    drawTag(tm, "RETEST", 0.56f, 0.43f, p.amber)
    drawTag(tm, "DROP", 0.80f, 0.76f, p.bear)
}

private fun DrawScope.drawDoubleTopDiv(p: SketchPalette, tm: TextMeasurer) {
    // Upper price chart
    drawDashLine(0.10f, 0.42f, 0.90f, 0.42f, p.cyan)
    drawPoly(
        listOf(
            0.08f to 0.56f, 0.24f to 0.22f, 0.39f to 0.42f,
            0.54f to 0.17f, 0.68f to 0.42f, 0.82f to 0.58f, 0.92f to 0.62f
        ),
        p.ink
    )
    drawLine(p.bull, pt(0.24f, 0.22f), pt(0.54f, 0.17f), 3.5f)
    drawDot(0.24f, 0.22f, p.bear)
    drawDot(0.54f, 0.17f, p.bear)
    drawTag(tm, "TOP 1", 0.18f, 0.12f, p.ink)
    drawTag(tm, "TOP 2 (HH)", 0.47f, 0.08f, p.bear)
    drawTag(tm, "NECKLINE", 0.10f, 0.44f, p.cyan)
    // Lower oscillator pane
    drawLine(p.mutedInk.copy(alpha = 0.4f), pt(0.06f, 0.68f), pt(0.94f, 0.68f), 2f)
    drawPoly(
        listOf(
            0.08f to 0.88f, 0.24f to 0.73f, 0.39f to 0.86f,
            0.54f to 0.80f, 0.68f to 0.90f, 0.86f to 0.93f
        ),
        p.amber,
        4.5f
    )
    drawLine(p.bear, pt(0.24f, 0.73f), pt(0.54f, 0.80f), 3.5f)
    drawTag(tm, "BEARISH DIVERGENCE", 0.28f, 0.69f, p.amber)
}

private fun DrawScope.drawAbcdPattern(p: SketchPalette, tm: TextMeasurer) {
    drawPoly(
        listOf(0.14f to 0.78f, 0.38f to 0.24f, 0.56f to 0.58f, 0.82f to 0.16f),
        p.cyan,
        6f
    )
    drawDashLine(0.14f, 0.78f, 0.56f, 0.58f, p.amber)
    drawDashLine(0.38f, 0.24f, 0.82f, 0.16f, p.amber)
    listOf(0.14f to 0.78f, 0.38f to 0.24f, 0.56f to 0.58f, 0.82f to 0.16f).forEach {
        drawDot(it.first, it.second, p.bull, 8f)
    }
    drawTag(tm, "A", 0.10f, 0.81f, p.ink, 11f)
    drawTag(tm, "B", 0.36f, 0.14f, p.ink, 11f)
    drawTag(tm, "C (RETRACE)", 0.50f, 0.62f, p.amber)
    drawTag(tm, "D (PRZ)", 0.75f, 0.08f, p.bull)
    drawTag(tm, "AB = CD", 0.36f, 0.44f, p.cyan)
}

private fun DrawScope.drawThreeValley(p: SketchPalette, tm: TextMeasurer) {
    drawZone(0.08f, 0.65f, 0.90f, 0.74f, p.bull, p.bull)
    drawPoly(
        listOf(
            0.08f to 0.24f, 0.20f to 0.68f, 0.30f to 0.52f,
            0.44f to 0.78f, 0.56f to 0.50f, 0.68f to 0.66f,
            0.80f to 0.30f, 0.90f to 0.18f
        ),
        p.ink
    )
    drawDot(0.20f, 0.68f, p.bull)
    drawDot(0.44f, 0.78f, p.amber)
    drawDot(0.68f, 0.66f, p.bull)
    drawArrow(0.74f, 0.48f, 0.88f, 0.22f, p.bull)
    drawTag(tm, "1", 0.18f, 0.77f, p.mutedInk)
    drawTag(tm, "2 (SWEEP)", 0.36f, 0.82f, p.amber)
    drawTag(tm, "3 (HL)", 0.64f, 0.77f, p.bull)
    drawTag(tm, "SUPPORT", 0.10f, 0.58f, p.bull)
    drawTag(tm, "REVERSAL", 0.68f, 0.14f, p.bull)
}

private fun DrawScope.drawHammer(p: SketchPalette, tm: TextMeasurer) {
    drawDashLine(0.10f, 0.76f, 0.92f, 0.76f, p.bull)
    drawLine(p.cyan, pt(0.12f, 0.18f), pt(0.78f, 0.60f), 3.5f)
    // Downtrend candles into hammer
    drawCandle(0.22f, 0.26f, 0.48f, 0.29f, 0.44f, p.bull, p.bear)
    drawCandle(0.32f, 0.40f, 0.62f, 0.43f, 0.58f, p.bull, p.bear)
    // Hammer candle at support
    drawCandle(0.46f, 0.46f, 0.80f, 0.52f, 0.47f, p.bull, p.bear, 0.065f)
    drawCircle(p.amber, radius = 34f, center = pt(0.46f, 0.62f), style = Stroke(3f, pathEffect = dashEffect))
    // Bullish break candles
    drawCandle(0.60f, 0.36f, 0.54f, 0.49f, 0.39f, p.bull, p.bear)
    drawCandle(0.72f, 0.22f, 0.42f, 0.39f, 0.26f, p.bull, p.bear)
    drawArrow(0.76f, 0.28f, 0.88f, 0.14f, p.bull)
    drawTag(tm, "HAMMER", 0.39f, 0.83f, p.amber)
    drawTag(tm, "LONG WICK", 0.52f, 0.68f, p.mutedInk)
    drawTag(tm, "SUPPORT", 0.10f, 0.80f, p.bull)
    drawTag(tm, "TRENDLINE BREAK", 0.52f, 0.12f, p.cyan)
}

private fun DrawScope.drawSymmetricalTriangle(p: SketchPalette, tm: TextMeasurer) {
    drawZone(0.08f, 0.66f, 0.56f, 0.76f, p.bull, p.bull)
    drawLine(p.bear, pt(0.28f, 0.24f), pt(0.74f, 0.48f), 4f)
    drawLine(p.bull, pt(0.28f, 0.72f), pt(0.74f, 0.50f), 4f)
    drawPoly(
        listOf(
            0.10f to 0.72f, 0.28f to 0.24f, 0.39f to 0.66f,
            0.49f to 0.35f, 0.58f to 0.57f, 0.66f to 0.45f,
            0.73f to 0.44f, 0.86f to 0.18f
        ),
        p.ink
    )
    drawArrow(0.74f, 0.42f, 0.88f, 0.16f, p.bull)
    drawTag(tm, "DEMAND", 0.10f, 0.78f, p.bull)
    drawTag(tm, "CONVERGING TRIANGLE", 0.28f, 0.14f, p.amber)
    drawTag(tm, "BREAKOUT", 0.70f, 0.22f, p.bull)
}

private fun DrawScope.drawFibOb(p: SketchPalette, tm: TextMeasurer) {
    drawZone(0.18f, 0.56f, 0.88f, 0.68f, p.cyan, p.cyan)
    drawDashLine(0.18f, 0.22f, 0.90f, 0.22f, p.mutedInk)
    drawDashLine(0.18f, 0.48f, 0.90f, 0.48f, p.amber)
    drawDashLine(0.18f, 0.78f, 0.90f, 0.78f, p.mutedInk)
    drawPoly(
        listOf(
            0.10f to 0.78f, 0.36f to 0.22f, 0.56f to 0.60f,
            0.66f to 0.56f, 0.84f to 0.16f
        ),
        p.ink
    )
    drawArrow(0.62f, 0.58f, 0.82f, 0.18f, p.bull)
    drawTag(tm, "0.0 (HIGH)", 0.70f, 0.14f, p.mutedInk)
    drawTag(tm, "0.5 EQ", 0.74f, 0.40f, p.amber)
    drawTag(tm, "ORDER BLOCK (0.618)", 0.18f, 0.69f, p.cyan)
    drawTag(tm, "1.0 (LOW)", 0.70f, 0.80f, p.mutedInk)
}

private fun DrawScope.drawDowntrendConfluence(p: SketchPalette, tm: TextMeasurer) {
    drawLine(p.bear, pt(0.10f, 0.14f), pt(0.88f, 0.64f), 3.5f)
    drawZone(0.24f, 0.44f, 0.84f, 0.52f, p.amber, p.amber)
    drawPoly(
        listOf(
            0.10f to 0.16f, 0.26f to 0.48f, 0.40f to 0.34f,
            0.54f to 0.64f, 0.65f to 0.48f, 0.82f to 0.86f
        ),
        p.ink
    )
    drawDot(0.65f, 0.48f, p.bear, 9f)
    drawArrow(0.69f, 0.56f, 0.82f, 0.82f, p.bear)
    drawTag(tm, "TRENDLINE + S/R", 0.42f, 0.24f, p.amber)
    drawTag(tm, "CONFLUENCE", 0.60f, 0.37f, p.bear)
    drawTag(tm, "RETEST", 0.22f, 0.54f, p.mutedInk)
}

private fun DrawScope.drawSrFlip(p: SketchPalette, tm: TextMeasurer) {
    drawDashLine(0.08f, 0.62f, 0.88f, 0.62f, p.bull)
    drawDashLine(0.22f, 0.38f, 0.92f, 0.38f, p.cyan)
    drawPoly(
        listOf(
            0.08f to 0.82f, 0.20f to 0.62f, 0.30f to 0.72f,
            0.42f to 0.40f, 0.52f to 0.62f, 0.64f to 0.22f,
            0.74f to 0.38f, 0.90f to 0.14f
        ),
        p.ink
    )
    drawDot(0.52f, 0.62f, p.bull, 7f)
    drawDot(0.74f, 0.38f, p.cyan, 7f)
    drawTag(tm, "R → S FLIP 1", 0.42f, 0.66f, p.bull)
    drawTag(tm, "R → S FLIP 2", 0.66f, 0.42f, p.cyan)
    drawTag(tm, "BREAKOUT", 0.56f, 0.16f, p.bull)
}

private fun DrawScope.drawResistanceChannel(p: SketchPalette, tm: TextMeasurer) {
    drawZone(0.08f, 0.22f, 0.90f, 0.32f, p.bear, p.bear)
    drawLine(p.cyan, pt(0.20f, 0.64f), pt(0.56f, 0.28f), 3f)
    drawLine(p.cyan, pt(0.32f, 0.76f), pt(0.68f, 0.40f), 3f)
    drawPoly(
        listOf(
            0.08f to 0.28f, 0.22f to 0.68f, 0.34f to 0.54f,
            0.44f to 0.60f, 0.58f to 0.28f, 0.74f to 0.66f, 0.88f to 0.84f
        ),
        p.ink
    )
    drawArrow(0.62f, 0.34f, 0.78f, 0.70f, p.bear)
    drawTag(tm, "MAJOR RESISTANCE", 0.12f, 0.13f, p.bear)
    drawTag(tm, "REJECTION", 0.58f, 0.14f, p.bear)
    drawTag(tm, "CHANNEL BREAK", 0.54f, 0.74f, p.cyan)
}

private fun DrawScope.drawRisingWedgeChannel(p: SketchPalette, tm: TextMeasurer) {
    drawLine(p.bear, pt(0.14f, 0.56f), pt(0.66f, 0.22f), 3.5f)
    drawLine(p.bear, pt(0.20f, 0.74f), pt(0.68f, 0.38f), 3.5f)
    drawPoly(
        listOf(
            0.08f to 0.82f, 0.22f to 0.52f, 0.32f to 0.64f,
            0.46f to 0.36f, 0.54f to 0.48f, 0.65f to 0.24f,
            0.73f to 0.46f, 0.80f to 0.39f, 0.90f to 0.80f
        ),
        p.ink
    )
    drawDot(0.80f, 0.39f, p.amber, 7f)
    drawArrow(0.81f, 0.45f, 0.89f, 0.76f, p.bear)
    drawTag(tm, "RISING CHANNEL", 0.16f, 0.30f, p.mutedInk)
    drawTag(tm, "RETEST", 0.72f, 0.29f, p.amber)
    drawTag(tm, "BREAKDOWN", 0.66f, 0.78f, p.bear)
}

private fun DrawScope.drawLiquiditySweepOb(p: SketchPalette, tm: TextMeasurer) {
    drawDashLine(0.10f, 0.28f, 0.72f, 0.28f, p.amber)
    drawZone(0.18f, 0.42f, 0.86f, 0.52f, p.cyan, p.cyan)
    drawPoly(
        listOf(
            0.10f to 0.60f, 0.26f to 0.28f, 0.38f to 0.54f,
            0.52f to 0.16f, 0.64f to 0.62f, 0.74f to 0.46f,
            0.88f to 0.84f
        ),
        p.ink
    )
    drawDot(0.52f, 0.16f, p.amber, 8f)
    drawArrow(0.76f, 0.50f, 0.88f, 0.80f, p.bear)
    drawTag(tm, "BSL SWEEP", 0.44f, 0.08f, p.amber)
    drawTag(tm, "PRIOR HIGH", 0.10f, 0.20f, p.mutedInk)
    drawTag(tm, "-BPR / OB", 0.20f, 0.54f, p.cyan)
    drawTag(tm, "DISPLACEMENT", 0.58f, 0.76f, p.bear)
}

private fun DrawScope.drawDragonflyDoji(p: SketchPalette, tm: TextMeasurer) {
    drawDashLine(0.12f, 0.78f, 0.88f, 0.78f, p.bull)
    // Centered large Dragonfly Doji
    val cx = 0.48f
    drawLine(p.bull, pt(cx, 0.24f), pt(cx, 0.78f), 8f, cap = StrokeCap.Round)
    drawLine(p.ink, pt(cx - 0.11f, 0.25f), pt(cx + 0.11f, 0.25f), 11f, cap = StrokeCap.Square)
    // Small context candles
    drawCandle(0.22f, 0.16f, 0.44f, 0.20f, 0.40f, p.bull, p.bear, 0.045f)
    drawCandle(0.30f, 0.34f, 0.60f, 0.38f, 0.56f, p.bull, p.bear, 0.045f)
    drawCandle(0.68f, 0.20f, 0.42f, 0.38f, 0.22f, p.bull, p.bear, 0.045f)
    drawCandle(0.78f, 0.12f, 0.30f, 0.26f, 0.14f, p.bull, p.bear, 0.045f)
    drawTag(tm, "OPEN = CLOSE = HIGH", 0.32f, 0.12f, p.ink)
    drawTag(tm, "LONG LOWER WICK", 0.54f, 0.54f, p.bull)
    drawTag(tm, "DEMAND REJECTION", 0.14f, 0.82f, p.bull)
}

private fun DrawScope.drawRbIfvgOb(p: SketchPalette, tm: TextMeasurer) {
    drawZone(0.16f, 0.22f, 0.86f, 0.30f, p.bear, p.bear)
    drawZone(0.36f, 0.40f, 0.88f, 0.50f, p.cyan, p.cyan)
    drawDashLine(0.10f, 0.56f, 0.82f, 0.56f, p.amber)
    drawPoly(
        listOf(
            0.10f to 0.72f, 0.28f to 0.36f, 0.38f to 0.56f,
            0.50f to 0.16f, 0.64f to 0.68f, 0.72f to 0.44f,
            0.88f to 0.86f
        ),
        p.ink
    )
    drawTag(tm, "-RB SWEEP", 0.46f, 0.08f, p.bear)
    drawTag(tm, "-IFVG / -OB", 0.40f, 0.51f, p.cyan)
    drawTag(tm, "MSS", 0.12f, 0.48f, p.amber)
    drawTag(tm, "BREAK LOWER", 0.62f, 0.80f, p.bear)
}

private fun DrawScope.drawRisingWedge(p: SketchPalette, tm: TextMeasurer) {
    drawLine(p.bear, pt(0.18f, 0.64f), pt(0.68f, 0.20f), 4f)
    drawLine(p.bear, pt(0.28f, 0.80f), pt(0.70f, 0.30f), 4f)
    drawPoly(
        listOf(
            0.08f to 0.84f, 0.24f to 0.60f, 0.32f to 0.74f,
            0.44f to 0.42f, 0.51f to 0.52f, 0.61f to 0.26f,
            0.66f to 0.34f, 0.86f to 0.82f
        ),
        p.ink
    )
    drawArrow(0.69f, 0.40f, 0.85f, 0.78f, p.bear)
    drawTag(tm, "CONVERGING", 0.16f, 0.32f, p.bear)
    drawTag(tm, "EXHAUSTION", 0.54f, 0.12f, p.amber)
    drawTag(tm, "BREAKDOWN", 0.68f, 0.80f, p.bear)
}

private fun DrawScope.drawInvHeadShoulders(p: SketchPalette, tm: TextMeasurer) {
    drawDashLine(0.14f, 0.44f, 0.90f, 0.44f, p.cyan)
    drawPoly(
        listOf(
            0.06f to 0.20f, 0.20f to 0.64f, 0.30f to 0.44f,
            0.44f to 0.84f, 0.58f to 0.44f, 0.69f to 0.62f,
            0.78f to 0.30f, 0.90f to 0.16f
        ),
        p.ink
    )
    drawArrow(0.74f, 0.42f, 0.88f, 0.18f, p.bull)
    drawTag(tm, "LS", 0.17f, 0.68f, p.mutedInk)
    drawTag(tm, "HEAD", 0.39f, 0.86f, p.bull)
    drawTag(tm, "RS", 0.66f, 0.66f, p.mutedInk)
    drawTag(tm, "NECKLINE", 0.12f, 0.36f, p.cyan)
    drawTag(tm, "BREAKOUT", 0.72f, 0.12f, p.bull)
}

private fun DrawScope.drawFallingWedgeHammer(p: SketchPalette, tm: TextMeasurer) {
    drawLine(p.bull, pt(0.16f, 0.24f), pt(0.66f, 0.56f), 4f)
    drawLine(p.bull, pt(0.16f, 0.52f), pt(0.66f, 0.72f), 4f)
    drawPoly(
        listOf(
            0.08f to 0.18f, 0.24f to 0.52f, 0.35f to 0.36f,
            0.46f to 0.62f, 0.55f to 0.49f, 0.63f to 0.68f,
            0.74f to 0.36f, 0.88f to 0.16f
        ),
        p.ink
    )
    drawCandle(0.63f, 0.58f, 0.80f, 0.62f, 0.59f, p.bull, p.bear, 0.036f)
    drawArrow(0.69f, 0.46f, 0.86f, 0.18f, p.bull)
    drawTag(tm, "FALLING WEDGE", 0.22f, 0.16f, p.bull)
    drawTag(tm, "HAMMER", 0.54f, 0.82f, p.amber)
    drawTag(tm, "BREAKOUT", 0.72f, 0.12f, p.bull)
}

private fun DrawScope.drawBosPoiFvg(p: SketchPalette, tm: TextMeasurer) {
    drawDashLine(0.12f, 0.46f, 0.62f, 0.46f, p.bull)
    drawZone(0.18f, 0.66f, 0.84f, 0.78f, p.cyan, p.cyan)
    drawZone(0.50f, 0.52f, 0.72f, 0.60f, p.amber, p.amber)
    drawPoly(
        listOf(
            0.08f to 0.82f, 0.26f to 0.46f, 0.36f to 0.70f,
            0.54f to 0.24f, 0.66f to 0.56f, 0.72f to 0.66f,
            0.88f to 0.16f
        ),
        p.ink
    )
    drawArrow(0.74f, 0.58f, 0.87f, 0.18f, p.bull)
    drawTag(tm, "BOS", 0.34f, 0.38f, p.bull)
    drawTag(tm, "FVG", 0.52f, 0.45f, p.amber)
    drawTag(tm, "POI ZONE", 0.20f, 0.80f, p.cyan)
    drawTag(tm, "CONTINUATION", 0.64f, 0.10f, p.bull)
}

private fun DrawScope.drawNyLiquidityGrab(p: SketchPalette, tm: TextMeasurer) {
    drawDashLine(0.08f, 0.34f, 0.72f, 0.34f, p.amber)
    drawZone(0.14f, 0.24f, 0.66f, 0.32f, p.bear, p.bear)
    drawZone(0.46f, 0.46f, 0.84f, 0.54f, p.cyan, p.cyan)
    drawPoly(
        listOf(
            0.08f to 0.54f, 0.22f to 0.34f, 0.34f to 0.48f,
            0.48f to 0.16f, 0.62f to 0.62f, 0.70f to 0.49f,
            0.88f to 0.84f
        ),
        p.ink
    )
    drawDot(0.48f, 0.16f, p.bear, 8f)
    drawTag(tm, "NY SWEEP (BSL)", 0.38f, 0.08f, p.amber)
    drawTag(tm, "EQUAL HIGHS", 0.10f, 0.36f, p.mutedInk)
    drawTag(tm, "IFVG / -OB", 0.48f, 0.56f, p.cyan)
    drawTag(tm, "4HR SYNC", 0.68f, 0.80f, p.bear)
}
