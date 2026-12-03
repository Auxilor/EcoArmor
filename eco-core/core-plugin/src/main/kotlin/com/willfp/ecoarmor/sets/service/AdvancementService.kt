package com.willfp.ecoarmor.sets.service

import com.willfp.ecoarmor.api.event.ArmorAdvanceEvent
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** Advancing pieces with advancement shards. */
class AdvancementService(private val pieces: PieceStore) {
    /** If [shard] is a shard for [piece]'s set and [piece] is not yet advanced. */
    fun canAdvance(shard: ItemStack, piece: ItemStack): Boolean {
        val shardSet = pieces.shardSetOf(shard) ?: return false

        return pieces.setOf(piece)?.id == shardSet.id && !pieces.isAdvanced(piece)
    }

    /** @return False when the piece is not in a set, or the advance event was cancelled. */
    fun advance(player: Player, piece: ItemStack): Boolean {
        val set = pieces.setOf(piece) ?: return false

        val advanceEvent = ArmorAdvanceEvent(player, piece, set)
        Bukkit.getPluginManager().callEvent(advanceEvent)
        if (!advanceEvent.isCancelled) {
            pieces.setAdvanced(piece, true)
        }
        return !advanceEvent.isCancelled
    }
}
