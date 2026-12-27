package com.aistudio.chartmaster.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aistudio.chartmaster.data.db.ChartAnnotationEntity
import com.aistudio.chartmaster.data.db.LessonWithProgress
import com.aistudio.chartmaster.ui.AcademyViewModel
import com.aistudio.chartmaster.ui.components.SafeChartImage
import com.aistudio.chartmaster.ui.components.SectionCard
import com.aistudio.chartmaster.ui.components.ZoomPanContainer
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.max

private enum class LabTool(val id: String, val label: String) {
    VIEW("VIEW", "Zoom/Pan"),
    TRENDLINE("TRENDLINE", "Trendline"),
    HLINE("HLINE", "H-Line S/R"),
    FIB("FIB", "Fib Tool"),
    RECT("RECT", "Zone Box"),
    TEXT("TEXT", "Text Note")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChartLabScreen(
    academyVm: AcademyViewModel,
    allLessons: List<LessonWithProgress>,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (onBack != null) BackHandler(onBack = onBack)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var difficultyFilter by remember { mutableStateOf("ALL") }
    val filteredExercises = remember(difficultyFilter) {
        if (difficultyFilter == "ALL") RealisticLabCharts.exercises
        else RealisticLabCharts.exercises.filter { it.difficulty == difficultyFilter }
    }
    var selectedExId by remember { mutableStateOf(RealisticLabCharts.exercises.first().id) }
    val exercise = remember(selectedExId) {
        RealisticLabCharts.exercises.firstOrNull { it.id == selectedExId } ?: RealisticLabCharts.exercises.first()
    }

    var activeTool by remember { mutableStateOf(LabTool.TRENDLINE) }
    var visibleCandles by remember(selectedExId) { mutableIntStateOf(exercise.initialVisible) }
    var autoPlay by remember(selectedExId) { mutableStateOf(false) }
    var showOriginalCompare by remember { mutableStateOf(false) }
    var showSpoilerHint by remember(selectedExId) { mutableStateOf(false) }
    var showPremiumDiscount by remember { mutableStateOf(false) }
    var showOrderBlockMitigations by remember { mutableStateOf(false) }
    var isFullScreen by remember { mutableStateOf(false) }
    var importedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val activeScenarioId = if (importedBitmap != null) "imported_screenshot" else exercise.id
    val savedAnnotations by remember(activeScenarioId) {
        academyVm.observeAnnotations(activeScenarioId)
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    var dragStart by remember { mutableStateOf<Offset?>(null) }
    var dragEnd by remember { mutableStateOf<Offset?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var pendingTextOffset by remember { mutableStateOf<Offset?>(null) }
    var noteDraft by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val bmp = decodeScaledLabBitmap(context, uri, 1280)
                if (bmp != null) importedBitmap = bmp
            }
        }
    }

    LaunchedEffect(autoPlay, visibleCandles, selectedExId) {
        if (autoPlay) {
            if (visibleCandles < exercise.candles.size) {
                delay(520L)
                visibleCandles++
            } else {
                autoPlay = false
            }
        }
    }

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val paper = if (isDark) SketchPaperDark else SketchPaperLight
    val grid = if (isDark) SketchGridDark else SketchGridLight
    val bull = if (isDark) BullishEmerald else BullishEmeraldDark
    val bear = if (isDark) BearishCoral else BearishCoralDark
    val cyan = if (isDark) SmartMoneyCyanLight else SmartMoneyCyan
    val amber = if (isDark) StructureAmber else StructureAmberDark
    val muted = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
    val textMeasurer = rememberTextMeasurer()

