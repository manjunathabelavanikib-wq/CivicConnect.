package com.civic.grievance.ai

import android.content.Context
import android.util.Log
import com.civic.grievance.complaint.ComplaintCategory
import com.civic.grievance.complaint.ComplaintImages
import com.civic.grievance.complaint.ComplaintPriority
import com.civic.grievance.i18n.CitizenStrings
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale

class ComplaintRelevanceAnalyzer {

    companion object {
        private const val TAG = "CivicAI"
        private const val ANALYZE_MAX_DIMENSION = 640
        private const val LABEL_CONFIDENCE_THRESHOLD = 0.40f
        private const val STRONG_CIVIC_THRESHOLD = 0.52f
        private const val UNRELATED_CONFIDENCE_THRESHOLD = 0.65f
    }

    suspend fun analyze(
        context: Context,
        imageUri: String,
        title: String,
        description: String,
        fallbackCategory: ComplaintCategory,
        strings: CitizenStrings
    ): VerificationResult {
        val combinedText = "$title $description".trim()
        val textCategory = inferCategoryFromText(combinedText) ?: fallbackCategory
        val recommendedPriority = recommendPriority(combinedText, textCategory)

        val bitmap = try {
            withContext(Dispatchers.IO) {
                ComplaintImages.loadDisplayBitmap(context, imageUri, ANALYZE_MAX_DIMENSION)
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "Failed to decode bitmap for AI analysis", e)
            null
        }

        if (bitmap == null) {
            return VerificationResult(
                status = RelevanceStatus.UNCERTAIN,
                confidence = 0f,
                detectedLabels = emptyList(),
                detectedIssue = strings.categoryLabel(textCategory),
                explanation = strings.aiUncertainAmbiguousExplanation,
                suggestedCategory = textCategory,
                recommendedPriority = recommendedPriority,
                modelUnavailable = false
            )
        }

        val labeler = ImageLabeling.getClient(
            ImageLabelerOptions.Builder()
                .setConfidenceThreshold(LABEL_CONFIDENCE_THRESHOLD)
                .build()
        )

        val rawLabels = try {
            val inputImage = InputImage.fromBitmap(bitmap, 0)
            labeler.process(inputImage).await()
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            Log.w(TAG, "ML Kit image labeling unavailable or still downloading", e)
            return VerificationResult(
                status = RelevanceStatus.UNCERTAIN,
                confidence = 0f,
                detectedLabels = emptyList(),
                detectedIssue = strings.categoryLabel(textCategory),
                explanation = strings.aiModelUnavailableExplanation,
                suggestedCategory = textCategory,
                recommendedPriority = recommendedPriority,
                modelUnavailable = true
            )
        } finally {
            runCatching { labeler.close() }
            if (!bitmap.isRecycled) {
                bitmap.recycle()
            }
        }

        val detectedLabels = rawLabels
            .sortedByDescending { it.confidence }
            .take(6)
            .map { DetectedVisualLabel(text = it.text, confidence = it.confidence) }

        if (detectedLabels.isEmpty()) {
            return VerificationResult(
                status = RelevanceStatus.UNCERTAIN,
                confidence = 0.35f,
                detectedLabels = emptyList(),
                detectedIssue = strings.aiNoLabelsDetected,
                explanation = strings.aiUncertainAmbiguousExplanation,
                suggestedCategory = textCategory,
                recommendedPriority = recommendedPriority
            )
        }

        return evaluateRelevance(
            labels = detectedLabels,
            textCategory = textCategory,
            recommendedPriority = recommendedPriority,
            strings = strings
        )
    }

