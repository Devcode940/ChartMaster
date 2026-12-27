package com.aistudio.chartmaster.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CandlestickChart
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Route
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun AcademyHubScreen(
    journalCount: Int,
    customStrategyCount: Int,
    quizAttempts: Int,
    onOpenStrategies: () -> Unit,
    onOpenStrategyBuilder: () -> Unit,
    onOpenChartLab: () -> Unit,
    onOpenAdvancedTa: () -> Unit,
    onOpenMultiTimeframe: () -> Unit,
    onOpenFundamentals: () -> Unit,
    onOpenRiskAcademy: () -> Unit,
    onOpenKnowledgeGraph: () -> Unit,
    onOpenLearningPaths: () -> Unit,
    onOpenQuizzes: () -> Unit,
    onOpenReplay: () -> Unit,
    onOpenCompare: () -> Unit,
    onOpenBacktesting: () -> Unit,
    onOpenTradeJournal: () -> Unit,
    onOpenGlossary: () -> Unit,
    onOpenLiquidityPuzzles: () -> Unit,
    onOpenAiTutor: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenBookmarks: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "BEYOND THE CANDLES",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "AI Forex Academy",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "20 strategies, Chart Laboratory, Strategy Builder, Knowledge Graph, Fundamentals, Risk Math & Backtesting.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Quick shortcuts to Textbook views
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompactShortcutPill("Categories", Icons.Filled.Category, onOpenCategories, Modifier.weight(1f).testTag("academy_shortcut_categories"))
                    CompactShortcutPill("Search", Icons.Filled.Search, onOpenSearch, Modifier.weight(1f).testTag("academy_shortcut_search"))
                    CompactShortcutPill("Saved", Icons.Filled.Bookmark, onOpenBookmarks, Modifier.weight(1f).testTag("academy_shortcut_saved"))
                }
            }

            item {
                com.aistudio.chartmaster.ui.components.MarketStructureVisualGallery()
            }

            item {
                Text(
                    text = "Academies & Curriculum",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            item {
                AcademyHubCard(
                    title = "Strategy Academy",
                    subtitle = "All 20 Forex strategies with 4 approaches, 4 visual examples, invalidation rules & accuracy checks.",
                    badge = "20 STRATEGIES",
                    icon = Icons.Filled.TrendingUp,
                    onClick = onOpenStrategies,
                    testTag = "academy_card_strategies"
                )
            }
            item {
                AcademyHubCard(
                    title = "Advanced Technical Analysis",
                    subtitle = "Market Structure, SMC, ICT (OTE, PO3, Kill Zones), RSI, MACD, ATR, EMA & VWAP.",
                    badge = "25 TOPICS",
                    icon = Icons.Filled.CandlestickChart,
                    onClick = onOpenAdvancedTa,
                    testTag = "academy_card_advanced_ta"
                )
            }
            item {
                AcademyHubCard(
                    title = "Multi-Timeframe Analysis",
                    subtitle = "Full top-down workflow from Monthly down to 1-Minute, including conflicting-timeframe rules.",
                    badge = "8 TIMEFRAMES",
                    icon = Icons.Filled.Schedule,
                    onClick = onOpenMultiTimeframe,
                    testTag = "academy_card_mtf"
                )
            }
            item {
                AcademyHubCard(
                    title = "Fundamental Analysis",
                    subtitle = "Rates, CPI/NFP, central banks, correlations, spread/slippage, sessions & Gold.",
                    badge = "6 MODULES",
                    icon = Icons.Filled.Public,
                    onClick = onOpenFundamentals,
                    testTag = "academy_card_fundamentals"
                )
            }
            item {
                AcademyHubCard(
                    title = "Risk Management Academy",
                    subtitle = "Interactive Position Size & Drawdown Calculator plus 10 survival principles.",
                    badge = "CALC + 10",
                    icon = Icons.Filled.Shield,
                    onClick = onOpenRiskAcademy,
                    testTag = "academy_card_risk"
                )
            }
            item {
                AcademyHubCard(
                    title = "Forex Knowledge Graph",
                    subtitle = "Interactive prerequisite flow connecting Liquidity → MSS → Displacement → FVG → Risk.",
                    badge = "16 NODES",
                    icon = Icons.Filled.AccountTree,
                    onClick = onOpenKnowledgeGraph,
                    testTag = "academy_card_kg"
                )
            }
            item {
                AcademyHubCard(
                    title = "Learning Paths",
                    subtitle = "Beginner, Intermediate & Advanced roadmaps linked directly to lessons and strategies.",
                    badge = "3 LEVELS",
                    icon = Icons.Filled.Route,
                    onClick = onOpenLearningPaths,
                    testTag = "academy_card_paths"
                )
            }

            item {
                Text(
                    text = "Labs, Builders & Analytics",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            item {
                AcademyHubCard(
                    title = "Interactive Chart Laboratory",
                    subtitle = "Draw Trendlines, H-Lines, Fibs, Zones & Notes; replay bars or import screenshots.",
                    badge = "DRAW + SAVE",
                    icon = Icons.Filled.Draw,
                    onClick = onOpenChartLab,
                    testTag = "academy_card_chart_lab"
                )
            }
            item {
                AcademyHubCard(
                    title = "Liquidity Sweep Puzzle Labs",
                    subtitle = "Master identifying false breakouts, stop hunts, EQH/EQL raids, and institutional order blocks.",
                    badge = "4 PUZZLES",
                    icon = Icons.Filled.Shield,
                    onClick = onOpenLiquidityPuzzles,
                    testTag = "academy_card_liquidity_puzzles"
                )
            }
            item {
                AcademyHubCard(
                    title = "Strategy Builder",
                    subtitle = "Combine structure, liquidity, zones, Fib, indicators & risk with conflict checklist.",
                    badge = "$customStrategyCount SAVED",
                    icon = Icons.Filled.Build,
                    onClick = onOpenStrategyBuilder,
                    testTag = "academy_card_builder"
                )
            }
            item {
                AcademyHubCard(
                    title = "Backtesting & Equity Curve",
                    subtitle = "Simulated samples with win rate, expectancy, profit factor, max DD & equity curve.",
                    badge = "SIMULATED",
                    icon = Icons.Filled.EditNote,
                    onClick = onOpenBacktesting,
                    testTag = "academy_card_backtesting"
                )
            }
            item {
                AcademyHubCard(
                    title = "Trade Journal",
                    subtitle = "Separate log for actual/paper trades with R-multiple stats and emotional notes.",
                    badge = "$journalCount TOTAL",
                    icon = Icons.Filled.MenuBook,
                    onClick = onOpenTradeJournal,
                    testTag = "academy_card_trade_journal"
                )
            }
            item {
                AcademyHubCard(
                    title = "Interactive Quizzes",
                    subtitle = "Chart Identification, Candlestick Recognition & Pattern Challenge with saved history.",
                    badge = if (quizAttempts > 0) "$quizAttempts RUNS" else "3 TRACKS",
                    icon = Icons.Filled.Quiz,
                    onClick = onOpenQuizzes,
                    testTag = "academy_card_quizzes"
                )
            }
            item {
                AcademyHubCard(
                    title = "Historical Chart Replay",
                    subtitle = "Quick step-by-step candle-reveal drills for spotting confirmation vs failure.",
                    badge = "DRILLS",
                    icon = Icons.Filled.PlayCircle,
                    onClick = onOpenReplay,
                    testTag = "academy_card_replay"
                )
            }
            item {
                AcademyHubCard(
                    title = "Strategy Comparison",
                    subtitle = "Compare any two of the 20 strategies side-by-side across rules, stops & mistakes.",
                    badge = "SIDE-BY-SIDE",
                    icon = Icons.Filled.CompareArrows,
                    onClick = onOpenCompare,
                    testTag = "academy_card_compare"
                )
            }
            item {
                AcademyHubCard(
                    title = "AI Chart Tutor",
                    subtitle = "Upload a chart screenshot for structured facts, scenarios & lesson recommendations.",
                    badge = "VISION AI",
                    icon = Icons.Filled.AutoAwesome,
                    onClick = onOpenAiTutor,
                    testTag = "academy_card_ai_tutor"
                )
            }
            item {
                AcademyHubCard(
                    title = "Searchable Forex Glossary",
                    subtitle = "28 concise definitions covering structure, SMC, patterns, candlesticks & risk.",
                    badge = "28 TERMS",
                    icon = Icons.Filled.MenuBook,
                    onClick = onOpenGlossary,
                    testTag = "academy_card_glossary"
                )
            }

            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Info,
                            contentDescription = "Accuracy notice",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Educational platform only — no trade signals, bots, or guaranteed returns. Simulated reconstructions and backtests are separated from verified market records.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun CompactShortcutPill(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun AcademyHubCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .padding(10.dp)
                        .size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open $title",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
