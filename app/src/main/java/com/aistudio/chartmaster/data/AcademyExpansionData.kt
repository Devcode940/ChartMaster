package com.aistudio.chartmaster.data

data class KnowledgeNode(
    val id: String,
    val title: String,
    val cluster: String,
    val summary: String,
    val prerequisites: List<String>,
    val nextConcepts: List<String>,
    val linkedLessonIds: List<String>,
    val linkedStrategyIds: List<String>
)

object AcademyExpansionData {
    // 10 additional ICT + Indicator technical analysis modules (complementing the 15 in AcademyContentData)
    val extraTaTopics: List<AcademyTopic> = listOf(
        AcademyTopic("ict_dealing", "Dealing Range & PD Arrays", "ICT", "Framing the active high-to-low leg to separate Premium sells from Discount buys.", listOf(
            "Dealing Range: Defined between a validated swing high and swing low following liquidity sweep and break.",
            "PD Arrays: Ordered zones including OB, Breaker, FVG, Mitigation Block, and Rejection Block inside the range."
        )),
        AcademyTopic("ict_ote", "Optimal Trade Entry (OTE)", "ICT", "Deep Fibonacci retracement pocket (0.618–0.786, centered near 0.705) evaluated only with structure.", listOf(
            "Never use OTE blindly — align with Discount/Premium, unmitigated OB/FVG, and session timing."
        )),
        AcademyTopic("ict_killzones", "ICT Kill Zones", "ICT", "High-activity intraday time windows around London and New York opens.", listOf(
            "Volatility and spread activity expand sharply during session transitions.",
            "Time-of-day filters help avoid low-liquidity midday drift."
        )),
        AcademyTopic("ict_po3", "Power of Three (PO3 / AMD)", "ICT", "Conceptual intraday cycle: Accumulation → Manipulation → Distribution.", listOf(
            "Accumulation: Tight sideways consolidation near the opening price.",
            "Manipulation (Judas Swing): Brief fake move sweeping liquidity opposite to eventual expansion.",
            "Distribution: Primary directional leg following the sweep."
        )),
        AcademyTopic("ict_mitigation_b", "Mitigation Blocks", "ICT", "Failed swing structure where price returns to clear underwater positions without sweeping liquidity first.", listOf(
            "Differs from a Breaker Block: a Mitigation Block does NOT raid the prior high/low before reversing."
        )),
        AcademyTopic("ind_rsi", "RSI (Relative Strength Index)", "INDICATORS", "Bounded momentum oscillator (0–100) comparing average recent gains vs losses.", listOf(
            "Highlights momentum divergence and overextension — NOT a standalone buy/sell switch.",
            "Can stay above 70 or below 30 throughout strong macro trends."
        )),
        AcademyTopic("ind_macd", "MACD", "INDICATORS", "Trend-momentum derivative tracking the spread between fast and slow EMAs.", listOf(
            "MACD Line, Signal Line, and Histogram assist with momentum shifts but lag raw price."
        )),
        AcademyTopic("ind_atr", "ATR (Average True Range)", "INDICATORS", "Volatility measure tracking average candle range including gaps.", listOf(
            "Useful for sizing realistic stop-loss buffers and recognizing quiet squeeze vs volatile regimes."
        )),
        AcademyTopic("ind_ema", "EMA (Exponential Moving Average)", "INDICATORS", "Weighted moving average giving greater emphasis to recent closes.", listOf(
            "Useful as a slope/trend filter; whipsaws heavily inside flat sideways markets."
        )),
        AcademyTopic("ind_vwap", "VWAP & Trendlines/Channels", "INDICATORS", "Intraday volume-weighted benchmark alongside diagonal boundary frameworks.", listOf(
            "Spot FX is decentralized, so broker tick-volume VWAP represents feed activity rather than global exchange flow.",
            "Channels combine parallel diagonal rails framing orderly corrective moves (see BTC-012, BTC-013)."
        ))
    )

