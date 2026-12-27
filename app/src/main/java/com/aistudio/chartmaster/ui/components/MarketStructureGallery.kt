package com.aistudio.chartmaster.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.aistudio.chartmaster.R
import com.aistudio.chartmaster.ui.theme.BearishCoral
import com.aistudio.chartmaster.ui.theme.BullishEmerald
import com.aistudio.chartmaster.ui.theme.JetBrainsMono
import com.aistudio.chartmaster.ui.theme.SmartMoneyCyanLight
import com.aistudio.chartmaster.ui.theme.StructureAmber
import kotlin.math.abs

private data class MarketStructurePlate(
    val id: String,
    val title: String,
    val tag: String,
    val caption: String,
    val drawableRes: Int? = null,
    val diagramKey: String? = null
)

private val structurePlates = listOf(
    MarketStructurePlate(
        id = "ms_bos_choch",
        title = "BOS vs CHoCH Transition",
        tag = "STRUCTURE",
        caption = "Bullish HH/HL sequence with external BOS continuation, followed by a clean CHoCH break below the last protected HL shifting structure bearish (LH/LL).",
        diagramKey = "BOS_CHOCH"
    ),
    MarketStructurePlate(
        id = "ms_liq_mss",
        title = "EQH Sweep + MSS + FVG",
        tag = "LIQUIDITY",
        caption = "Equal Highs (BSL pool) swept by an upper raid wick, followed by aggressive red displacement breaking internal structure (MSS) and mitigating FVG / -OB.",
        drawableRes = R.drawable.img_ms_liquidity_mss_1798403510787
    ),
    MarketStructurePlate(
        id = "ms_ob_bb",
        title = "Order Block vs Breaker",
        tag = "SMC",
        caption = "Side-by-side schematic: a held bullish Order Block defends support, while a failed Order Block sliced cleanly lower flips into a bearish Breaker Block.",
        diagramKey = "OB_VS_BB"
    ),
    MarketStructurePlate(
        id = "ms_amd",
        title = "ICT Power of Three (AMD)",
        tag = "ICT",
        caption = "Accumulation (tight Asian range) → Manipulation (Judas Swing sweeping lows) → Distribution (primary directional expansion leg).",
        drawableRes = R.drawable.img_ms_range_amd_1798403511176
    ),
    MarketStructurePlate(
        id = "ms_pd_ote",
        title = "Premium / Discount & OTE",
        tag = "LOCATION",
        caption = "Dealing range divided at 0.50 Equilibrium: Premium (>50%) above, Discount (<50%) below, highlighting the 0.618–0.786 OTE pocket.",
        drawableRes = R.drawable.img_ms_pd_ote_1798403512043
    ),
    MarketStructurePlate(
        id = "ms_internal_ext",
        title = "Internal vs External Structure",
        tag = "STRUCTURE",
        caption = "Distinguishes noisy internal pullback swings inside a broader 4H impulse from major external swing highs/lows that actually confirm trend change.",
        diagramKey = "INTERNAL_EXT"
    )
)