    private fun evaluateRelevance(
        labels: List<DetectedVisualLabel>,
        textCategory: ComplaintCategory,
        recommendedPriority: ComplaintPriority,
        strings: CitizenStrings
    ): VerificationResult {
        val categoryScores = mutableMapOf<ComplaintCategory, Float>()
        var generalOutdoorScore = 0f
        var nightOrCloseUpScore = 0f
        var topUnrelated: DetectedVisualLabel? = null

        for (label in labels) {
            val normalized = label.text.lowercase(Locale.US)

            if (isNightOrCloseUpLabel(normalized)) {
                nightOrCloseUpScore = maxOf(nightOrCloseUpScore, label.confidence)
            }

            val matchedCategories = mapVisualLabelToCategories(normalized)
            if (matchedCategories.isNotEmpty()) {
                for (category in matchedCategories) {
                    categoryScores[category] = maxOf(categoryScores[category] ?: 0f, label.confidence)
                }
            } else if (isGeneralOutdoorCivicLabel(normalized)) {
                generalOutdoorScore = maxOf(generalOutdoorScore, label.confidence)
            } else if (isUnrelatedNonCivicLabel(normalized) && topUnrelated == null) {
                topUnrelated = label
            }
        }

        val bestVisualEntry = categoryScores.maxByOrNull { it.value }
        val bestVisualCategory = bestVisualEntry?.key
        val bestVisualScore = bestVisualEntry?.value ?: 0f
        val targetCategoryScore = categoryScores[textCategory] ?: 0f

        // 1. Night-time, low-light, or close-up photos must never be auto-rejected.
        if (nightOrCloseUpScore >= 0.45f && targetCategoryScore < STRONG_CIVIC_THRESHOLD) {
            val issueLabel = bestVisualCategory?.let { strings.categoryLabel(it) }
                ?: strings.categoryLabel(textCategory)
            return VerificationResult(
                status = RelevanceStatus.UNCERTAIN,
                confidence = nightOrCloseUpScore.coerceIn(0.35f, 0.75f),
                detectedLabels = labels,
                detectedIssue = issueLabel,
                explanation = strings.aiUncertainNightOrCloseUpExplanation,
                suggestedCategory = textCategory,
                recommendedPriority = recommendedPriority
            )
        }

        // 2. Direct visual match with the described civic category.
        if (targetCategoryScore >= STRONG_CIVIC_THRESHOLD) {
            return VerificationResult(
                status = RelevanceStatus.RELEVANT,
                confidence = targetCategoryScore,
                detectedLabels = labels,
                detectedIssue = strings.categoryLabel(textCategory),
                explanation = strings.aiRelevantExplanation,
                suggestedCategory = textCategory,
                recommendedPriority = recommendedPriority
            )
        }

        // 3. Clearly unrelated non-civic photo (e.g. selfie, food, indoor furniture) with no civic cues.
        if (topUnrelated != null &&
            topUnrelated.confidence >= UNRELATED_CONFIDENCE_THRESHOLD &&
            bestVisualScore < 0.45f &&
            generalOutdoorScore < 0.50f
        ) {
            return VerificationResult(
                status = RelevanceStatus.NOT_RELEVANT,
                confidence = (1f - topUnrelated.confidence).coerceIn(0.05f, 0.35f),
                detectedLabels = labels,
                detectedIssue = topUnrelated.text,
                explanation = "${strings.aiUnrelatedSceneExplanationPrefix} (${topUnrelated.text}).",
                suggestedCategory = textCategory,
                recommendedPriority = recommendedPriority
            )
        }

        // 4. Strong visual mismatch between two distinct civic categories.
        if (bestVisualCategory != null &&
            bestVisualCategory != textCategory &&
            bestVisualScore >= 0.72f &&
            targetCategoryScore < 0.30f &&
            !areCompatibleCategories(textCategory, bestVisualCategory)
        ) {
            return VerificationResult(
                status = RelevanceStatus.NOT_RELEVANT,
                confidence = (1f - bestVisualScore).coerceIn(0.10f, 0.35f),
                detectedLabels = labels,
                detectedIssue = strings.categoryLabel(bestVisualCategory),
                explanation = String.format(
                    Locale.getDefault(),
                    strings.aiCategoryMismatchExplanationTemplate,
                    strings.categoryLabel(textCategory),
                    strings.categoryLabel(bestVisualCategory)
                ),
                suggestedCategory = bestVisualCategory,
                recommendedPriority = recommendedPriority
            )
        }

        // 5. Partial outdoor civic match: relevant if outdoor environment supports the description.
        val supportScore = maxOf(targetCategoryScore, generalOutdoorScore * 0.85f)
        if (supportScore >= 0.55f && topUnrelated == null) {
            return VerificationResult(
                status = RelevanceStatus.RELEVANT,
                confidence = supportScore,
                detectedLabels = labels,
                detectedIssue = strings.categoryLabel(bestVisualCategory ?: textCategory),
                explanation = strings.aiRelevantExplanation,
                suggestedCategory = bestVisualCategory ?: textCategory,
                recommendedPriority = recommendedPriority
            )
        }

        // 6. Default safe fallback: Uncertain (Needs Review), never auto-reject.
        val fallbackConfidence = maxOf(supportScore, bestVisualScore, labels.first().confidence * 0.6f)
            .coerceIn(0.30f, 0.69f)
        return VerificationResult(
            status = RelevanceStatus.UNCERTAIN,
            confidence = fallbackConfidence,
            detectedLabels = labels,
            detectedIssue = strings.categoryLabel(bestVisualCategory ?: textCategory),
            explanation = strings.aiUncertainAmbiguousExplanation,
            suggestedCategory = bestVisualCategory ?: textCategory,
            recommendedPriority = recommendedPriority
        )
    }

