package com.aistudio.chartmaster.data

object PatternDeepDiveBatch2 {
    val items: Map<String, PatternDeepDive> = mapOf(
        "BTC-012" to PatternDeepDive(
            imageId = "BTC-012",
            isDualDirectional = true,
            directionNote = "Horizontal level reaction entry applies cleanly to both Resistance rejections (bearish) and Support bounces (bullish).",
            approaches = dualApproaches(
                structuralSummary = "A horizontal boundary reaction combined with a corrective channel pullback, creating a focused decision area where buyers or sellers repeatedly defend value.",
                structuralBullets = listOf(
                    "Identify a major horizontal level tested cleanly multiple times.",
                    "Price travels back to the level inside an orderly corrective channel.",
                    "Reaction candle or channel break reveals whether the boundary holds.",
                    "Keep focus on clean closing bodies rather than noisy micro wicks."
                ),
                bullishSummary = "Support Entry Level counterpart: price drifts downward in a corrective channel straight into major horizontal support, then breaks the channel upward.",
                bullishBullets = listOf(
                    "Lower channel wicks reject aggressively along the support floor.",
                    "Upside break out of the falling channel confirms buyers taking control.",
                    "Next swing targets the upper range boundary."
                ),
                bearishSummary = "Directly shown in BTC-012: price pulls upward inside a rising channel right into major horizontal resistance before rejecting downward and snapping the channel floor.",
                bearishBullets = listOf(
                    "Ascending channel loses upward punch approaching resistance.",
                    "Bearish rejection candle prints inside the shaded resistance band.",
                    "Break beneath the channel lower rail confirms downside release."
                ),
                tradingSummary = "Pair horizontal levels with corrective channel breaks so you do not blindly fade strong momentum.",
                tradingBullets = listOf(
                    "Evaluation: Confirm the level held previously with decisive departure moves.",
                    "Confirmation: Rejection candle at the level followed by a corrective channel break.",
                    "Entry approaches: Channel breakout close or shallow retest right off the horizontal boundary.",
                    "Invalidation & risk: Logical stop principle lies beyond the opposite boundary of the horizontal band.",
                    "False signal: Heavy trend candles closing smoothly straight through the level with no pause."
                )
            ),
            examples = buildFourExamples(
                renderKey = "RESISTANCE_CHANNEL",
                basicTitle = "Rising Channel Into Resistance",
                basicExplanation = "Price climbs steadily inside a channel directly into major horizontal resistance before rejecting downward.",
                basicAnnotations = listOf("Resistance Band", "Channel", "Rejection", "Break Down"),
                varTitle = "Falling Channel Into Support",
                varExplanation = "Mirrored bullish bounce where a declining channel lands on horizontal support and breaks upward.",
                varAnnotations = listOf("Support Band", "Down Channel", "Bounce Wick", "Break Up"),
                ctxTitle = "Range Ceiling Multi-Touch Context",
                ctxExplanation = "Surrounding sideways range displays prior resistance reactions framing the current channel arrival.",
                ctxAnnotations = listOf("Touch 1", "Touch 2", "Touch 3 (Entry)", "Mid Range"),
                cfTitle = "Rejection Hold vs Level Breakout",
                cfExplanation = "Left: price rejects resistance and breaks the channel floor. Right: strong green candle closes cleanly above resistance.",
                cfAnnotations = listOf("Valid Reject", "Channel Snap", "Level Broken", "Invalidated")
            )
        ),

        "BTC-013" to PatternDeepDive(
            imageId = "BTC-013",
            isDualDirectional = true,
            directionNote = "Channel breakout & zone retest works symmetrically for both bearish breakdowns and bullish breakouts.",
            approaches = dualApproaches(
                structuralSummary = "A three-step price action progression: price trends inside a parallel/sloped channel, breaks outside one boundary, and pulls back to retest the broken channel line inside a horizontal zone.",
                structuralBullets = listOf(
                    "Draw parallel trendlines enclosing clean swing highs and lows.",
                    "Identify decisive breakout candle closing beyond the boundary.",
                    "Mark the horizontal zone overlapping the breakout point.",
                    "Watch the retest where diagonal channel and horizontal zone intersect."
                ),
                bullishSummary = "Bullish Channel Breakout: descending channel snaps upward, pulls back cleanly onto the broken upper line plus horizontal Demand, then accelerates higher.",
                bullishBullets = listOf(
                    "Buyers force a clean close above descending channel resistance.",
                    "Pullback shrinks in candle size while defending the zone.",
                    "Bullish departure prints a fresh Higher High."
                ),
                bearishSummary = "Bearish Channel Breakdown (as in BTC-013): rising channel loses support, retests the underside of the broken line plus Supply zone, then drops strongly.",
                bearishBullets = listOf(
                    "Sellers close strongly beneath the ascending channel floor.",
                    "Weak bounce re-tags the intersection of horizontal zone and underside rail.",
                    "Expansion resumes downward toward prior swing origins."
                ),
                tradingSummary = "The highest-clarity retests happen where a broken channel rail crosses a crisp horizontal Supply/Demand shelf.",
                tradingBullets = listOf(
                    "Evaluation: Ensure at least two crisp touches on each side of the channel.",
                    "Confirmation: Break-and-close outside channel plus rejection at the intersection zone.",
                    "Entry approaches: Confirmation candle leaving the zone retest.",
                    "Invalidation & risk: Logical stop principle lies back inside the broken channel body.",
                    "False signal: Rapid whipsaw candle closing back across the midline of the channel."
                )
            ),
            examples = buildFourExamples(
                renderKey = "RISING_WEDGE_CHANNEL",
                basicTitle = "Rising Channel Break & Retest",
                basicExplanation = "Price exits beneath a rising channel, retests the underside line, and drops away cleanly.",
                basicAnnotations = listOf("Channel Rail", "Breakdown", "Retest Kiss", "Drop Leg"),
                varTitle = "Descending Channel Bullish Break",
                varExplanation = "Mirrored bullish breakout escaping above a downward channel and holding the broken rail as support.",
                varAnnotations = listOf("Upper Rail", "Breakout", "Zone Retest", "Rally Leg"),
                ctxTitle = "Channel + Horizontal Zone Cross",
                ctxExplanation = "Surrounding chart shows the retest aligning precisely where a prior horizontal pivot intersects the channel rail.",
                ctxAnnotations = listOf("Prior Pivot", "Cross Zone", "Channel Break", "Target Swing"),
                cfTitle = "Held Retest vs Re-Entry Trap",
                cfExplanation = "Left: price rejects underside rail cleanly. Right: price pushes strongly back inside the rising channel.",
                cfAnnotations = listOf("Valid Retest", "Move Lower", "Back Inside", "Invalidated")
            )
        ),

        "BTC-014" to PatternDeepDive(
            imageId = "BTC-014",
            isDualDirectional = true,
            directionNote = "ICT Killzone liquidity sweep + Balanced Price Range (-BPR / +BPR) applies symmetrically to both NY buyside and sellside sweeps.",
            approaches = dualApproaches(
                structuralSummary = "A session-timed ICT setup linking liquidity sweeps of prior session highs/lows with displacement and an overlapping Fair Value Gap/Balanced Price Range (-BPR / +BPR).",
                structuralBullets = listOf(
                    "Mark key prior highs/lows (Asian/London session extremes) holding resting stops.",
                    "Wait for active session volatility (e.g., New York Killzone) to sweep one extreme.",
                    "Require sharp opposite displacement breaking short-term market structure.",
                    "Use the resulting BPR/OB overlap as the disciplined retest reference zone."
                ),
                bullishSummary = "Sellside Sweep (+BPR): price raids resting lows beneath London/Asia low, snaps upward with displacement leaving a bullish gap, and retraces to push higher.",
                bullishBullets = listOf(
                    "Sweep clears stop-loss liquidity beneath obvious equal lows.",
                    "Fast bullish engulfing leg creates imbalance and breaks prior high.",
                    "Pullback taps +BPR / +OB before expanding upward."
                ),
                bearishSummary = "Buyside Sweep (-BPR, as captured in BTC-014): EURUSD 5m sweeps prior highs inside NY Killzone, displaces aggressively lower leaving a -BPR, then retests and drops.",
                bearishBullets = listOf(
                    "Spike takes buyside liquidity resting above earlier highs.",
                    "Sharp bearish displacement leaves a clean overlapping inefficiency (-BPR).",
                    "Orderly mitigation into the zone fuels downward continuation."
                ),
                tradingSummary = "Never enter simply because a session high was tagged — require displacement and a clean structural shift first.",
                tradingBullets = listOf(
                    "Evaluation: Check session timing and confirm a clear untouched liquidity pool.",
                    "Confirmation: Aggressive displacement candle reversing back inside range and breaking structure.",
                    "Entry approaches: Retest of the resulting -BPR/+BPR or adjacent Order Block.",
                    "Invalidation & risk: Logical stop principle sits cleanly beyond the sweep extreme wick.",
                    "False signal: Price continuing straight through session highs with sustained trending closes."
                )
            ),
            examples = buildFourExamples(
                renderKey = "LIQUIDITY_SWEEP_OB",
                basicTitle = "BSL Sweep + -BPR Drop",
                basicExplanation = "Price spikes above prior high liquidity, displaces down, retests the -BPR/OB band, and expands lower.",
                basicAnnotations = listOf("Prior High", "BSL Sweep", "-BPR / OB", "Displacement"),
                varTitle = "SSL Sweep + +BPR Rally",
                varExplanation = "Mirrored bullish model sweeping sellside lows, reclaiming quickly, and bouncing off the bullish +BPR zone.",
                varAnnotations = listOf("Prior Low", "SSL Sweep", "+BPR / OB", "Bull Shift"),
                ctxTitle = "London Extreme → NY Killzone",
                ctxExplanation = "Surrounding intraday range frames Asian/London highs sweeping right as NY volume opens.",
                ctxAnnotations = listOf("London Range", "NY Open Sweep", "MSS Down", "Session Target"),
                cfTitle = "Displacement vs Trend Breakout",
                cfExplanation = "Left: sweep snaps back and holds -BPR. Right: sustained candle closes above the sweep high invalidate the reversal.",
                cfAnnotations = listOf("Valid Sweep", "Drop Confirmed", "Breakout Hold", "Invalidated")
            )
        ),

        "BTC-015" to PatternDeepDive(
            imageId = "BTC-015",
            isDualDirectional = false,
            directionNote = "A Dragonfly Doji is strictly defined by Open ≈ Close ≈ High with a long lower wick. Approaches 2 and 3 examine two legitimate contextual variations without inventing a bearish dragonfly rule.",
            approaches = variationApproaches(
                structuralSummary = "A textbook T-shaped rejection candle where price opens, plunges sharply lower, and rallies all the way back to close at or near the opening high — leaving virtually zero upper wick.",
                structuralBullets = listOf(
                    "Open and Close occur nearly at the identical upper price (flat top).",
                    "Extended lower shadow documents rejected downward selling pressure.",
                    "Minimal upper wick shows buyers controlled the close.",
                    "Meaning depends strongly on surrounding trend and level location."
                ),
                varATabLabel = "Var A • Base",
                varATitle = "Support Bottom Dragonfly",
                varABadge = "BULLISH VARIATION",
                varASummary = "After a clear downtrend into horizontal Support or Demand, the Dragonfly Doji signals potent absorption of selling pressure and warns of an upside turn.",
                varABullets = listOf(
                    "Long wick probes beneath support before snapping back.",
                    "Follow-through green candle closing above the flat top validates buyers.",
                    "Stronger when aligned with higher-timeframe structure."
                ),
                varBTabLabel = "Var B • Mid",
                varBTitle = "Mid-Range Indecision Warning",
                varBBadge = "CONTEXTUAL VARIATION",
                varBSummary = "When printed inside noisy sideways consolidation or after an extended rally, a Dragonfly shape signals temporary indecision rather than a reliable buy signal.",
                varBBullets = listOf(
                    "Lacks resting downside liquidity or trapped sellers to fuel reversal.",
                    "Can precede sideways chop or sudden breakdown if next candle closes red.",
                    "Teaches why candle anatomy always needs location context."
                ),
                tradingSummary = "Use the Dragonfly Doji as an alert — not a standalone trigger — and always verify location and next-candle confirmation.",
                tradingBullets = listOf(
                    "Evaluation: Confirm long lower wick at key Support/Demand after a directional decline.",
                    "Confirmation: Next candle closing decisively above the Doji high.",
                    "Entry approaches: Confirmation close above the flat top or micro pullback into the upper third of the wick.",
                    "Invalidation & risk: Logical stop principle lies just beneath the lower wick extreme.",
                    "False signal: Treating a T-shaped candle in choppy mid-range air as a reversal guarantee."
                )
            ),
            examples = buildFourExamples(
                renderKey = "DRAGONFLY_DOJI",
                basicTitle = "Dragonfly Doji Anatomy",
                basicExplanation = "Clean T-shape with Open, Close, and High clustered at the top and a long lower rejection wick.",
                basicAnnotations = listOf("Open=Close=High", "Long Lower Wick", "Demand Base", "Next Candle"),
                varTitle = "Dragonfly at Support Bounce",
                varExplanation = "Preceding red candles drop into Support where the Dragonfly sweeps lows before bullish follow-through.",
                varAnnotations = listOf("Prior Drop", "Support Sweep", "Dragonfly", "Confirm Close"),
                ctxTitle = "Indecision Mid-Range Context",
                ctxExplanation = "Same candle shape appearing inside tight sideways chop without strong support — lower reliability.",
                ctxAnnotations = listOf("Sideways Range", "No Key Level", "Indecision", "Wait for Break"),
                cfTitle = "Confirmed High vs Broken Low",
                cfExplanation = "Left: bullish candle clears the flat top. Right: bearish candle closes beneath the long lower wick.",
                cfAnnotations = listOf("Top Cleared", "Valid Turn", "Low Breached", "Invalidated")
            )
        ),

        "BTC-016" to PatternDeepDive(
            imageId = "BTC-016",
            isDualDirectional = true,
            directionNote = "SMC Rejection Block (-RB/+RB), Inverse FVG (-IFVG/+IFVG), and Order Block (-OB/+OB) sequences function symmetrically in both bullish and bearish directions.",
            approaches = dualApproaches(
                structuralSummary = "A multi-layer institutional reversal sequence combining a wick Rejection Block (-RB), an internal Market Structure Shift (MSS), a flipped Fair Value Gap (-IFVG), and an Order Block (-OB).",
                structuralBullets = listOf(
                    "Price sweeps resting liquidity and prints an elongated rejection wick (RB).",
                    "Strong displacement breaks the opposite minor swing (MSS).",
                    "A previously respected FVG flips polarity into an Inverse FVG (IFVG).",
                    "Retest of the aligned IFVG and OB zone frames structured continuation."
                ),
                bullishSummary = "Bullish +RB / +IFVG / +OB: sellside sweep forms a lower-wick +RB, displacement shifts structure upward (MSS), turning an old bearish FVG into supportive +IFVG.",
                bullishBullets = listOf(
                    "Deep lower wick marks absorption beneath equal lows.",
                    "Bullish close flips prior bearish gap into support.",
                    "Price mitigates +IFVG/+OB before pushing toward opposing highs."
                ),
                bearishSummary = "Directly shown in BTC-016: buyside sweep forms a -RB, MSS breaks down, the prior bullish FVG fails and turns into -IFVG aligned with -OB before dropping cleanly.",
                bearishBullets = listOf(
                    "Upper wick sweeps buyside liquidity (Equal Highs / focus level).",
                    "Strong drop invalidates the prior +FVG, inverting it into -IFVG resistance.",
                    "Immediate rebalance and breakaway gap confirm seller dominance."
                ),
                tradingSummary = "Stacking three independent SMC signatures (-RB, MSS, -IFVG/-OB) improves selectivity versus trading any single FVG alone.",
                tradingBullets = listOf(
                    "Evaluation: Ensure liquidity was actually swept prior to forming the Rejection Block.",
                    "Confirmation: Decisive displacement candle shifting structure and inverting the FVG.",
                    "Entry approaches: Retest into the flipped IFVG/OB overlap zone.",
                    "Invalidation & risk: Logical stop principle lies beyond the -RB / sweep wick extreme.",
                    "False signal: Slow overlapping drift across an FVG with no true displacement or MSS."
                )
            ),
            examples = buildFourExamples(
                renderKey = "RB_IFVG_OB",
                basicTitle = "Bearish -RB / -IFVG / -OB",
                basicExplanation = "Upper wick rejection block sweeps highs, triggers MSS down, inverts the FVG, and continues lower.",
                basicAnnotations = listOf("-RB Sweep", "MSS", "-IFVG", "-OB"),
                varTitle = "Bullish +RB / +IFVG / +OB",
                varExplanation = "Mirrored bottoming reversal where sellside sweep creates +RB, upward MSS, and supportive +IFVG/+OB.",
                varAnnotations = listOf("+RB Sweep", "MSS Up", "+IFVG", "+OB"),
                ctxTitle = "Full Liquidity & HTF Alignment",
                ctxExplanation = "Surrounding chart links Equal Highs, BSL sweep, Breakaway Gap, and lower Immediate Rebalance target.",
                ctxAnnotations = listOf("Equal Highs", "Breakaway Gap", "Rebalance", "HTF Target"),
                cfTitle = "IFVG Hold vs Failed Inversion",
                cfExplanation = "Left: price respects the flipped -IFVG and drops. Right: buyers reclaim above -RB extreme, invalidating reversal.",
                cfAnnotations = listOf("Valid Flip", "Drop Leg", "-RB Breached", "Invalidated")
            )
        ),

        "BTC-017" to PatternDeepDive(
            imageId = "BTC-017",
            isDualDirectional = false,
            directionNote = "A Rising Wedge is structurally a bearish exhaustion pattern. Approaches 2 and 3 contrast its reversal-top form and its bearish-continuation form cleanly.",
            approaches = variationApproaches(
                structuralSummary = "Two upward-sloping trendlines converging tightly as successive rallies cover progressively less vertical distance, exposing weakening buyer momentum.",
                structuralBullets = listOf(
                    "Upper resistance line climbs gradually while lower support line climbs steeper.",
                    "Swing highs make marginal progress even as candles crowd upward.",
                    "Compression traps late breakout buyers near the tightening apex.",
                    "Sharp break beneath the lower ascending rail releases pent-up selling."
                ),
                varATabLabel = "Var A • Rev",
                varATitle = "Topping Reversal Rising Wedge",
                varABadge = "BEARISH REVERSAL",
                varASummary = "Appearing at the end of a long uptrend, the wedge signals final buyer exhaustion and often drops sharply back toward the origin of the wedge.",
                varABullets = listOf(
                    "Follows an extended bullish trend leg showing deceleration.",
                    "Often coincides with resistance zones or weakening momentum.",
                    "Breakdown reverses macro market structure lower."
                ),
                varBTabLabel = "Var B • Cont",
                varBTitle = "Downtrend Continuation Wedge",
                varBBadge = "BEARISH CONTINUATION",
                varBSummary = "Appearing as a slow corrective bounce inside a larger downtrend, the wedge acts like an uphill pause before sellers drive a new Lower Low.",
                varBBullets = listOf(
                    "Wedge peak stays below the preceding macro Lower High.",
                    "Generally resolves faster because macro order flow is already bearish.",
                    "Aligns smoothly with Supply zones."
                ),
                tradingSummary = "Wait for the steeper lower support line to break decisively — shorting prematurely into the wedge top invites repeated stop-outs.",
                tradingBullets = listOf(
                    "Evaluation: Require at least two clear converging touches on both upper and lower rails.",
                    "Confirmation: Full bearish candle close beneath the lower ascending boundary.",
                    "Entry approaches: Breakdown close or shallow retest of the underside of the broken support line.",
                    "Invalidation & risk: Logical stop principle lies above the final wedge high.",
                    "False signal: Strong upside expansion closing cleanly above the upper wedge rail."
                )
            ),
            examples = buildFourExamples(
                renderKey = "RISING_WEDGE",
                basicTitle = "Standard Rising Wedge",
                basicExplanation = "Upward-sloping converging lines squeeze momentum tighter before breaking beneath the steeper lower rail.",
                basicAnnotations = listOf("Upper Rail", "Lower Rail", "Tightening", "Breakdown"),
                varTitle = "Continuation Rising Wedge",
                varExplanation = "Bearish macro impulse followed by a slow rising wedge bounce that breaks lower into a new Lower Low.",
                varAnnotations = listOf("Prior Drop", "Corrective Wedge", "LH Cap", "LL Expansion"),
                ctxTitle = "Wedge Into HTF Resistance",
                ctxExplanation = "Surrounding uptrend pushes the apex right against a higher-timeframe supply ceiling prior to snapback.",
                ctxAnnotations = listOf("HTF Supply", "Apex Trap", "Break Close", "Wedge Origin"),
                cfTitle = "Valid Drop vs Upside Blowout",
                cfExplanation = "Left: lower rail breaks and holds as resistance. Right: buyers surge decisively above upper rail, breaking wedge logic.",
                cfAnnotations = listOf("Confirmed Down", "Retest Hold", "Upper Break", "Invalidated")
            )
        ),

        "BTC-018" to PatternDeepDive(
            imageId = "BTC-018",
            isDualDirectional = false,
            directionNote = "Inverted Head & Shoulders is a bullish bottoming reversal. Approaches 2 and 3 cover a legitimate slanted-neckline variation and its mirror top counterpart.",
            approaches = variationApproaches(
                structuralSummary = "A three-trough bottoming reversal terminating a downtrend: Left Shoulder, deeper central Head, higher Right Shoulder, and an overhead Neckline resistance capping the interim rallies.",
                structuralBullets = listOf(
                    "Prior downtrend pushes into Left Shoulder low and rebounds.",
                    "Head sweeps lower to exhaust remaining sellers, then snaps back to Neckline.",
                    "Right Shoulder prints a Higher Low showing buyers entering earlier.",
                    "Decisive close above the Neckline validates the bottoming transition."
                ),
                varATabLabel = "Var A • Slope",
                varATitle = "Slanted Neckline Variation",
                varABadge = "BULLISH VARIATION",
                varASummary = "Not every neckline is flat: an upward-sloping neckline reflects eager buyers, while a downward-sloping neckline can trigger faster early breakouts.",
                varABullets = listOf(
                    "Connect the two interim swing highs faithfully — never force a flat line.",
                    "Downward-tilting neckline confirms shift sooner once crossed.",
                    "Retest along the tilted line often creates clean structural support."
                ),
                varBTabLabel = "Var B • Top",
                varBTitle = "Mirror: Standard H&S Top",
                varBBadge = "COUNTERPART STRUCTURE",
                varBSummary = "Flipped upside down at market highs (see BTC-001), the exact same three-swing psychology warns of distribution and downside reversal.",
                varBBullets = listOf(
                    "Inverse H&S builds accumulation beneath resistance.",
                    "Standard H&S builds distribution above support.",
                    "Direction always mirrors the preceding trend into the pattern."
                ),
                tradingSummary = "Treat the Right Shoulder as preparation and the Neckline break-and-retest as confirmation.",
                tradingBullets = listOf(
                    "Evaluation: Ensure a clear prior downtrend and a visibly higher Right Shoulder.",
                    "Confirmation: Strong bullish candle closing completely above the Neckline.",
                    "Entry approaches: Breakout close or pullback retest turning the Neckline into support.",
                    "Invalidation & risk: Logical stop principle lies below the Right Shoulder low (or Head on wide swings).",
                    "False signal: Upper wick briefly spiking above the Neckline before collapsing back inside."
                )
            ),
            examples = buildFourExamples(
                renderKey = "INV_HEAD_SHOULDERS",
                basicTitle = "Standard Inverse H&S",
                basicExplanation = "Left Shoulder, deeper Head, higher Right Shoulder beneath a horizontal Neckline before breaking upward.",
                basicAnnotations = listOf("LS", "Head", "RS (HL)", "Neckline", "Breakout"),
                varTitle = "Slanted Neckline Inverse H&S",
                varExplanation = "Downward-sloping neckline connecting descending interim peaks breaks upward cleanly once Right Shoulder holds.",
                varAnnotations = listOf("Tilted Neckline", "Deep Head", "Higher Low", "Early Break"),
                ctxTitle = "Accumulation Inside HTF Demand",
                ctxExplanation = "Surrounding downtrend sweeps into a broader Demand block where the Head clears stops prior to reversal.",
                ctxAnnotations = listOf("Prior Drop", "HTF Demand", "Head Sweep", "BOS Higher"),
                cfTitle = "Neckline Hold vs RS Breakdown",
                cfExplanation = "Left: price clears Neckline and holds it as support. Right: sellers crush Right Shoulder below Head low.",
                cfAnnotations = listOf("Valid Break", "Retest Support", "RS Failed", "Invalidated")
            )
        ),

        "BTC-019" to PatternDeepDive(
            imageId = "BTC-019",
            isDualDirectional = false,
            directionNote = "Falling Wedge + Hammer is a bullish combination. Approaches 2 and 3 examine its bottoming-reversal and uptrend-continuation variations honestly.",
            approaches = variationApproaches(
                structuralSummary = "A converging downward wedge whose lower rail absorbs selling with a crisp Hammer rejection candle, uniting structural contraction with single-candle buyer conviction.",
                structuralBullets = listOf(
                    "Upper resistance slopes steeper downward while lower support flattens gradually.",
                    "Candle ranges compress as bearish momentum fades.",
                    "Hammer candle probes the lower rail and closes high with a long rejection wick.",
                    "Break above the upper descending wedge boundary confirms reversal."
                ),
                varATabLabel = "Var A • Rev",
                varATitle = "Bottoming Reversal Wedge",
                varABadge = "BULLISH REVERSAL",
                varASummary = "After a prolonged selloff, the Falling Wedge exhausts remaining sellers while the Hammer marks the exact rejection low near the apex.",
                varABullets = listOf(
                    "Downward thrust decelerates into tight overlapping waves.",
                    "Hammer wick sweeps resting sell stops along the bottom rail.",
                    "Breakout starts a fresh bullish trend phase."
                ),
                varBTabLabel = "Var B • Cont",
                varBTitle = "Uptrend Continuation Wedge",
                varBBadge = "BULLISH CONTINUATION",
                varBSummary = "Inside an active uptrend, a shallow Falling Wedge acts like an orderly flag pullback before continuing higher.",
                varBBullets = listOf(
                    "Pullback stays above the prior major Higher Low.",
                    "Hammer confirms buyers stepped back in early.",
                    "Breakout typically aims to extend past the prior impulse high."
                ),
                tradingSummary = "The Hammer identifies location, while the wedge upper-line break confirms the buyers truly won control.",
                tradingBullets = listOf(
                    "Evaluation: Confirm genuine converging downward rails and a true long-wick Hammer at support.",
                    "Confirmation: Bullish candle closing cleanly above the upper descending wedge rail.",
                    "Entry approaches: Upper-rail breakout close or shallow retest turning the rail into support.",
                    "Invalidation & risk: Logical stop principle lies just beneath the Hammer lower wick extreme.",
                    "False signal: Heavy bearish close slicing straight through both the Hammer wick and lower wedge rail."
                )
            ),
            examples = buildFourExamples(
                renderKey = "FALLING_WEDGE_HAMMER",
                basicTitle = "Falling Wedge + Hammer",
                basicExplanation = "Converging downward rails squeeze into a long-wick Hammer at support before breaking upward.",
                basicAnnotations = listOf("Upper Rail", "Lower Rail", "Hammer", "Breakout"),
                varTitle = "Uptrend Continuation Flag Wedge",
                varExplanation = "After an impulse rally, a compact falling wedge dips slightly before a Hammer sparks trend continuation.",
                varAnnotations = listOf("Prior Rally", "Pullback Wedge", "Hammer HL", "New High"),
                ctxTitle = "Wedge Resting on HTF Demand",
                ctxExplanation = "Surrounding chart frames the Hammer wick dipping directly inside a broader Demand shelf before expansion.",
                ctxAnnotations = listOf("HTF Demand", "Wick Sweep", "Rail Break", "Target High"),
                cfTitle = "Confirmed Break vs Rail Collapse",
                cfExplanation = "Left: price clears the upper rail and trends higher. Right: sellers close decisively beneath Hammer wick low.",
                cfAnnotations = listOf("Valid Break", "Held Support", "Hammer Lost", "Invalidated")
            )
        ),

        "BTC-020" to PatternDeepDive(
            imageId = "BTC-020",
            isDualDirectional = true,
            directionNote = "Source image BTC-020 remains flagged NEEDS_REVIEW because a blue pen and overlay banner partially obscure right-side labels. Educational reconstruction stays strictly faithful to visible BOS + POI + FVG principles.",
            approaches = dualApproaches(
                structuralSummary = "A three-part SMC continuation model uniting Break of Structure (BOS), a resting Point of Interest (POI) liquidity zone, and an overlapping Fair Value Gap / Inverse FVG.",
                structuralBullets = listOf(
                    "Identify a clear Break of Structure (BOS) confirming active directional momentum.",
                    "Mark the originating Point of Interest (POI) zone where strong displacement began.",
                    "Spot any Fair Value Gap (FVG) / IFVG inefficiency positioned above/inside the POI.",
                    "Wait for disciplined mitigation back into the overlapping zone."
                ),
                bullishSummary = "Bullish BOS + POI + FVG (depicted in BTC-020): price breaks prior swing high upward, pulls back into the Demand POI + FVG/IFVG pocket, and expands upward.",
                bullishBullets = listOf(
                    "Upward BOS verifies buyers remain in structural control.",
                    "Retracement refills the imbalance zone rather than chasing high candles.",
                    "Bullish response candle signals continuation toward prior high liquidity."
                ),
                bearishSummary = "Bearish BOS + POI + FVG counterpart: price breaks a prior low downward, pulls back into overhead Supply POI + bearish FVG, and continues lower.",
                bearishBullets = listOf(
                    "Downward BOS confirms bearish structural order flow.",
                    "Pullback fills inefficiency back into premium pricing.",
                    "Bearish rejection off the overlap drives the next downward wave."
                ),
                tradingSummary = "Note: Source photo awaits cleaner re-upload for full text verification; focus on clean structural sequence rather than obscured right-side captions.",
                tradingBullets = listOf(
                    "Evaluation: Confirm BOS actually closed beyond the swing — avoid treating weak wicks as BOS.",
                    "Confirmation: Clear rejection or lower-timeframe shift inside the POI/FVG overlap.",
                    "Entry approaches: Retest mitigation inside the POI/FVG pocket.",
                    "Invalidation & risk: Logical stop principle lies beyond the far edge of the POI zone.",
                    "False signal: Heavy impulse slicing straight through both FVG and POI base."
                )
            ),
            examples = buildFourExamples(
                renderKey = "BOS_POI_FVG",
                basicTitle = "Bullish BOS + POI + FVG",
                basicExplanation = "Price breaks prior high (BOS), retraces to mitigate the aligned FVG and POI zone, then resumes upward.",
                basicAnnotations = listOf("BOS", "FVG", "POI Zone", "Continuation"),
                varTitle = "Bearish BOS + POI + FVG",
                varExplanation = "Mirrored downtrend sequence breaking lower, pulling up into overhead Supply POI/FVG, and dropping.",
                varAnnotations = listOf("Bearish BOS", "Bearish FVG", "Supply POI", "Drop Leg"),
                ctxTitle = "BOS Continuation Inside Trend",
                ctxExplanation = "Surrounding multi-swing uptrend places the POI directly over a previously broken resistance shelf.",
                ctxAnnotations = listOf("Prior Shelf", "BOS Impulse", "Overlap FVG", "Target High"),
                cfTitle = "Mitigation Hold vs POI Failure",
                cfExplanation = "Left: price taps FVG/POI cleanly and expands upward. Right: candle closes entirely below the POI floor.",
                cfAnnotations = listOf("Valid Tap", "Bull Continue", "POI Broken", "Invalidated")
            )
        ),

        "BTC-021" to PatternDeepDive(
            imageId = "BTC-021",
            isDualDirectional = true,
            directionNote = "Buyside/Sellside Liquidity Grab paired with higher-timeframe candle synchronization works identically in both bullish and bearish directions.",
            approaches = dualApproaches(
                structuralSummary = "A multi-timeframe ICT execution framework combining Equal Highs/Lows liquidity sweeps during an active session (e.g., NY) with higher-timeframe (4hr) candle alignment and an OB/IFVG entry zone.",
                structuralBullets = listOf(
                    "Identify Equal Highs (BSL) or Equal Lows (SSL) where resting stop liquidity clusters.",
                    "Check higher-timeframe (4hr) candle bias and wick context before dropping to 5m.",
                    "Wait for the sweep leg to pierce the equal level and snap back inside.",
                    "Use the freshly printed IFVG or Order Block to frame the structural move."
                ),
                bullishSummary = "Sellside Liquidity Grab (+OB): price raids Equal Lows during session volatility, aligns with a lower-wick 4hr bullish rejection, shifts upward, and holds +OB/+IFVG.",
                bullishBullets = listOf(
                    "Below Equal Lows, sellers trigger stops that fuel institutional buying.",
                    "4hr candle prints a supportive lower wick validating upside intent.",
                    "5m IFVG/OB retest aligns micro timing with macro direction."
                ),
                bearishSummary = "Buyside Liquidity Grab (-OB, directly illustrated in BTC-021): NY session sweeps Equal Highs on EURUSD 5m in sync with a bearish 4hr candle rejection before dropping off -OB/IFVG.",
                bearishBullets = listOf(
                    "Buyside sweep clears resting stops sitting above obvious highs.",
                    "Aligned 4hr red candle confirms higher-timeframe distribution.",
                    "Bearish shift back below equal highs opens downward expansion."
                ),
                tradingSummary = "Synchronizing a 5m sweep with a 4hr candle gives dramatic clarity compared to staring at a single low timeframe alone.",
                tradingBullets = listOf(
                    "Evaluation: Map untouched Equal Highs/Lows first, then verify 4hr candle context.",
                    "Confirmation: Fast reclaim inside the swept level plus structural shift on 5m.",
                    "Entry approaches: Retest of the resulting IFVG / Order Block inside the reversal leg.",
                    "Invalidation & risk: Logical stop principle sits cleanly beyond the sweep wick extreme.",
                    "False signal: Sweeping highs during a surging 4hr breakout candle with zero rejection."
                )
            ),
            examples = buildFourExamples(
                renderKey = "NY_LIQUIDITY_GRAB",
                basicTitle = "BSL Liquidity Grab + -OB",
                basicExplanation = "Price pierces Equal Highs to raid stops, shifts lower, retests the -OB/IFVG, and drops cleanly.",
                basicAnnotations = listOf("Equal Highs", "BSL Sweep", "IFVG / -OB", "4hr Sync"),
                varTitle = "SSL Liquidity Grab + +OB",
                varExplanation = "Mirrored bullish sweep below Equal Lows aligning with upward displacement and supportive +OB/+IFVG.",
                varAnnotations = listOf("Equal Lows", "SSL Sweep", "IFVG / +OB", "Bullish Leg"),
                ctxTitle = "5m Sweep Synced With 4hr Candle",
                ctxExplanation = "Surrounding chart links intraday Equal Highs raid directly to a forming higher-timeframe upper rejection wick.",
                ctxAnnotations = listOf("HTF 4hr Wick", "NY Session", "5m MSS", "Opposing Pool"),
                cfTitle = "Valid Reclaim vs Breakout Hold",
                cfExplanation = "Left: sweep snaps back below Equal Highs and respects -OB. Right: strong closes hold above the sweep high.",
                cfAnnotations = listOf("Trap Confirmed", "Drop Leg", "Held High", "Invalidated")
            )
        )
    )
}
