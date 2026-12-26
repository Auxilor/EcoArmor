package wiki.ecohub.ecoarmor.api.event

import wiki.ecohub.ecoarmor.api.set.ArmorSet
import org.bukkit.entity.Player
import org.bukkit.event.player.PlayerEvent

/**
 * Base for player events about wearing an armor set.
 *
 * @param who The player.
 * @property set The armor set.
 * @property advanced Whether the set is advanced.
 */
abstract class PlayerArmorSetEvent(
    who: Player,
    override val set: ArmorSet,
    override val advanced: Boolean
) : PlayerEvent(who), ArmorSetEvent
