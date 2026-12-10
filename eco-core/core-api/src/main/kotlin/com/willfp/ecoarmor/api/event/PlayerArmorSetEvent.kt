package com.willfp.ecoarmor.api.event

import com.willfp.ecoarmor.api.set.ArmorSet
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerEvent

/**
 * Base for player events about wearing an armor set.
 *
 * @param who The player.
 */
abstract class PlayerArmorSetEvent(
    who: Player,
    override val set: ArmorSet,
    override val advanced: Boolean
) : PlayerEvent(who), ArmorSetEvent
