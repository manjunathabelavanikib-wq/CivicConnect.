package com.civic.grievance.complaint

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ComplaintValidatorTest {
    @Test
    fun rejectsShortFields() {
        val errors = ComplaintValidator.validate("Road", "Too short", "MG")
        assertEquals("Title should be at least 5 characters.", errors.title)
        assertEquals("Description should be at least 15 characters.", errors.description)
        assertEquals("Enter a more complete address.", errors.address)
        assertTrue(errors.hasAny())
    }

    @Test
    fun acceptsCompleteComplaint() {
        val errors = ComplaintValidator.validate(
            "Pothole on MG Road",
            "A deep pothole is blocking traffic near the bus stop.",
            "MG Road, near the bus stop"
        )
        assertNull(errors.title)
        assertNull(errors.description)
        assertNull(errors.address)
        assertFalse(errors.hasAny())
    }

    @Test
    fun mapsHomeLabelsToDepartments() {
        assertEquals(ComplaintCategory.WATER_SUPPLY, ComplaintCategory.fromLabel("Water Issues"))
        assertEquals(ComplaintCategory.STREETLIGHT, ComplaintCategory.fromLabel("Streetlights"))
        assertEquals("Public Works", ComplaintCategory.fromLabel("Road Damage").department)
        assertEquals(ComplaintCategory.ROAD_DAMAGE, ComplaintCategory.fromLabel(null))
    }

    @Test
    fun complaintIdsStayInOneDocumentFormat() {
        val id = ComplaintIds.create()
        assertTrue(id.matches(Regex("CC-\\d{8}-[A-F0-9]{6}")))
        assertTrue(ComplaintIds.create() != ComplaintIds.create())
    }
}
