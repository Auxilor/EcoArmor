package wiki.ecohub.ecoarmor.tiers.integration

import wiki.ecohub.ecoarmor.tiers.service.CrystalService
import wiki.ecohub.ecoarmor.tiers.service.TierService
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.entity.EntityPlaceEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.drag.DragAndDropHandler
import wiki.ecohub.modules.menus.drag.DragAndDropResult

/** Applies upgrade crystals dropped onto pieces, and stops crystals being placed as entities. */
class CrystalHandler(
    private val crystals: CrystalService,
    private val tiers: TierService
) : Listener, DragAndDropHandler {
    override val id = "ecoarmor:crystal"

    override fun matches(cursor: ItemStack, current: ItemStack): Boolean =
        crystals.canApply(crystal = cursor, piece = current)

    override fun apply(player: Player, cursor: ItemStack, current: ItemStack): DragAndDropResult =
        if (crystals.apply(player, crystal = cursor, piece = current)) {
            DragAndDropResult.APPLIED
        } else {
            DragAndDropResult.DENIED
        }

    @EventHandler
    fun onPlaceCrystalEntity(event: EntityPlaceEvent) {
        val player = event.player ?: return
        val item = player.inventory.getItem(event.hand)
        if (tiers.crystalTier(item) != null) {
            event.isCancelled = true
        }
    }
}
