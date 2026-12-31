package wiki.ecohub.ecoarmor.effectssystem

import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import wiki.ecohub.ecoarmor.core.slots.ArmorSlots
import wiki.ecohub.ecoarmor.sets.service.ArmorSetService
import wiki.ecohub.ecoarmor.sets.service.PieceStore
import wiki.ecohub.ecoarmor.tiers.service.TierService
import wiki.ecohub.rules.trigger.TriggerData

/**
 * The slots accepted by the slot argument, for documentation.
 */
internal val slotChoices = ArmorSlot.entries.map { it.name.lowercase() }

/**
 * Read the optional slot argument, returning null if it wasn't specified.
 *
 * Throws away invalid slots by returning [ArmorSlot] null, so callers should check
 * [Config.has] themselves to tell an absent slot from an invalid one.
 */
internal fun Config.getArmorSlot(key: String = "slot"): ArmorSlot? =
    ArmorSlots.fromName(this.getString(key))

/**
 * Get if an item is an armor piece on one of the given [tierIds].
 *
 * Reads from the meta rather than the item, as reading from the item writes
 * the default tier back to untiered pieces, which is too expensive to do
 * every time a condition is checked.
 */
internal fun ItemStack.isOnTier(tierIds: Collection<String>, pieces: PieceStore, tiers: TierService): Boolean {
    val meta = this.itemMeta?.takeIf { pieces.setOf(it) != null } ?: return false
    val tier = tiers.tierOf(meta) ?: tiers.defaultTier

    return tierIds.any { it.equals(tier.id, ignoreCase = true) }
}

/**
 * Apply [edit] to the armor piece an effect targets: the piece in the configured slot, written back to that slot,
 * or the trigger's found item if no slot is configured.
 *
 * Returns false if there is no such item or it is not an armor piece.
 */
internal fun TriggerData.editArmorPiece(
    config: Config,
    sets: ArmorSetService,
    pieces: PieceStore,
    edit: (ItemStack) -> Unit
): Boolean = if (config.has("slot")) {
    editSlotPiece(config, sets, pieces, edit)
} else {
    foundItem?.takeIf { pieces.setOf(it) != null }?.also(edit) != null
}

private fun TriggerData.editSlotPiece(
    config: Config,
    sets: ArmorSetService,
    pieces: PieceStore,
    edit: (ItemStack) -> Unit
): Boolean {
    val player = player ?: return false
    val slot = config.getArmorSlot()
    val item = slot?.let { sets.itemInSlot(player, it) }?.takeIf { pieces.setOf(it) != null }

    if (slot != null && item != null) {
        edit(item)
        player.equipment.setItem(slot.slot, item)
    }

    return item != null
}
