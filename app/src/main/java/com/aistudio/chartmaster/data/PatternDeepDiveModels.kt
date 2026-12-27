package com.aistudio.chartmaster.data

import com.aistudio.chartmaster.data.db.ReviewStatus
import com.aistudio.chartmaster.data.db.TextbookLessonEntity

enum class ApproachKind {
    STRUCTURAL,
    BULLISH,
    BEARISH,
    VARIATION_A,
    VARIATION_B,
    TRADING
}

data class PatternApproach(
    val index: Int,
    val tabLabel: String,
    val title: String,
    val badgeLabel: String,
    val kind: ApproachKind,
    val summary: String,
    val bullets: List<String>,
    val linkedExampleIndex: Int
)

enum class ExampleType(val code: String, val label: String) {
    BASIC("Example A", "Basic Formation"),
    VARIATION("Example B", "Market Variation"),
    CONTEXT("Example C", "Realistic Market Context"),
    CONFIRM_FAIL("Example D", "Confirmation & Failure")
}

data class VisualExampleSpec(
    val code: String,
    val type: ExampleType,
    val title: String,
    val shortExplanation: String,
    val annotations: List<String>,
    val linkedApproachIndex: Int,
    val renderKey: String
)

data class PatternQualityCheck(
    val hasFourApproaches: Boolean,
    val hasFourExamples: Boolean,
    val hasFourExplanations: Boolean,
    val hasSourceReference: Boolean,
    val hasConfirmInvalidation: Boolean,
    val isSourceVerified: Boolean
) {
    val passedCount: Int
        get() = listOf(
            hasFourApproaches,
            hasFourExamples,
            hasFourExplanations,
            hasSourceReference,
            hasConfirmInvalidation,
            isSourceVerified
        ).count { it }

    val isComplete: Boolean get() = passedCount == 6
}

data class PatternDeepDive(
    val imageId: String,
    val isDualDirectional: Boolean,
    val directionNote: String,
    val approaches: List<PatternApproach>,
    val examples: List<VisualExampleSpec>
)

internal fun dualApproaches(
    structuralSummary: String,
    structuralBullets: List<String>,
    bullishSummary: String,
    bullishBullets: List<String>,
    bearishSummary: String,
    bearishBullets: List<String>,
    tradingSummary: String,
    tradingBullets: List<String>
): List<PatternApproach> = listOf(
    PatternApproach(
        index = 0,
        tabLabel = "Structural",
        title = "Structural Analysis",
        badgeLabel = "ANATOMY & STAGES",
        kind = ApproachKind.STRUCTURAL,
        summary = structuralSummary,
        bullets = structuralBullets,
        linkedExampleIndex = 0
    ),
    PatternApproach(
        index = 1,
        tabLabel = "Bullish View",
        title = "Bullish Interpretation",
        badgeLabel = "BULLISH CONTEXT",
        kind = ApproachKind.BULLISH,
        summary = bullishSummary,
        bullets = bullishBullets,
        linkedExampleIndex = 1
    ),
    PatternApproach(
        index = 2,
        tabLabel = "Bearish View",
        title = "Bearish Interpretation",
        badgeLabel = "BEARISH CONTEXT",
        kind = ApproachKind.BEARISH,
        summary = bearishSummary,
        bullets = bearishBullets,
        linkedExampleIndex = 2
    ),
    PatternApproach(
        index = 3,
        tabLabel = "Trading",
        title = "Trading Application",
        badgeLabel = "EXECUTION & RISK",
        kind = ApproachKind.TRADING,
        summary = tradingSummary,
        bullets = tradingBullets,
        linkedExampleIndex = 3
    )
)

internal fun variationApproaches(
    structuralSummary: String,
    structuralBullets: List<String>,
    varATabLabel: String,
    varATitle: String,
    varABadge: String,
    varASummary: String,
    varABullets: List<String>,
    varBTabLabel: String,
    varBTitle: String,
    varBBadge: String,
    varBSummary: String,
    varBBullets: List<String>,
    tradingSummary: String,
    tradingBullets: List<String>
): List<PatternApproach> = listOf(
    PatternApproach(
        index = 0,
        tabLabel = "Structural",
        title = "Structural Analysis",
        badgeLabel = "ANATOMY & STAGES",
        kind = ApproachKind.STRUCTURAL,
        summary = structuralSummary,
        bullets = structuralBullets,
        linkedExampleIndex = 0
    ),
    PatternApproach(
        index = 1,
        tabLabel = varATabLabel,
        title = varATitle,
        badgeLabel = varABadge,
        kind = ApproachKind.VARIATION_A,
        summary = varASummary,
        bullets = varABullets,
        linkedExampleIndex = 1
    ),
    PatternApproach(
        index = 2,
        tabLabel = varBTabLabel,
        title = varBTitle,
        badgeLabel = varBBadge,
        kind = ApproachKind.VARIATION_B,
        summary = varBSummary,
        bullets = varBBullets,
        linkedExampleIndex = 2
    ),
    PatternApproach(
        index = 3,
        tabLabel = "Trading",
        title = "Trading Application",
        badgeLabel = "EXECUTION & RISK",
        kind = ApproachKind.TRADING,
        summary = tradingSummary,
        bullets = tradingBullets,
        linkedExampleIndex = 3
    )
)

internal fun buildFourExamples(
    renderKey: String,
    basicTitle: String,
    basicExplanation: String,
    basicAnnotations: List<String>,
    varTitle: String,
    varExplanation: String,
    varAnnotations: List<String>,
    ctxTitle: String,
    ctxExplanation: String,
    ctxAnnotations: List<String>,
    cfTitle: String,
    cfExplanation: String,
    cfAnnotations: List<String>
): List<VisualExampleSpec> = listOf(
    VisualExampleSpec("Example A", ExampleType.BASIC, basicTitle, basicExplanation, basicAnnotations, 0, renderKey),
    VisualExampleSpec("Example B", ExampleType.VARIATION, varTitle, varExplanation, varAnnotations, 1, renderKey),
    VisualExampleSpec("Example C", ExampleType.CONTEXT, ctxTitle, ctxExplanation, ctxAnnotations, 2, renderKey),
    VisualExampleSpec("Example D", ExampleType.CONFIRM_FAIL, cfTitle, cfExplanation, cfAnnotations, 3, renderKey)
)

fun evaluatePatternQuality(
    lesson: TextbookLessonEntity,
    deepDive: PatternDeepDive?
): PatternQualityCheck {
    val approaches = deepDive?.approaches.orEmpty()
    val examples = deepDive?.examples.orEmpty()
    return PatternQualityCheck(
        hasFourApproaches = approaches.size == 4 && approaches.all { it.summary.isNotBlank() && it.bullets.isNotEmpty() },
        hasFourExamples = examples.size == 4 && examples.map { it.type }.toSet().size == 4,
        hasFourExplanations = examples.size == 4 && examples.all { it.shortExplanation.isNotBlank() },
        hasSourceReference = lesson.sourceFileName.isNotBlank() && lesson.sha256Short.isNotBlank(),
        hasConfirmInvalidation = lesson.confirmationsList.isNotEmpty() && lesson.invalidationsList.isNotEmpty(),
        isSourceVerified = lesson.reviewStatus == ReviewStatus.VERIFIED
    )
}
