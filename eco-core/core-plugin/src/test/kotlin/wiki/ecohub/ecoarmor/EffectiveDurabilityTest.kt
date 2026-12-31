package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.sets.model.EffectiveDurability
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class EffectiveDurabilityTest {
    @Test
    fun `double durability halves loss`() {
        assertTrue(EffectiveDurability.skipsDamage(effectiveDurability = 200, maxDurability = 100, roll = 0.6))
        assertFalse(EffectiveDurability.skipsDamage(effectiveDurability = 200, maxDurability = 100, roll = 0.4))
    }

    @Test
    fun `unset durability never skips`() {
        assertFalse(EffectiveDurability.skipsDamage(effectiveDurability = 0, maxDurability = 100, roll = 1.0))
    }

    @Test
    fun `unbreakable item never skips`() {
        assertFalse(EffectiveDurability.skipsDamage(effectiveDurability = 200, maxDurability = 0, roll = 1.0))
    }
}
