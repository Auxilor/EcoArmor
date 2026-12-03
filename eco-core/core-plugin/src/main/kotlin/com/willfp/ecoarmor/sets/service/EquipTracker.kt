package com.willfp.ecoarmor.sets.service

import com.willfp.ecoarmor.api.event.PlayerArmorSetEquipEvent
import com.willfp.ecoarmor.api.event.PlayerArmorSetUnequipEvent
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import java.util.Collections
import java.util.WeakHashMap

/** Remembers the full set each player wears, and fires the equip and unequip events when it changes. */
class EquipTracker(private val plugin: EcoPlugin) {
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

        plugin.scheduler.on(player).run {
            if (player.isOnline) {
                fireChange(player, old, set, advanced)
            }
        }
    }

    private fun fireChange(player: Player, old: WornState?, set: ArmorSet?, advanced: Boolean) {
        if (old?.set != null) {
            plugin.server.pluginManager.callEvent(PlayerArmorSetUnequipEvent(player, old.set, old.advanced))
        }
        if (set != null) {
            plugin.server.pluginManager.callEvent(PlayerArmorSetEquipEvent(player, set, advanced))
        }
    }

    fun forget(player: Player) {
        worn.remove(player)
    }

    fun clear() {
        worn.clear()
    }
}
