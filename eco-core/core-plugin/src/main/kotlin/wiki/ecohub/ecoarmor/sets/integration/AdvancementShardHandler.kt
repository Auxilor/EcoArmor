package wiki.ecohub.ecoarmor.sets.integration

import wiki.ecohub.ecoarmor.sets.service.AdvancementService
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.menus.drag.DragAndDropHandler
import wiki.ecohub.modules.menus.drag.DragAndDropResult

/** Advances pieces that advancement shards are dropped onto. */
class AdvancementShardHandler(private val advancement: AdvancementService) : DragAndDropHandler {
    override val id = "ecoarmor:shard"

    override fun matches(cursor: ItemStack, current: ItemStack): Boolean =
        advancement.canAdvance(shard = cursor, piece = current)

    override fun apply(player: Player, cursor: ItemStack, current: ItemStack): DragAndDropResult =
        if (advancement.advance(player, current)) DragAndDropResult.APPLIED else DragAndDropResult.DENIED
}
