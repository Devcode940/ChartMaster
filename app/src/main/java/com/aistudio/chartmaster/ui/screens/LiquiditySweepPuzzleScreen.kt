package com.aistudio.chartmaster.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aistudio.chartmaster.ui.components.SectionCard
import com.aistudio.chartmaster.ui.theme.BearishCoral
import com.aistudio.chartmaster.ui.theme.BullishEmerald
import com.aistudio.chartmaster.ui.theme.SmartMoneyCyan
import com.aistudio.chartmaster.ui.theme.StructureAmber

data class SweepPuzzle(
    val id: String,
    val title: String,
    val difficulty: String,
    val symbol: String,
    val description: String,
    val liquidityPoolNote: String,
    val optionsLiquidity: List<String>,
    val correctLiquidityIndex: Int,
    val sweepNote: String,
    val optionsSweep: List<String>,
    val correctSweepIndex: Int,
    val mssNote: String,
    val optionsMss: List<String>,
    val correctMssIndex: Int,
    val institutionalInsight: String
)

object LiquiditySweepPuzzleData {
    val puzzles = listOf(
        SweepPuzzle(
            id = "puzzle_asia_bsl",
            title = "Asia Session Stop Hunt & BSL Raid",
            difficulty = "HARD",
            symbol = "EURUSD 15m",
            description = "Retail traders clustered sell stops and breakout buy orders right above the clean Asian Session double top. Smart money engineered a high-wick sweep before reversing.",
            liquidityPoolNote = "Identify where retail buy-side liquidity (BSL) is resting:",
            optionsLiquidity = listOf(
                "Mid-range sideways choppy equilibrium",
                "Equal Highs (EQH) resistance ceiling at 1.0925",
                "Deep session opening low"
            ),
            correctLiquidityIndex = 1,
            sweepNote = "Which candle action represents the true institutional stop hunt (inducement sweep)?",
            optionsSweep = listOf(
                "A tiny doji hesitation bar in the middle of the range",
                "A tall bullish wick piercing 18 pips above EQH that immediately closes back inside",
                "A clean breakdown candle with zero upper wick"
            ),
            correctSweepIndex = 1,
            mssNote = "What confirms the valid Market Structure Shift (MSS) after the sweep?",
            optionsMss = listOf(
                "A minor 2-pip tick downward",
                "An aggressive displacement candle breaking the internal Higher Low (HL) structure with a Fair Value Gap",
                "Crossing the 50 moving average"
            ),
            correctMssIndex = 1,
            institutionalInsight = "Institutions require resting liquidity (stops) above equal highs to fill massive short institutional orders. Once liquidity is harvested ('Turtle Soup'), price experiences rapid displacement away from the sweep zone."
        ),
        SweepPuzzle(
            id = "puzzle_london_turtle",
            title = "London Open Turtle Soup Reversal",
            difficulty = "PRO",
            symbol = "GBPUSD 5m",
            description = "At the 08:00 UTC London open, price spikes sharply into previous day high, trapping breakout traders before a violent sell-off.",
            liquidityPoolNote = "Where did retail breakout traders enter their aggressive long positions?",
            optionsLiquidity = listOf(
                "At the 50% discount equilibrium",
                "On the breakout above Asian Session High (Equal Highs / BSL)",
                "At the daily support floor"
            ),
            correctLiquidityIndex = 1,
            sweepNote = "How do you distinguish a genuine breakout from an institutional liquidity sweep?",
            optionsSweep = listOf(
                "Genuine breakouts close on their highs with expansion; sweeps leave a long rejection wick and close back inside the range",
                "Sweeps always occur on Fridays",
                "Breakouts never have volume"
            ),
            correctSweepIndex = 0,
            mssNote = "Where is the optimal entry after the sweep and bearish MSS?",
            optionsMss = listOf(
                "Chasing the market at the absolute bottom of the drop",
                "Retest of the bearish Order Block (-OB) or Fair Value Gap left during MSS displacement",
                "Waiting for the daily close"
            ),
            correctMssIndex = 1,
            institutionalInsight = "Breakout trading in tight ranges is heavily targeted by algorithmic market makers. Spotting the rejection wick and waiting for the -OB retest gives high risk-to-reward setups."
        ),
        SweepPuzzle(
            id = "puzzle_ny_eq_lows",
            title = "New York Equal Lows Squeezing",
            difficulty = "PRO",
            symbol = "XAUUSD 5m",
            description = "Gold forms pristine Equal Lows (SSL) during early New York morning. Shorts pile in expecting a breakdown.",
            liquidityPoolNote = "What type of liquidity is accumulating below the pristine Equal Lows?",
            optionsLiquidity = listOf(
                "Sell-Side Liquidity (SSL) consisting of retail long stop-losses and breakout short entries",
                "Institutional dividend yields",
                "Central bank reserves"
            ),
            correctLiquidityIndex = 0,
            sweepNote = "What happens immediately after the SSL sweep wick taps the daily demand zone?",
            optionsSweep = listOf(
                "Market closes for the weekend",
                "A sharp bullish Change of Character (CHoCH) displaces price upward, mitigating a bullish Order Block (+OB)",
                "Consolidation continues indefinitely"
            ),
            correctSweepIndex = 1,
            mssNote = "Where should the protective stop loss be placed in this sweep recovery setup?",
            optionsMss = listOf(
                "100 pips away",
                "Just beneath the extreme low of the sweep wick anomaly",
                "At the exact break-even entry"
            ),
            correctMssIndex = 1,
            institutionalInsight = "Sweeping sell-side liquidity below equal lows cleanses the books of weak retail longs and fuels institutional accumulation before a bullish markup phase."
        ),
        SweepPuzzle(
            id = "puzzle_premium_discount",
            title = "Premium Zone Sweep & Mitigation",
            difficulty = "HARD",
            symbol = "USDJPY 1H",
            description = "Price rallies into the Premium zone (>0.50 Fib) during a bearish HTF trend, sweeping minor swing highs before respecting a Daily Order Block.",
            liquidityPoolNote = "Why is selling in the Premium zone statistically favored in a bearish trend?",
            optionsLiquidity = listOf(
                "Because retail traders prefer buying high",
                "Because premium pricing (>0.50) offers banks the highest possible short auction prices while discount (<0.50) is for buying",
                "It is purely random"
            ),
            correctLiquidityIndex = 1,
            sweepNote = "What indicates that the premium sweep has successfully found institutional supply?",
            optionsSweep = listOf(
                "An unbroken green candle sequence",
                "A sharp impulsive bearish engulfing candle breaking structure (MSS) out of an unmitigated -OB",
                "Zero volume"
            ),
            correctSweepIndex = 1,
            mssNote = "What does 'Order Block Mitigation' mean in this context?",
            optionsMss = listOf(
                "Canceling pending orders",
                "Price returning to retest the originating institutional candle before continuing the primary trend",
                "Deleting chart drawings"
            ),
            correctMssIndex = 1,
            institutionalInsight = "Smart money operates in cycles of accumulation, manipulation (sweeps), and distribution. Combining Premium/Discount zones with unmitigated Order Blocks eliminates random guesswork."
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiquiditySweepPuzzleScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    var selectedPuzzleId by remember { mutableStateOf<String?>(null) }
    var currentStep by remember { mutableIntStateOf(1) }
    var selectedLiqChoice by remember { mutableStateOf<Int?>(null) }
    var selectedSweepChoice by remember { mutableStateOf<Int?>(null) }
    var selectedMssChoice by remember { mutableStateOf<Int?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showExplanation by remember { mutableStateOf(false) }

    val puzzle = remember(selectedPuzzleId) {
        LiquiditySweepPuzzleData.puzzles.firstOrNull { it.id == selectedPuzzleId }
    }

    val bg = MaterialTheme.colorScheme.background
    val surface = MaterialTheme.colorScheme.surface
    val onBg = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val bull = BullishEmerald
    val bear = BearishCoral
    val cyan = SmartMoneyCyan
    val amber = StructureAmber

    Column(modifier = modifier.fillMaxSize().background(bg)) {
        TopAppBar(
            title = {
                Text(
                    text = puzzle?.title ?: "Liquidity Sweep & Trap Labs",
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            navigationIcon = {
                IconButton(
                    onClick = {
                        if (selectedPuzzleId != null) selectedPuzzleId = null else onBack()
                    },
                    modifier = Modifier.testTag("sweep_puzzle_back")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            actions = {
                if (selectedPuzzleId != null) {
                    IconButton(
                        onClick = {
                            currentStep = 1
                            selectedLiqChoice = null
                            selectedSweepChoice = null
                            selectedMssChoice = null
                            errorMessage = null
                            showExplanation = false
                        },
                        modifier = Modifier.testTag("reset_puzzle")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Reset Puzzle")
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = bg)
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            val p = puzzle
            if (p == null) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        SectionCard(title = "Institutional Liquidity Sweep Puzzles") {
                            Text(
                                "Retail traders consistently lose by buying breakout highs and selling breakdown lows. These interactive puzzle labs train your eye to recognize institutional liquidity raids and optimal entry mitigations.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = muted
                            )
                        }
                    }
                    items(LiquiditySweepPuzzleData.puzzles) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedPuzzleId = item.id
                                    currentStep = 1
                                    selectedLiqChoice = null
                                    selectedSweepChoice = null
                                    selectedMssChoice = null
                                    errorMessage = null
                                    showExplanation = false
                                }
                                .testTag("puzzle_item_${item.id}"),
                            colors = CardDefaults.cardColors(containerColor = surface),
                            shape = RoundedCornerShape(12.dp),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = onBg,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        color = if (item.difficulty == "PRO") bear.copy(alpha = 0.15f) else amber.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = item.difficulty,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (item.difficulty == "PRO") bear else amber,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${item.symbol} • ${item.description}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = muted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.HelpOutline, contentDescription = null, tint = cyan)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Tap to launch interactive sweep analysis",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = cyan,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = surface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = p.symbol,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = cyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Step $currentStep of 3",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = muted
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = p.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = onBg
                                )
                            }
                        }
                    }

                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = surface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Simulated Institutional Price Action Schematic",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = muted,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bg)
                                        .border(1.dp, muted.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val w = size.width
                                        val h = size.height
                                        val dash = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)

                                        drawLine(muted.copy(alpha = 0.4f), Offset(0f, h * 0.5f), Offset(w, h * 0.5f), 1f, pathEffect = dash)

                                        val numCandles = 14
                                        val cw = w / numCandles
                                        val points = listOf(
                                            0.7f, 0.65f, 0.6f, 0.68f, 0.55f, 0.45f, 0.5f,
                                            0.4f, 0.28f, 0.22f, 0.15f,
                                            0.42f, 0.58f, 0.75f
                                        )
                                        points.forEachIndexed { idx, pVal ->
                                            val cx = cw * idx + cw / 2f
                                            val py = h * pVal
                                            val isGreen = idx % 2 == 0 || idx == 10
                                            val col = if (isGreen) bull else bear
                                            val wickTop = if (idx == 10) py - 35f else py - 15f
                                            val wickBot = py + 15f
                                            drawLine(col, Offset(cx, wickTop), Offset(cx, wickBot), 1.5f, cap = StrokeCap.Round)
                                            drawRect(col, Offset(cx - cw * 0.3f, py - 8f), Size(cw * 0.6f, 16f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (currentStep >= 1) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = surface),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "1. Liquidity Pool Analysis",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = onBg,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = p.liquidityPoolNote,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = muted
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    p.optionsLiquidity.forEachIndexed { idx, opt ->
                                        val isCorrectAnswer = idx == p.correctLiquidityIndex
                                        OutlinedButton(
                                            onClick = {
                                                if (selectedLiqChoice == null) {
                                                    selectedLiqChoice = idx
                                                    if (idx == p.correctLiquidityIndex) {
                                                        errorMessage = null
                                                    } else {
                                                        errorMessage = "Incorrect liquidity pool. Retail liquidity rests at equal highs/lows where stop-losses accumulate."
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .testTag("liq_opt_$idx"),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = opt,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = onBg
                                            )
                                        }
                                    }
                                    if (selectedLiqChoice == p.correctLiquidityIndex) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(
                                            onClick = { currentStep = 2; errorMessage = null },
                                            modifier = Modifier.fillMaxWidth().testTag("proceed_sweep")
                                        ) {
                                            Text("Correct! Proceed to Stop Hunt Analysis")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (currentStep >= 2) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = surface),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "2. Stop Hunt & Sweep Detection",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = onBg,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = p.sweepNote,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = muted
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    p.optionsSweep.forEachIndexed { idx, opt ->
                                        OutlinedButton(
                                            onClick = {
                                                if (selectedSweepChoice == null) {
                                                    selectedSweepChoice = idx
                                                    if (idx != p.correctSweepIndex) {
                                                        errorMessage = "Not quite. Institutional stop hunts leave rejection wicks piercing key levels before closing back inside."
                                                    } else {
                                                        errorMessage = null
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .testTag("sweep_opt_$idx"),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = opt,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = onBg
                                            )
                                        }
                                    }
                                    if (selectedSweepChoice == p.correctSweepIndex) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(
                                            onClick = { currentStep = 3; errorMessage = null },
                                            modifier = Modifier.fillMaxWidth().testTag("proceed_mss")
                                        ) {
                                            Text("Spot On! Proceed to Market Structure Shift")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (currentStep >= 3) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = surface),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = "3. Market Structure Shift & Mitigation",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = onBg,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = p.mssNote,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = muted
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    p.optionsMss.forEachIndexed { idx, opt ->
                                        OutlinedButton(
                                            onClick = {
                                                if (selectedMssChoice == null) {
                                                    selectedMssChoice = idx
                                                    if (idx == p.correctMssIndex) {
                                                        showExplanation = true
                                                    } else {
                                                        errorMessage = "Review order block mitigation principles before executing."
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                                .testTag("mss_opt_$idx"),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = opt,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = onBg
                                            )
                                        }
                                    }
                                    if (showExplanation) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Surface(
                                            color = cyan.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = cyan)
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "Puzzle Successfully Solved!",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = cyan,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = p.institutionalInsight,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = onBg
                                                )
                                                Spacer(modifier = Modifier.height(10.dp))
                                                Button(
                                                    onClick = { selectedPuzzleId = null },
                                                    modifier = Modifier.fillMaxWidth().testTag("puzzle_back_to_list")
                                                ) {
                                                    Text("Choose Another Liquidity Puzzle")
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (errorMessage != null) {
                        item {
                            Surface(
                                color = bear.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Warning, contentDescription = null, tint = bear)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = errorMessage!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = bear
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
