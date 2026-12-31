package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.tiers.service.TierProperties
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

@Suppress("DEPRECATION")
class TierPropertiesTest {
    @Test
    fun `combine sums stats`() {
        val combined = TierProperties.combine(
            listOf(TierProperties(armor = 2, maxHealth = 4), TierProperties(armor = 3))
        )
        assertEquals(5, combined.armor)
        assertEquals(4, combined.maxHealth)
        assertEquals(0, combined.toughness)
    }

    @Test
    fun `legacy stats detected`() {
        assertTrue(TierProperties(armor = 1).hasLegacyStats)
        assertFalse(TierProperties().hasLegacyStats)
    }
}
