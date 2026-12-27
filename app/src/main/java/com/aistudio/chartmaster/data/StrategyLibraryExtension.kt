package com.aistudio.chartmaster.data

internal object StrategyLibraryExtension {
    val extra: List<StrategyModule> = listOf(
        StrategyModule(
            id = "strat_tl_breakout",
            number = 13,
            title = "Trendline Breakout",
            tag = "Price Action",
            renderKey = "RESISTANCE_CHANNEL",
            linkedLessonIds = listOf("BTC-007", "BTC-012", "BTC-013"),
            explanation = "Monitors multi-touch diagonal trendlines framing an orderly move; when price closes decisively across the line with momentum, it evaluates a shift in short-term directional control.",
            marketConditions = "Clean diagonal swings displaying at least three aligned touch points before decelerating into the trendline.",
            requiredConcepts = listOf("Diagonal Trendlines", "Touch Validation", "Breakout Close", "Retest Confirmation"),
            setupIdentification = listOf("Connect at least 3 clean swing highs (falling) or swing lows (rising).", "Confirm candles are compressing closer to the line rather than bouncing vigorously."),
            entryMethodology = listOf("Wait for a full-body closing candle beyond the trendline, ideally followed by a brief retest holding the broken line."),
            confirmationConditions = listOf("Decisive close outside trendline plus break of the most recent minor swing high/low."),
            invalidationConditions = listOf("Immediate snapback closing firmly back inside the prior trend channel."),
            stopLossPrinciples = "Place logical stop behind the pullback swing prior to the trendline break or on the opposite side of the retest wick.",
            takeProfitMethodology = "Prior swing origin of the broken diagonal leg or major horizontal S/R boundary.",
            riskRewardAnalysis = "Angle sensitivity matters — overly steep trendlines break repeatedly with poor follow-through.",
            commonMistakes = listOf("Redrawing diagonal lines continuously after every wick poke.", "Treating shallow two-touch lines as major structural breaks."),
            fourApproaches = listOf(
                "Structural" to "3+ aligned swing pivots establishing a sloping dynamic boundary prior to closing breach.",
                "Bullish" to "Close and hold above a falling resistance trendline alongside a Higher Low.",
                "Bearish" to "Close and hold beneath a rising support trendline alongside a Lower High.",
                "Trading" to "Pair diagonal breaks with horizontal S/R or Supply/Demand rather than relying on lines alone."
            ),
            caseStudyNote = "Linked reference cases: BTC-007 (Hammer + Trendline Break), BTC-012 (Channel Break), and BTC-013 (Channel & Zone Retest).",
            practiceExercise = "Inspect BTC-012 and trace where the corrective rising channel breaks compared to the horizontal resistance band.",
            accuracy = acc(
                "Sloping swing highs and lows visually frame momentum corridors on candlestick charts.",
                "Require 3+ clean touches, full-body close outside, and structural follow-through.",
                "A broken diagonal suggests slowing momentum, though sideways consolidation often follows instead of reversal.",
                "Hypothetical R:R projections assume clean fills and omit spread spikes during sharp breaks.",
                "No verified profitability statistics included; log independent observations in Backtesting."
            )
        ),
        StrategyModule(
            id = "strat_double_tb",
            number = 14,
            title = "Double Top and Double Bottom",
            tag = "Reversal",
            renderKey = "DOUBLE_TOP_DIV",
            linkedLessonIds = listOf("BTC-004", "BTC-006"),
            explanation = "Classic two-test reversal formations (M-top / W-bottom) showing failure to sustain progress past a horizontal extreme, confirmed strictly when the intervening central neckline breaks.",
            marketConditions = "Extended directional swings encountering established higher-timeframe Support or Resistance.",
            requiredConcepts = listOf("Neckline", "Equal Highs / Lows", "Momentum Divergence", "Break & Retest"),
            setupIdentification = listOf("Confirm a clear prior trend arriving at a notable zone.", "Identify Peak/Trough 1, the central swing (Neckline), and Peak/Trough 2 failing to extend cleanly."),
            entryMethodology = listOf("Evaluate entries on decisive Neckline break-and-retest rather than prematurely fading Peak 2."),
            confirmationConditions = listOf("Full-body candle closing past the Neckline; optional oscillator divergence adds context only."),
            invalidationConditions = listOf("Sustained candle close beyond the outer extreme of Peak 2 / Trough 2."),
            stopLossPrinciples = "Logical stop lies beyond Peak 2 (Double Top) or Trough 2 (Double Bottom) plus spread buffer.",
            takeProfitMethodology = "Opposing structural levels or measured height conceptual projection from Neckline.",
            riskRewardAnalysis = "Waiting for Neckline retest reduces fakeout exposure relative to calling tops early, though stop distance must stay controlled.",
            commonMistakes = listOf("Calling every sideways M/W consolidation a confirmed reversal before the Neckline breaks.", "Relying solely on RSI divergence without price structure confirmation."),
            fourApproaches = listOf(
                "Structural" to "Prior Trend → Extreme 1 → Central Neckline → Extreme 2 → Neckline Break.",
                "Bullish" to "Double Bottom (W) holding Support and reclaiming the central Neckline upward.",
                "Bearish" to "Double Top (M) rejecting Resistance and closing cleanly beneath the central Neckline.",
                "Trading" to "Watch for liquidity sweeps on Peak/Trough 2 that rapidly close back inside range."
            ),
            caseStudyNote = "Linked reference cases: BTC-004 (Double Top + Bearish Divergence) and BTC-006 (Three Valley Support Variation).",
            practiceExercise = "Open BTC-004 and identify why Top 2 is weaker structurally even though price briefly prints higher.",
            accuracy = acc(
                "Double tests visually appear frequently at horizontal boundaries across FX pairs.",
                "No setup exists until the central Neckline breaks decisively.",
                "Divergence suggests waning rate-of-change, never guaranteed reversal.",
                "Measured-move height targets are conceptual estimates, not reliable price promises.",
                "No verified return statistics are bundled in this textbook."
            )
        ),
        StrategyModule(
            id = "strat_hs",
            number = 15,
            title = "Head and Shoulders",
            tag = "Reversal",
            renderKey = "HS_DISTRIBUTION",
            linkedLessonIds = listOf("BTC-001", "BTC-018"),
            explanation = "Three-swing distribution (top) or accumulation (inverse bottom) formation mapping a shift from trend continuation to lower highs / higher lows around a shared Neckline.",
            marketConditions = "Mature trends transitioning through distribution (top) or basing accumulation (bottom).",
            requiredConcepts = listOf("Left Shoulder / Head / Right Shoulder", "Neckline", "Distribution Phase", "Volume / Momentum Shift"),
            setupIdentification = listOf("Locate Left Shoulder, more extreme Head, and Right Shoulder failing to reach the Head.", "Connect intervening swing troughs/peaks to establish the Neckline."),
            entryMethodology = listOf("Wait for a closing break of the Neckline and subsequent underside/topside retest hold."),
            confirmationConditions = listOf("Decisive close beyond Neckline followed by weak corrective pullback respecting it."),
            invalidationConditions = listOf("Price closing past the Right Shoulder invalidates standard tight structure; past the Head cancels completely."),
            stopLossPrinciples = "Place stop beyond the Right Shoulder extreme (with spread buffer) rather than moving it if invalidated.",
            takeProfitMethodology = "Prior consolidation shelves or opposing HTF liquidity pools.",
            riskRewardAnalysis = "Clear structural shoulder landmarks help define objective invalidation distance.",
            commonMistakes = listOf("Forcing H&S labels onto tiny 3-candle noise inside ranges.", "Shorting the Right Shoulder prematurely before Neckline loss."),
            fourApproaches = listOf(
                "Structural" to "LS → Head (exhaustion) → RS (structural failure) → Neckline breakdown/breakout.",
                "Bullish" to "Inverse H&S bottoming sequence turning Lower Lows into a Higher Low RS.",
                "Bearish" to "Standard H&S topping sequence turning Higher Highs into a Lower High RS.",
                "Trading" to "Expect occasional slanted necklines and distribution ledges before expansion (see BTC-001)."
            ),
            caseStudyNote = "Linked reference cases: BTC-001 (H&S + Distribution) and BTC-018 (Inverse H&S).",
            practiceExercise = "Compare BTC-001 and BTC-018 side by side to practice reading both flat and slightly sloped necklines.",
            accuracy = acc(
                "Three-swing exhaustion clusters are visually recognizable classic transition structures.",
                "Require clear prior trend, distinct Right Shoulder failure, and Neckline closing break.",
                "Often marks transition from trend to range or reversal — not always immediate straight-line drops.",
                "Hypothetical measured heights do not account for intervening HTF S/R shelves.",
                "No verified win-rate claims are supplied."
            )
        ),
        StrategyModule(
            id = "strat_ma_pullback",
            number = 16,
            title = "Moving Average Pullback",
            tag = "Indicators",
            renderKey = "DOWNTREND_CONFLUENCE",
            linkedLessonIds = listOf("BTC-003", "BTC-010"),
            explanation = "Uses a dynamic Exponential Moving Average (e.g., 20 EMA or 50 EMA) strictly as a visual trend filter and pullback guide alongside horizontal structure and price action.",
            marketConditions = "Orderly trending pairs cleanly respecting the slope of the moving average without whipping back and forth across it.",
            requiredConcepts = listOf("EMA Slope & Separation", "Dynamic S/R", "Price Action Rejection", "Avoid Flat Ranges"),
            setupIdentification = listOf("Confirm steady EMA slope aligned with HH/HL or LH/LL market structure.", "Wait for controlled pullback returning toward the EMA band."),
            entryMethodology = listOf("Enter only when a rejection candle or LTF structure shift leaves the EMA zone aligned with trend."),
            confirmationConditions = listOf("Strong candle close back in the dominant EMA direction overlapping prior S/R."),
            invalidationConditions = listOf("Repeated full-body closes slicing decisively past the EMA and prior swing."),
            stopLossPrinciples = "Anchor stop past the structural pullback swing (not merely 2 pips past the lagging EMA line).",
            takeProfitMethodology = "Prior trend extreme high/low or trailing beneath newly printed HL/LH swings.",
            riskRewardAnalysis = "EMAs are lagging math averages — they perform well in smooth trends and whipsaw relentlessly in flat ranges.",
            commonMistakes = listOf("Using moving average crossovers blindly in sideways chop.", "Treating a moving average as an unbreakable wall instead of a dynamic reference."),
            fourApproaches = listOf(
                "Structural" to "EMA slope quantifies average closing price velocity relative to recent candles.",
                "Bullish" to "Price above rising EMA; buy pullback rejections aligned with Higher Lows.",
                "Bearish" to "Price below falling EMA; sell pullback rejections aligned with Lower Highs.",
                "Trading" to "Stand aside immediately when the EMA flattens horizontally through price bars."
            ),
            caseStudyNote = "Pair with structure lessons BTC-003 and BTC-010. Note: no indicator screenshots are fabricated inside existing lessons.",
            practiceExercise = "Check how a horizontal range breaks down moving-average pullback logic by logging range vs trend conditions.",
            accuracy = acc(
                "Moving averages mathematically smooth historical closing prices; they cannot predict future shocks.",
                "Filter for clear slope + structural HH/HL or LH/LL + candle confirmation.",
                "Pullbacks near dynamic averages reflect mean reversion within active directional flow.",
                "Parameter choices (20/50/200 EMA) vary across regimes and risk curve-fitting if over-optimized.",
                "No verified performance stats included."
            )
        ),
        StrategyModule(
            id = "strat_rsi_div",
            number = 17,
            title = "RSI Divergence",
            tag = "Indicators",
            renderKey = "DOUBLE_TOP_DIV",
            linkedLessonIds = listOf("BTC-004", "BTC-001"),
            explanation = "Compares swing extremes on price against the Relative Strength Index (RSI) to spot weakening momentum — used strictly as an alert supporting structural confirmation.",
            marketConditions = "Extended waves entering major HTF Supply, Demand, S/R, or liquidity sweep regions.",
            requiredConcepts = listOf("Regular Divergence", "Hidden Divergence", "Momentum Exhaustion", "Structure Confirmation"),
            setupIdentification = listOf("Bullish regular: Price prints Lower Low while RSI prints Higher Low.", "Bearish regular: Price prints Higher High while RSI prints Lower High."),
            entryMethodology = listOf("Treat divergence strictly as a heads-up; enter only after CHoCH/MSS or Neckline breakdown confirms price agreed."),
            confirmationConditions = listOf("Price closes beyond the minor structural pivot separating the two divergent extremes."),
            invalidationConditions = listOf("Strong breakout momentum erasing the divergence as RSI pushes steeply to new extremes."),
            stopLossPrinciples = "Place stop beyond the divergent swing extreme with normal volatility buffer.",
            takeProfitMethodology = "Prior equilibrium range midpoint or opposing S/R band.",
            riskRewardAnalysis = "RSI can remain 'overbought/oversold' and print triple divergence during relentless macro trends.",
            commonMistakes = listOf("Shorting solely because RSI crossed above 70.", "Ignoring dominant higher-timeframe trend force."),
            fourApproaches = listOf(
                "Structural" to "Contrasting swing-extreme slope between price chart and oscillator sub-window.",
                "Bullish" to "Regular bullish divergence at HTF Support / SSL sweep, followed by upward MSS.",
                "Bearish" to "Regular bearish divergence at HTF Resistance / BSL sweep, followed by downward MSS.",
                "Trading" to "Pair with classic patterns (Double Top in BTC-004) to confirm slowing velocity."
            ),
            caseStudyNote = "Linked reference case: BTC-004 (Double Top with Bearish Divergence).",
            practiceExercise = "Inspect BTC-004 and describe why divergence is the warning while the Neckline break is the trigger.",
            accuracy = acc(
                "RSI mathematically compares recent average gains vs losses over a fixed lookback period.",
                "Never trigger entries off RSI thresholds alone — require price-structure confirmation.",
                "Divergence measures decelerating rate of change, not guaranteed reversal timing.",
                "Backtesting across trending vs ranging markets reveals stark regime sensitivity.",
                "No verified profitability claims supplied."
            )
        ),
        StrategyModule(
            id = "strat_macd",
            number = 18,
            title = "MACD Confirmation",
            tag = "Indicators",
            renderKey = "SR_FLIP",
            linkedLessonIds = listOf("BTC-004", "BTC-011"),
            explanation = "Uses MACD line, signal line, and histogram shifts as a secondary momentum filter confirming whether a structural breakout or pullback shift carries genuine expansion.",
            marketConditions = "Post-consolidation breakouts and swing transitions requiring momentum-shift confirmation.",
            requiredConcepts = listOf("MACD Line & Signal", "Histogram Expansion", "Zero-Line Context", "Lag Awareness"),
            setupIdentification = listOf("Mark the primary price-action setup first (S/R break, trendline, or OB).", "Observe whether MACD histogram is expanding with or diverging against the break."),
            entryMethodology = listOf("Enter on confirmed price-structure break/retest supported by expanding MACD histogram in the same direction."),
            confirmationConditions = listOf("Price closes beyond key boundary while histogram shifts across zero or expands cleanly."),
            invalidationConditions = listOf("Price fails back inside range even if a lagging crossover briefly appeared."),
            stopLossPrinciples = "Anchor stop to price structure (never MACD crossover reversal alone, which lags heavily).",
            takeProfitMethodology = "Predetermined structural S/R zones or opposing liquidity pools.",
            riskRewardAnalysis = "Because MACD derives from two EMAs, waiting for crossovers adds lag — lowering fakeouts sometimes while entering later.",
            commonMistakes = listOf("Taking every MACD signal crossover in a tight sideways market.", "Using MACD without checking raw candlestick structure first."),
            fourApproaches = listOf(
                "Structural" to "EMA-spread oscillator measuring convergence/divergence of fast vs slow momentum.",
                "Bullish" to "Bullish breakout + histogram lifting above zero with higher troughs.",
                "Bearish" to "Bearish breakdown + histogram dropping below zero with lower peaks.",
                "Trading" to "Use exclusively as a secondary confirmation lens — price remains primary."
            ),
            caseStudyNote = "Conceptual companion to BTC-011 (Breakout Retest) and BTC-004 (Divergence).",
            practiceExercise = "Journal 5 sample charts noting whether MACD histogram confirmed or contradicted the breakout close.",
            accuracy = acc(
                "MACD is a lagging derivative of price closing values (typically 12/26/9 EMA settings).",
                "Prioritize horizontal price structure and use MACD solely for secondary momentum context.",
                "Histogram contraction signals slowing velocity, not automatic reversal.",
                "Default settings are conventions, not magic parameters.",
                "No verified return data included."
            )
        ),
        StrategyModule(
            id = "strat_liq_rev",
            number = 19,
            title = "Liquidity-Based Reversal",
            tag = "Liquidity",
            renderKey = "NY_LIQUIDITY_GRAB",
            linkedLessonIds = listOf("BTC-014", "BTC-016", "BTC-021"),
            explanation = "Centers strictly on major external swing highs/lows, prior day/week extremes, and clustered Equal Highs/Lows where sudden stop-runs exhaust into institutional counter-flow.",
            marketConditions = "High-liquidity FX opens (London / New York) targeting clean untouched prior session or daily extremes.",
            requiredConcepts = listOf("Prior Day High/Low", "External vs Internal Liquidity", "Sweep Wick", "Displacement Back Inside"),
            setupIdentification = listOf("Mark untouched PDH/PDL, PWH/PWL, or prominent EQH/EQL.", "Wait for rapid excursion piercing the level followed by immediate wick refusal."),
            entryMethodology = listOf("Enter on LTF MSS + -IFVG/-BPR/OB retracement pointing back toward opposing internal liquidity."),
            confirmationConditions = listOf("Candle body closes swiftly back inside the prior range followed by energetic opposite displacement."),
            invalidationConditions = listOf("Clean acceptance (multiple candle bodies holding outside the raided extreme)."),
            stopLossPrinciples = "Place stop strictly beyond the liquidity raid extreme wick.",
            takeProfitMethodology = "Internal opposing equilibrium or untouched liquidity pool on the opposite side of the dealing range.",
            riskRewardAnalysis = "Clear sweep wicks produce compact invalidation; runaway news catalysts can slice straight through pools.",
            commonMistakes = listOf("Stepping in front of high-impact CPI/NFP news spikes expecting an instant fade.", "Confusing a clean trending breakout with a liquidity sweep."),
            fourApproaches = listOf(
                "Structural" to "Untouched Pool → Raid Spike → Reclaim Inside → Counter Displacement.",
                "Bullish" to "Sell-side raid below PDL/EQL reclaiming rapidly into upward MSS.",
                "Bearish" to "Buy-side raid above PDH/EQH rejecting sharply into downward MSS.",
                "Trading" to "Check calendar timing so macro news releases don't turn sweeps into runaway trends."
            ),
            caseStudyNote = "Linked reference cases: BTC-014, BTC-016, and BTC-021.",
            practiceExercise = "Zoom into BTC-016 and trace: BSL sweep → -RB → -IFVG → -OB → target pool.",
            accuracy = acc(
                "Stop orders mathematically cluster around obvious prior highs and lows.",
                "Require sweep + reclaim + displacement before treating any pierce as a reversal.",
                "Not every breakout is a trap — genuine fundamental repricing produces real acceptance.",
                "Whipsaw volatility near opens widens spreads dramatically.",
                "No verified performance statistics included."
            )
        ),
        StrategyModule(
            id = "strat_pa_confirm",
            number = 20,
            title = "Price Action Confirmation",
            tag = "Price Action",
            renderKey = "HAMMER",
            linkedLessonIds = listOf("BTC-007", "BTC-015", "BTC-019"),
            explanation = "Wait-and-verify methodology reading raw candlestick anatomy (Hammers, Dragonfly Dojis, Engulfing bars, pin rejections) ONLY at pre-defined key structural zones.",
            marketConditions = "Price arriving directly into a pre-mapped HTF S/R zone, Demand/Supply base, or converging wedge boundary.",
            requiredConcepts = listOf("Hammer / Pin Bars", "Dragonfly Doji", "Engulfing Close", "Location Over Pattern"),
            setupIdentification = listOf("Map a significant zone FIRST — ignore candlesticks floating in empty mid-range space.", "Wait for bar completion (never act on unfinished live wicks)."),
            entryMethodology = listOf("Enter on close of confirmed rejection candle or small break of its confirmation high/low."),
            confirmationConditions = listOf("Completed rejection wick at zone followed by follow-through body in the expected direction."),
            invalidationConditions = listOf("Break past the extreme rejection wick of the signal candle."),
            stopLossPrinciples = "Place logical stop directly past the signal candle wick extreme or enclosing zone edge.",
            takeProfitMethodology = "Nearest opposing structural barrier or range midpoint.",
            riskRewardAnalysis = "Clear single-candle invalidation simplifies R-multiple math, though lower-timeframe wicks get retested frequently.",
            commonMistakes = listOf("Trading every Hammer found mid-trend with zero structural location.", "Entering 30 seconds before a candle closes."),
            fourApproaches = listOf(
                "Structural" to "Evaluating OHLC open-to-close narrative revealing intrabar buyer/seller control.",
                "Bullish" to "Bullish Hammer, Dragonfly Doji, or Bullish Engulfing closing off Support/Demand.",
                "Bearish" to "Shooting Star, Gravestone Doji, or Bearish Engulfing closing off Resistance/Supply.",
                "Trading" to "Combine wick rejection with micro-trendline break (as shown in BTC-007 and BTC-019)."
            ),
            caseStudyNote = "Linked reference cases: BTC-007 (Hammer), BTC-015 (Dragonfly Doji), and BTC-019 (Falling Wedge + Hammer).",
            practiceExercise = "Compare BTC-007 and BTC-015 and explain how close location distinguishes a Hammer from a Dragonfly Doji.",
            accuracy = acc(
                "OHLC candlesticks objectively record the opening, high, low, and closing transaction boundaries.",
                "Location + candle close + follow-through must align before evaluating a setup.",
                "Long rejection wicks suggest intrabar refusal but do not prevent secondary sweeps.",
                "Intraday noise generates frequent wick shapes on 1m–5m charts.",
                "No verified profitability data is supplied."
            )
        )
    )

    private fun acc(o: String, r: String, i: String, h: String, v: String) =
        EducationalAccuracy(o, r, i, h, v)
}