    // Complete 8-timeframe list (Monthly down to 1-Minute)
    val fullMtfGuides: List<TimeframeGuide> = listOf(
        TimeframeGuide("Monthly (MN)", "Secular Context", "Multi-year highs/lows, major macro S/R regions, secular trend direction.", "Provides big-picture awareness; rarely changes intraday."),
        TimeframeGuide("Weekly (W1)", "Macro Bias", "Weekly candle expansion/rejection, key institutional swing pools.", "Frames major weekly draws and multi-week ranges."),
        TimeframeGuide("Daily (D1)", "Primary Direction", "Daily BOS/CHoCH, Supply/Demand bases, PDH/PDL liquidity targets.", "Core reference anchor for swing and intraday narrative."),
        TimeframeGuide("4-Hour (4H)", "Swing Structure & POIs", "Intermediate trends, clean Order Blocks, FVGs, wedges, H&S formations.", "Connects daily macro context to actionable session zones."),
        TimeframeGuide("1-Hour (1H)", "Session Framing", "Asian/London ranges, channels, S/R flips, refined 4H POIs.", "Aligns price location with active trading session windows."),
        TimeframeGuide("15-Minute (15m)", "Setup Refinement", "Pattern breaks, tight bases, early CHoCH/MSS confirmation.", "Inspect only after price interacts with a higher-timeframe zone."),
        TimeframeGuide("5-Minute (5m)", "Execution Timing", "Session liquidity sweeps, -BPR/-IFVG mitigation, micro structure shifts.", "Higher noise and spread impact; sync with 1H/4H candle context."),
        TimeframeGuide("1-Minute (1m)", "Micro Precision (High Noise)", "Very short-term liquidity raids and immediate displacement.", "Highest whipsaw/spread sensitivity — NOT required for valid setups; beginners should usually avoid.")
    )

    // Fundamental Analysis Academy (Section 14)
    val fundamentalTopics: List<AcademyTopic> = listOf(
        AcademyTopic("fa_calendar", "Economic Calendar Concepts", "MACRO", "Scheduled macro releases that frequently expand volatility and widen spreads.", listOf(
            "High-impact events: central-bank rate decisions, CPI inflation, NFP jobs, GDP prints.",
            "This offline app intentionally avoids displaying fabricated live dates — verify live schedules via an official economic calendar."
        )),
        AcademyTopic("fa_rates", "Interest Rates & Central Banks", "POLICY", "Relative interest-rate expectations are a primary long-term driver of currency valuation.", listOf(
            "Hawkish stance (higher/tighter rates) often supports a currency; dovish stance often weighs on it.",
            "Markets price expectations ahead of decisions — surprises drive the sharpest swings."
        )),
        AcademyTopic("fa_inflation", "Inflation & Employment Reports", "DATA", "CPI, PCE, and payroll reports shape central-bank policy outlooks.", listOf(
            "Unexpected inflation surges can reprice rate expectations rapidly within seconds.",
            "Avoid executing tight technical stops right across major scheduled announcements."
        )),
        AcademyTopic("fa_strength", "Currency Strength & Correlations", "FX MECHANICS", "Understanding which base/quote currency drives movement and which pairs move together.", listOf(
            "Positive correlation example: EURUSD & GBPUSD often move broadly in similar directions.",
            "Inverse correlation example: EURUSD & USDCHF historically often shift oppositely.",
            "Correlations drift over time — opening correlated pairs quietly doubles your effective risk!"
        )),
        AcademyTopic("fa_spread", "Spread, Slippage & Sessions", "EXECUTION", "Real-world friction factors often omitted in clean textbook diagrams.", listOf(
            "Spreads widen dramatically during daily rollover and major news releases.",
            "Stop orders execute at the next available price — slippage can exceed planned 1R risk during gaps."
        )),
        AcademyTopic("fa_gold", "Gold (XAUUSD) & Major Pairs", "INSTRUMENTS", "Comparing temperament differences across major liquid markets.", listOf(
            "EURUSD / GBPUSD: Deep liquidity during London & NY overlaps.",
            "XAUUSD (Gold): Higher average volatility, reactive to real yields, USD strength, and risk sentiment.",
            "Adjust position size using exact pip/tick value rather than copying FX lot sizes blindly."
        ))
    )

