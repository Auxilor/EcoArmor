package wiki.ecohub.ecoarmor.sets.service

import wiki.ecohub.ecoarmor.api.set.ArmorPiecesManager
import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import wiki.ecohub.ecoarmor.core.slots.ArmorSlots
import wiki.ecohub.ecoarmor.tiers.service.TierService
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.ecoarmor.api.set.ArmorSet as ArmorSetApi

/** Set pieces and advancement shards as items, for the API. */
class ArmorPieceService(
    private val pieces: PieceStore,
    private val sets: ArmorSetService,
    private val tiers: TierService,
    private val advancement: AdvancementService
) : ArmorPiecesManager {
    override fun getSet(item: ItemStack): ArmorSet? = pieces.setOf(item)

    override fun getSlot(item: ItemStack): ArmorSlot? = ArmorSlots.fromItem(item)

    override fun isAdvanced(item: ItemStack): Boolean = pieces.isAdvanced(item)

    override fun setAdvanced(item: ItemStack, advanced: Boolean) {
        if (pieces.setOf(item) != null) {
            pieces.setAdvanced(item, advanced)
        }
    }

    override fun createPiece(set: ArmorSetApi, slot: ArmorSlot, advanced: Boolean): ItemStack {
        val loaded = loaded(set)
        val item = loaded.pieces.item(slot, advanced).clone()
        tiers.setTier(item, tiers.findOrDefault(loaded.pieces.defaultTierId(slot)))
        return item
    }

    override fun createShard(set: ArmorSetApi): ItemStack = loaded(set).pieces.shard.clone()

    override fun getShardSet(item: ItemStack): ArmorSet? = pieces.shardSetOf(item)

    override fun advance(player: Player, piece: ItemStack): Boolean = advancement.advance(player, piece)

    private fun loaded(set: ArmorSetApi): ArmorSet =
        requireNotNull(sets.getSet(set.id)) { "Armor set ${set.id} is not loaded" }
}
