package com.civic.grievance.complaint

import com.civic.grievance.i18n.CitizenStrings
import com.civic.grievance.i18n.EnglishCitizenStrings

data class ComplaintFieldErrors(
    val title: String? = null,
    val description: String? = null,
    val address: String? = null,
    val priority: String? = null,
    val photo: String? = null
) {
    fun hasAny(): Boolean {
        return title != null || description != null || address != null || priority != null || photo != null
    }
}

object ComplaintValidator {
    fun validate(
        title: String,
        description: String,
        address: String,
        priority: ComplaintPriority?,
        imageUri: String? = null,
        strings: CitizenStrings = EnglishCitizenStrings
    ): ComplaintFieldErrors {
        val cleanTitle = title.trim()
        val cleanDescription = description.trim()
        val cleanAddress = address.trim()

        return ComplaintFieldErrors(
            title = when {
                cleanTitle.isEmpty() -> strings.titleEmptyError
                cleanTitle.length < 5 -> strings.titleMinLengthError
                cleanTitle.length > 80 -> strings.titleMaxLengthError
                else -> null
            },
            description = when {
                cleanDescription.isEmpty() -> strings.descriptionEmptyError
                cleanDescription.length < 15 -> strings.descriptionMinLengthError
                cleanDescription.length > 1000 -> strings.descriptionMaxLengthError
                else -> null
            },
            address = when {
                cleanAddress.isEmpty() -> strings.addressEmptyError
                cleanAddress.length < 5 -> strings.addressMinLengthError
                cleanAddress.length > 200 -> strings.addressMaxLengthError
                else -> null
            },
            priority = if (priority == null) {
                strings.priorityRequiredError
            } else {
                null
            },
            photo = if (imageUri.isNullOrBlank()) {
                strings.photoRequiredError
            } else {
                null
            }
        )
    }
}