    // Interactive Forex Knowledge Graph (Section 13)
    val knowledgeGraph: List<KnowledgeNode> = listOf(
        KnowledgeNode(
            id = "kg_structure",
            title = "Market Structure",
            cluster = "Foundation",
            summary = "HH/HL (uptrend) and LH/LL (downtrend) swing sequence defining directional control.",
            prerequisites = emptyList(),
            nextConcepts = listOf("kg_bos", "kg_sr", "kg_liquidity"),
            linkedLessonIds = listOf("BTC-003", "BTC-010"),
            linkedStrategyIds = listOf("strat_trend_pb", "strat_mtf")
        ),
        KnowledgeNode(
            id = "kg_sr",
            title = "Support & Resistance",
            cluster = "Foundation",
            summary = "Horizontal reaction zones acting as floors, ceilings, and role-flip levels.",
            prerequisites = emptyList(),
            nextConcepts = listOf("kg_breakout", "kg_sd", "kg_candlesticks"),
            linkedLessonIds = listOf("BTC-006", "BTC-011", "BTC-012"),
            linkedStrategyIds = listOf("strat_sr", "strat_range", "strat_breakout_retest")
        ),
        KnowledgeNode(
            id = "kg_candlesticks",
            title = "Candlestick Psychology",
            cluster = "Foundation",
            summary = "OHLC wick vs body anatomy revealing intrabar rejection and conviction.",
            prerequisites = listOf("kg_sr"),
            nextConcepts = listOf("kg_confirm"),
            linkedLessonIds = listOf("BTC-007", "BTC-015", "BTC-019"),
            linkedStrategyIds = listOf("strat_pa_confirm")
        ),
        KnowledgeNode(
            id = "kg_liquidity",
            title = "Liquidity Pools (BSL/SSL)",
            cluster = "Smart Money",
            summary = "Resting stop orders clustered above EQH/swing highs and below EQL/swing lows.",
            prerequisites = listOf("kg_structure"),
            nextConcepts = listOf("kg_sweep"),
            linkedLessonIds = listOf("BTC-014", "BTC-021"),
            linkedStrategyIds = listOf("strat_liq_rev", "strat_asian_london")
        ),
        KnowledgeNode(
            id = "kg_sweep",
            title = "Liquidity Sweep",
            cluster = "Smart Money",
            summary = "Brief raid piercing a swing extreme to trigger stops before snapping back inside.",
            prerequisites = listOf("kg_liquidity"),
            nextConcepts = listOf("kg_mss"),
            linkedLessonIds = listOf("BTC-014", "BTC-016", "BTC-021"),
            linkedStrategyIds = listOf("strat_liq_mss", "strat_liq_rev")
        ),
        KnowledgeNode(
            id = "kg_bos",
            title = "Break of Structure (BOS)",
            cluster = "Foundation",
            summary = "Decisive close beyond a prior trend swing confirming continuation.",
            prerequisites = listOf("kg_structure"),
            nextConcepts = listOf("kg_disp", "kg_ob", "kg_fib"),
            linkedLessonIds = listOf("BTC-020", "BTC-009"),
            linkedStrategyIds = listOf("strat_trend_pb", "strat_ob_fvg")
        ),
        KnowledgeNode(
            id = "kg_mss",
            title = "Market Structure Shift (MSS)",
            cluster = "Smart Money",
            summary = "Forceful internal swing break after a sweep signaling potential reversal.",
            prerequisites = listOf("kg_sweep"),
            nextConcepts = listOf("kg_disp"),
            linkedLessonIds = listOf("BTC-016", "BTC-021"),
            linkedStrategyIds = listOf("strat_liq_mss")
        ),
        KnowledgeNode(
            id = "kg_disp",
            title = "Displacement",
            cluster = "Smart Money",
            summary = "High-momentum wide-body candles confirming urgent directional intent.",
            prerequisites = listOf("kg_bos", "kg_mss"),
            nextConcepts = listOf("kg_fvg", "kg_ob"),
            linkedLessonIds = listOf("BTC-016", "BTC-020"),
            linkedStrategyIds = listOf("strat_momentum", "strat_ob_fvg")
        ),
        KnowledgeNode(
            id = "kg_fvg",
            title = "Fair Value Gap (FVG)",
            cluster = "Smart Money",
            summary = "3-candle imbalance zone left by rapid displacement with no wick overlap.",
            prerequisites = listOf("kg_disp"),
            nextConcepts = listOf("kg_retrace"),
            linkedLessonIds = listOf("BTC-014", "BTC-016", "BTC-020"),
            linkedStrategyIds = listOf("strat_ob_fvg")
        ),
        KnowledgeNode(
            id = "kg_ob",
            title = "Order Blocks & Breakers",
            cluster = "Smart Money",
            summary = "Last opposing candle before displacement; failed OBs become Breaker Blocks.",
            prerequisites = listOf("kg_disp"),
            nextConcepts = listOf("kg_retrace", "kg_fib"),
            linkedLessonIds = listOf("BTC-009", "BTC-016", "BTC-021"),
            linkedStrategyIds = listOf("strat_ob_fvg")
        ),
        KnowledgeNode(
            id = "kg_sd",
            title = "Supply & Demand",
            cluster = "Core Zones",
            summary = "Fresh consolidation bases preceding explosive imbalances.",
            prerequisites = listOf("kg_sr"),
            nextConcepts = listOf("kg_retrace"),
            linkedLessonIds = listOf("BTC-002", "BTC-003"),
            linkedStrategyIds = listOf("strat_sd")
        ),
        KnowledgeNode(
            id = "kg_fib",
            title = "Fibonacci & PD Arrays",
            cluster = "Confluence",
            summary = "0.50 equilibrium splitting Discount (<50%) from Premium (>50%).",
            prerequisites = listOf("kg_bos", "kg_ob"),
            nextConcepts = listOf("kg_retrace"),
            linkedLessonIds = listOf("BTC-005", "BTC-009"),
            linkedStrategyIds = listOf("strat_fib")
        ),
        KnowledgeNode(
            id = "kg_breakout",
            title = "Breakout & Retest",
            cluster = "Core Zones",
            summary = "Decisive close outside boundary followed by role-flip retest hold.",
            prerequisites = listOf("kg_sr"),
            nextConcepts = listOf("kg_confirm"),
            linkedLessonIds = listOf("BTC-011", "BTC-013"),
            linkedStrategyIds = listOf("strat_breakout_retest", "strat_tl_breakout")
        ),
        KnowledgeNode(
            id = "kg_retrace",
            title = "Retracement / Mitigation",
            cluster = "Execution",
            summary = "Orderly pullback revisiting an unmitigated OB, FVG, S/D, or Fib confluence.",
            prerequisites = listOf("kg_fvg", "kg_ob", "kg_sd", "kg_fib"),
            nextConcepts = listOf("kg_confirm"),
            linkedLessonIds = listOf("BTC-009", "BTC-014", "BTC-020"),
            linkedStrategyIds = listOf("strat_ob_fvg", "strat_liq_mss")
        ),
        KnowledgeNode(
            id = "kg_confirm",
            title = "Entry Confirmation",
            cluster = "Execution",
            summary = "Completed rejection bar, LTF MSS, or neckline close proving buyer/seller reaction.",
            prerequisites = listOf("kg_retrace", "kg_candlesticks", "kg_breakout"),
            nextConcepts = listOf("kg_risk"),
            linkedLessonIds = listOf("BTC-001", "BTC-004", "BTC-018"),
            linkedStrategyIds = listOf("strat_pa_confirm", "strat_reversal", "strat_double_tb", "strat_hs")
        ),
        KnowledgeNode(
            id = "kg_risk",
            title = "Risk Management",
            cluster = "Survival",
            summary = "Fixed % risk sizing, invalidation-based stops, drawdown caps, and journaling.",
            prerequisites = listOf("kg_confirm"),
            nextConcepts = emptyList(),
            linkedLessonIds = listOf("BTC-001", "BTC-010"),
            linkedStrategyIds = listOf("strat_mtf")
        )
    )
}
