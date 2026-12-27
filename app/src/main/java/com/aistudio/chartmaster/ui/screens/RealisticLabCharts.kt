package com.aistudio.chartmaster.ui.screens

import kotlin.math.abs

data class LabCandle(val o: Float, val h: Float, val l: Float, val c: Float)

data class LabExercise(
    val id: String,
    val title: String,
    val difficulty: String, // "HARD" or "PRO"
    val pairLabel: String,
    val priceHigh: Double,
    val priceLow: Double,
    val decimals: Int,
    val linkedLessonId: String,
    val initialVisible: Int,
    val taskPrompt: String,
    val spoilerNote: String,
    val candles: List<LabCandle>
)

/**
 * Generates dense, realistic multi-swing Forex candlestick sequences with overlapping pullbacks,
 * doji hesitation bars, inducement wicks, and asymmetrical noise — NOT clean textbook cartoons.
 * Strictly labeled as simulated educational reconstructions (not live broker ticks).
 */
private fun generateRealisticBars(
    anchors: List<Float>,
    totalBars: Int,
    seed: Int,
    wickScale: Float = 0.042f,
    chopAmp: Float = 0.028f,
    spikeBars: Map<Int, Pair<Float, Float>> = emptyMap() // barIndex -> (extraUpperWick, extraLowerWick)
): List<LabCandle> {
    val result = mutableListOf<LabCandle>()
    val segs = anchors.lastIndex.coerceAtLeast(1)
    var prevClose = anchors.first()

    for (i in 0 until totalBars) {
        val t = i.toFloat() / (totalBars - 1).coerceAtLeast(1) * segs
        val idx = t.toInt().coerceIn(0, segs - 1)
        val frac = t - idx
        val target = anchors[idx] + (anchors[idx + 1] - anchors[idx]) * frac

        // Deterministic pseudo-random noise (-1f..1f)
        fun noise(k: Int): Float {
            val v = ((i * 73 + seed * 31 + k * 19) * 1103515245 + 12345) and 0x7fffffff
            return (v % 1000) / 500f - 1f
        }

        val open = prevClose
        val jitter = noise(1) * chopAmp
        // Inject occasional counter-trend pullbacks and tiny doji hesitation bars
        val isDoji = abs(noise(2)) > 0.78f
        val isCounter = i % 4 == 2 && abs(noise(3)) > 0.1f
        val rawClose = when {
            isDoji -> open + noise(4) * 0.008f
            isCounter -> open - (target - open) * 0.55f + jitter * 0.6f
            else -> target + jitter
        }
        val close = rawClose.coerceIn(0.11f, 0.89f)

        val upperNoise = (0.25f + abs(noise(5)) * 1.1f) * wickScale
        val lowerNoise = (0.25f + abs(noise(6)) * 1.1f) * wickScale
        val (extraUp, extraDn) = spikeBars[i] ?: (0f to 0f)

        val high = (minOf(open, close) - upperNoise - extraUp).coerceIn(0.03f, 0.94f)
        val low = (maxOf(open, close) + lowerNoise + extraDn).coerceIn(0.06f, 0.97f)

        result.add(LabCandle(open, high, low, close))
        prevClose = close
    }
    return result
}

