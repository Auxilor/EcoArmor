package wiki.ecohub.ecoarmor.api.set

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** Set pieces and advancement shards as items. */
interface ArmorPiecesManager {
    /** The set [item] is a piece of; null for any other item. */
    fun getSet(item: ItemStack): ArmorSet?

    /** The armor slot [item] goes in, telling elytras from chestplates; null for other items. */
    fun getSlot(item: ItemStack): ArmorSlot?

    /** If [item] is an advanced set piece. */
    fun isAdvanced(item: ItemStack): Boolean

    /** Advances or unadvances a piece without firing an event; ignored for items that are not pieces. */
    fun setAdvanced(item: ItemStack, advanced: Boolean)

    /** A new piece of [set], on the slot's default tier, as `/ecoarmor give` makes. */
    fun createPiece(set: ArmorSet, slot: ArmorSlot, advanced: Boolean): ItemStack

    /** A new advancement shard for [set]. */
    fun createShard(set: ArmorSet): ItemStack

    /** The set an advancement shard advances; null for any other item. */
    fun getShardSet(item: ItemStack): ArmorSet?

    /**
     * Advances [piece] as an advancement shard does, firing ArmorAdvanceEvent.
     *
     * @return False when [piece] is not a set piece, or the event was cancelled.
     */
    fun advance(player: Player, piece: ItemStack): Boolean
}
