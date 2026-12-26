package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.api.event.ArmorTierEvent
import wiki.ecohub.ecoarmor.tiers.service.CrystalService
import wiki.ecohub.ecoarmor.tiers.service.Tier
import wiki.ecohub.ecoarmor.tiers.service.TierService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.event.Event
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.concurrent.CopyOnWriteArrayList

class CrystalEventTest {
    private val tiers = mockk<TierService>(relaxed = true)
    private val fired = CopyOnWriteArrayList<Event>()
    private val crystal = mockk<ItemStack>()
    private val piece = mockk<ItemStack>()
    private val iron = tier("iron", requires = emptyList())
    private val gold = tier("gold", requires = listOf("iron"))

    private fun tier(tierId: String, requires: List<String>) = mockk<Tier>(relaxed = true) {
        every { id } returns tierId
        every { additive } returns false
        every { requiredTierIds } returns requires
    }

    private fun service(allow: Boolean) = CrystalService(
        tiers = tiers,
        events = { event ->
            fired += event
            allow
        },
        isSetPiece = { true }
    )

    init {
        every { tiers.crystalTier(crystal) } returns gold
        every { tiers.getTier("iron") } returns iron
        every { tiers.tierOf(piece) } returns iron
    }

    @Test
    fun `cancelled keeps tier`() {
        assertFalse(service(allow = false).apply(mockk(relaxed = true), crystal, piece))
        verify(exactly = 0) { tiers.setTier(any(), any()) }
    }

    @Test
    fun `allowed sets tier`() {
        assertTrue(service(allow = true).apply(mockk(relaxed = true), crystal, piece))
        verify { tiers.setTier(piece, gold) }
    }

    @Test
    fun `event carries previous tier`() {
        service(allow = true).apply(mockk(relaxed = true), crystal, piece)

        val event = fired.single() as ArmorTierEvent
        assertSame(gold, event.tier)
        assertSame(iron, event.previousTier)
    }

    @Test
    fun `wrong tier fires nothing`() {
        every { tiers.tierOf(piece) } returns gold

        assertFalse(service(allow = true).apply(mockk(relaxed = true), crystal, piece))
        assertTrue(fired.isEmpty())
    }
}