    val linkedLesson = remember(exercise.linkedLessonId, allLessons) {
        allLessons.firstOrNull { it.lesson.imageId == exercise.linkedLessonId }
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("Chart Lab • Realistic Drills", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (importedBitmap != null) "Annotating screenshot • ${savedAnnotations.size} drawings"
                        else "${exercise.difficulty} • ${exercise.pairLabel} • ${savedAnnotations.size} saved",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            navigationIcon = {
                if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("chart_lab_back")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            },
            actions = {
                IconButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.testTag("lab_import_image")
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Import chart screenshot")
                }
                IconButton(
                    onClick = { showOriginalCompare = !showOriginalCompare },
                    modifier = Modifier.testTag("lab_compare_toggle")
                ) {
                    Icon(
                        Icons.Filled.Compare,
                        contentDescription = "Compare with original lesson chart",
                        tint = if (showOriginalCompare) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { isFullScreen = !isFullScreen },
                    modifier = Modifier.testTag("lab_fullscreen_toggle")
                ) {
                    Icon(
                        Icons.Filled.Refresh,
                        contentDescription = "Toggle Full Screen Chart View",
                        tint = if (isFullScreen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 780.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isFullScreen) {
                    // Difficulty + Realistic Exercise Selector
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("ALL" to "All (${RealisticLabCharts.exercises.size})", "HARD" to "HARD", "PRO" to "PRO").forEach { (id, lbl) ->
                                FilterChip(
                                    selected = difficultyFilter == id,
                                    onClick = { difficultyFilter = id },
                                    label = { Text(lbl) },
                                    modifier = Modifier.testTag("lab_diff_$id")
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            filteredExercises.forEach { ex ->
                                FilterChip(
                                    selected = importedBitmap == null && selectedExId == ex.id,
                                    onClick = {
                                        importedBitmap = null
                                        selectedExId = ex.id
                                    },
                                    label = { Text("[${ex.difficulty}] ${ex.title}", maxLines = 1) },
                                    modifier = Modifier.testTag("lab_ex_${ex.id}")
                                )
                            }
                        }
                    }
                }

                // Drawing tool selector
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        LabTool.entries.forEach { tool ->
                            FilterChip(
                                selected = activeTool == tool,
                                onClick = { activeTool = tool },
                                label = { Text(tool.label, maxLines = 1) },
                                modifier = Modifier.testTag("lab_tool_${tool.id}")
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = showPremiumDiscount,
                            onClick = { showPremiumDiscount = !showPremiumDiscount },
                            label = { Text("Premium / Discount Zones") },
                            modifier = Modifier.testTag("toggle_premium_discount")
                        )
                        FilterChip(
                            selected = showOrderBlockMitigations,
                            onClick = { showOrderBlockMitigations = !showOrderBlockMitigations },
                            label = { Text("Order Block Mitigations") },
                            modifier = Modifier.testTag("toggle_ob_mitigations")
                        )
                    }
                }

                // Realistic Multi-Swing TradingView-Style Chart Canvas
                item {
                    val drawContent: @Composable () -> Unit = {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .onSizeChanged { canvasSize = it }
                                .then(
                                    if (activeTool == LabTool.TEXT) {
                                        Modifier.pointerInput(activeTool, activeScenarioId, canvasSize) {
                                            detectTapGestures { offset ->
                                                if (canvasSize.width > 0 && canvasSize.height > 0) {
                                                    pendingTextOffset = Offset(
                                                        (offset.x / canvasSize.width).coerceIn(0.02f, 0.85f),
                                                        (offset.y / canvasSize.height).coerceIn(0.04f, 0.90f)
                                                    )
                                                    noteDraft = ""
                                                }
                                            }
                                        }
                                    } else if (activeTool != LabTool.VIEW) {
                                        Modifier.pointerInput(activeTool, activeScenarioId, canvasSize) {
                                            detectDragGestures(
                                                onDragStart = { start ->
                                                    dragStart = start
                                                    dragEnd = start
                                                },
                                                onDrag = { change, _ ->
                                                    change.consume()
                                                    dragEnd = change.position
                                                },
                                                onDragEnd = {
                                                    val s = dragStart
                                                    val e = dragEnd
                                                    if (s != null && e != null && canvasSize.width > 0 && canvasSize.height > 0) {
                                                        academyVm.addAnnotation(
                                                            scenarioId = activeScenarioId,
                                                            title = if (importedBitmap != null) "Imported Chart" else exercise.title,
                                                            toolType = activeTool.id,
                                                            x1 = (s.x / canvasSize.width).coerceIn(0f, 1f),
                                                            y1 = (s.y / canvasSize.height).coerceIn(0f, 1f),
                                                            x2 = (e.x / canvasSize.width).coerceIn(0f, 1f),
                                                            y2 = (e.y / canvasSize.height).coerceIn(0f, 1f),
                                                            label = activeTool.label
                                                        )
                                                    }
                                                    dragStart = null
                                                    dragEnd = null
                                                },
                                                onDragCancel = {
                                                    dragStart = null
                                                    dragEnd = null
                                                }
                                            )
                                        }
                                    } else Modifier
                                )
                        ) {
                            val bmp = importedBitmap
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Imported chart screenshot in laboratory",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.White)
                                )
                            }
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                if (bmp == null) {
                                    val axisW = 54.dp.toPx()
                                    val plotW = (size.width - axisW).coerceAtLeast(100f)
                                    val dash = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)

                                    // Session shading & labels (ASIA / LONDON / NY)
                                    val sessSplits = listOf(0f to "ASIA", 0.34f to "LONDON", 0.67f to "NY")
                                    sessSplits.forEachIndexed { idx, (frac, sName) ->
                                        val sx = plotW * frac
                                        if (idx > 0) {
                                            drawLine(muted.copy(alpha = 0.25f), Offset(sx, 0f), Offset(sx, size.height), 1.4f, pathEffect = dash)
                                        }
                                        val sLbl = textMeasurer.measure(
                                            sName,
                                            TextStyle(fontFamily = JetBrainsMono, fontSize = 8.sp, color = muted.copy(alpha = 0.65f), fontWeight = FontWeight.SemiBold)
                                        )
                                        drawText(sLbl, topLeft = Offset(sx + 6f, 6f))
                                    }

                                    // Horizontal grid + Simulated Price Scale Axis
                                    val steps = 6
                                    for (j in 0..steps) {
                                        val y = size.height * (0.06f + 0.88f * j / steps)
                                        drawLine(grid.copy(alpha = 0.35f), Offset(0f, y), Offset(plotW, y), 1f)
                                        val price = exercise.priceHigh - (exercise.priceHigh - exercise.priceLow) * (j.toDouble() / steps)
                                        val fmt = "%.${exercise.decimals}f".format(price)
                                        val pLbl = textMeasurer.measure(
                                            fmt,
                                            TextStyle(fontFamily = JetBrainsMono, fontSize = 8.5.sp, color = muted)
                                        )
                                        drawText(pLbl, topLeft = Offset(plotW + 5f, (y - pLbl.size.height / 2f).coerceIn(0f, size.height - pLbl.size.height)))
                                    }
                                    // Right axis border
                                    drawLine(muted.copy(alpha = 0.35f), Offset(plotW, 0f), Offset(plotW, size.height), 1.2f)

                                    // Dense realistic candles (42–48 bars)
                                    val total = exercise.candles.size.toFloat()
                                    val slotW = plotW / total
                                    val bodyW = (slotW * 0.60f).coerceAtLeast(3.5f)
                                    exercise.candles.take(visibleCandles).forEachIndexed { idx, c ->
                                        val cx = slotW * idx + slotW / 2f
                                        val col = if (c.c <= c.o) bull else bear
                                        drawLine(col, Offset(cx, size.height * c.h), Offset(cx, size.height * c.l), 1.7f, cap = StrokeCap.Round)
                                        val top = minOf(c.o, c.c) * size.height
                                        val h = (abs(c.o - c.c) * size.height).coerceAtLeast(2.2f)
                                        drawRect(col, Offset(cx - bodyW / 2f, top), Size(bodyW, h))
                                    }

                                    // Active price dashed line & badge on latest revealed bar
                                    val last = exercise.candles.getOrNull((visibleCandles - 1).coerceAtLeast(0))
                                    if (last != null) {
                                        val lastY = size.height * last.c
                                        val activeCol = if (last.c <= last.o) bull else bear
                                        drawLine(activeCol.copy(alpha = 0.75f), Offset(0f, lastY), Offset(plotW, lastY), 1.4f, pathEffect = dash)
                                        val livePrice = exercise.priceHigh - (exercise.priceHigh - exercise.priceLow) * ((last.c - 0.06f) / 0.88f).coerceIn(0f, 1f)
                                        val liveStr = "%.${exercise.decimals}f".format(livePrice)
                                        val liveLbl = textMeasurer.measure(
                                            liveStr,
                                            TextStyle(fontFamily = JetBrainsMono, fontSize = 8.5.sp, color = Color(0xFF070A0F), fontWeight = FontWeight.Bold)
                                        )
                                        val boxTop = (lastY - liveLbl.size.height / 2f - 2f).coerceIn(0f, size.height - liveLbl.size.height - 4f)
                                        drawRect(activeCol, Offset(plotW + 1f, boxTop), Size(axisW - 2f, liveLbl.size.height + 4f))
                                        drawText(liveLbl, topLeft = Offset(plotW + 4f, boxTop + 2f))
                                    }
                                }

                                // Saved drawings
                                savedAnnotations.forEach { ann ->
                                    drawLabAnnotation(ann, cyan, amber, bull, textMeasurer)
                                }

                                // Active drag preview
                                val s = dragStart
                                val e = dragEnd
                                if (s != null && e != null && size.width > 0 && size.height > 0) {
                                    val preview = ChartAnnotationEntity(
                                        scenarioId = activeScenarioId,
                                        title = "",
                                        toolType = activeTool.id,
                                        x1 = (s.x / size.width).coerceIn(0f, 1f),
                                        y1 = (s.y / size.height).coerceIn(0f, 1f),
                                        x2 = (e.x / size.width).coerceIn(0f, 1f),
                                        y2 = (e.y / size.height).coerceIn(0f, 1f),
                                        label = activeTool.label
                                    )
                                    drawLabAnnotation(preview, cyan, amber, bull, textMeasurer)
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1.18f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(paper)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp))
                    ) {
                        if (activeTool == LabTool.VIEW) {
                            ZoomPanContainer(
                                resetKey = activeScenarioId,
                                modifier = Modifier.fillMaxSize(),
                                maxScale = 5f,
                                labelHint = "Pinch or +/- to inspect wicks"
                            ) {
                                drawContent()
                            }
                        } else {
                            drawContent()
                            Surface(
                                color = Color(0xCC0B0E14),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = if (activeTool == LabTool.TEXT) "TAP TO NOTE • $visibleCandles/${exercise.candles.size}"
                                    else "DRAG ${activeTool.label.uppercase()} • $visibleCandles/${exercise.candles.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // Replay & Undo/Clear Controls (+1 / +5 / Auto / Reset / Undo / Clear)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (importedBitmap == null) {
                            Button(
                                onClick = {
                                    autoPlay = false
                                    if (visibleCandles < exercise.candles.size) visibleCandles++
                                },
                                enabled = visibleCandles < exercise.candles.size,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("lab_reveal_next")
                            ) {
                                Icon(Icons.Filled.SkipNext, contentDescription = null)
                                Text("+1")
                            }
                            OutlinedButton(
                                onClick = {
                                    autoPlay = false
                                    visibleCandles = (visibleCandles + 5).coerceAtMost(exercise.candles.size)
                                },
                                enabled = visibleCandles < exercise.candles.size,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.FastForward, contentDescription = null)
                                Text("+5")
                            }
                            OutlinedButton(
                                onClick = {
                                    if (visibleCandles >= exercise.candles.size) visibleCandles = exercise.initialVisible
                                    autoPlay = !autoPlay
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Text(if (autoPlay) "Stop" else "Play")
                            }
                            OutlinedButton(
                                onClick = {
                                    autoPlay = false
                                    visibleCandles = exercise.initialVisible
                                },
                                modifier = Modifier.testTag("lab_reset_bars")
                            ) {
                                Icon(Icons.Filled.Refresh, contentDescription = "Reset future candles")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { savedAnnotations.lastOrNull()?.let { academyVm.deleteAnnotation(it) } },
                            enabled = savedAnnotations.isNotEmpty(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lab_undo")
                        ) {
                            Icon(Icons.Filled.Undo, contentDescription = null)
                            Text(" Undo Drawing")
                        }
                        OutlinedButton(
                            onClick = { academyVm.clearAnnotations(activeScenarioId) },
                            enabled = savedAnnotations.isNotEmpty(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("lab_clear")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = null)
                            Text(" Clear All")
                        }
                    }
                }

                // Task + Toggleable Spoiler Explanation (OFF by default for real difficulty!)
                item {
                    SectionCard(title = "[${exercise.difficulty}] ${exercise.title} • ${exercise.pairLabel}") {
                        Text(
                            if (importedBitmap != null) "Draw trendlines, S/R levels, Fibs, zone boxes, and text notes directly over your uploaded screenshot."
                            else exercise.taskPrompt,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (importedBitmap == null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Show Solution Hint / Breakdown", style = MaterialTheme.typography.bodySmall)
                                Switch(
                                    checked = showSpoilerHint,
                                    onCheckedChange = { showSpoilerHint = it },
                                    modifier = Modifier.testTag("lab_spoiler_switch")
                                )
                            }
                            if (showSpoilerHint) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = exercise.spoilerNote,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            "Simulated practice price action (${exercise.candles.size} dense bars with noise, dojis & fakeout wicks) — not live broker quotes.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (showOriginalCompare && linkedLesson != null) {
                    item {
                        SectionCard(title = "Original Source Reference • ${linkedLesson.lesson.imageId}") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.3f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White)
                            ) {
                                SafeChartImage(
                                    drawableResId = linkedLesson.lesson.drawableResId,
                                    contentDescription = linkedLesson.lesson.title,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Text(linkedLesson.lesson.title, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }

    pendingTextOffset?.let { pt ->
        AlertDialog(
            onDismissRequest = { pendingTextOffset = null },
            title = { Text("Add Chart Note") },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    label = { Text("Label (e.g., Sweep, Inducement, MSS)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (noteDraft.isNotBlank()) {
                        academyVm.addAnnotation(
                            scenarioId = activeScenarioId,
                            title = if (importedBitmap != null) "Imported Chart" else exercise.title,
                            toolType = LabTool.TEXT.id,
                            x1 = pt.x,
                            y1 = pt.y,
                            x2 = pt.x,
                            y2 = pt.y,
                            label = noteDraft
                        )
                    }
                    pendingTextOffset = null
                }) { Text("Place") }
            },
            dismissButton = {
                TextButton(onClick = { pendingTextOffset = null }) { Text("Cancel") }
            }
        )
    }
}

private fun DrawScope.drawLabAnnotation(
    ann: ChartAnnotationEntity,
    cyan: Color,
    amber: Color,
    bull: Color,
    tm: TextMeasurer
) {
    val dash = PathEffect.dashPathEffect(floatArrayOf(9f, 7f), 0f)
    val p1 = Offset(ann.x1 * size.width, ann.y1 * size.height)
    val p2 = Offset(ann.x2 * size.width, ann.y2 * size.height)
    when (ann.toolType) {
        LabTool.TRENDLINE.id -> {
            drawLine(cyan, p1, p2, strokeWidth = 3.2f, cap = StrokeCap.Round)
            drawCircle(cyan, radius = 5.5f, center = p1)
            drawCircle(cyan, radius = 5.5f, center = p2)
        }
        LabTool.HLINE.id -> {
            drawLine(amber, Offset(0f, p1.y), Offset(size.width, p1.y), strokeWidth = 2.6f, pathEffect = dash)
        }
        LabTool.RECT.id -> {
            val l = minOf(p1.x, p2.x)
            val t = minOf(p1.y, p2.y)
            val w = abs(p2.x - p1.x).coerceAtLeast(6f)
            val h = abs(p2.y - p1.y).coerceAtLeast(6f)
            drawRect(bull.copy(alpha = 0.20f), Offset(l, t), Size(w, h))
            drawRect(bull, Offset(l, t), Size(w, h), style = Stroke(2.0f))
        }
        LabTool.FIB.id -> {
            val levels = listOf(0f to "0.0", 0.382f to "0.382", 0.5f to "0.50", 0.618f to "0.618", 0.786f to "0.786", 1f to "1.0")
            val xStart = minOf(p1.x, p2.x)
            val xEnd = maxOf(p1.x, p2.x).coerceAtLeast(xStart + size.width * 0.22f)
            levels.forEach { (ratio, label) ->
                val y = p1.y + (p2.y - p1.y) * ratio
                val col = if (ratio == 0.5f || ratio == 0.618f) amber else cyan
                drawLine(col, Offset(xStart, y), Offset(xEnd, y), strokeWidth = 1.8f, pathEffect = dash)
                val measured = tm.measure(label, TextStyle(fontFamily = JetBrainsMono, fontSize = 8.5.sp, color = col, fontWeight = FontWeight.SemiBold))
                drawText(measured, topLeft = Offset((xStart + 4f).coerceIn(0f, size.width - measured.size.width), (y - measured.size.height).coerceAtLeast(0f)))
            }
        }
        LabTool.TEXT.id -> {
            val measured = tm.measure(
                ann.label.ifBlank { "Note" },
                TextStyle(fontFamily = JetBrainsMono, fontSize = 10.sp, color = amber, fontWeight = FontWeight.Bold)
            )
            val left = p1.x.coerceIn(0f, (size.width - measured.size.width - 8f).coerceAtLeast(0f))
            val top = p1.y.coerceIn(0f, (size.height - measured.size.height - 4f).coerceAtLeast(0f))
            drawRect(Color(0xCC0B0E14), Offset(left - 4f, top - 2f), Size(measured.size.width + 8f, measured.size.height + 4f))
            drawText(measured, topLeft = Offset(left, top))
        }
    }
}

private suspend fun decodeScaledLabBitmap(context: Context, uri: Uri, maxEdge: Int): Bitmap? = withContext(Dispatchers.IO) {
    try {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        var sample = 1
        while (max(opts.outWidth / sample, opts.outHeight / sample) > maxEdge * 2) sample *= 2
        val bmp = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return@withContext null
        val dim = max(bmp.width, bmp.height)
        if (dim > maxEdge) {
            val s = maxEdge.toFloat() / dim.toFloat()
            Bitmap.createScaledBitmap(bmp, (bmp.width * s).toInt().coerceAtLeast(1), (bmp.height * s).toInt().coerceAtLeast(1), true)
        } else bmp
    } catch (_: Exception) {
        null
    }
}
