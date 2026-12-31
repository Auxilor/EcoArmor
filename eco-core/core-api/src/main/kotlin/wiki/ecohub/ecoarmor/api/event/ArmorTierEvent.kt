package wiki.ecohub.ecoarmor.api.event

import wiki.ecohub.ecoarmor.api.tier.Tier
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent
import org.bukkit.inventory.ItemStack

/**
 * Called when a set piece is upgraded to a new tier with a crystal. Cancellable.
 *
 * @param who The player upgrading the piece.
 * @property item The piece being upgraded.
 * @property tier The tier being applied.
 * @property previousTier The tier the piece was on before; null when none.
 */
class ArmorTierEvent(
    who: Player,
    val item: ItemStack,
    val tier: Tier,
    val previousTier: Tier?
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
