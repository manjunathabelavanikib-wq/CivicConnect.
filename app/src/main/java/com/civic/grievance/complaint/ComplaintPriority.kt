package com.civic.grievance.complaint

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class ComplaintPriority(
    val label: String,
    val color: Color,
    val description: String,
    val sortRank: Int
) {
    CRITICAL(
        label = "Critical",
        color = Color(0xFFD93025),
        description = "Emergency or immediate danger.",
        sortRank = 0
    ),
    HIGH(
        label = "High",
        color = Color(0xFFE67C23),
        description = "Serious problem requiring urgent attention.",
        sortRank = 1
    ),
    MEDIUM(
        label = "Medium",
        color = Color(0xFFD4A52D),
        description = "Normal complaint.",
        sortRank = 2
    ),
    LOW(
        label = "Low",
        color = Color(0xFF1E9E6A),
        description = "Minor issue that can wait.",
        sortRank = 3
    );

    companion object {
        fun fromString(raw: String?): ComplaintPriority {
            if (raw.isNullOrBlank()) {
                return MEDIUM
            }
            val clean = raw.trim()
            return entries.firstOrNull {
                it.name.equals(clean, ignoreCase = true) ||
                    it.label.equals(clean, ignoreCase = true)
            } ?: MEDIUM
        }
    }
}

@Composable
fun PriorityBadge(
    priority: ComplaintPriority,
    modifier: Modifier = Modifier,
    onDark: Boolean = false,
    label: String = priority.label
) {
    Text(
        text = label,
        color = if (onDark) Color.White else priority.color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (onDark) priority.color.copy(alpha = 0.88f)
                else priority.color.copy(alpha = 0.14f)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}
