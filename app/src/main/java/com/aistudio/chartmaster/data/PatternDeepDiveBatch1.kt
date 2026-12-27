package com.aistudio.chartmaster.data

object PatternDeepDiveBatch1 {
    val items: Map<String, PatternDeepDive> = mapOf(
        "BTC-001" to PatternDeepDive(
            imageId = "BTC-001",
            isDualDirectional = false,
            directionNote = "Head & Shoulders is a bearish top reversal. Instead of forcing a fake bullish case, Approaches 2 and 3 examine its classic distribution variation and its legitimate mirror counterpart (Inverse H&S).",
            approaches = variationApproaches(
                structuralSummary = "A three-peak exhaustion top forming after an uptrend: Left Shoulder (initial pause), Head (final push higher), Right Shoulder (failed recovery), and a horizontal or slightly sloped Neckline sitting above a Distribution box.",
                structuralBullets = listOf(
                    "Stage 1: Prior bullish leg sets momentum into the Left Shoulder high.",
                    "Stage 2: New swing high forms the Head, followed by a sharp return to the Neckline.",
                    "Stage 3: Right Shoulder prints a Lower High, signaling weakening buyer strength.",
                    "Stage 4: Sideways Distribution range traps late buyers right underneath the Right Shoulder before breakdown."
                ),
                varATabLabel = "Var A • Dist",
                varATitle = "Distribution Range Variation",
                varABadge = "BEARISH VARIATION",
                varASummary = "Instead of an immediate waterfall drop off the Neckline, price coils sideways inside a compact Distribution range beneath the Right Shoulder before releasing sharply downward.",
                varABullets = listOf(
                    "Tight horizontal lows along the bottom edge of the range build sell stops.",
                    "Repeated weak wicks failing to reclaim the Right Shoulder confirm supply absorption.",
                    "Downside breakout candle closing outside the box triggers expansion."
                ),
                varBTabLabel = "Var B • Inv",
                varBTitle = "Counterpart: Slanted / Inverse Form",
                varBBadge = "MIRROR STRUCTURE",
                varBSummary = "When inverted after a downtrend (see BTC-018), the same three-swing psychology becomes bullish accumulation with a neckline acting as resistance turning into support.",
                varBBullets = listOf(
                    "Top H&S warns of buyer exhaustion; sloping Neckline downward accelerates breakdown.",
                    "Bottom Inverse H&S mirrors the same shoulder-head-shoulder liquidity shift.",
                    "Keep direction strictly tied to the prior trend entering the formation."
                ),
                tradingSummary = "Treat the pattern as a sequence of confirmations rather than predicting the exact top of the Head.",
                tradingBullets = listOf(
                    "Evaluation: Require a clear preceding uptrend and distinct three-peak symmetry.",
                    "Confirmation: Decisive candle close beneath the Neckline or Distribution box low.",
                    "Entry approaches: Breakdown close or pullback retest of the broken Neckline as resistance.",
                    "Invalidation & risk: Logical stop-loss principle sits above the Right Shoulder high or Distribution upper bound; size risk per trade strictly.",
                    "False signal: Intra-candle wick below the Neckline that closes back inside the range."
                )
            ),
            examples = buildFourExamples(
                renderKey = "HS_DISTRIBUTION",
                basicTitle = "Standard H&S + Neckline",
                basicExplanation = "Classic Left Shoulder, higher Head, lower Right Shoulder resting along a horizontal Neckline before breaking lower.",
                basicAnnotations = listOf("LS", "Head", "RS", "Neckline", "Breakdown"),
                varTitle = "H&S With Distribution Box",
                varExplanation = "After the Right Shoulder stalls, price consolidates sideways in a tight Distribution range prior to releasing downward.",
                varAnnotations = listOf("Right Shoulder", "Distribution Box", "Range Support", "Exit Candle"),
                ctxTitle = "H&S Inside HTF Resistance",
                ctxExplanation = "Surrounding uptrend pushes into a higher-timeframe supply zone where the Head sweeps prior highs before rolling over.",
                ctxAnnotations = listOf("Prior Uptrend", "HTF Supply", "Head Sweep", "BOS Lower"),
                cfTitle = "Confirmed Break vs Failed Fakeout",
                cfExplanation = "Left: clean close and retest below Neckline confirms downside. Right: sharp wick below Neckline snaps back above Right Shoulder.",
                cfAnnotations = listOf("Clean Close", "Retest Hold", "Fakeout Wick", "Invalidated High")
            )
        ),

        "BTC-002" to PatternDeepDive(
            imageId = "BTC-002",
            isDualDirectional = false,
            directionNote = "Rising Bearish Wedges inside a downtrend are bearish continuation structures. Approaches 2 and 3 focus on two legitimate stacked/single variations rather than manufacturing a bullish view.",
            approaches = variationApproaches(
                structuralSummary = "A corrective upward-drifting channel with converging trendlines nested inside a macro downtrend, showing weakening bullish retracements that repeatedly resolve downward.",
                structuralBullets = listOf(
                    "Macro impulse establishes a strong bearish leg (High to Low).",
                    "Corrective pullback slopes upward as upper and lower trendlines converge.",
                    "Each wedge peak remains below the prior macro Lower High.",
                    "A decisive break beneath the lower ascending boundary resumes the trend."
                ),
                varATabLabel = "Var A • Stack",
                varATitle = "Stacked Wedges (1 → 2 → 3)",
                varABadge = "CONTINUATION VARIATION",
                varASummary = "Sustained bearish trends often print back-to-back rising wedges connected by a horizontal Supply shelf, allowing multiple continuation phases.",
                varABullets = listOf(
                    "Wedge 1 drops into a shared Supply box that caps Wedge 2.",
                    "Compression tightens across each pullback as buyers lose urgency.",
                    "Macro stair-step of Lower Highs and Lower Lows stays intact throughout."
                ),
                varBTabLabel = "Var B • Steep",
                varBTitle = "Steep Short Pullback Wedge",
                varBBadge = "MOMENTUM VARIATION",
                varBSummary = "In high-momentum selloffs, the rising wedge forms rapidly with sharp overlapping candles and breaks down with minimal retest.",
                varBBullets = listOf(
                    "Shorter duration reflects aggressive sellers stepping in early.",
                    "Lower boundary slope is steeper, signaling fragility when breached.",
                    "Watch for breakdown candle size exceeding the average wedge candle."
                ),
                tradingSummary = "Trade strictly in the direction of the breakdown from the lower wedge boundary once the corrective drift stalls.",
                tradingBullets = listOf(
                    "Evaluation: Confirm the overarching trend is making Lower Highs and Lower Lows.",
                    "Confirmation: Full candle close outside the lower ascending trendline.",
                    "Entry approaches: Break-and-close beneath the lower rail or minor retest of the broken line/Supply shelf.",
                    "Invalidation & risk: Logical stop principle lies above the wedge peak or preceding Lower High.",
                    "False signal: Prematurely shorting inside the wedge before sellers break the lower line."
                )
            ),
            examples = buildFourExamples(
                renderKey = "THREE_BEARISH_WEDGES",
                basicTitle = "Single Rising Bearish Wedge",
                basicExplanation = "One clean converging upward drift following a bearish drop, breaking beneath the lower rail to resume downward.",
                basicAnnotations = listOf("Impulse Drop", "Upper Rail", "Lower Rail", "Breakdown"),
                varTitle = "Stacked Wedges (1 → 2 → 3)",
                varExplanation = "Three sequential rising corrective wedges linked by a Supply shelf in a persistent downtrend.",
                varAnnotations = listOf("Wedge 1", "Supply Shelf", "Wedge 2 (LH)", "Wedge 3 (LH)"),
                ctxTitle = "Wedge Beneath Macro Trendline",
                ctxExplanation = "Surrounding downtrend rejects a descending macro trendline right at the upper corner of the rising wedge.",
                ctxAnnotations = listOf("Macro LH", "Resistance Line", "Tight Drift", "LL Target Leg"),
                cfTitle = "Clean Breakdown vs Upward Break",
                cfExplanation = "Left: lower line snaps and holds as resistance. Right: buyers push cleanly above the upper wedge line, invalidating continuation.",
                cfAnnotations = listOf("Confirmed Break", "Retest Fail", "Invalidation", "Reclaimed LH")
            )
        ),

        "BTC-003" to PatternDeepDive(
            imageId = "BTC-003",
            isDualDirectional = true,
            directionNote = "Bearish Lower High + Supply Rejection mirrors bullish Higher Low + Demand Retest.",
            approaches = dualApproaches(
                structuralSummary = "A trend-continuation structure defined by successive swing highs failing at lower levels and reacting decisively inside an overhead Supply zone created by prior displacement.",
                structuralBullets = listOf(
                    "Bearish break creates a new swing Low and leaves an unmitigated Supply zone.",
                    "Price retraces slowly back into the Supply boundary (Lower High).",
                    "Rejection wicks and engulfing closes signal sellers defending the zone.",
                    "Descending trendline visually aligns multiple Lower High touches."
                ),
                bullishSummary = "The mirrored bullish counterpart builds Higher Lows pressing into Demand zones during an uptrend, defending prior breakout shelves.",
                bullishBullets = listOf(
                    "Impulsive rally breaks prior structure high and leaves a Demand box.",
                    "Orderly pullback prints a Higher Low inside Demand with long lower wicks.",
                    "Bullish close away from Demand confirms buyers remain in control."
                ),
                bearishSummary = "Directly shown in BTC-003: price pulls up into Supply along a descending rhythm, prints bearish rejection candles, and drops to print a fresh Lower Low.",
                bearishBullets = listOf(
                    "Sellers absorb buying pressure inside the shaded Supply rectangle.",
                    "Bearish confirmation candle closes sharply below the rejection wick low.",
                    "Momentum expansion targets beneath the previous swing Low."
                ),
                tradingSummary = "Focus on clean confluence where a Supply/Demand zone overlaps a clear trendline or prior structure shift.",
                tradingBullets = listOf(
                    "Evaluation: Ensure the impulse leaving the zone actually broke previous structure.",
                    "Confirmation: Strong rejection candle or lower-timeframe structure shift inside the zone.",
                    "Entry approaches: Close of the rejection candle or mitigated retest of the zone edge.",
                    "Invalidation & risk: Place stop logic cleanly beyond the far edge of Supply (or Demand in bullish version).",
                    "False signal: Weak choppy drift straight through the zone without visible rejection wicks."
                )
            ),
            examples = buildFourExamples(
                renderKey = "LH_SUPPLY_RETEST",
                basicTitle = "Clean Lower High Supply Retest",
                basicExplanation = "Price drops away from Supply, pulls back once to print a Lower High rejection candle, and continues lower.",
                basicAnnotations = listOf("Supply Zone", "Lower High", "Rejection Wick", "Continuation"),
                varTitle = "Bullish Counterpart: HL Demand",
                varExplanation = "Mirrored uptrend structure where price pulls back into Demand, prints a Higher Low, and pushes higher.",
                varAnnotations = listOf("Demand Zone", "Higher Low", "Bullish Close", "HH Leg"),
                ctxTitle = "Supply Aligned With Trendline",
                ctxExplanation = "Multiple preceding swing highs trace a descending trendline directly intersecting the Supply box inside a broader downtrend.",
                ctxAnnotations = listOf("Trendline", "Prior BOS", "Confluence Zone", "New LL"),
                cfTitle = "Rejection Hold vs Zone Blow-Through",
                cfExplanation = "Left: sellers reject inside Supply and break minor low. Right: strong bullish body closes straight through Supply high.",
                cfAnnotations = listOf("Valid Rejection", "Zone Held", "Close Above", "Invalidated")
            )
        ),

        "BTC-004" to PatternDeepDive(
            imageId = "BTC-004",
            isDualDirectional = true,
            directionNote = "Double Top with Bearish Divergence naturally mirrors Double Bottom with Bullish Divergence.",
            approaches = dualApproaches(
                structuralSummary = "A two-peak reversal pattern where the second high tests or slightly exceeds the first while momentum oscillators print a weaker second peak, signaling fading strength.",
                structuralBullets = listOf(
                    "Peak 1 establishes resistance after a prior directional leg.",
                    "Interim pullback marks the central Neckline support level.",
                    "Peak 2 retests Peak 1 while oscillator prints a clear Lower High (divergence).",
                    "Neckline breakdown confirms the structural shift."
                ),
                bullishSummary = "Double Bottom counterpart: price tests equal lows or makes a slight Lower Low while the oscillator forms a Higher Low, confirming waning selling pressure.",
                bullishBullets = listOf(
                    "Second trough fails to generate fresh downside momentum.",
                    "Oscillator slopes upward between troughs (Bullish Divergence).",
                    "Candle close above the central Neckline confirms reversal upward."
                ),
                bearishSummary = "Double Top directly demonstrated in BTC-004: price prints a second high alongside falling oscillator peaks, showing buyers are exhausted before losing the Neckline.",
                bearishBullets = listOf(
                    "Price line connecting Tops slopes flat or slightly up.",
                    "Momentum oscillator line connecting corresponding peaks slopes clearly downward.",
                    "Break below the interim trough unlocks downward continuation."
                ),
                tradingSummary = "Never trade divergence alone — always require price structure (Neckline break or shift candle) to agree with the oscillator.",
                tradingBullets = listOf(
                    "Evaluation: Match peaks vertically between price and oscillator with zero skew.",
                    "Confirmation: Bearish/bullish candle close across the central Neckline.",
                    "Entry approaches: Neckline breakdown/breakout retest rather than guessing Peak 2.",
                    "Invalidation & risk: Logical stop sits beyond Peak 2 high (Double Top) or Trough 2 low (Double Bottom).",
                    "False signal: Divergence persisting across strong trending markets without a Neckline break."
                )
            ),
            examples = buildFourExamples(
                renderKey = "DOUBLE_TOP_DIV",
                basicTitle = "Double Top + Bearish Divergence",
                basicExplanation = "Price forms two highs while the lower oscillator pane prints a visibly lower second peak before Neckline break.",
                basicAnnotations = listOf("Top 1", "Top 2", "Neckline", "Oscillator Div"),
                varTitle = "Double Bottom + Bullish Divergence",
                varExplanation = "Mirrored reversal showing a slightly lower second trough paired with a higher oscillator trough.",
                basicAnnotationsFallback(listOf("Bottom 1", "Bottom 2", "Neckline", "Bullish Div")),
                ctxTitle = "Divergence Into Prior Resistance",
                ctxExplanation = "Top 2 sweeps a higher-timeframe equal high before rolling back beneath minor structure support.",
                ctxAnnotations = listOf("HTF High", "Liquidity Sweep", "Bearish Div", "BOS Down"),
                cfTitle = "Neckline Confirm vs Trend Override",
                cfExplanation = "Left: price confirms divergence by breaking Neckline. Right: strong trend breaks Peak 2 high, erasing divergence.",
                cfAnnotations = listOf("Neckline Break", "Valid Shift", "Peak 2 Broken", "Trap Invalid")
            )
        ),

        "BTC-005" to PatternDeepDive(
            imageId = "BTC-005",
            isDualDirectional = true,
            directionNote = "AB=CD harmonic geometry naturally applies in both bullish and bearish orientations.",
            approaches = dualApproaches(
                structuralSummary = "A four-point measured harmonic swing where leg CD tends to mirror leg AB in price length and tempo after a disciplined retracement leg BC.",
                structuralBullets = listOf(
                    "Leg AB establishes the initial measured impulse swing.",
                    "Leg BC retraces part of AB without violating point A.",
                    "Leg CD projects symmetrically away from point C toward the Potential Reversal Zone (PRZ).",
                    "Ratio balance (e.g., equal AB and CD length) creates disciplined symmetry."
                ),
                bullishSummary = "Bullish AB=CD points downward from A to D, completing at a discounted PRZ where buyers often step in for a counter-swing rally.",
                bullishBullets = listOf(
                    "A is the starting high, B is the low, C is a Lower High retracement.",
                    "D finishes at measured extension beneath B into clean Demand.",
                    "Bullish rejection candle at D confirms interest in reversing upward."
                ),
                bearishSummary = "Bearish AB=CD (as illustrated in BTC-005) rises from A to D into a premium PRZ where exhaustion often sparks a downward turn.",
                bearishBullets = listOf(
                    "A is the starting low, B is the high, C pulls back to form a Higher Low.",
                    "D stretches upward to complete the measured AB=CD projection.",
                    "Bearish reversal candle or structure break at D validates seller response."
                ),
                tradingSummary = "Treat point D as a watch zone — never a blind market order — and confirm with price action.",
                tradingBullets = listOf(
                    "Evaluation: Measure AB and CD symmetry; ensure C never closes beyond A.",
                    "Confirmation: Rejection wick, engulfing candle, or micro structure break at the PRZ.",
                    "Entry approaches: Confirmation close exiting the PRZ rather than catching a moving candle.",
                    "Invalidation & risk: Logical stop principle lies just beyond the extended PRZ boundary.",
                    "False signal: Runaway news impulse slicing straight through point D with no pause."
                )
            ),
            examples = buildFourExamples(
                renderKey = "ABCD",
                basicTitle = "Standard Bearish AB=CD",
                basicExplanation = "Classic four-pivot rising harmonic where projected leg CD matches leg AB into the upper PRZ.",
                basicAnnotations = listOf("A", "B", "C", "D (PRZ)", "AB=CD"),
                varTitle = "Bullish AB=CD Orientation",
                varExplanation = "Inverted descending harmonic where leg CD extends symmetrically downward into a lower Demand PRZ.",
                varAnnotations = listOf("A (High)", "B", "C (LH)", "D (Demand PRZ)"),
                ctxTitle = "PRZ Aligned With HTF Supply",
                ctxExplanation = "Surrounding range context shows point D completing directly inside an existing upper resistance block.",
                ctxAnnotations = listOf("Prior Supply", "Confluence D", "Reversal Candle", "Return to C"),
                cfTitle = "PRZ Rejection vs Momentum Blowout",
                cfExplanation = "Left: strong bearish candle turns downward out of D. Right: full-body candle drives cleanly above D, invalidating reversal.",
                cfAnnotations = listOf("Valid Turn", "Target Zone", "No Reaction", "Invalidated")
            )
        ),

        "BTC-006" to PatternDeepDive(
            imageId = "BTC-006",
            isDualDirectional = false,
            directionNote = "Three Valley & a River is a classic bottoming reversal. Approaches 2 and 3 highlight two legitimate variations: the deep Valley 2 shakeout and the mirror Three Peaks & a Dome top.",
            approaches = variationApproaches(
                structuralSummary = "A three-trough bottoming reversal sitting along a horizontal support river where selling pressure drains across three distinct attempts lower.",
                structuralBullets = listOf(
                    "Valley 1 tests support after an extended decline.",
                    "Valley 2 sweeps slightly deeper beneath support (spring / shakeout).",
                    "Valley 3 holds above Valley 2 (Higher Low), signaling seller exhaustion.",
                    "Morning Star or strong bullish candle closes out of Valley 3 to trigger rally."
                ),
                varATabLabel = "Var A • Sweep",
                varATitle = "Deep Valley 2 Spring Variation",
                varABadge = "BULLISH VARIATION",
                varASummary = "The middle trough visibly pierces beneath Valley 1 to sweep resting stop liquidity before snapping back into the range.",
                varABullets = listOf(
                    "Long lower wick under support reveals rapid absorption.",
                    "Recovery back inside the support river confirms the trap.",
                    "Valley 3 then builds tighter, higher support."
                ),
                varBTabLabel = "Var B • Top",
                varBTitle = "Mirror: Three Peaks & a Dome",
                varBBadge = "COUNTERPART STRUCTURE",
                varBSummary = "Inverted at market tops, three sequential highs fail along a resistance ceiling with Peak 2 sweeping liquidity before rolling lower.",
                varBBullets = listOf(
                    "Peak 1 marks resistance; Peak 2 pierces higher as a bull trap.",
                    "Peak 3 fails to reclaim Peak 2, printing a Lower High.",
                    "Break below the interim trough confirms reversal."
                ),
                tradingSummary = "Wait for Valley 3 to prove buyers have absorbed supply rather than buying Valley 1 blindly.",
                tradingBullets = listOf(
                    "Evaluation: Ensure a clear prior downtrend leads into Valley 1.",
                    "Confirmation: Bullish reversal cluster (e.g., Morning Star) at Valley 3 and break of interim high.",
                    "Entry approaches: Valley 3 bullish confirmation close or retest of the broken interim ceiling.",
                    "Invalidation & risk: Logical stop principle sits beneath Valley 2 (lowest extreme of the pattern).",
                    "False signal: Heavy bearish close below Valley 2 invalidates the bottoming thesis."
                )
            ),
            examples = buildFourExamples(
                renderKey = "THREE_VALLEY",
                basicTitle = "Three Valleys Along Support",
                basicExplanation = "Three orderly troughs resting along a horizontal support river before breaking higher.",
                basicAnnotations = listOf("Valley 1", "Valley 2", "Valley 3 (HL)", "Support River"),
                varTitle = "Valley 2 Deep Liquidity Sweep",
                varExplanation = "Center trough spikes beneath prior support before reclaiming the river, building a springboard for Valley 3.",
                varAnnotations = listOf("Equal Low", "Stop Sweep", "Reclaim", "Higher Low"),
                ctxTitle = "Reversal Inside HTF Demand",
                ctxExplanation = "Surrounding downtrend terminates directly inside a broader Demand zone with volume exhaustion.",
                ctxAnnotations = listOf("Prior Drop", "HTF Demand", "Morning Star", "BOS High"),
                cfTitle = "Valid Breakout vs River Failure",
                cfExplanation = "Left: price clears interim peaks and accelerates up. Right: sellers crush Valley 3 beneath Valley 2 low.",
                cfAnnotations = listOf("River Reclaim", "Confirmed Up", "V2 Broken", "Invalidated")
            )
        ),

        "BTC-007" to PatternDeepDive(
            imageId = "BTC-007",
            isDualDirectional = false,
            directionNote = "A Hammer is specifically a bullish lower-wick rejection candle after a decline. Approaches 2 and 3 examine two legitimate contextual variations without inventing a false bearish hammer.",
            approaches = variationApproaches(
                structuralSummary = "A single-candle rejection signal featuring a compact upper body and a long lower wick (at least ~2x the body) showing sellers drove price down before buyers aggressively reclaimed it.",
                structuralBullets = listOf(
                    "Prior downtrend brings price into an identifiable support or trendline.",
                    "Lower wick extends sharply below the body as intrabar selling fails.",
                    "Little to no upper wick confirms strong closing conviction near the candle high.",
                    "Next candle close validates whether buyers actually follow through."
                ),
                varATabLabel = "Var A • TL",
                varATitle = "Hammer + Trendline Break (BTC-007)",
                varABadge = "BULLISH VARIATION",
                varASummary = "Directly shown in BTC-007: the Hammer prints at horizontal support and is reinforced when subsequent candles break a descending trendline.",
                varABullets = listOf(
                    "Support rejection provides location; trendline break confirms timing.",
                    "Pullback retesting the broken trendline gives structured secondary confirmation.",
                    "Reduces false signals compared to trading a standalone Hammer mid-air."
                ),
                varBTabLabel = "Var B • Hang",
                varBTitle = "Contextual Twin: Hanging Man",
                varBBadge = "LOCATION WARNING",
                varBSummary = "An identical candle shape appearing at the TOP of an uptrend is not a bullish Hammer — it is a Hanging Man signaling emerging intrabar selling pressure.",
                varBBullets = listOf(
                    "Same anatomy, completely opposite location context.",
                    "Never read single candle shapes in isolation without prior trend.",
                    "Requires bearish next-candle close before acting as a warning."
                ),
                tradingSummary = "Treat the Hammer as a buyer-rejection clue at key support, then confirm with follow-through price action.",
                tradingBullets = listOf(
                    "Evaluation: Require a clean downtrend AND meaningful support/Demand level beneath the wick.",
                    "Confirmation: Following bullish candle closing above the Hammer high (or breaking minor trendline).",
                    "Entry approaches: Confirmation candle close or pullback test inside the upper half of the Hammer wick.",
                    "Invalidation & risk: Logical stop principle lies just beneath the Hammer lower wick extreme.",
                    "False signal: Hammer printing mid-range with no support or immediately engulfed downward."
                )
            ),
            examples = buildFourExamples(
                renderKey = "HAMMER",
                basicTitle = "Classic Hammer Anatomy",
                basicExplanation = "Small upper body with a long lower rejection wick terminating right at horizontal support.",
                basicAnnotations = listOf("Small Body", "Long Lower Wick", "Support", "Follow-Through"),
                varTitle = "Hammer + Trendline Break",
                varExplanation = "After rejecting support, bullish candles clear a descending trendline for double confluence.",
                varAnnotations = listOf("Hammer", "Trendline", "Break Candle", "Retest"),
                ctxTitle = "Hammer at Major Demand Sweep",
                ctxExplanation = "Surrounding downtrend wicks briefly below equal lows inside a higher-timeframe Demand zone.",
                ctxAnnotations = listOf("Prior Drop", "SSL Sweep", "HTF Demand", "Shift Up"),
                cfTitle = "Confirmed Reversal vs Failed Low",
                cfExplanation = "Left: next candle closes strongly above Hammer high. Right: next candle closes below Hammer wick, invalidating setup.",
                cfAnnotations = listOf("High Cleared", "Valid Turn", "Wick Broken", "Trap Invalid")
            )
        ),

        "BTC-008" to PatternDeepDive(
            imageId = "BTC-008",
            isDualDirectional = true,
            directionNote = "Symmetrical Triangles are naturally bilateral consolidation patterns — both bullish and bearish resolutions are legitimate.",
            approaches = dualApproaches(
                structuralSummary = "A coiling volatility contraction bounded by descending resistance highs and ascending support lows that converge toward an apex, storing energy before directional expansion.",
                structuralBullets = listOf(
                    "At least two lower swing highs define the upper converging trendline.",
                    "At least two higher swing lows define the lower converging trendline.",
                    "Candle ranges narrow toward the apex as buyers and sellers reach temporary equilibrium.",
                    "Decisive expansion candle exiting either rail signals breakout direction."
                ),
                bullishSummary = "When formed above a Demand shelf or inside an uptrend (as in BTC-008), an upside close above the descending resistance rail signals bullish continuation.",
                bullishBullets = listOf(
                    "Buyers step in at higher lows, progressively absorbing overhead supply.",
                    "Strong green candle closes cleanly above the upper converging boundary.",
                    "Retest of the broken rail holding as support validates upward follow-through."
                ),
                bearishSummary = "When the lower ascending rail gives way under selling pressure, the same symmetrical coil resolves into a bearish expansion leg.",
                bearishBullets = listOf(
                    "Lower highs dominate near the apex while buyers fail to bounce forcefully.",
                    "Strong red candle closes cleanly beneath the ascending support rail.",
                    "Retest of the broken support rail turning resistance confirms downside."
                ),
                tradingSummary = "Never predict breakout direction inside the middle of the triangle — wait for the market to reveal its hand.",
                tradingBullets = listOf(
                    "Evaluation: Require crisp alternating touches on both trendlines without excessive overshoot.",
                    "Confirmation: Full-body candle close outside either converging boundary.",
                    "Entry approaches: Breakout close or pullback retest of the broken rail.",
                    "Invalidation & risk: Logical stop principle lies back inside the opposite swing of the coil.",
                    "False signal: Sharp apex wick stabbing outside one side then reversing hard across the triangle."
                )
            ),
            examples = buildFourExamples(
                renderKey = "SYMMETRICAL_TRIANGLE",
                basicTitle = "Clean Symmetrical Coil",
                basicExplanation = "Lower highs and higher lows squeeze neatly into an apex before breaking upward.",
                basicAnnotations = listOf("Lower Highs", "Higher Lows", "Apex", "Breakout"),
                varTitle = "Bearish Triangle Resolution",
                varExplanation = "Identical converging symmetry resolving downward when sellers break the ascending support line.",
                varAnnotations = listOf("Upper Cap", "Support Break", "Retest", "Down Leg"),
                ctxTitle = "Channel + Demand + Triangle",
                ctxExplanation = "Surrounding context shows price leaving a Demand shelf inside a rising channel before coiling and expanding.",
                ctxAnnotations = listOf("Demand Base", "Channel", "Coil Zone", "Expansion"),
                cfTitle = "Clean Retest vs Apex Fakeout",
                cfExplanation = "Left: breakout holds on retest outside the triangle. Right: spike above upper rail collapses back below lower rail.",
                cfAnnotations = listOf("Valid Retest", "Held Rail", "Fake Spike", "Whipsaw Trap")
            )
        ),

        "BTC-009" to PatternDeepDive(
            imageId = "BTC-009",
            isDualDirectional = true,
            directionNote = "50% Equilibrium Fibonacci + Order Block confluence works symmetrically in both bullish (discount) and bearish (premium) market legs.",
            approaches = dualApproaches(
                structuralSummary = "A high-confluence retracement model combining the 0.50 equilibrium midpoint of an impulse leg with an unmitigated institutional Order Block (OB) candle.",
                structuralBullets = listOf(
                    "Anchor Fibonacci strictly from impulse swing Low to swing High (or High to Low).",
                    "Identify 0.50 midpoint separating Discount (below) from Premium (above).",
                    "Locate the last opposite-colored candle prior to strong displacement (Order Block).",
                    "Highest clarity occurs where the OB overlaps the 0.50–0.618 retracement zone."
                ),
                bullishSummary = "In a bullish uptrend, wait for price to pull back BELOW 0.50 into Discount to tap a bullish Order Block before resuming upward.",
                bullishBullets = listOf(
                    "Draw Fib from impulse Low (1.0) to impulse High (0.0).",
                    "Buying in Discount avoids chasing extended upper highs.",
                    "Bullish shift candle exiting the OB confirms renewed institutional demand."
                ),
                bearishSummary = "As illustrated in BTC-009, in a bearish downtrend wait for price to retrace ABOVE 0.50 into Premium to mitigate a bearish Order Block before dropping.",
                bearishBullets = listOf(
                    "Draw Fib from impulse High (1.0) to impulse Low (0.0).",
                    "Selling in Premium aligns with trend continuation after equilibrium rebalance.",
                    "Rejection candle off the OB confirms sellers defending the block."
                ),
                tradingSummary = "Confluence removes guesswork: combine range location (Discount/Premium) with a specific footprint candle (OB).",
                tradingBullets = listOf(
                    "Evaluation: Ensure the impulse leg broke clear market structure (BOS) before anchoring Fib.",
                    "Confirmation: Rejection wick or micro structure shift inside the overlapping OB zone.",
                    "Entry approaches: Confirmation close departing the OB rather than blind limits against strong momentum.",
                    "Invalidation & risk: Logical stop principle sits cleanly beyond the distal edge of the OB (or swing extreme).",
                    "False signal: Price slicing straight through 0.50 and the entire OB body with heavy full-bodied candles."
                )
            ),
            examples = buildFourExamples(
                renderKey = "FIB_OB",
                basicTitle = "Bearish 50% Fib + Order Block",
                basicExplanation = "Price drops with displacement, retraces into Premium above 0.50, taps the OB, and continues lower.",
                basicAnnotations = listOf("0.50 Eq", "Bearish OB", "Premium", "Drop Leg"),
                varTitle = "Bullish Discount Fib + OB",
                varExplanation = "Mirrored uptrend pullback dipping beneath 0.50 into Discount to mitigate a bullish Order Block.",
                varAnnotations = listOf("0.50 Eq", "Bullish OB", "Discount", "Rally Leg"),
                ctxTitle = "Fib + OB After Structure Break",
                ctxExplanation = "Surrounding chart shows the prior swing low breaking (BOS) to validate anchoring the Fibonacci range.",
                ctxAnnotations = listOf("Range High", "BOS Low", "Fib Anchor", "OB Tap"),
                cfTitle = "Mitigation Turn vs Full Invalidation",
                cfExplanation = "Left: price rejects cleanly from OB boundary. Right: candle closes entirely through the OB distal edge.",
                cfAnnotations = listOf("Valid Tap", "Turn Down", "OB Breached", "Invalidated")
            )
        ),

        "BTC-010" to PatternDeepDive(
            imageId = "BTC-010",
            isDualDirectional = false,
            directionNote = "This lesson compares two legitimate entry styles inside a downtrend. Approaches 2 and 3 contrast the high-confluence pullback entry with the aggressive breakout-retest variation.",
            approaches = variationApproaches(
                structuralSummary = "A comparison framework inside established bearish structure showing why trendline + horizontal level confluence differs from trading a shallow low retest.",
                structuralBullets = listOf(
                    "Identify macro downtrend using Lower Highs and Lower Lows.",
                    "Map both diagonal descending trendline resistance and horizontal broken support.",
                    "Compare risk location: higher confluent pullback versus lower breakdown shelf.",
                    "Always anchor analysis to structure rather than chasing extended red candles."
                ),
                varATabLabel = "Var A • Conf",
                varATitle = "High-Confluence Pullback Entry",
                varABadge = "PATIENT VARIATION",
                varASummary = "Wait for price to pull all the way back to where the descending trendline intersects broken horizontal structure before confirming seller rejection.",
                varABullets = listOf(
                    "Higher pullback location offers a cleaner structural invalidation point.",
                    "Multiple independent tools align at one price area.",
                    "Requires patience — some fast trends never pull back this deep."
                ),
                varBTabLabel = "Var B • Low",
                varBTitle = "Minor Low Retest Entry",
                varBBadge = "AGGRESSIVE VARIATION",
                varBSummary = "When momentum is strong and sellers refuse deep retracements, price may only kiss the underside of the most recent broken low before dropping again.",
                varBBullets = listOf(
                    "Catches faster momentum legs that miss deep trendline zones.",
                    "Higher risk of being stopped by a deeper normal pullback.",
                    "Requires smaller risk exposure or strict confirmation close."
                ),
                tradingSummary = "Match the entry style to trend tempo — never force a deep limit order in a runaway trend or chase blindly into support.",
                tradingBullets = listOf(
                    "Evaluation: Measure retracement depth of preceding waves to judge trend speed.",
                    "Confirmation: Bearish engulfing or wick rejection at the chosen structural zone.",
                    "Entry approaches: Select either Confluence Trendline Retest or Minor Low Retest based on confirmation.",
                    "Invalidation & risk: Place stop principle above the rejected Lower High; adjust position size to stop distance.",
                    "False signal: Treating a sharp trendline break to the upside as 'just another entry'."
                )
            ),
            examples = buildFourExamples(
                renderKey = "DOWNTREND_CONFLUENCE",
                basicTitle = "Trendline + S/R Confluence",
                basicExplanation = "Descending trendline meets horizontal broken support, creating a clear Lower High rejection zone.",
                basicAnnotations = listOf("Trendline", "Broken S/R", "Confluence", "Rejection"),
                varTitle = "Shallow Broken-Low Retest",
                varExplanation = "Faster momentum leg pauses just beneath the recent swing low before resuming lower without reaching the trendline.",
                varAnnotations = listOf("Broken Low", "Shallow Kiss", "Fast Drop", "No Deep PB"),
                ctxTitle = "Downtrend Multi-Leg Context",
                ctxExplanation = "Surrounding chart contrasts an early confluence retest with a late-trend minor low retest along one trendline.",
                ctxAnnotations = listOf("Leg 1 (Deep)", "Leg 2 (Mid)", "Leg 3 (Shallow)", "Macro TL"),
                cfTitle = "Valid Trend Hold vs TL Break",
                cfExplanation = "Left: price rejects confluence and breaks lower. Right: bullish impulse slices above trendline and prior LH.",
                cfAnnotations = listOf("Held LH", "Continuation", "TL Broken", "Structure Shift")
            )
        ),

        "BTC-011" to PatternDeepDive(
            imageId = "BTC-011",
            isDualDirectional = true,
            directionNote = "Breakout-Retest (S/R Flip) is one of the most universal dual-direction price action concepts.",
            approaches = dualApproaches(
                structuralSummary = "A role-reversal structure where a formerly respected horizontal boundary breaks decisively and later flips function — former Support becomes Resistance, or former Resistance becomes Support.",
                structuralBullets = listOf(
                    "Horizontal level establishes credibility via at least two prior touches.",
                    "Decisive impulse candle closes completely past the level (Breakout).",
                    "Price retraces to re-tag the broken zone (Retest).",
                    "Rejection candle confirms the flipped role holds."
                ),
                bullishSummary = "Resistance-to-Support Flip: price clears an overhead ceiling, dips back gently onto the former ceiling, finds buyers, and expands upward.",
                bullishBullets = listOf(
                    "Breakout candle closes clearly above prior resistance wicks.",
                    "Retest candles narrow with lower rejecting wicks.",
                    "Upside continuation confirms old sellers were trapped."
                ),
                bearishSummary = "Support-to-Resistance Flip (directly illustrated in BTC-011): consecutive floors break downward and each broken floor caps the next bounce lower.",
                bearishBullets = listOf(
                    "Breakdown candle closes firmly beneath prior support lows.",
                    "Pullback rallies stall right underneath the old floor.",
                    "Sequential S/R flips build disciplined stair-step trends."
                ),
                tradingSummary = "Waiting for the retest turns an emotional breakout chase into a disciplined, well-defined test of market intent.",
                tradingBullets = listOf(
                    "Evaluation: Confirm level significance — ignore minor single-candle bumps.",
                    "Confirmation: Clear rejection wick or engulfing close off the retested boundary.",
                    "Entry approaches: Retest confirmation close rather than chasing mid-air breakout candles.",
                    "Invalidation & risk: Logical stop principle sits cleanly back inside the broken side of the zone.",
                    "False signal: Immediate snap-back close inside the prior range (fakeout / deviation)."
                )
            ),
            examples = buildFourExamples(
                renderKey = "SR_FLIP",
                basicTitle = "Bearish Support → Resistance Flip",
                basicExplanation = "Price closes cleanly beneath support, pulls up to retest it as resistance, and drops away.",
                basicAnnotations = listOf("Old Support", "Breakdown", "Retest", "New Resistance"),
                varTitle = "Bullish Resistance → Support Flip",
                varExplanation = "Price clears a horizontal ceiling, pulls down to kiss the broken level as support, and rallies higher.",
                varAnnotations = listOf("Old Resistance", "Breakout", "Retest Hold", "New Support"),
                ctxTitle = "Stair-Step Consecutive Flips",
                ctxExplanation = "Surrounding downtrend prints two stacked S/R flips sequentially, connecting major structural shelves.",
                ctxAnnotations = listOf("Flip 1", "Mid Shelf", "Flip 2", "Trend Continuation"),
                cfTitle = "Clean Flip vs Range Fakeout",
                cfExplanation = "Left: retest rejects the broken line and extends lower. Right: price closes back above the level, negating the flip.",
                cfAnnotations = listOf("Valid Flip", "Held Zone", "Reclaimed", "Fakeout Trap")
            )
        )
    )
}

private fun basicAnnotationsFallback(list: List<String>) = list
