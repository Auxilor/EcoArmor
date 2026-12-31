package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.api.event.ArmorTierEvent
import wiki.ecohub.ecoarmor.api.tier.Tier
import wiki.ecohub.ecoarmor.tiers.model.TierStacking
import io.mockk.mockk
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import wiki.ecohub.ecoarmor.tiers.service.Tier as LoadedTier

class TierApiTest {
    private fun tier(id: String, stackLimit: Int): Tier = LoadedTier(
        id = id,
        displayName = id,
        stacking = TierStacking(additive = true, stackLimit = stackLimit),
        requiredTierIds = emptyList(),
        crystal = mockk(),
        properties = emptyMap()
    )

    @Test
    fun `tier exposes stack limit`() {
        assertEquals(3, tier("ancient", stackLimit = 3).stackLimit)
    }

    @Test
    fun `tier event keeps previous tier`() {
        val previous = tier("iron", stackLimit = -1)
        val event = ArmorTierEvent(
            who = mockk<Player>(relaxed = true),
            item = mockk<ItemStack>(),
            tier = tier("gold", stackLimit = 1),
            previousTier = previous
        )

        assertSame(previous, event.previousTier)
    }
}
