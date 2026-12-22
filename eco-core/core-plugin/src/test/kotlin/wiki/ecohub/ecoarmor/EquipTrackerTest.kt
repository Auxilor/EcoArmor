package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.api.event.PlayerArmorSetEquipEvent
import wiki.ecohub.ecoarmor.api.event.PlayerArmorSetUnequipEvent
import wiki.ecohub.ecoarmor.sets.service.ArmorSet
import wiki.ecohub.ecoarmor.sets.service.EquipTracker
import io.mockk.every
import io.mockk.mockk
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.concurrent.CopyOnWriteArrayList

class EquipTrackerTest {
    private val fired = CopyOnWriteArrayList<Event>()
    private val player = mockk<Player>(relaxed = true) {
        every { isOnline } returns true
    }
    private val set = mockk<ArmorSet>()

    private val plugin = mockk<EcoPlugin> {
        every { scheduler.onEntity(any()).run(any()) } answers {
            firstArg<Runnable>().run()
            mockk()
        }
    }

    private val tracker = EquipTracker(plugin) { event ->
        fired += event
        true
    }

    @Test
    fun `equip fires equip event`() {
        tracker.update(player, set, advanced = true)

        val event = fired.single() as PlayerArmorSetEquipEvent
        assertSame(set, event.set)
        assertTrue(event.advanced)
    }

    @Test
    fun `same state fires nothing`() {
        tracker.update(player, set, advanced = false)
        tracker.update(player, set, advanced = false)

        assertEquals(1, fired.size)
    }

    @Test
    fun `unequip fires unequip event`() {
        tracker.update(player, set, advanced = false)
        tracker.update(player, null, advanced = false)

        assertSame(set, (fired.last() as PlayerArmorSetUnequipEvent).set)
    }
}
