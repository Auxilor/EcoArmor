package wiki.ecohub.ecoarmor.api.event

import wiki.ecohub.ecoarmor.api.set.ArmorSet
import org.bukkit.entity.Player
import org.bukkit.event.HandlerList

/**
 * Called when a player stops wearing a full armor set.
 *
 * @param who The player.
 * @property set The armor set.
 * @property advanced Whether the set is advanced.
 */
class PlayerArmorSetUnequipEvent(
    who: Player,
    override val set: ArmorSet,
    override val advanced: Boolean
) : PlayerArmorSetEvent(who, set, advanced) {
    override fun getHandlers(): HandlerList = handlerList

    /** Bukkit handler list holder. */
    companion object {
        private val handlerList = HandlerList()

        /**
         * Get the handler list.
         *
         * @return The handler list.
         */
        @JvmStatic
        fun getHandlerList(): HandlerList = handlerList
    }
}