object RealisticLabCharts {
    val exercises: List<LabExercise> = listOf(
        LabExercise(
            id = "lab_hard_asia_bsl",
            title = "Asia Chop & BSL Trap",
            difficulty = "HARD",
            pairLabel = "SIM EURUSD • 15m",
            priceHigh = 1.0940,
            priceLow = 1.0800,
            decimals = 4,
            linkedLessonId = "BTC-021",
            initialVisible = 22,
            taskPrompt = "Map the messy Asian range high/low with H-Line. Watch for a false inducement spike before calling the real direction.",
            spoilerNote = "Bar 26 raids Equal Highs (BSL) with a tall upper wick trap, followed by displacement down breaking internal HL (MSS) around bar 30, then a messy double-wick retest of the -OB/FVG pocket (bars 34–38) before dropping.",
            candles = generateRealisticBars(
                anchors = listOf(
                    0.62f, 0.54f, 0.59f, 0.48f, 0.56f, 0.43f, 0.34f, 0.44f,
                    0.32f, 0.38f, 0.30f, 0.22f, 0.48f, 0.62f, 0.45f, 0.39f,
                    0.56f, 0.72f, 0.66f, 0.84f
                ),
                totalBars = 46,
                seed = 107,
                wickScale = 0.038f,
                chopAmp = 0.025f,
                spikeBars = mapOf(
                    25 to (0.11f to 0.02f), // Stop raid sweep!
                    26 to (0.09f to 0.03f),
                    35 to (0.07f to 0.01f), // Retest rejection wick
                    14 to (0.02f to 0.08f)  // Early SSL trap decoy
                )
            )
        ),
        LabExercise(
            id = "lab_pro_choch_trap",
            title = "Internal CHoCH Fakeout",
            difficulty = "PRO",
            pairLabel = "SIM GBPUSD • 1H",
            priceHigh = 1.2780,
            priceLow = 1.2580,
            decimals = 4,
            linkedLessonId = "BTC-020",
            initialVisible = 20,
            taskPrompt = "Separate noisy internal pullback breaks from the real protected external swing low. Don't panic-short the decoy CHoCH!",
            spoilerNote = "Price creates a sharp internal CHoCH drop (bars 22–26) that traps impatient shorts, taps deep into Discount OTE (~0.705) right above the protected external HL, and rallies to take external BOS highs.",
            candles = generateRealisticBars(
                anchors = listOf(
                    0.82f, 0.74f, 0.79f, 0.64f, 0.50f, 0.58f, 0.42f, 0.30f,
                    0.46f, 0.37f, 0.60f, 0.71f, 0.59f, 0.74f, 0.61f, 0.46f,
                    0.52f, 0.32f, 0.24f, 0.16f
                ),
                totalBars = 48,
                seed = 219,
                wickScale = 0.044f,
                chopAmp = 0.030f,
                spikeBars = mapOf(
                    27 to (0.02f to 0.10f), // Deep Discount sweep!
                    30 to (0.01f to 0.09f), // Secondary HL shakeout
                    18 to (0.07f to 0.02f)  // Fake high wick
                )
            )
        ),
        LabExercise(
            id = "lab_pro_news_whipsaw",
            title = "News Whipsaw Range",
            difficulty = "PRO",
            pairLabel = "SIM XAUUSD • 5m",
            priceHigh = 2368.0,
            priceLow = 2324.0,
            decimals = 1,
            linkedLessonId = "BTC-012",
            initialVisible = 18,
            taskPrompt = "Extreme two-sided wicks simulate high-volatility news releases. Mark the true range edges and practice staying patient.",
            spoilerNote = "Both range highs AND lows get swept violently during volatility spikes (bars 21 & 29) before closing cleanly back inside. Tight stops inside mid-range chop get stopped out repeatedly.",
            candles = generateRealisticBars(
                anchors = listOf(
                    0.52f, 0.38f, 0.60f, 0.42f, 0.57f, 0.36f, 0.64f, 0.46f,
                    0.34f, 0.58f, 0.68f, 0.42f, 0.30f, 0.54f, 0.48f, 0.62f,
                    0.38f, 0.50f, 0.44f, 0.53f
                ),
                totalBars = 44,
                seed = 337,
                wickScale = 0.052f,
                chopAmp = 0.036f,
                spikeBars = mapOf(
                    19 to (0.14f to 0.05f), // News upper whip
                    21 to (0.04f to 0.13f), // News lower whip
                    29 to (0.02f to 0.15f), // Double-stop raid
                    32 to (0.12f to 0.03f)
                )
            )
        ),
        LabExercise(
            id = "lab_hard_breaker_ote",
            title = "Failed OB -> Breaker + OTE",
            difficulty = "HARD",
            pairLabel = "SIM USDJPY • 1H",
            priceHigh = 156.80,
            priceLow = 154.20,
            decimals = 2,
            linkedLessonId = "BTC-016",
            initialVisible = 21,
            taskPrompt = "Use Fib Tool across the drop after the demand OB fails. Highlight the Breaker Block + 0.618–0.705 zone.",
            spoilerNote = "Former bullish OB (bars 10–14) gets sliced aggressively downward (bars 21–26), flipping polarity into a bearish Breaker Block. Messy retrace climbs straight into 0.618 OTE/Breaker overlap (bars 31–35) before rejecting lower.",
            candles = generateRealisticBars(
                anchors = listOf(
                    0.68f, 0.58f, 0.64f, 0.48f, 0.56f, 0.40f, 0.31f, 0.42f,
                    0.26f, 0.52f, 0.66f, 0.74f, 0.58f, 0.44f, 0.38f, 0.46f,
                    0.36f, 0.55f, 0.70f, 0.85f
                ),
                totalBars = 46,
                seed = 413,
                wickScale = 0.040f,
                chopAmp = 0.026f,
                spikeBars = mapOf(
                    18 to (0.08f to 0.01f),
                    33 to (0.09f to 0.02f), // OTE rejection wick
                    34 to (0.07f to 0.01f)
                )
            )
        ),
        LabExercise(
            id = "lab_hard_wedge_shake",
            title = "Grinding Wedge Shakeout",
            difficulty = "HARD",
            pairLabel = "SIM EURJPY • 4H",
            priceHigh = 169.40,
            priceLow = 166.10,
            decimals = 2,
            linkedLessonId = "BTC-019",
            initialVisible = 19,
            taskPrompt = "Draw converging trendlines along the overlapping diagonal grind. Watch for a downward fakeout wick right before breakout.",
            spoilerNote = "Slow overlapping falling wedge frustrates early buyers with a sharp lower shakeout wick at bar 27 before decisively reclaiming the upper rail (bars 32–34), retesting, and expanding.",
            candles = generateRealisticBars(
                anchors = listOf(
                    0.24f, 0.36f, 0.28f, 0.45f, 0.35f, 0.52f, 0.42f, 0.58f,
                    0.48f, 0.64f, 0.56f, 0.72f, 0.62f, 0.50f, 0.58f, 0.40f,
                    0.46f, 0.30f, 0.20f, 0.14f
                ),
                totalBars = 42,
                seed = 509,
                wickScale = 0.036f,
                chopAmp = 0.024f,
                spikeBars = mapOf(
                    26 to (0.01f to 0.11f), // Classic wedge shakeout wick!
                    33 to (0.04f to 0.06f)
                )
            )
        )
    )
}
