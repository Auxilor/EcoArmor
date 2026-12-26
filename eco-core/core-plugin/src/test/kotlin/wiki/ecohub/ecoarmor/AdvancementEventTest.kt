package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.api.event.ArmorAdvanceEvent
import wiki.ecohub.ecoarmor.sets.service.AdvancementService
import wiki.ecohub.ecoarmor.sets.service.ArmorSet
import wiki.ecohub.ecoarmor.sets.service.PieceStore
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.concurrent.CopyOnWriteArrayList

class AdvancementEventTest {
    private val pieces = mockk<PieceStore>(relaxed = true)
    private val fired = CopyOnWriteArrayList<Event>()
    private val set = mockk<ArmorSet>()
    private val piece = mockk<ItemStack>()

    private fun service(allow: Boolean) = AdvancementService(pieces) { event ->
        fired += event
        allow
    }

    init {
        every { pieces.setOf(piece) } returns set
    }

    @Test
    fun `cancelled leaves piece`() {
        assertFalse(service(allow = false).advance(mockk(relaxed = true), piece))
        verify(exactly = 0) { pieces.setAdvanced(any(), any()) }
    }

    @Test
    fun `allowed advances piece`() {
        assertTrue(service(allow = true).advance(mockk(relaxed = true), piece))
        verify { pieces.setAdvanced(piece, advanced = true) }
    }

    @Test
    fun `event carries the set`() {
        val player = mockk<Player>(relaxed = true)
        service(allow = true).advance(player, piece)

        val event = fired.single() as ArmorAdvanceEvent
        assertSame(set, event.set)
        assertSame(piece, event.item)
    }

    @Test
    fun `no set fires nothing`() {
        val other = mockk<ItemStack>()
        every { pieces.setOf(other) } returns null

        assertFalse(service(allow = true).advance(mockk(relaxed = true), other))
        assertTrue(fired.isEmpty())
    }
}
