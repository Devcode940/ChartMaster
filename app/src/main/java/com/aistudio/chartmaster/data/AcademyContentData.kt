package com.aistudio.chartmaster.data

data class AcademyTopic(
    val id: String,
    val title: String,
    val badge: String,
    val summary: String,
    val bullets: List<String>
)

data class TimeframeGuide(
    val label: String,
    val role: String,
    val focus: String,
    val howToAlign: String
)

data class GlossaryEntry(
    val term: String,
    val category: String,
    val definition: String
)

data class LearningPathStage(
    val level: String,
    val subtitle: String,
    val lessonIds: List<String>,
    val strategyIds: List<String>,
    val milestones: List<String>
)

object AcademyContentData {
    val advancedTaTopics: List<AcademyTopic> = listOf(
        AcademyTopic("ta_bos", "BOS, CHoCH & MSS", "STRUCTURE", "Three distinct structural breaks distinguishing trend continuation from potential reversal.", listOf(
            "BOS (Break of Structure): Close beyond a prior swing high (uptrend) or low (downtrend) confirming continuation.",
            "CHoCH (Change of Character): Earliest warning break of a minor counter-trend swing signaling momentum shift.",
            "MSS (Market Structure Shift): Aggressive displacement breaking structure after a liquidity sweep."
        )),
        AcademyTopic("ta_swings", "HH, HL, LH & LL", "STRUCTURE", "The foundational swing vocabulary defining every market trend.", listOf(
            "Uptrend: Sequence of Higher Highs (HH) and Higher Lows (HL).",
            "Downtrend: Sequence of Lower Highs (LH) and Lower Lows (LL).",
            "Range: Sideways highs and lows without sustained directional progress."
        )),
        AcademyTopic("ta_liq", "Buy-Side & Sell-Side Liquidity", "LIQUIDITY", "Pools of resting stop orders clustered above swing highs and below swing lows.", listOf(
            "BSL (Buy-Side Liquidity): Buy stops sitting above obvious highs (short sellers' stops + breakout buys).",
            "SSL (Sell-Side Liquidity): Sell stops sitting beneath obvious lows.",
            "Large players often need opposing liquidity pools to fill size."
        )),
        AcademyTopic("ta_eq", "Equal Highs & Equal Lows", "LIQUIDITY", "Visibly flat double/triple highs (EQH) or lows (EQL) acting as high-visibility liquidity magnets.", listOf(
            "Retail often labels EQH as 'unbreakable resistance', clustering stops right above it.",
            "Sharp spikes clearing EQH/EQL often reverse rapidly back inside range."
        )),
        AcademyTopic("ta_sweeps", "Liquidity Sweeps", "LIQUIDITY", "A brief excursion past a swing extreme to trigger resting orders followed by immediate reclaim.", listOf(
            "Usually prints an elongated wick closing back inside the prior boundary.",
            "Confirm reversal intent only after displacement and structure shift follow."
        )),
        AcademyTopic("ta_ob_bb", "Order Blocks & Breaker Blocks", "SMC", "Institutional footprints left by forceful directional departures.", listOf(
            "Order Block (OB): Last opposing candle before strong displacement breaking structure.",
            "Breaker Block (BB): A failed Order Block that price slices straight through and later retests from the opposite side."
        )),
        AcademyTopic("ta_fvg", "Fair Value Gaps & Imbalances", "SMC", "Three-candle gaps where rapid price movement leaves one-sided delivery with no wick overlap.", listOf(
            "Bullish FVG: Space between Candle 1 high and Candle 3 low.",
            "Bearish FVG: Space between Candle 1 low and Candle 3 high.",
            "Inverse FVG (IFVG): A broken FVG flipping polarity to support/resist the opposite move."
        )),
        AcademyTopic("ta_pd", "Premium & Discount Zones", "LOCATION", "Range equilibrium dividing expensive upper prices from cheaper lower prices at the 50% midpoint.", listOf(
            "Discount (below 50%): Preferred analytical location for bullish retracements.",
            "Premium (above 50%): Preferred analytical location for bearish retracements."
        )),
        AcademyTopic("ta_fib", "Fibonacci Retracements & Extensions", "RATIOS", "Proportion tools anchored strictly across validated swing impulses.", listOf(
            "Common retracement zones: 0.50, 0.618, 0.705, 0.786.",
            "Extensions (-0.27, -0.618) serve as conceptual measured objectives beyond 0.00."
        )),
        AcademyTopic("ta_disp", "Displacement & Mitigation", "DELIVERY", "Two halves of clean price delivery: urgent impulse and controlled return.", listOf(
            "Displacement: Wide-bodied candles closing strongly with visible momentum and FVGs.",
            "Mitigation: Orderly pullback returning to test unmitigated OB/FVG/Supply/Demand zones."
        )),
        AcademyTopic("ta_sr", "Support & Resistance", "CORE", "Horizontal reaction bands reflecting prior buying and selling inflection zones.", listOf(
            "Treat levels as shaded zones rather than single razor-thin prices.",
            "Broken boundaries often flip function on subsequent retests."
        )),
        AcademyTopic("ta_sd", "Supply & Demand", "CORE", "Origin bases where large imbalances triggered aggressive upward or downward expansion.", listOf(
            "Fresh zones carry higher clarity than repeatedly mitigated areas.",
            "Evaluate departure speed and whether structure broke."
        )),
        AcademyTopic("ta_candle", "Candlestick Psychology", "PRICE ACTION", "Reading open-high-low-close battles between buyers and sellers inside each bar.", listOf(
            "Long lower wick (Hammer / Dragonfly Doji): Rejected selling pressure.",
            "Large full body with tiny wicks: Strong directional conviction.",
            "Tiny body with balanced wicks (Doji): Temporary equilibrium/indecision."
        )),
        AcademyTopic("ta_vol", "Volume & Volatility", "CONTEXT", "Understanding expansion versus contraction regimes.", listOf(
            "Spot FX tick volume reflects activity frequency rather than centralized exchange volume.",
            "Low-volatility squeezes frequently precede rapid directional expansion."
        )),
        AcademyTopic("ta_sessions", "Market Sessions", "TIMING", "Global liquidity cycles shaping intraday Forex movement.", listOf(
            "Asian Session: Typically lower volatility and tighter consolidation ranges.",
            "London Session: Major European liquidity arrival and frequent range breaks/sweeps.",
            "New York Session: High volatility overlap with London and US macro data catalysts."
        ))
    )

