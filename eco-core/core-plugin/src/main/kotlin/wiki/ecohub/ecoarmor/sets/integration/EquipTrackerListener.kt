package wiki.ecohub.ecoarmor.sets.integration

import wiki.ecohub.ecoarmor.sets.service.EquipTracker
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent

class EquipTrackerListener(private val equipTracker: EquipTracker) : Listener {
    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        equipTracker.forget(event.player)
    }
}
