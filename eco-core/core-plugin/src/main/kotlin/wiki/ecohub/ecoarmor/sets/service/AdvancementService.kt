package wiki.ecohub.ecoarmor.sets.service

import wiki.ecohub.ecoarmor.api.event.ArmorAdvanceEvent
import wiki.ecohub.ecoarmor.core.event.EventDispatcher
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** Advancing pieces with advancement shards. */
class AdvancementService(
    private val pieces: PieceStore,
    private val events: EventDispatcher
) {
    /** If [shard] is a shard for [piece]'s set and [piece] is not yet advanced. */
    fun canAdvance(shard: ItemStack, piece: ItemStack): Boolean {
        val shardSet = pieces.shardSetOf(shard) ?: return false

        return pieces.setOf(piece)?.id == shardSet.id && !pieces.isAdvanced(piece)
    }

    /** @return False when the piece is not in a set, or the advance event was cancelled. */
    fun advance(player: Player, piece: ItemStack): Boolean {
        val set = pieces.setOf(piece) ?: return false

        val allowed = events.dispatch(ArmorAdvanceEvent(player, piece, set))
        if (allowed) {
            pieces.setAdvanced(piece, true)
        }
        return allowed
    }
}