    val mtfGuides: List<TimeframeGuide> = listOf(
        TimeframeGuide("Monthly & Weekly", "Macro Direction", "Major cycle highs/lows, secular S/R bands, multi-year liquidity pools.", "Defines the overarching narrative — never expect a 5m setup to automatically reverse a Weekly impulse."),
        TimeframeGuide("Daily (D1)", "Primary Bias & Draw", "Key daily swing points, active BOS/CHoCH, major Supply/Demand zones, daily candle bodies.", "Sets primary directional expectation for the coming days and maps major target liquidity."),
        TimeframeGuide("4-Hour (4H)", "Swing Structure & POIs", "Intermediate trends, clean Order Blocks, FVGs, wedges, and Head & Shoulders formations.", "Ideal anchor for linking macro Daily narrative to intraday reaction zones."),
        TimeframeGuide("1-Hour (1H)", "Session Framing", "Intraday channels, Asian/London ranges, crisp S/R flips, and refined 4H POIs.", "Bridges swing zones to executable intraday timing during active sessions."),
        TimeframeGuide("15-Minute (15m)", "Setup Refinement", "Pattern breaks, tight supply/demand bases, early CHoCH/MSS confirmation.", "Use only AFTER price reaches your 4H or 1H zone of interest."),
        TimeframeGuide("5-Minute (5m)", "Execution Timing", "Session liquidity sweeps, exact -BPR/-IFVG mitigation, micro structure shifts.", "Highest noise & spread sensitivity — synchronize tightly with 1H/4H candle context (see BTC-021).")
    )

