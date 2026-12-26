package wiki.ecohub.ecoarmor.api.event

import wiki.ecohub.ecoarmor.api.set.ArmorSet
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack

/**
 * Called when a set piece is advanced with a shard. Cancellable.
 *
 * @param who The player advancing the piece.
 * @property item The piece being advanced.
 * @property set The set the piece belongs to.
 */
class ArmorAdvanceEvent(
    who: Player,
    val item: ItemStack,
    val set: ArmorSet
) : PlayerEvent(who), Cancellable {
    private var cancelled = false

    override fun isCancelled() = cancelled

    override fun setCancelled(cancelled: Boolean) {
        this.cancelled = cancelled
    }

    override fun getHandlers(): HandlerList = handlerList

    /** Bukkit handler list holder. */
    companion object {
        /** The handler list. */
        @JvmStatic
        val handlerList = HandlerList()
    }
}
