package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.tiers.service.CrystalService
import wiki.ecohub.ecoarmor.tiers.service.Tier
import wiki.ecohub.ecoarmor.tiers.service.TierService
import wiki.ecohub.ecoarmor.tiers.service.UpgradeService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class UpgradeServiceTest {
    private val tiers = mockk<TierService>(relaxed = true)
    private val crystals = mockk<CrystalService>(relaxed = true)
    private val service = UpgradeService(tiers, crystals)
    private val tier = mockk<Tier> {
        every { id } returns "gold"
    }

    @Test
    fun `unusable crystal not applied`() {
        every { crystals.canApply(any(), any()) } returns false

        assertFalse(service.applyCrystal(mockk(), mockk(), mockk()))
        verify(exactly = 0) { crystals.apply(any(), any(), any()) }
    }

    @Test
    fun `usable crystal applied`() {
        every { crystals.canApply(any(), any()) } returns true
        every { crystals.apply(any(), any(), any()) } returns true

        assertTrue(service.applyCrystal(mockk(), mockk(), mockk()))
    }

    @Test
    fun `set tier uses loaded tier`() {
        val loaded = mockk<Tier>()
        val item = mockk<ItemStack>()
        every { tiers.getTier("gold") } returns loaded

        service.setTier(item, tier)

        verify { tiers.setTier(item, loaded) }
    }

    @Test
    fun `unloaded tier rejected`() {
        every { tiers.getTier("gold") } returns null

        assertThrows(IllegalArgumentException::class.java) { service.createCrystal(tier) }
    }

    @Test
    fun `crystal is a copy`() {
        val crystal = mockk<ItemStack>()
        val copy = mockk<ItemStack>()
        every { crystal.clone() } returns copy
        every { tier.crystal } returns crystal
        every { tiers.getTier("gold") } returns tier

        assertSame(copy, service.createCrystal(tier))
    }

    @Test
    fun `reads delegate to tiers`() {
        val item = mockk<ItemStack>()
        every { item.itemMeta } returns null
        every { tiers.tierOf(item) } returns tier
        every { tiers.crystalTier(item) } returns tier

        assertSame(tier, service.getTier(item))
        assertSame(tier, service.getCrystalTier(item))
        assertTrue(service.getAppliedTiers(item).isEmpty())
    }
}