    val riskAcademyTopics: List<AcademyTopic> = listOf(
        AcademyTopic("rk_size", "Position Sizing", "MATHEMATICS", "Calculating lot size directly from account balance, max % risk, and stop-loss pip distance.", listOf(
            "Formula: Risk Amount = Balance × (Risk % ÷ 100).",
            "Units = Risk Amount ÷ (Stop Loss Pips × Pip Value per Lot).",
            "Never use one arbitrary fixed lot size across different stop distances."
        )),
        AcademyTopic("rk_pct", "Percentage Risk Per Trade", "PRESERVATION", "Capping each single trade's maximum downside to a small fixed slice of capital.", listOf(
            "Many learners study 0.25%–1.0% fractional risk to survive normal losing streaks.",
            "Lower risk dramatically reduces emotional decision-making."
        )),
        AcademyTopic("rk_rr", "Risk/Reward Ratios (R:R)", "EXPECTANCY", "Measuring potential reward relative to 1R of defined stop risk.", listOf(
            "1:2 R:R requires fewer winners than 1:1 to break even mathematically — ignoring spread/fees.",
            "High R:R targets are typically reached less often; win rate and R:R always trade off."
        )),
        AcademyTopic("rk_sl", "Stop-Loss Placement", "INVALIDATION", "Anchoring stops where the chart idea is objectively proven wrong — not where a loss feels painful.", listOf(
            "Never widen a stop loss to 'give a losing trade room'.",
            "Include realistic spread/volatility buffers outside exact wick extremes."
        )),
        AcademyTopic("rk_tp", "Take-Profit Planning", "EXITS", "Pre-defining logical exit zones prior to opening a trade.", listOf(
            "Anchor targets to opposing liquidity pools, S/R boundaries, or prior swing highs/lows.",
            "Decide partial exits or trailing rules before entering to eliminate improvisation."
        )),
        AcademyTopic("rk_dd", "Maximum Drawdown", "SURVIVAL", "Asymmetric math explains why deep drawdowns are brutally hard to recover from.", listOf(
            "-10% drawdown requires +11.1% gain to recover.",
            "-25% drawdown requires +33.3% gain to recover.",
            "-50% drawdown requires +100% gain just to break even."
        )),
        AcademyTopic("rk_streak", "Consecutive Losses", "PROBABILITY", "Even a legitimate strategy with a 50% historical win rate routinely hits 6–8 losses in a row.", listOf(
            "Risking 5% per trade turns a 6-loss streak into a devastating -26.5% hole.",
            "Risking 1% per trade leaves ~94.1% of capital intact."
        )),
        AcademyTopic("rk_limits", "Daily & Weekly Loss Limits", "DISCIPLINE", "Hard circuit breakers that stop emotional spirals on bad days.", listOf(
            "Example educational rule: stop trading for the day after -2R or 2 consecutive stopped setups.",
            "Review journal calmly before re-engaging next session."
        )),
        AcademyTopic("rk_cap", "Capital Preservation", "PRINCIPLE", "Your primary job is protecting account longevity so you can keep learning objectively.", listOf(
            "All strategies can fail and experience unexpected volatility regimes.",
            "Consistent survival outperforms chasing oversized lucky trades."
        )),
        AcademyTopic("rk_psych", "Trading Psychology", "MINDSET", "Recognizing fear, greed, FOMO, and revenge trading before they derail process.", listOf(
            "Journal emotions alongside setups inside the Trade Journal.",
            "Judge trade quality by rule adherence — never by the random outcome of a single trade."
        ))
    )

