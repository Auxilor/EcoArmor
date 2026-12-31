package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.tiers.model.TierStacking
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TierStackingTest {
    @Test
    fun `no limit always stacks`() {
        assertTrue(TierStacking(additive = true, stackLimit = -1).canStack(100))
    }

    @Test
    fun `stops at limit`() {
        val stacking = TierStacking(additive = true, stackLimit = 2)
        assertTrue(stacking.canStack(1))
        assertFalse(stacking.canStack(2))
    }
}
