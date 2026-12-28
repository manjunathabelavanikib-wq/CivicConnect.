package com.civic.grievance.complaint

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class ComplaintCategory(
    val label: String,
    val department: String
) {
    ROAD_DAMAGE("Road Damage", "Public Works"),
    WATER_SUPPLY("Water Supply", "Water Department"),
    GARBAGE("Garbage", "Sanitation"),
    DRAINAGE("Drainage", "Drainage Department"),
    STREETLIGHT("Streetlight", "Electrical"),
    TRAFFIC_SIGNAL("Traffic Signal", "Traffic"),
    PUBLIC_SANITATION("Public Sanitation", "Sanitation"),
    OTHER("Other", "General Administration");

    companion object {
        fun fromLabel(raw: String?): ComplaintCategory {
            if (raw.isNullOrBlank()) {
                return ROAD_DAMAGE
            }
            entries.firstOrNull { it.label.equals(raw.trim(), ignoreCase = true) }?.let { return it }
            val value = raw.trim()
            return when {
                value.contains("water", ignoreCase = true) -> WATER_SUPPLY
                value.contains("garbage", ignoreCase = true) ||
                    value.contains("waste", ignoreCase = true) -> GARBAGE
                value.contains("drain", ignoreCase = true) -> DRAINAGE
                value.contains("light", ignoreCase = true) -> STREETLIGHT
                value.contains("traffic", ignoreCase = true) ||
                    value.contains("signal", ignoreCase = true) -> TRAFFIC_SIGNAL
                value.contains("sanitation", ignoreCase = true) -> PUBLIC_SANITATION
                value.contains("road", ignoreCase = true) -> ROAD_DAMAGE
                else -> OTHER
            }
        }
    }
}

object ComplaintStatus {
    const val PENDING = "Pending"
    const val IN_PROGRESS = "In Progress"
    const val RESOLVED = "Resolved"

    val ALL = listOf(PENDING, IN_PROGRESS, RESOLVED)

    fun isValid(status: String): Boolean = status in ALL
}

data class Complaint(
    val complaintId: String,
    val userId: String,
    val title: String,
    val description: String,
    val category: String,
    val imageUrl: String?,
    val resolutionImageUrl: String? = null,
    val latitude: Double?,
    val longitude: Double?,
    val address: String,
    val submittedAtMillis: Long,
    val status: String,
    val assignedDepartment: String,
    val priority: String = ComplaintPriority.MEDIUM.name,
    val adminResponse: String = "",
    val updatedAtMillis: Long = 0L
)

data class ComplaintStatusUpdate(
    val historyId: String = "",
    val status: String = ComplaintStatus.PENDING,
    val adminResponse: String = "",
    val timestampMillis: Long = 0L,
    val adminUserId: String = "",
    val updatedBy: String = "",
    val updatedByRole: String = "",
    val assignedDepartment: String = ""
)

data class ComplaintDraft(
    val complaintId: String,
    val title: String,
    val description: String,
    val category: ComplaintCategory,
    val priority: ComplaintPriority,
    val imageUri: String?,
    val latitude: Double?,
    val longitude: Double?,
    val address: String
)

object ComplaintIds {
    fun create(now: Long = System.currentTimeMillis()): String {
        val day = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(now))
        val suffix = UUID.randomUUID()
            .toString()
            .replace("-", "")
            .take(6)
            .uppercase(Locale.US)
        return "CC-$day-$suffix"
    }
}
