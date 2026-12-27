package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.db.CustomStrategyEntity
import com.example.ui.components.SectionCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrategyBuilderScreen(
    savedStrategies: List<CustomStrategyEntity>,
    onSave: (CustomStrategyEntity) -> Unit,
    onDelete: (CustomStrategyEntity) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var name by remember { mutableStateOf("") }
    var direction by remember { mutableStateOf("Bullish") }
    var structure by remember { mutableStateOf("BOS / HH-HL") }
    var liquidity by remember { mutableStateOf("SSL Sweep") }
    var zone by remember { mutableStateOf("Discount OB + FVG") }
    var fib by remember { mutableStateOf("0.50–0.618") }
    var confirm by remember { mutableStateOf("LTF MSS") }
    var indicator by remember { mutableStateOf("None (Price Action)") }
    var timeframe by remember { mutableStateOf("4H / 15m") }
    var entryRules by remember { mutableStateOf("Wait for pullback into zone + confirmation close.") }
    var exitRules by remember { mutableStateOf("Target opposing untouched liquidity pool.") }
    var invalidation by remember { mutableStateOf("Full candle close past sweep extreme / OB distal edge.") }
    var riskPct by remember { mutableStateOf("1.0") }
    var minRR by remember { mutableStateOf("2.0") }

    // Honest confluence agreement / conflict analysis (NOT proof of profitability!)
    val agreeing = remember(direction, structure, liquidity, zone, confirm) {
        val list = mutableListOf<String>()
        if (direction == "Bullish" && "HH-HL" in structure) list += "Direction aligns with HH/HL structure."
        if (direction == "Bearish" && "LH-LL" in structure) list += "Direction aligns with LH/LL structure."
        if (direction == "Bullish" && "SSL" in liquidity) list += "Bullish bias aligns with Sell-Side Liquidity sweep."
        if (direction == "Bearish" && "BSL" in liquidity) list += "Bearish bias aligns with Buy-Side Liquidity sweep."
        if (direction == "Bullish" && "Discount" in zone) list += "Discount zone matches bullish pricing."
        if (direction == "Bearish" && "Premium" in zone) list += "Premium zone matches bearish pricing."
        if (confirm != "None") list += "Includes explicit entry confirmation ($confirm)."
        list
    }
    val conflicts = remember(direction, structure, liquidity, zone, confirm) {
        val list = mutableListOf<String>()
        if (direction == "Bullish" && "LH-LL" in structure) list += "Conflict: Bullish bias against LH/LL downtrend."
        if (direction == "Bearish" && "HH-HL" in structure) list += "Conflict: Bearish bias against HH/HL uptrend."
        if (direction == "Bullish" && "BSL" in liquidity) list += "Caution: Buying right after a BSL sweep often faces reversal."
        if (direction == "Bearish" && "SSL" in liquidity) list += "Caution: Selling right after an SSL sweep often bounces."
        if (direction == "Bullish" && "Premium" in zone) list += "Pricing conflict: Looking for longs in Premium (>50%)."
        if (direction == "Bearish" && "Discount" in zone) list += "Pricing conflict: Looking for shorts in Discount (<50%)."
        if (confirm == "None") list += "Missing explicit confirmation trigger."
        list
    }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text("Strategy Builder", style = MaterialTheme.typography.titleMedium)
                    Text("Build, check conflicts & save locally", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("builder_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SectionCard(title = "Define Strategy Rules") {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Strategy Name") },
                            placeholder = { Text("e.g., NY Sweep + Discount OB") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("builder_name_input")
                        )
                        ChipSelector("Market Direction", listOf("Bullish", "Bearish", "Range"), direction) { direction = it }
                        ChipSelector("Market Structure", listOf("BOS / HH-HL", "BOS / LH-LL", "MSS Shift", "Horizontal Range"), structure) { structure = it }
                        ChipSelector("Liquidity", listOf("SSL Sweep", "BSL Sweep", "EQH/EQL Raid", "None"), liquidity) { liquidity = it }
                        ChipSelector("Zone (OB / FVG / S/R)", listOf("Discount OB + FVG", "Premium OB + FVG", "S/R Flip Zone", "Supply / Demand"), zone) { zone = it }
                        ChipSelector("Fibonacci", listOf("0.50–0.618", "0.705 OTE", "None"), fib) { fib = it }
                        ChipSelector("Confirmation", listOf("LTF MSS", "Rejection Candle", "Neckline Close", "None"), confirm) { confirm = it }
                        ChipSelector("Indicator Filter", listOf("None (Price Action)", "20/50 EMA Slope", "RSI Divergence", "MACD Histogram"), indicator) { indicator = it }
                        ChipSelector("Timeframe Stack", listOf("D1 / 4H / 15m", "4H / 15m", "1H / 5m", "W1 / D1"), timeframe) { timeframe = it }

                        OutlinedTextField(value = entryRules, onValueChange = { entryRules = it }, label = { Text("Explicit Entry Rule") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = exitRules, onValueChange = { exitRules = it }, label = { Text("Take-Profit / Exit Rule") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = invalidation, onValueChange = { invalidation = it }, label = { Text("Invalidation Condition") }, modifier = Modifier.fillMaxWidth())

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = riskPct,
                                onValueChange = { riskPct = it },
                                label = { Text("Max Risk %") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = minRR,
                                onValueChange = { minRR = it },
                                label = { Text("Min R:R") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Live Confluence Checklist
                item {
                    SectionCard(title = "Confluence & Conflict Checklist") {
                        agreeing.forEach { msg ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(msg, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        conflicts.forEach { msg ->
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                Text(msg, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text(
                            "Note: Confluence count checks internal rule alignment only — it is NOT proof of profitability. Backtest independently before risking capital.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                onSave(
                                    CustomStrategyEntity(
                                        name = name.trim().ifBlank { "$direction $structure" },
                                        marketDirection = direction,
                                        structureRule = structure,
                                        liquidityRule = liquidity,
                                        zoneRule = zone,
                                        fibRule = fib,
                                        confirmationRule = confirm,
                                        indicatorRule = indicator,
                                        timeframeRule = timeframe,
                                        entryRules = entryRules.trim(),
                                        exitRules = exitRules.trim(),
                                        invalidationRules = invalidation.trim(),
                                        riskPercent = riskPct.toDoubleOrNull()?.coerceIn(0.05, 10.0) ?: 1.0,
                                        minRR = minRR.toDoubleOrNull()?.coerceIn(0.5, 20.0) ?: 2.0
                                    )
                                )
                                name = ""
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("builder_save_button")
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null)
                            Text(" Save Custom Strategy")
                        }
                    }
                }

                // Saved Strategies
                if (savedStrategies.isNotEmpty()) {
                    item {
                        Text("Saved Custom Strategies (${savedStrategies.size})", style = MaterialTheme.typography.titleMedium)
                    }
                    items(savedStrategies, key = { it.id }) { strat ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(strat.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { onDelete(strat) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete custom strategy")
                                    }
                                }
                                Text("${strat.marketDirection} • ${strat.timeframeRule} • Risk ${strat.riskPercent}% • Min 1:${strat.minRR}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Text("Rules: ${strat.structureRule} + ${strat.liquidityRule} + ${strat.zoneRule} + ${strat.confirmationRule}", style = MaterialTheme.typography.bodySmall)
                                Text("Invalidation: ${strat.invalidationRules}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
private fun ChipSelector(
    label: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            options.forEach { opt ->
                FilterChip(
                    selected = selected == opt,
                    onClick = { onSelect(opt) },
                    label = { Text(opt, maxLines = 1) }
                )
            }
        }
    }
}