@Composable
fun MarketStructureVisualGallery(
    modifier: Modifier = Modifier
) {
    var inspecting by remember { mutableStateOf<MarketStructurePlate?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Visual Market Structure Plates",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Tap to zoom",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            structurePlates.forEach { plate ->
                Card(
                    modifier = Modifier
                        .width(248.dp)
                        .clickable { inspecting = plate }
                        .testTag("ms_plate_${plate.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF0E131D))
                        ) {
                            PlateVisual(plate = plate, modifier = Modifier.fillMaxSize())
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(5.dp)
                        ) {
                            Text(
                                text = plate.tag,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Text(
                            text = plate.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = plate.caption,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }

    inspecting?.let { plate ->
        Dialog(
            onDismissRequest = { inspecting = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            BackHandler { inspecting = null }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF070A0F))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${plate.tag} • CONCEPTUAL ILLUSTRATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = BullishEmerald
                        )
                        Text(
                            text = plate.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                    IconButton(onClick = { inspecting = null }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close visual plate", tint = Color.White)
                    }
                }
                ZoomPanContainer(
                    resetKey = plate.id,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    maxScale = 4.5f,
                    labelHint = "Pinch, double-tap, or +/- to inspect"
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .background(Color(0xFF0E131D))
                    ) {
                        PlateVisual(plate = plate, modifier = Modifier.fillMaxSize())
                    }
                }
                Surface(
                    color = Color(0xFF121826),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "${plate.caption}\nNote: Educational illustration — not live or verified historical price ticks.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1),
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlateVisual(plate: MarketStructurePlate, modifier: Modifier = Modifier) {
    if (plate.drawableRes != null) {
        SafeChartImage(
            drawableResId = plate.drawableRes,
            contentDescription = plate.title,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        PrecisionStructureCanvas(key = plate.diagramKey.orEmpty(), modifier = modifier)
    }
}

@Composable
private fun PrecisionStructureCanvas(key: String, modifier: Modifier = Modifier) {
    val tm = rememberTextMeasurer()
    val dash = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
    Canvas(modifier = modifier.background(Color(0xFF0E131D)).padding(10.dp)) {
        for (i in 1 until 10) {
            drawLine(Color(0xFF1E293B), Offset(size.width * i / 10f, 0f), Offset(size.width * i / 10f, size.height), 1f)
        }
        for (j in 1 until 6) {
            drawLine(Color(0xFF1E293B), Offset(0f, size.height * j / 6f), Offset(size.width, size.height * j / 6f), 1f)
        }

        fun lbl(text: String, x: Float, y: Float, color: Color, sp: Float = 9.5f) {
            val res = tm.measure(text, TextStyle(fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold, fontSize = sp.sp, color = color))
            drawText(res, topLeft = Offset((size.width * x).coerceIn(0f, (size.width - res.size.width).coerceAtLeast(0f)), (size.height * y).coerceIn(0f, (size.height - res.size.height).coerceAtLeast(0f))))
        }

        fun bar(x: Float, o: Float, h: Float, l: Float, c: Float, wFrac: Float = 0.025f) {
            val col = if (c <= o) BullishEmerald else BearishCoral
            val cx = size.width * x
            drawLine(col, Offset(cx, size.height * h), Offset(cx, size.height * l), 2.2f, cap = StrokeCap.Round)
            val top = minOf(o, c) * size.height
            val bh = (abs(o - c) * size.height).coerceAtLeast(3f)
            val bw = size.width * wFrac
            drawRect(col, Offset(cx - bw / 2f, top), Size(bw, bh))
        }

        when (key) {
            "BOS_CHOCH" -> {
                val bars = listOf(
                    Triple(0.06f, 0.80f to 0.70f, 0.67f to 0.82f),
                    Triple(0.11f, 0.70f to 0.56f, 0.53f to 0.72f),
                    Triple(0.16f, 0.56f to 0.44f, 0.40f to 0.59f),
                    Triple(0.21f, 0.44f to 0.55f, 0.42f to 0.58f),
                    Triple(0.26f, 0.55f to 0.62f, 0.52f to 0.66f), // HL
                    Triple(0.31f, 0.62f to 0.45f, 0.42f to 0.64f),
                    Triple(0.36f, 0.45f to 0.30f, 0.27f to 0.47f), // BOS!
                    Triple(0.41f, 0.30f to 0.20f, 0.16f to 0.32f), // HH
                    Triple(0.46f, 0.20f to 0.34f, 0.18f to 0.37f),
                    Triple(0.51f, 0.34f to 0.52f, 0.31f to 0.56f),
                    Triple(0.56f, 0.52f to 0.69f, 0.49f to 0.72f), // CHoCH break below HL!
                    Triple(0.61f, 0.69f to 0.54f, 0.51f to 0.71f),
                    Triple(0.66f, 0.54f to 0.46f, 0.42f to 0.57f), // LH
                    Triple(0.72f, 0.46f to 0.65f, 0.44f to 0.68f),
                    Triple(0.78f, 0.65f to 0.80f, 0.63f to 0.83f), // LL
                    Triple(0.84f, 0.80f to 0.66f, 0.63f to 0.82f),
                    Triple(0.90f, 0.66f to 0.85f, 0.64f to 0.90f)
                )
                drawLine(SmartMoneyCyanLight, Offset(size.width * 0.14f, size.height * 0.44f), Offset(size.width * 0.42f, size.height * 0.44f), 2.2f, pathEffect = dash)
                drawLine(StructureAmber, Offset(size.width * 0.24f, size.height * 0.62f), Offset(size.width * 0.64f, size.height * 0.62f), 2.2f, pathEffect = dash)
                bars.forEach { (x, oc, hl) -> bar(x, oc.first, hl.first, hl.second, oc.second) }
                lbl("HH", 0.13f, 0.30f, BullishEmerald)
                lbl("BOS", 0.26f, 0.36f, SmartMoneyCyanLight)
                lbl("HH", 0.38f, 0.06f, BullishEmerald)
                lbl("HL", 0.23f, 0.69f, BullishEmerald)
                lbl("CHoCH", 0.49f, 0.67f, StructureAmber)
                lbl("LH", 0.64f, 0.33f, BearishCoral)
                lbl("LL", 0.76f, 0.85f, BearishCoral)
            }
            "OB_VS_BB" -> {
                drawLine(Color(0xFF334155), Offset(size.width * 0.5f, size.height * 0.06f), Offset(size.width * 0.5f, size.height * 0.94f), 2f, pathEffect = dash)
                lbl("ORDER BLOCK (HOLDS)", 0.04f, 0.03f, BullishEmerald, 9f)
                lbl("BREAKER BLOCK (FLIPS)", 0.54f, 0.03f, BearishCoral, 9f)
                // Left OB
                drawRect(BullishEmerald.copy(alpha = 0.22f), Offset(size.width * 0.05f, size.height * 0.62f), Size(size.width * 0.40f, size.height * 0.12f))
                drawRect(BullishEmerald, Offset(size.width * 0.05f, size.height * 0.62f), Size(size.width * 0.40f, size.height * 0.12f), style = Stroke(1.5f))
                listOf(
                    Triple(0.09f, 0.62f to 0.72f, 0.59f to 0.75f),
                    Triple(0.14f, 0.72f to 0.50f, 0.46f to 0.73f),
                    Triple(0.19f, 0.50f to 0.30f, 0.26f to 0.52f),
                    Triple(0.24f, 0.30f to 0.48f, 0.28f to 0.51f),
                    Triple(0.29f, 0.48f to 0.64f, 0.46f to 0.69f),
                    Triple(0.34f, 0.64f to 0.42f, 0.39f to 0.66f),
                    Triple(0.39f, 0.42f to 0.20f, 0.16f to 0.44f),
                    Triple(0.44f, 0.20f to 0.14f, 0.11f to 0.23f)
                ).forEach { (x, oc, hl) -> bar(x, oc.first, hl.first, hl.second, oc.second, 0.022f) }
                lbl("+OB DEMAND", 0.06f, 0.77f, BullishEmerald, 8f)
                lbl("HH", 0.41f, 0.07f, BullishEmerald, 8.5f)
                // Right Breaker
                drawRect(BearishCoral.copy(alpha = 0.22f), Offset(size.width * 0.54f, size.height * 0.46f), Size(size.width * 0.42f, size.height * 0.12f))
                drawRect(BearishCoral, Offset(size.width * 0.54f, size.height * 0.46f), Size(size.width * 0.42f, size.height * 0.12f), style = Stroke(1.5f))
                listOf(
                    Triple(0.57f, 0.46f to 0.56f, 0.43f to 0.59f),
                    Triple(0.62f, 0.56f to 0.32f, 0.28f to 0.58f),
                    Triple(0.67f, 0.32f to 0.20f, 0.16f to 0.35f),
                    Triple(0.72f, 0.20f to 0.52f, 0.18f to 0.56f),
                    Triple(0.77f, 0.52f to 0.74f, 0.50f to 0.78f),
                    Triple(0.82f, 0.74f to 0.54f, 0.50f to 0.76f),
                    Triple(0.87f, 0.54f to 0.70f, 0.52f to 0.73f),
                    Triple(0.92f, 0.70f to 0.88f, 0.68f to 0.91f)
                ).forEach { (x, oc, hl) -> bar(x, oc.first, hl.first, hl.second, oc.second, 0.022f) }
                lbl("FAILED OB -> BREAKER", 0.55f, 0.37f, BearishCoral, 7.8f)
                lbl("RETEST (SELL)", 0.75f, 0.40f, StructureAmber, 7.8f)
            }
            else -> { // INTERNAL_EXT
                drawLine(BullishEmerald, Offset(size.width * 0.06f, size.height * 0.82f), Offset(size.width * 0.44f, size.height * 0.22f), 3.4f)
                drawLine(StructureAmber, Offset(size.width * 0.44f, size.height * 0.22f), Offset(size.width * 0.68f, size.height * 0.58f), 2.5f, pathEffect = dash)
                drawLine(BullishEmerald, Offset(size.width * 0.68f, size.height * 0.58f), Offset(size.width * 0.94f, size.height * 0.12f), 3.4f)
                // Internal noisy swings inside the pullback
                listOf(
                    Triple(0.14f, 0.76f to 0.64f, 0.60f to 0.79f),
                    Triple(0.22f, 0.64f to 0.48f, 0.45f to 0.67f),
                    Triple(0.30f, 0.48f to 0.56f, 0.45f to 0.59f),
                    Triple(0.38f, 0.56f to 0.32f, 0.28f to 0.59f),
                    Triple(0.45f, 0.32f to 0.22f, 0.18f to 0.36f),
                    Triple(0.51f, 0.22f to 0.40f, 0.20f to 0.43f),
                    Triple(0.56f, 0.40f to 0.33f, 0.30f to 0.43f),
                    Triple(0.61f, 0.33f to 0.50f, 0.30f to 0.53f),
                    Triple(0.67f, 0.50f to 0.60f, 0.48f to 0.64f),
                    Triple(0.75f, 0.60f to 0.42f, 0.39f to 0.62f),
                    Triple(0.83f, 0.42f to 0.26f, 0.22f to 0.44f),
                    Triple(0.91f, 0.26f to 0.14f, 0.10f to 0.29f)
                ).forEach { (x, oc, hl) -> bar(x, oc.first, hl.first, hl.second, oc.second, 0.022f) }
                drawLine(SmartMoneyCyanLight, Offset(size.width * 0.06f, size.height * 0.82f), Offset(size.width * 0.94f, size.height * 0.82f), 2f, pathEffect = dash)
                lbl("PROTECTED EXTERNAL HL", 0.08f, 0.85f, SmartMoneyCyanLight, 8.5f)
                lbl("INTERNAL CHoCH (PULLBACK)", 0.43f, 0.10f, StructureAmber, 8.2f)
                lbl("EXTERNAL BOS", 0.72f, 0.04f, BullishEmerald, 8.5f)
            }
        }
    }
}
