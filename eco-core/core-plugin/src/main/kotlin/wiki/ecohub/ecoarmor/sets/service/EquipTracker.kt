package wiki.ecohub.ecoarmor.sets.service

import wiki.ecohub.ecoarmor.api.event.PlayerArmorSetEquipEvent
import wiki.ecohub.ecoarmor.api.event.PlayerArmorSetUnequipEvent
import wiki.ecohub.ecoarmor.core.event.EventDispatcher
import java.util.Collections
import java.util.WeakHashMap
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin

/** Remembers the full set each player wears, and fires the equip and unequip events when it changes. */
class EquipTracker(
    private val plugin: EcoPlugin,
    private val events: EventDispatcher
) {
    private class WornState(val set: ArmorSet?, val advanced: Boolean)

    private val worn: MutableMap<Player, WornState> = Collections.synchronizedMap(WeakHashMap())

    /**
     * Update cache immediately so subsequent calls see correct state
     *
     * Defer event firing to next tick to avoid re-entrancy from listeners
     */
    fun update(player: Player, set: ArmorSet?, advanced: Boolean) {
        val old = worn[player]

        if (old?.set == set && old?.advanced == advanced) {
            return
        }

        worn[player] = WornState(set, advanced)

        plugin.scheduler.onEntity(player).run {
            if (player.isOnline) {
                fireChange(player, old, set, advanced)
            }
        }
    }

    private fun fireChange(player: Player, old: WornState?, set: ArmorSet?, advanced: Boolean) {
        if (old?.set != null) {
            events.dispatch(PlayerArmorSetUnequipEvent(player, old.set, old.advanced))
        }
        if (set != null) {
            events.dispatch(PlayerArmorSetEquipEvent(player, set, advanced))
        }
    }

    fun forget(player: Player) {
        worn.remove(player)
    }

    fun clear() {
        worn.clear()
    }
}
