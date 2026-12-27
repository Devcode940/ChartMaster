package com.aistudio.chartmaster.data

object TextbookCategories {
    const val TARGET_IMAGE_ESTIMATE = 684
    const val AVAILABLE_SOURCE_COUNT = 633

    // Mirrors source_manifest.json (kept in sync by SeedDataIntegrityTest).
    const val DUPLICATE_COUNT = 51
    const val REMAINING_AWAITING_UPLOAD = 0
    const val JPG_COUNT = 571
    const val WEBP_COUNT = 60
    const val MP4_COUNT = 2

    const val CANDLESTICK = "Candlestick Patterns"
    const val CHART_PATTERNS = "Chart Patterns"
    const val MARKET_STRUCTURE = "Market Structure"
    const val SMC = "Smart Money Concepts (SMC)"
    const val ICT = "Inner Circle Trader (ICT)"
    const val ORDER_BLOCKS = "Order Blocks"
    const val BREAKER_BLOCKS = "Breaker Blocks"
    const val FVG = "Fair Value Gaps (FVG)"
    const val LIQUIDITY = "Liquidity Concepts"
    const val LIQUIDITY_SWEEPS = "Liquidity Sweeps"
    const val SUPPORT_RESISTANCE = "Support and Resistance"
    const val SUPPLY_DEMAND = "Supply and Demand"
    const val TREND_ANALYSIS = "Trend Analysis"
    const val BREAKOUTS_RETESTS = "Breakouts and Retests"
    const val FIBONACCI = "Fibonacci"
    const val PREMIUM_DISCOUNT = "Premium and Discount"
    const val ENTRY_MODELS = "Entry Models"
    const val REVERSAL = "Reversal Patterns"
    const val CONTINUATION = "Continuation Patterns"
    const val RISK_MANAGEMENT = "Risk Management"
    const val PSYCHOLOGY = "Trading Psychology"
    const val FOREX_STRATEGIES = "Forex Strategies"
    const val NEEDS_REVIEW = "Other / Needs Review"

    val all: List<String> = listOf(
        CANDLESTICK,
        CHART_PATTERNS,
        MARKET_STRUCTURE,
        SMC,
        ICT,
        ORDER_BLOCKS,
        BREAKER_BLOCKS,
        FVG,
        LIQUIDITY,
        LIQUIDITY_SWEEPS,
        SUPPORT_RESISTANCE,
        SUPPLY_DEMAND,
        TREND_ANALYSIS,
        BREAKOUTS_RETESTS,
        FIBONACCI,
        PREMIUM_DISCOUNT,
        ENTRY_MODELS,
        REVERSAL,
        CONTINUATION,
        RISK_MANAGEMENT,
        PSYCHOLOGY,
        FOREX_STRATEGIES,
        NEEDS_REVIEW
    )

    val quickSearchTerms: List<String> = listOf(
        "FVG", "Order Block", "MSS", "BOS", "Liquidity",
        "Neckline", "Hammer", "Doji", "Wedge", "Head & Shoulders",
        "Fibonacci", "Divergence", "Supply", "Retest", "Breaker"
    )
}
