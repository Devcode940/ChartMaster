package com.aistudio.chartmaster.data

data class EducationalAccuracy(
    val establishedObservations: String,
    val strategyRules: String,
    val possibleInterpretations: String,
    val hypotheticalScenarios: String,
    val verifiedHistoricalResults: String
)

data class StrategyModule(
    val id: String,
    val number: Int,
    val title: String,
    val tag: String,
    val renderKey: String,
    val linkedLessonIds: List<String>,
    val explanation: String,
    val marketConditions: String,
    val requiredConcepts: List<String>,
    val setupIdentification: List<String>,
    val entryMethodology: List<String>,
    val confirmationConditions: List<String>,
    val invalidationConditions: List<String>,
    val stopLossPrinciples: String,
    val takeProfitMethodology: String,
    val riskRewardAnalysis: String,
    val commonMistakes: List<String>,
    val fourApproaches: List<Pair<String, String>>,
    val caseStudyNote: String,
    val practiceExercise: String,
    val accuracy: EducationalAccuracy
)

object StrategyLibraryData {
    val all: List<StrategyModule> = listOf(
        StrategyModule(
            id = "strat_liq_mss",
            number = 1,
            title = "Liquidity Sweep + Market Structure Shift",
            tag = "SMC / ICT",
            renderKey = "LIQUIDITY_SWEEP_OB",
            linkedLessonIds = listOf("BTC-014", "BTC-021", "BTC-016"),
            explanation = "Targets reversals occurring after price briefly raids resting stop-loss liquidity above equal highs or below equal lows and then aggressively displaces in the opposite direction, breaking internal market structure (MSS).",
            marketConditions = "Most relevant around active session transitions (London/New York) when clean prior highs or lows remain untouched.",
            requiredConcepts = listOf("BSL / SSL Liquidity", "Equal Highs / Equal Lows", "Displacement", "Market Structure Shift (MSS)", "Order Block / FVG"),
            setupIdentification = listOf("Mark obvious Equal Highs/Lows or prior session extremes.", "Wait for a sharp wick or burst raiding that boundary.", "Confirm rapid rejection back inside the prior range."),
            entryMethodology = listOf("Enter on a pullback into the FVG or Order Block formed by the displacement leg.", "Alternative conservative approach: wait for a lower-timeframe confirmation candle inside the zone."),
            confirmationConditions = listOf("Full-body candle displacement reversing away from the swept level.", "Clear close beyond the minor internal swing forming the MSS."),
            invalidationConditions = listOf("Sustained candle closes beyond the sweep extreme wick.", "Grinding drift back across the entire displacement origin."),
            stopLossPrinciples = "Place logical invalidation strictly beyond the sweep wick extreme (adjusted for normal spread buffer) without widening stops after entry.",
            takeProfitMethodology = "Target opposing untouched liquidity pools, prior session midpoint, or major higher-timeframe S/R shelves.",
            riskRewardAnalysis = "Tight invalidation at the sweep extreme can offer asymmetric hypothetical R:R, though win rate varies widely and requires real backtesting before risking capital.",
            commonMistakes = listOf("Shorting simply because price tapped a high with no MSS.", "Ignoring strong higher-timeframe trend momentum running straight through liquidity.", "Chasing mid-air candles after displacement instead of waiting for retracement."),
            fourApproaches = listOf(
                "Structural" to "Tracks the 3-step sequence: resting pool → stop raid → internal structure break (MSS).",
                "Bullish" to "Raid beneath Equal Lows (SSL), rapid reclaim, upward MSS, retest of +OB/+FVG.",
                "Bearish" to "Raid above Equal Highs (BSL), sharp drop, downward MSS, retest of -OB/-FVG.",
                "Trading" to "Combine with session timing and higher-timeframe bias; skip sweeps during surging news breakouts."
            ),
            caseStudyNote = "Linked reference cases: BTC-014 (EURUSD 5m NY Killzone -BPR) and BTC-021 (EURUSD 5m Liquidity Grab & -OB). No verified historical win-rate claims are attached.",
            practiceExercise = "Open BTC-014 and BTC-021 in the Library, zoom into the original charts, and label: (1) Liquidity Pool, (2) Sweep Extreme, (3) Displacement/MSS, and (4) Retest Zone.",
            accuracy = standardAccuracy(
                obs = "Price frequently probes obvious prior highs and lows where resting orders cluster.",
                rules = "Wait for sweep + displacement + MSS + zone mitigation before evaluating risk.",
                interp = "A fast snapback suggests resting liquidity may have been absorbed rather than fueling a genuine breakout.",
                hypo = "Hypothetical scenario: targeting opposing liquidity yields positive R:R only if stops are respected during losses.",
                verified = "No verified multi-year backtest results are included in this app. Perform independent sample logging in the Backtesting Journal."
            )
        ),
        StrategyModule(
            id = "strat_ob_fvg",
            number = 2,
            title = "Order Block + Fair Value Gap",
            tag = "SMC",
            renderKey = "BOS_POI_FVG",
            linkedLessonIds = listOf("BTC-009", "BTC-016", "BTC-020"),
            explanation = "Pairs the last opposing candle before sharp displacement (Order Block) with a 3-candle price imbalance (Fair Value Gap) to define disciplined mitigation zones inside trending legs.",
            marketConditions = "Trending markets displaying clear Break of Structure (BOS) and energetic displacement candles.",
            requiredConcepts = listOf("Order Block (OB)", "Fair Value Gap (FVG)", "Break of Structure (BOS)", "Premium & Discount Zones"),
            setupIdentification = listOf("Confirm a valid BOS creating a fresh swing extreme.", "Mark the originating opposing candle (OB) at the start of the impulse.", "Highlight any clean 3-candle gap (FVG) left directly above/below the OB."),
            entryMethodology = listOf("Wait for price to pull back into the overlapping FVG/OB pocket (ideally in Discount for longs or Premium for shorts).", "Enter on rejection candle close or LTF shift."),
            confirmationConditions = listOf("Visible slowing of pullback candles entering the overlap.", "Decisive reaction wick or engulfing departure leaving the zone."),
            invalidationConditions = listOf("Full candle close completely past the far boundary of the Order Block."),
            stopLossPrinciples = "Logical invalidation sits beyond the distal edge of the OB or the parent swing extreme.",
            takeProfitMethodology = "Plan exits at the recent BOS swing extreme or the next opposing higher-timeframe inefficiency.",
            riskRewardAnalysis = "Focusing on smaller overlapping OB+FVG zones narrows risk distance, but tight zones can also increase stop-outs during deeper pullbacks.",
            commonMistakes = listOf("Marking every red/green candle as an OB without checking displacement or BOS.", "Trading OBs sitting on the wrong side of 50% equilibrium (buying in Premium)."),
            fourApproaches = listOf(
                "Structural" to "Anatomy of a 3-candle FVG stacked adjacent to an unmitigated OB after BOS.",
                "Bullish" to "Bullish BOS, pullback below 50% into Discount +OB and +FVG, reaction higher.",
                "Bearish" to "Bearish BOS, pullback above 50% into Premium -OB and -FVG, rejection lower.",
                "Trading" to "Filter for fresh, unmitigated zones only; ignore zones already tapped multiple times."
            ),
            caseStudyNote = "Linked reference cases: BTC-009 (50% Fib + OB), BTC-016 (-RB/-IFVG/-OB), and BTC-020 (BOS+POI+FVG, currently flagged Needs Review for obscured source text).",
            practiceExercise = "Compare BTC-009 and BTC-016 side by side and explain why the Order Block sits inside Premium for bearish continuation.",
            accuracy = standardAccuracy(
                obs = "Large displacement legs often leave visible 3-candle imbalances on candlestick charts.",
                rules = "Require displacement + BOS + unmitigated OB/FVG alignment.",
                interp = "Retracements into imbalances are often interpreted as price seeking equilibrium.",
                hypo = "Hypothetical trade examples assume fills occur cleanly and omit variable broker spreads or slippage.",
                verified = "No verified profitability statistics are supplied. Test across your chosen pair and timeframe in the Backtesting Journal."
            )
        ),
        StrategyModule(
            id = "strat_breakout_retest",
            number = 3,
            title = "Breakout + Retest",
            tag = "Price Action",
            renderKey = "SR_FLIP",
            linkedLessonIds = listOf("BTC-011", "BTC-013", "BTC-008"),
            explanation = "Avoids chasing initial breakout spikes by waiting for price to close beyond a key level, return to retest the broken boundary, and confirm a Support-to-Resistance or Resistance-to-Support role flip.",
            marketConditions = "Clear horizontal ranges, triangles, or well-defined trendline channels breaking into directional expansion.",
            requiredConcepts = listOf("Horizontal S/R", "Breakout Close vs Wick", "S/R Flip", "Momentum Confirmation"),
            setupIdentification = listOf("Identify a level validated by multiple clean touches.", "Wait for a strong closing candle completely beyond the boundary.", "Watch for an orderly lower-volatility pullback toward the level."),
            entryMethodology = listOf("Enter after a rejection candle or engulfing close forms off the retested boundary."),
            confirmationConditions = listOf("Broken Support rejects rallies as Resistance (or broken Resistance holds pullbacks as Support)."),
            invalidationConditions = listOf("Price closes firmly back inside the broken range past the retest buffer."),
            stopLossPrinciples = "Place logical stop behind the opposite side of the flipped boundary zone or retest swing extreme.",
            takeProfitMethodology = "Prior measured swing projection or next major opposing horizontal level.",
            riskRewardAnalysis = "Trading the retest often improves entry location compared to chasing breakout tops, though strong breakouts sometimes depart without retesting.",
            commonMistakes = listOf("Entering on intra-candle breakout wicks prior to close.", "Treating every minor intra-range bump as a major breakout level."),
            fourApproaches = listOf(
                "Structural" to "4 stages: Established Level → Decisive Break → Pullback Retest → Role-Flip Hold.",
                "Bullish" to "Resistance breaks upward, retest holds as new Support, expansion continues higher.",
                "Bearish" to "Support breaks downward, retest caps bounce as new Resistance, drop resumes.",
                "Trading" to "Accept missed trades when price never retests rather than abandoning discipline to chase."
            ),
            caseStudyNote = "Linked reference cases: BTC-011 (Support Breakout Retest Entry) and BTC-013 (Breakout, Channel & Zone Retest).",
            practiceExercise = "Inspect Example D on BTC-011 and list two differences between a confirmed S/R flip and a range fakeout.",
            accuracy = standardAccuracy(
                obs = "Broken horizontal boundaries frequently act as reference points when revisited.",
                rules = "Wait for close outside boundary + pullback + rejection.",
                interp = "A successful retest is interpreted as former breakout resistance/support reversing roles.",
                hypo = "Hypothetical R:R estimates exclude news gap risk during high-impact announcements.",
                verified = "No verified strategy return data exists in this textbook. Log at least 30 sample observations before judging consistency."
            )
        ),
        StrategyModule(
            id = "strat_fib",
            number = 4,
            title = "Fibonacci Confluence",
            tag = "Ratios",
            renderKey = "FIB_OB",
            linkedLessonIds = listOf("BTC-009", "BTC-005"),
            explanation = "Applies Fibonacci retracement ratios (0.50, 0.618, 0.705) strictly as confluence filters overlapping horizontal structure, trendlines, or Order Blocks — never as standalone blind entries.",
            marketConditions = "Clean directional impulse swings with distinct swing High and swing Low anchor points.",
            requiredConcepts = listOf("Swing High / Low Anchoring", "0.50 Equilibrium", "0.618–0.786 Deep Retracement", "Extension Targets"),
            setupIdentification = listOf("Wait for a completed impulse leg breaking structure.", "Anchor Fib accurately across the swing body/wick extremes.", "Highlight zones where Fib levels overlap S/R, Supply/Demand, or OBs."),
            entryMethodology = listOf("Wait for price-action confirmation (rejection candle or structure shift) inside the confluence band."),
            confirmationConditions = listOf("Reaction candle rejecting the overlapping Fib + structural zone."),
            invalidationConditions = listOf("Clean close past the 1.00 swing anchor invalidates the entire impulse structure."),
            stopLossPrinciples = "Place stop beyond the overlapping OB/zone edge or the 1.00 origin swing depending on strategy tolerance.",
            takeProfitMethodology = "Prior swing extreme (0.00) first, with extensions (-0.27 / -0.618) treated as hypothetical further objectives.",
            riskRewardAnalysis = "Deeper retracements create larger hypothetical reward-to-risk ratios toward 0.00 but occur less frequently during rapid trends.",
            commonMistakes = listOf("Moving Fib anchors repeatedly until lines match bias.", "Placing blind orders at 0.618 with zero structural confluence."),
            fourApproaches = listOf(
                "Structural" to "Consistent impulse anchor rules separating Discount (<0.50) from Premium (>0.50).",
                "Bullish" to "Anchor Low→High; look for Discount 0.50–0.618 overlapping Demand or +OB.",
                "Bearish" to "Anchor High→Low; look for Premium 0.50–0.618 overlapping Supply or -OB.",
                "Trading" to "Pair Fib with horizontal price structure; never treat arbitrary percentages as guaranteed floors."
            ),
            caseStudyNote = "Linked reference cases: BTC-009 (50% Fibonacci + Order Block Entry) and BTC-005 (AB=CD Harmonic Pattern).",
            practiceExercise = "Check BTC-009 and identify which two tools overlap right above the 0.50 equilibrium midpoint.",
            accuracy = standardAccuracy(
                obs = "Pullbacks in trending markets frequently retrace between 38% and 78% of the prior leg.",
                rules = "Fixed anchor rules + overlapping structural zone + candle confirmation.",
                interp = "Self-fulfilling clustering occurs mainly when ratios coincide with visible market levels.",
                hypo = "Extension targets are conceptual projections, not guaranteed price destinations.",
                verified = "No verified empirical edge claims are provided. Validate independently via Backtesting Journal."
            )
        ),
        StrategyModule(
            id = "strat_trend_pb",
            number = 5,
            title = "Trend Following + Pullback",
            tag = "Core Trend",
            renderKey = "DOWNTREND_CONFLUENCE",
            linkedLessonIds = listOf("BTC-002", "BTC-003", "BTC-010"),
            explanation = "Aligns trades strictly with the dominant HH/HL (uptrend) or LH/LL (downtrend) swing sequence, entering only on corrective pullbacks into dynamic trendlines or broken structure shelves.",
            marketConditions = "Persistent directional markets with orderly impulse-pullback rhythm and expanding wave lengths.",
            requiredConcepts = listOf("HH / HL / LH / LL", "Trendlines", "Impulse vs Correction", "Broken Structure Shelves"),
            setupIdentification = listOf("Confirm at least two consecutive swings in the same direction.", "Wait for slower, overlapping corrective pullback candles.", "Mark the confluence of trendline and horizontal structure."),
            entryMethodology = listOf("Enter on trend-resumption confirmation candle rejecting the pullback zone."),
            confirmationConditions = listOf("Rejection wick or engulfing candle pointing back in the macro trend direction."),
            invalidationConditions = listOf("Close past the prior protected Higher Low (uptrend) or Lower High (downtrend)."),
            stopLossPrinciples = "Anchor stop logic outside the protected structural swing that defines the trend.",
            takeProfitMethodology = "Previous extreme swing high/low or trailing stop behind newly confirmed HL/LH swings.",
            riskRewardAnalysis = "Can capture multi-leg moves during strong trends, though sideways chop triggers repeated small losses.",
            commonMistakes = listOf("Trying to call tops/bottoms repeatedly against clear HH/HL or LH/LL flow.", "Entering deep after an impulse wave is already overextended."),
            fourApproaches = listOf(
                "Structural" to "Alternating impulse legs and weaker corrective waves respecting trend boundaries.",
                "Bullish" to "Buy HL pullbacks inside HH/HL uptrends aligned with rising trendlines/Demand.",
                "Bearish" to "Sell LH pullbacks inside LH/LL downtrends aligned with falling trendlines/Supply.",
                "Trading" to "Differentiate deep confluence pullbacks from shallow momentum retests (see BTC-010)."
            ),
            caseStudyNote = "Linked reference cases: BTC-002 (Stacked Bearish Wedges), BTC-003 (LH Rejection), and BTC-010 (Different Entries in a Downtrend).",
            practiceExercise = "Study BTC-010 and write down when a patient trendline entry beats a shallow broken-low retest.",
            accuracy = standardAccuracy(
                obs = "Markets periodically alternate between directional trends and sideways consolidations.",
                rules = "Only participate in direction of confirmed HH/HL or LH/LL structure.",
                interp = "Corrective low-momentum pullbacks suggest temporary profit-taking rather than trend reversal.",
                hypo = "Hypothetical trailing exits differ significantly across choppy versus smooth trend regimes.",
                verified = "No verified historical performance claims included; record regime notes in the Backtesting Journal."
            )
        ),
        StrategyModule(
            id = "strat_sr",
            number = 6,
            title = "Support and Resistance",
            tag = "Foundational",
            renderKey = "RESISTANCE_CHANNEL",
            linkedLessonIds = listOf("BTC-011", "BTC-012", "BTC-006"),
            explanation = "Uses repeatedly tested horizontal reaction zones (floors and ceilings) as objective maps for evaluating rejections, bounces, and breakout transitions.",
            marketConditions = "Applicable across all markets, especially clean ranging environments and structural HTF turning points.",
            requiredConcepts = listOf("Support & Resistance Zones", "Multiple Touch Validation", "Role Reversal", "Channel Approach"),
            setupIdentification = listOf("Plot horizontal bands (zones, not laser lines) covering clear swing reversals.", "Observe how price approaches — aggressive spike versus corrective channel."),
            entryMethodology = listOf("Bounce/Rejection candle at the zone paired with a minor trendline or channel break."),
            confirmationConditions = listOf("Decisive close rejecting away from the band with follow-through momentum."),
            invalidationConditions = listOf("Full-body candle closing cleanly through the opposite edge of the S/R band."),
            stopLossPrinciples = "Place stop past the far boundary of the horizontal band plus reasonable volatility buffer.",
            takeProfitMethodology = "Opposing S/R band across the range or major midpoint pivot.",
            riskRewardAnalysis = "Clear visual boundaries make risk calculation straightforward; false breakouts require strict stop discipline.",
            commonMistakes = listOf("Drawing dozens of cluttered lines on one chart.", "Assuming a level gets infinitely stronger with every touch — repeated taps often absorb liquidity and break."),
            fourApproaches = listOf(
                "Structural" to "Mapping major HTF zones before refining LTF horizontal reaction shelves.",
                "Bullish" to "Evaluating Support holds and Resistance-to-Support flips.",
                "Bearish" to "Evaluating Resistance rejections and Support-to-Resistance flips.",
                "Trading" to "Pair horizontal bands with corrective channel breaks (BTC-012) to filter momentum."
            ),
            caseStudyNote = "Linked reference cases: BTC-012 (Resistance Entry Level) and BTC-006 (Three Valley Support River).",
            practiceExercise = "Inspect BTC-012 and explain why drawing a band (zone) handles wicks better than a single thin line.",
            accuracy = standardAccuracy(
                obs = "Historical reversal highs and lows visually cluster around horizontal price regions.",
                rules = "Focus on clean major bands with minimal chart clutter and wait for reaction confirmation.",
                interp = "Repeated defense suggests balanced interest, though levels can break at any time.",
                hypo = "Zone width directly impacts hypothetical stop size and required target distance.",
                verified = "No verified win-rate claims are supplied."
            )
        ),
        StrategyModule(
            id = "strat_sd",
            number = 7,
            title = "Supply and Demand",
            tag = "Imbalance",
            renderKey = "LH_SUPPLY_RETEST",
            linkedLessonIds = listOf("BTC-003", "BTC-002", "BTC-008"),
            explanation = "Focuses on narrow base areas where massive institutional imbalance triggered explosive price departure — Supply (sell origins) and Demand (buy origins).",
            marketConditions = "Markets exhibiting clean Rally-Base-Drop, Drop-Base-Rally, Rally-Base-Rally, or Drop-Base-Drop impulses.",
            requiredConcepts = listOf("Base Candles", "Explosive Departure", "Freshness / Mitigation", "Structure Break"),
            setupIdentification = listOf("Locate compact consolidation candles immediately preceding large expansion candles.", "Confirm the departure actually broke opposing structure."),
            entryMethodology = listOf("Wait for price to revisit the fresh proximal edge and show decisive rejection."),
            confirmationConditions = listOf("Sharp rejection wick or LTF CHoCH/MSS inside the zone."),
            invalidationConditions = listOf("Candle closing beyond the distal outer edge of the base."),
            stopLossPrinciples = "Distal outer edge plus volatility buffer defines logical invalidation.",
            takeProfitMethodology = "Nearest opposing fresh Demand (for shorts) or Supply (for longs).",
            riskRewardAnalysis = "Fresh zones can yield clean risk/reward ratios, while heavily retested zones lose effectiveness rapidly.",
            commonMistakes = listOf("Trading weak gradual departures with overlapping candles.", "Re-entering the same zone after its third or fourth tap."),
            fourApproaches = listOf(
                "Structural" to "Anatomy: Base (equilibrium) → Strong Departure (imbalance) → Return (mitigation).",
                "Bullish" to "Drop-Base-Rally / Rally-Base-Rally Demand zones beneath price.",
                "Bearish" to "Rally-Base-Drop / Drop-Base-Drop Supply zones overhead.",
                "Trading" to "Rank zones by freshness, departure speed, and whether structure broke."
            ),
            caseStudyNote = "Linked reference cases: BTC-003 (Supply Zone LH Rejection) and BTC-002 (Stacked Wedges beneath Supply).",
            practiceExercise = "Check BTC-003 and distinguish the proximal (entry-facing) edge from the distal (invalidation) edge.",
            accuracy = standardAccuracy(
                obs = "Sharp directional departures often originate from brief sideways bases.",
                rules = "Require freshness + strong departure + structural break.",
                interp = "First-time revisits are interpreted as unfilled orders potentially reacting.",
                hypo = "Unfilled zones may never be revisited; others slice straight through during catalysts.",
                verified = "No verified empirical profitability statistics included."
            )
        ),
        StrategyModule(
            id = "strat_asian_london",
            number = 8,
            title = "Asian Range + London Breakout",
            tag = "Sessions",
            renderKey = "NY_LIQUIDITY_GRAB",
            linkedLessonIds = listOf("BTC-014", "BTC-021"),
            explanation = "Uses the typically quieter Asian consolidation range as a reference box, observing how incoming London/NY session volume either breaks cleanly or performs a false sweep (Judas swing) before expanding.",
            marketConditions = "Major Forex pairs with active European/US volume (e.g., EURUSD, GBPUSD) following a tight overnight Asian range.",
            requiredConcepts = listOf("Market Sessions", "Asian High / Low", "False Breakout Sweep", "Killzone Timing"),
            setupIdentification = listOf("Box the Asian session high and low before London opens.", "Observe whether the first push outside the box holds or snaps sharply back inside."),
            entryMethodology = listOf("Breakout-Retest approach OR Sweep-and-MSS reversal back across the Asian box."),
            confirmationConditions = listOf("Clear directional close holding outside the box (for breakout) OR fast reclaim + MSS (for sweep)."),
            invalidationConditions = listOf("Re-entry past box midline (for breakout) or close beyond sweep wick (for reversal)."),
            stopLossPrinciples = "Keep stops tight to the sweep extreme or box edge; respect daily loss limits if whipsawed.",
            takeProfitMethodology = "Measured box height projection or opposing prior day high/low.",
            riskRewardAnalysis = "Session spikes cause widened spreads and sudden whipsaws — avoid trading oversized during opens.",
            commonMistakes = listOf("Trading oversized ranges when Asian session already moved aggressively.", "Ignoring high-impact scheduled European/US news releases."),
            fourApproaches = listOf(
                "Structural" to "Tight overnight consolidation framing morning liquidity expansion.",
                "Bullish" to "Asian High break-and-hold OR Asian Low sweep reversing upward.",
                "Bearish" to "Asian Low break-and-hold OR Asian High sweep reversing downward.",
                "Trading" to "Restrict to one clean attempt per session; avoid revenge trading whipsaws."
            ),
            caseStudyNote = "Related session cases: BTC-014 (EURUSD 5m NY Killzone) and BTC-021 (NY Liquidity Grab).",
            practiceExercise = "Review BTC-014 and identify why timing matters alongside price structure.",
            accuracy = standardAccuracy(
                obs = "Intraday volatility often rises markedly at London and New York market opens.",
                rules = "Wait for tight Asian range + session open confirmation (breakout OR sweep).",
                interp = "Early session fakeouts are often interpreted as liquidity collection before primary directional flow.",
                hypo = "Spread spikes around session opens can degrade hypothetical execution prices.",
                verified = "No verified session backtest results included."
            )
        ),
        StrategyModule(
            id = "strat_reversal",
            number = 9,
            title = "Reversal Trading",
            tag = "Counter-Trend",
            renderKey = "HS_DISTRIBUTION",
            linkedLessonIds = listOf("BTC-001", "BTC-004", "BTC-018", "BTC-017"),
            explanation = "Seeks to identify mature trends losing momentum via classic structural tops/bottoms (H&S, Inverse H&S, Double Top/Bottom, Wedges) paired with divergence or liquidity sweeps.",
            marketConditions = "Extended trends reaching significant higher-timeframe Supply, Demand, or exhaustion boundaries.",
            requiredConcepts = listOf("Head & Shoulders", "Double Top / Bottom", "Divergence", "CHoCH / MSS", "Neckline Break"),
            setupIdentification = listOf("Confirm extended prior trend reaching HTF boundary.", "Identify structural failure (LH after HH, or HL after LL) + Neckline loss."),
            entryMethodology = listOf("Enter on Neckline break-and-retest rather than guessing the absolute top/bottom candle."),
            confirmationConditions = listOf("Decisive close across the Neckline confirming structure shifted."),
            invalidationConditions = listOf("New extreme breaking beyond the Head or Peak 2 high/low."),
            stopLossPrinciples = "Logical stop lies above the Right Shoulder/Peak 2; keep position sizing conservative for counter-trend attempts.",
            takeProfitMethodology = "Prior major structural swings or originating consolidation ranges.",
            riskRewardAnalysis = "Early reversals carry lower hit rates than trend continuation but can offer extended moves when HTF turns hold.",
            commonMistakes = listOf("Catching falling knives simply because price 'looks too low'.", "Shorting every divergence inside a healthy strong trend."),
            fourApproaches = listOf(
                "Structural" to "Prior Trend → Exhaustion Cluster → Neckline Break → New Trend Origin.",
                "Bullish" to "Inverse H&S, Double Bottom + Bullish Divergence, Three Valley, Falling Wedge.",
                "Bearish" to "Standard H&S, Double Top + Bearish Divergence, Rising Wedge.",
                "Trading" to "Require HTF location + confirmed structural shift before ever fading a trend."
            ),
            caseStudyNote = "Linked reference cases: BTC-001, BTC-004, BTC-017, BTC-018.",
            practiceExercise = "Compare BTC-001 (Top H&S) and BTC-018 (Inverse H&S) and verify identical Neckline confirmation rules.",
            accuracy = standardAccuracy(
                obs = "Trends eventually decelerate and reverse, frequently printing multi-peak/trough clusters.",
                rules = "Wait for HTF boundary + structural break before fading trend.",
                interp = "Divergence indicates slowing rate of change, not immediate guaranteed reversal.",
                hypo = "Counter-trend entries face higher consecutive-loss risk in strong macro trends.",
                verified = "No verified empirical statistics included."
            )
        ),
        StrategyModule(
            id = "strat_range",
            number = 10,
            title = "Range Trading",
            tag = "Mean Reversion",
            renderKey = "THREE_VALLEY",
            linkedLessonIds = listOf("BTC-006", "BTC-008", "BTC-012"),
            explanation = "Operates inside horizontal consolidation where price oscillates between clearly established Support and Resistance boundaries instead of trending.",
            marketConditions = "Low-trend, balanced markets displaying repeated rejections off parallel upper and lower bounds.",
            requiredConcepts = listOf("Range High / Low", "Equilibrium Midpoint (50%)", "Deviation / Sweep", "Mean Reversion"),
            setupIdentification = listOf("Confirm at least two clean upper rejections and two lower rejections.", "Avoid entering inside the choppy 50% midpoint."),
            entryMethodology = listOf("Look for rejection candles or quick deviation reclaims exclusively at range extremes."),
            confirmationConditions = listOf("Close back inside range boundary following wick sweep or strong pin rejection."),
            invalidationConditions = listOf("Multiple full-body closes holding cleanly outside the range edge."),
            stopLossPrinciples = "Place stop past the deviation wick or clear breakout threshold; immediately stand aside if breakout succeeds.",
            takeProfitMethodology = "Midpoint (50%) first partial concept, opposing range boundary as primary objective.",
            riskRewardAnalysis = "Trading only from edges keeps risk defined; trading the middle destroys R:R.",
            commonMistakes = listOf("Entering mid-range out of boredom.", "Holding onto losing range fades once the market clearly enters breakout mode."),
            fourApproaches = listOf(
                "Structural" to "Horizontal Range High, 50% Equilibrium, Range Low, and outer liquidity deviations.",
                "Bullish" to "Sweep or hold of Range Low targeting Equilibrium and Range High.",
                "Bearish" to "Sweep or hold of Range High targeting Equilibrium and Range Low.",
                "Trading" to "Stop fading immediately upon decisive close-and-hold breakout."
            ),
            caseStudyNote = "Linked reference cases: BTC-006 (Support River) and BTC-012 (Range Resistance Rejection).",
            practiceExercise = "Mark the 50% midpoint of a range and identify why edge-to-edge setups outperform midpoint guesses.",
            accuracy = standardAccuracy(
                obs = "Markets spend substantial time rotating inside horizontal balance zones.",
                rules = "Edge-only evaluation + stop fading upon confirmed breakout.",
                interp = "Deviations outside edges may represent failed auctions returning toward balance.",
                hypo = "Range strategies suffer sharp drawdowns if traders refuse stops during regime transitions.",
                verified = "No verified empirical performance claims included."
            )
        ),
        StrategyModule(
            id = "strat_momentum",
            number = 11,
            title = "Momentum Trading",
            tag = "Expansion",
            renderKey = "FALLING_WEDGE_HAMMER",
            linkedLessonIds = listOf("BTC-002", "BTC-008", "BTC-019"),
            explanation = "Participates in rapid directional expansion when tight consolidation coils (wedges, triangles, flags) break forcefully with oversized full-body candles.",
            marketConditions = "Post-consolidation expansions, clean breakout releases, and energetic trend continuations.",
            requiredConcepts = listOf("Volatility Squeeze", "Full-Body Displacement", "Breakout Follow-Through", "Trailing Structure"),
            setupIdentification = listOf("Spot progressively narrowing candle ranges inside a triangle, wedge, or flag.", "Watch for sudden expansion candle closing clearly outside the boundary."),
            entryMethodology = listOf("Enter on clean momentum close or first brief pause/micro-flag following release."),
            confirmationConditions = listOf("Strong candle close near its high (bullish) or low (bearish) outside compression."),
            invalidationConditions = listOf("Rapid reversal erasing the breakout candle back past the opposite compression edge."),
            stopLossPrinciples = "Place stop behind the breakout candle base or opposite coil swing; avoid chasing exhausted multi-bar spikes.",
            takeProfitMethodology = "Scale at logical structural milestones or trail below consecutive fast pullbacks.",
            riskRewardAnalysis = "Fast momentum creates rapid feedback; widened stops from late chasing rapidly degrade R:R.",
            commonMistakes = listOf("Buying the 4th huge consecutive green candle right into HTF resistance.", "Trading low-volatility dead-session breakouts."),
            fourApproaches = listOf(
                "Structural" to "Compression Phase → Release Candle → Follow-Through Wave.",
                "Bullish" to "Upside release from falling wedge, symmetrical triangle, or tight bull flag.",
                "Bearish" to "Downside release from rising wedge, bearish flag, or stacked wedges.",
                "Trading" to "Ensure room to the next opposing HTF zone before engaging."
            ),
            caseStudyNote = "Linked reference cases: BTC-002, BTC-008, BTC-019.",
            practiceExercise = "Inspect BTC-008 and BTC-019 to note how candle size shrinks before expansion begins.",
            accuracy = standardAccuracy(
                obs = "Periods of narrow volatility compression are frequently followed by expansion.",
                rules = "Wait for decisive closing expansion with clear space to opposing structure.",
                interp = "Large full-body closes indicate temporary directional conviction.",
                hypo = "Volatility spikes increase slippage risk on stop and market orders.",
                verified = "No verified empirical profitability statistics included."
            )
        ),
        StrategyModule(
            id = "strat_mtf",
            number = 12,
            title = "Multi-Timeframe Confluence",
            tag = "Framework",
            renderKey = "INV_HEAD_SHOULDERS",
            linkedLessonIds = listOf("BTC-014", "BTC-021", "BTC-016"),
            explanation = "A top-down workflow synchronizing higher-timeframe direction and zones (W/D/4H) with lower-timeframe entry confirmation (15m/5m) so trades stay aligned with bigger picture structure.",
            marketConditions = "Applicable across nearly all trading styles to filter noisy low-timeframe signals.",
            requiredConcepts = listOf("Top-Down Analysis", "HTF Bias & Zones", "LTF Execution Trigger", "Candle Synchronization"),
            setupIdentification = listOf("Step 1: Define macro context on Weekly/Daily.", "Step 2: Map active 4H/1H zones (Supply, Demand, Liquidity).", "Step 3: Drop to 15m/5m only AFTER price arrives at the HTF zone."),
            entryMethodology = listOf("Require LTF structure shift (MSS/BOS) aligning with the HTF directional thesis."),
            confirmationConditions = listOf("Both HTF candle context and LTF structure shift agree."),
            invalidationConditions = listOf("Close invalidating the active HTF zone overrides any LTF signal."),
            stopLossPrinciples = "Anchor stop logic to structural invalidation while keeping total account risk strictly capped.",
            takeProfitMethodology = "Plan targets on the HTF map (opposing 4H/D liquidity or S/R).",
            riskRewardAnalysis = "Refining entry on 5m inside a 4H zone tightens stop distance conceptually, but increases noise and requires careful spread awareness.",
            commonMistakes = listOf("Staring exclusively at 5m charts and fighting a massive Daily trend.", "Switching timeframes constantly until you find one matching a bias."),
            fourApproaches = listOf(
                "Structural" to "HTF Map → MTF Zone → LTF Trigger hierarchy.",
                "Bullish" to "Bullish Daily/4H candle tapping Demand, refined via 5m upward MSS.",
                "Bearish" to "Bearish Daily/4H candle rejecting Supply, refined via 5m downward MSS.",
                "Trading" to "Follow one fixed timeframe trio consistently (e.g., D / 4H / 15m or 4H / 1H / 5m)."
            ),
            caseStudyNote = "Linked reference cases: BTC-021 (EURUSD 5m synced with 4hr candle) and BTC-016 (HTF target framing).",
            practiceExercise = "Check BTC-021 and locate the 1hr/4hr candle inset illustrating higher-timeframe wick alignment.",
            accuracy = standardAccuracy(
                obs = "Lower-timeframe swings form inside larger higher-timeframe candles.",
                rules = "Wait for price to reach an HTF zone before searching LTF triggers.",
                interp = "Alignment reduces conflicting signals, though HTF levels still fail during major catalysts.",
                hypo = "Hypothetical tighter LTF stops may get hit more frequently by ordinary noise.",
                verified = "No verified empirical return claims included."
            )
        )
    ) + StrategyLibraryExtension.extra

    private fun standardAccuracy(
        obs: String,
        rules: String,
        interp: String,
        hypo: String,
        verified: String
    ) = EducationalAccuracy(obs, rules, interp, hypo, verified)
}