    private fun inferCategoryFromText(rawText: String): ComplaintCategory? {
        val text = rawText.lowercase(Locale.getDefault())
        if (text.isBlank()) return null

        return when {
            containsAny(
                text,
                "pothole", "road", "asphalt", "pavement", "crack", "highway", "footpath", "sidewalk",
                "ರಸ್ತೆ", "ಗುಂಡಿ", "ಹೊಂಡ", "ಡಾಂಬರು", "ಪಾದಚಾರಿ"
            ) -> ComplaintCategory.ROAD_DAMAGE

            containsAny(
                text,
                "water", "pipe", "leak", "tap", "supply", "drinking", "tanker", "borewell",
                "ನೀರು", "ನೀರಿನ", "ಪೈಪ್", "ಸೋರಿಕೆ", "ಕುಡಿಯುವ ನೀರು", "ನಲ್ಲಿ"
            ) -> ComplaintCategory.WATER_SUPPLY

            containsAny(
                text,
                "garbage", "trash", "waste", "dump", "litter", "rubbish", "bin", "plastic",
                "ಕಸ", "ತ್ಯಾಜ್ಯ", "ಕಸದ", "ಪ್ಲಾಸ್ಟಿಕ್", "ಕೊಳಕು"
            ) -> ComplaintCategory.GARBAGE

            containsAny(
                text,
                "drain", "sewer", "gutter", "manhole", "flood", "stagnant", "overflow", "clog",
                "ಒಳಚರಂಡಿ", "ಚರಂಡಿ", "ಮ್ಯಾನ್‌ಹೋಲ್", "ಕೊಳಚೆ", "ತುಂಬಿ"
            ) -> ComplaintCategory.DRAINAGE

            containsAny(
                text,
                "streetlight", "street light", "lamp", "bulb", "dark", "electric", "pole", "wire",
                "ಬೀದಿ ದೀಪ", "ದೀಪ", "ಬಲ್ಬ್", "ಕತ್ತಲೆ", "ಕಂಬ", "ವಿದ್ಯುತ್"
            ) -> ComplaintCategory.STREETLIGHT

            containsAny(
                text,
                "traffic", "signal", "junction", "crossing", "zebra", "red light",
                "ಟ್ರಾಫಿಕ್", "ಸಿಗ್ನಲ್", "ಸಂಚಾರ"
            ) -> ComplaintCategory.TRAFFIC_SIGNAL

            containsAny(
                text,
                "toilet", "sanitation", "hygiene", "urinal", "restroom", "smell", "odor",
                "ಶೌಚಾಲಯ", "ನೈರ್ಮಲ್ಯ", "ದುರ್ವಾಸನೆ", "ಸ್ವಚ್ಛತೆ"
            ) -> ComplaintCategory.PUBLIC_SANITATION

            else -> null
        }
    }

    private fun recommendPriority(rawText: String, category: ComplaintCategory): ComplaintPriority {
        val text = rawText.lowercase(Locale.getDefault())
        if (containsAny(
                text,
                "emergency", "danger", "accident", "live wire", "spark", "fire", "collapsed",
                "flood", "open manhole", "electric shock", "urgent", "immediate",
                "ತುರ್ತು", "ಅಪಾಯ", "ಅಪಘಾತ", "ಬೆಂಕಿ", "ಪ್ರವಾಹ", "ವಿದ್ಯುತ್ ತಂತಿ", "ಕುಸಿದಿದೆ", "ತಕ್ಷಣ"
            )
        ) {
            return ComplaintPriority.CRITICAL
        }

        if (containsAny(
                text,
                "broken", "overflow", "blocked", "leak", "leaking", "major", "huge", "deep",
                "dark", "no water", "stinking", "days", "week",
                "ಮುರಿದಿದೆ", "ಸೋರಿಕೆ", "ಕತ್ತಲೆ", "ನೀರಿಲ್ಲ", "ದೊಡ್ಡ", "ಜಾಮ್", "ಹಾನಿ"
            )
        ) {
            return ComplaintPriority.HIGH
        }

        if (containsAny(
                text,
                "minor", "small", "paint", "faded", "trim", "slow",
                "ಸಣ್ಣ", "ಕಡಿಮೆ", "ಬಣ್ಣ"
            )
        ) {
            return ComplaintPriority.LOW
        }

        return when (category) {
            ComplaintCategory.TRAFFIC_SIGNAL,
            ComplaintCategory.DRAINAGE -> ComplaintPriority.HIGH
            else -> ComplaintPriority.MEDIUM
        }
    }

