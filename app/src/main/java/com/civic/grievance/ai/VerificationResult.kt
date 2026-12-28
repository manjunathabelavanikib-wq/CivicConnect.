package com.civic.grievance.ai

import com.civic.grievance.complaint.ComplaintCategory
import com.civic.grievance.complaint.ComplaintPriority

enum class RelevanceStatus {
    RELEVANT,
    NOT_RELEVANT,
    UNCERTAIN
}

data class DetectedVisualLabel(
    val text: String,
    val confidence: Float
)

data class VerificationResult(
    val status: RelevanceStatus,
    val confidence: Float,
    val detectedLabels: List<DetectedVisualLabel>,
    val detectedIssue: String,
    val explanation: String,
    val suggestedCategory: ComplaintCategory,
    val recommendedPriority: ComplaintPriority,
    val modelUnavailable: Boolean = false
)
