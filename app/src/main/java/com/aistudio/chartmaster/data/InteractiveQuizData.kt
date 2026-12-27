package com.aistudio.chartmaster.data

enum class QuizTrack(val id: String, val title: String, val subtitle: String) {
    CHART_ID("chart_id", "Chart Identification Quiz", "Read structure, zones, and breaks on candlestick charts."),
    CANDLESTICK("candlestick", "Candlestick Recognition Test", "Identify wick rejection, Doji, and candle anatomy."),
    PATTERN_CHALLENGE("pattern_challenge", "Pattern Challenge", "Spot confirmation vs invalidation traps accurately.")
}

data class QuizQuestion(
    val id: String,
    val track: QuizTrack,
    val prompt: String,
    val example: VisualExampleSpec,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

object InteractiveQuizData {
    val questions: List<QuizQuestion> = listOf(
        // Track 1: Chart Identification
        QuizQuestion(
            id = "q_cid_1",
            track = QuizTrack.CHART_ID,
            prompt = "Which market structure reversal sequence is illustrated here?",
            example = VisualExampleSpec("Quiz", ExampleType.BASIC, "Three-Peak Top", "", emptyList(), 0, "HS_DISTRIBUTION"),
            options = listOf("Head & Shoulders + Distribution", "Falling Wedge Breakout", "Ascending Triangle", "Dragonfly Doji Base"),
            correctIndex = 0,
            explanation = "Three peaks (Left Shoulder, higher Head, lower Right Shoulder) rest on a horizontal Neckline before distributing and breaking downward."
        ),
        QuizQuestion(
            id = "q_cid_2",
            track = QuizTrack.CHART_ID,
            prompt = "After breaking below horizontal support, what role does the zone play on the pullback?",
            example = VisualExampleSpec("Quiz", ExampleType.BASIC, "Role Reversal", "", emptyList(), 0, "SR_FLIP"),
            options = listOf("New Support floor", "New Resistance ceiling (S → R flip)", "Random midpoint", "Guaranteed reversal top"),
            correctIndex = 1,
            explanation = "A decisive close beneath support followed by an underside retest flips former Support into Resistance."
        ),
        QuizQuestion(
            id = "q_cid_3",
            track = QuizTrack.CHART_ID,
            prompt = "In a bearish retracement anchored High-to-Low, what region lies ABOVE the 0.50 Fib midpoint?",
            example = VisualExampleSpec("Quiz", ExampleType.BASIC, "Fib + OB", "", emptyList(), 0, "FIB_OB"),
            options = listOf("Discount zone", "Breakaway gap", "Premium zone", "Consolidation floor"),
            correctIndex = 2,
            explanation = "Above 0.50 Equilibrium is Premium — where bearish continuation analysis commonly evaluates Order Blocks."
        ),
        QuizQuestion(
            id = "q_cid_4",
            track = QuizTrack.CHART_ID,
            prompt = "Which harmonic measurement defines point D in this four-pivot chart?",
            example = VisualExampleSpec("Quiz", ExampleType.BASIC, "Harmonic Swing", "", emptyList(), 0, "ABCD"),
            options = listOf("Leg CD mirrors leg AB symmetrically", "Point C breaks past A", "Horizontal range midpoint", "Triple bottom sweep"),
            correctIndex = 0,
            explanation = "AB=CD completes when leg CD projects approximately equal in length to impulse leg AB into the PRZ."
        ),

        // Track 2: Candlestick Recognition
        QuizQuestion(
            id = "q_cnd_1",
            track = QuizTrack.CANDLESTICK,
            prompt = "A candle with Open ≈ Close ≈ High and a long lower shadow at support is a:",
            example = VisualExampleSpec("Quiz", ExampleType.BASIC, "T-Shape Candle", "", emptyList(), 0, "DRAGONFLY_DOJI"),
            options = listOf("Gravestone Doji", "Dragonfly Doji", "Bearish Marubozu", "Inside Bar"),
            correctIndex = 1,
            explanation = "Dragonfly Doji forms when sellers drive price low, then buyers push all the way back up to the flat open/high."
        ),
        QuizQuestion(
            id = "q_cnd_2",
            track = QuizTrack.CANDLESTICK,
            prompt = "What makes the highlighted Hammer meaningful in this setup?",
            example = VisualExampleSpec("Quiz", ExampleType.BASIC, "Hammer Context", "", emptyList(), 0, "HAMMER"),
            options = listOf("Long lower wick rejecting key support", "It appears in the middle of a range", "It has no lower wick", "It guarantees a profitable trade"),
            correctIndex = 0,
            explanation = "A Hammer only holds analytical weight in context — such as rejecting Support after a clear decline, followed by confirmation."
        ),
        QuizQuestion(
            id = "q_cnd_3",
            track = QuizTrack.CANDLESTICK,
            prompt = "Combining a Falling Wedge with a Hammer at the lower rail primarily signals:",
            example = VisualExampleSpec("Quiz", ExampleType.BASIC, "Wedge + Hammer", "", emptyList(), 0, "FALLING_WEDGE_HAMMER"),
            options = listOf("Strong bearish continuation", "Potential bullish exhaustion & breakout", "Sideways range lock", "Immediate short entry"),
            correctIndex = 1,
            explanation = "Downward converging rails show waning selling pressure, while the Hammer highlights buyer rejection right at support."
        ),

        // Track 3: Pattern Challenge (Confirm vs Invalidate)
        QuizQuestion(
            id = "q_pat_1",
            track = QuizTrack.PATTERN_CHALLENGE,
            prompt = "What turns a potential Rising Wedge breakdown into an INVALIDATED setup?",
            example = VisualExampleSpec("Quiz", ExampleType.CONFIRM_FAIL, "Wedge Check", "", emptyList(), 3, "RISING_WEDGE"),
            options = listOf("Weak wick beneath lower rail", "Clean close above the upper wedge rail", "Consolidation near apex", "Lower highs forming"),
            correctIndex = 1,
            explanation = "Sustained full-body closes above the upper ascending wedge rail invalidate bearish exhaustion logic."
        ),
        QuizQuestion(
            id = "q_pat_2",
            track = QuizTrack.PATTERN_CHALLENGE,
            prompt = "In a Double Top with bearish oscillator divergence, what confirms the shift?",
            example = VisualExampleSpec("Quiz", ExampleType.CONFIRM_FAIL, "Neckline Check", "", emptyList(), 3, "DOUBLE_TOP_DIV"),
            options = listOf("Divergence alone", "Touching Top 2 once", "Decisive close below the central Neckline", "Seeing a green candle"),
            correctIndex = 2,
            explanation = "Never rely on divergence alone — require price structure (Neckline breakdown) to confirm."
        ),
        QuizQuestion(
            id = "q_pat_3",
            track = QuizTrack.PATTERN_CHALLENGE,
            prompt = "After sweeping buyside liquidity above Equal Highs, what confirms the bearish SMC setup?",
            example = VisualExampleSpec("Quiz", ExampleType.CONFIRM_FAIL, "Sweep Check", "", emptyList(), 3, "LIQUIDITY_SWEEP_OB"),
            options = listOf("Continuing steadily above the highs", "Displacement down breaking internal structure (MSS)", "Low-volume sideways chop", "Entering before any candle closes"),
            correctIndex = 1,
            explanation = "A sweep must be paired with strong displacement and MSS back inside range; sustained closes above invalidate it."
        ),
        QuizQuestion(
            id = "q_pat_4",
            track = QuizTrack.PATTERN_CHALLENGE,
            prompt = "What defines a valid Inverse Head & Shoulders invalidation boundary?",
            example = VisualExampleSpec("Quiz", ExampleType.CONFIRM_FAIL, "IHS Check", "", emptyList(), 3, "INV_HEAD_SHOULDERS"),
            options = listOf("Right Shoulder holding above Head", "Price dropping cleanly below the Right Shoulder / Head", "Slanted neckline touching twice", "Pullback to test Neckline as support"),
            correctIndex = 1,
            explanation = "If sellers drive price below the Right Shoulder (and certainly below the Head), the bottoming Higher-Low thesis fails."
        )
    )

    fun byTrack(track: QuizTrack): List<QuizQuestion> = questions.filter { it.track == track }
}
