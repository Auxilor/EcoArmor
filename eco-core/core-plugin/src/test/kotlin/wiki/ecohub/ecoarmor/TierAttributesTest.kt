package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import wiki.ecohub.ecoarmor.tiers.model.TierStacking
import wiki.ecohub.ecoarmor.tiers.service.Tier
import wiki.ecohub.ecoarmor.tiers.service.TierModifier
import wiki.ecohub.ecoarmor.tiers.service.TierProperties
import io.mockk.mockk
import org.bukkit.NamespacedKey
import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier
import org.bukkit.inventory.EquipmentSlotGroup
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TierAttributesTest {
    private val attribute = mockk<Attribute>()
    private val modifier = TierModifier(
        attribute = attribute,
        key = NamespacedKey("ecoarmor", "gold.armor.helmet"),
        amount = 2.5,
        operation = AttributeModifier.Operation.ADD_NUMBER,
        slot = EquipmentSlotGroup.HEAD
    )

    private val tier = Tier(
        id = "gold",
        displayName = "Gold",
        stacking = TierStacking(additive = false, stackLimit = -1),
        requiredTierIds = listOf("iron"),
        crystal = mockk(),
        properties = mapOf(ArmorSlot.HELMET to TierProperties(modifiers = listOf(modifier)))
    )

    @Test
    fun `configured modifiers exposed`() {
        val attributes = tier.getAttributes(ArmorSlot.HELMET)

        assertSame(attribute, attributes.single().attribute)
        assertEquals(2.5, attributes.single().modifier.amount)
    }

    @Test
    fun `unconfigured slot is empty`() {
        assertTrue(tier.getAttributes(ArmorSlot.BOOTS).isEmpty())
    }

    @Test
    fun `stacked modifiers add up`() {
        assertEquals(listOf(modifier.copy(amount = 5.0)), combined(modifier, modifier))
    }

    @Test
    fun `stacked multipliers compound`() {
        val multiplier = modifier.copy(amount = 0.5, operation = AttributeModifier.Operation.MULTIPLY_SCALAR_1)

        assertEquals(1.25, combined(multiplier, multiplier).single().amount)
    }

    @Test
    fun `last of the same key wins`() {
        val other = modifier.copy(amount = 4.0)

        assertEquals(listOf(other), combined(modifier, other))
    }

    private fun combined(vararg modifiers: TierModifier): List<TierModifier> =
        TierProperties.combine(modifiers.map { TierProperties(modifiers = listOf(it)) }).modifiers

    @Test
    fun `required tiers exposed`() {
        assertEquals(listOf("iron"), tier.requiredTierIds)
    }
}