    val glossary: List<GlossaryEntry> = listOf(
        GlossaryEntry("BOS", "Market Structure", "Break of Structure — close past a prior swing confirming trend continuation."),
        GlossaryEntry("CHoCH", "Market Structure", "Change of Character — early minor structure break signaling momentum weakening."),
        GlossaryEntry("MSS", "Market Structure", "Market Structure Shift — forceful displacement breaking internal structure after a sweep."),
        GlossaryEntry("BSL", "Liquidity", "Buy-Side Liquidity — buy stops clustered above swing highs or equal highs."),
        GlossaryEntry("SSL", "Liquidity", "Sell-Side Liquidity — sell stops clustered below swing lows or equal lows."),
        GlossaryEntry("EQH / EQL", "Liquidity", "Equal Highs / Equal Lows — flat turning points acting as visible stop-liquidity targets."),
        GlossaryEntry("Order Block (OB)", "SMC", "Last opposite-colored candle prior to strong displacement breaking structure."),
        GlossaryEntry("Breaker Block", "SMC", "Failed Order Block breached cleanly and retested from the opposing side."),
        GlossaryEntry("FVG", "SMC", "Fair Value Gap — 3-candle price imbalance with no wick overlap between candles 1 and 3."),
        GlossaryEntry("IFVG", "SMC", "Inverse Fair Value Gap — broken FVG flipping role from support to resistance or vice versa."),
        GlossaryEntry("BPR", "SMC", "Balanced Price Range — overlapping opposite-direction FVGs creating a tight mitigation band."),
        GlossaryEntry("POI", "SMC", "Point of Interest — notable OB, FVG, or Supply/Demand zone where reaction is awaited."),
        GlossaryEntry("Rejection Block", "SMC", "Elongated wick area sweeping liquidity and showing rapid price refusal."),
        GlossaryEntry("Premium", "Pricing", "Upper half (>50%) of an impulse range — relatively expensive for buying."),
        GlossaryEntry("Discount", "Pricing", "Lower half (<50%) of an impulse range — relatively cheaper for buying."),
        GlossaryEntry("Displacement", "Price Action", "Energetic multi-candle impulse demonstrating clear directional conviction."),
        GlossaryEntry("Mitigation", "SMC", "Orderly return into an earlier OB, FVG, or Supply/Demand zone."),
        GlossaryEntry("S/R Flip", "Price Action", "Broken Support becoming Resistance, or broken Resistance becoming Support."),
        GlossaryEntry("Hammer", "Candlesticks", "Bullish rejection candle with compact upper body and long lower wick at support."),
        GlossaryEntry("Dragonfly Doji", "Candlesticks", "T-shaped candle with Open≈Close≈High and long lower wick rejecting lows."),
        GlossaryEntry("Rising Wedge", "Patterns", "Converging upward-sloping trendlines showing weakening buyer momentum."),
        GlossaryEntry("Falling Wedge", "Patterns", "Converging downward-sloping trendlines signaling fading selling pressure."),
        GlossaryEntry("AB=CD", "Harmonics", "Four-pivot harmonic structure where leg CD mirrors leg AB symmetrically."),
        GlossaryEntry("Divergence", "Momentum", "Disagreement between price swing peaks/troughs and oscillator momentum peaks/troughs."),
        GlossaryEntry("Drawdown", "Risk", "Peak-to-trough percentage decline in account equity."),
        GlossaryEntry("R-Multiple", "Risk", "Outcome expressed in multiples of initial risk unit (e.g., +2.5R win, -1R loss)."),
        GlossaryEntry("Killzone", "Sessions", "Active intraday window (e.g., London or NY open) known for higher volatility."),
        GlossaryEntry("Pip", "Basics", "Standardized minimum FX price increment (typically 0.0001 on non-JPY pairs).")
    )

    val learningPaths: List<LearningPathStage> = listOf(
        LearningPathStage(
            level = "Beginner Path",
            subtitle = "Core chart reading, S/R boundaries, candlesticks, and survival math.",
            lessonIds = listOf("BTC-007", "BTC-015", "BTC-011", "BTC-012", "BTC-006"),
            strategyIds = listOf("strat_sr", "strat_breakout_retest", "strat_trend_pb"),
            milestones = listOf("Read candle bodies vs wicks", "Draw clean horizontal S/R zones", "Calculate position size for 1% max risk")
        ),
        LearningPathStage(
            level = "Intermediate Path",
            subtitle = "Chart patterns, wedges, harmonics, Supply/Demand, and divergence confirmation.",
            lessonIds = listOf("BTC-001", "BTC-002", "BTC-003", "BTC-004", "BTC-005", "BTC-008", "BTC-017", "BTC-018", "BTC-019"),
            strategyIds = listOf("strat_sd", "strat_fib", "strat_reversal", "strat_range", "strat_momentum"),
            milestones = listOf("Separate confirmed Neckline breaks from fakeouts", "Combine Fibonacci 0.50–0.618 with structure", "Log 10+ sample charts in Backtesting Journal")
        ),
        LearningPathStage(
            level = "Advanced Path",
            subtitle = "Liquidity sweeps, SMC/ICT inefficiencies, session timing, and multi-timeframe sync.",
            lessonIds = listOf("BTC-009", "BTC-010", "BTC-013", "BTC-014", "BTC-016", "BTC-020", "BTC-021"),
            strategyIds = listOf("strat_liq_mss", "strat_ob_fvg", "strat_asian_london", "strat_mtf"),
            milestones = listOf("Align 4H candle context with 5m sweeps", "Spot -RB, -IFVG, and -BPR sequences accurately", "Complete Risk Academy & pass all 3 interactive quizzes")
        )
    )
}