    private fun mapVisualLabelToCategories(label: String): List<ComplaintCategory> {
        val categories = mutableListOf<ComplaintCategory>()
        if (containsAny(label, "road", "asphalt", "street", "highway", "pavement", "sidewalk", "lane", "gravel", "soil", "mud", "hole", "crater")) {
            categories += ComplaintCategory.ROAD_DAMAGE
        }
        if (containsAny(label, "water", "liquid", "puddle", "flood", "pipe", "plumbing", "faucet", "tap", "river", "stream")) {
            categories += ComplaintCategory.WATER_SUPPLY
        }
        if (containsAny(label, "trash", "garbage", "waste", "litter", "rubbish", "plastic", "bag", "bottle", "debris", "dump")) {
            categories += ComplaintCategory.GARBAGE
        }
        if (containsAny(label, "drain", "sewer", "gutter", "puddle", "flood", "mud", "pipe", "manhole")) {
            categories += ComplaintCategory.DRAINAGE
        }
        if (containsAny(label, "light", "lamp", "lantern", "pole", "lighting", "bulb", "electricity", "wire", "cable")) {
            categories += ComplaintCategory.STREETLIGHT
        }
        if (containsAny(label, "traffic", "signal", "sign", "intersection", "crosswalk")) {
            categories += ComplaintCategory.TRAFFIC_SIGNAL
        }
        if (containsAny(label, "toilet", "bathroom", "restroom", "sink", "trash", "waste")) {
            categories += ComplaintCategory.PUBLIC_SANITATION
        }
        return categories
    }

    private fun isGeneralOutdoorCivicLabel(label: String): Boolean {
        return containsAny(
            label,
            "infrastructure", "urban", "city", "town", "neighborhood", "building", "wall",
            "concrete", "metal", "vehicle", "car", "tree", "outdoor", "public space", "ground"
        )
    }

    private fun isNightOrCloseUpLabel(label: String): Boolean {
        return containsAny(
            label,
            "night", "darkness", "black", "shadow", "midnight", "evening",
            "close-up", "macro", "texture", "pattern", "monochrome", "blur"
        )
    }

    private fun isUnrelatedNonCivicLabel(label: String): Boolean {
        return containsAny(
            label,
            "selfie", "smile", "portrait", "face", "hair", "beard", "eyewear", "glasses",
            "food", "dish", "meal", "cuisine", "fruit", "vegetable", "snack", "cake", "coffee",
            "cat", "dog", "pet", "bird", "animal",
            "screenshot", "document", "paper", "book", "newspaper", "cartoon", "anime", "toy",
            "bedroom", "living room", "sofa", "couch", "bed", "pillow", "kitchen", "furniture",
            "clothing", "shirt", "shoe", "sneaker", "dress", "jewelry"
        )
    }

    private fun areCompatibleCategories(a: ComplaintCategory, b: ComplaintCategory): Boolean {
        val waterPair = setOf(ComplaintCategory.WATER_SUPPLY, ComplaintCategory.DRAINAGE)
        val sanitationPair = setOf(ComplaintCategory.GARBAGE, ComplaintCategory.PUBLIC_SANITATION)
        val roadPair = setOf(ComplaintCategory.ROAD_DAMAGE, ComplaintCategory.TRAFFIC_SIGNAL)
        return (a in waterPair && b in waterPair) ||
            (a in sanitationPair && b in sanitationPair) ||
            (a in roadPair && b in roadPair)
    }

    private fun containsAny(text: String, vararg keywords: String): Boolean {
        return keywords.any { text.contains(it) }
    }
}
