package wiki.ecohub.ecoarmor.sets.ui

import wiki.ecohub.ecoarmor.api.event.PlayerArmorSetEquipEvent
import wiki.ecohub.ecoarmor.api.event.PlayerArmorSetUnequipEvent
import wiki.ecohub.ecoarmor.sets.service.ArmorSet
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener

/** Plays a set's equip and unequip sounds. */
class EquipSounds : Listener {
    @EventHandler
    fun handleEquip(event: PlayerArmorSetEquipEvent) {
        val sounds = (event.set as? ArmorSet)?.sounds ?: return
        (if (event.advanced) sounds.advancedEquip else sounds.equip)?.playTo(event.player)
    }

    @EventHandler
    fun handleUnequip(event: PlayerArmorSetUnequipEvent) {
        (event.set as? ArmorSet)?.sounds?.unequip?.playTo(event.player)
    }
}
