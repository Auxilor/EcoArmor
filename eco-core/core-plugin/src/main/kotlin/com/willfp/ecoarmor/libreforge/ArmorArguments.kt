package com.willfp.ecoarmor.libreforge

import com.willfp.ecoarmor.api.set.ArmorSlot
import com.willfp.ecoarmor.core.slots.ArmorSlots
import com.willfp.ecoarmor.sets.service.PieceStore
import com.willfp.ecoarmor.tiers.service.TierService
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config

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
 */
internal fun ItemStack.isOnTier(tierIds: Collection<String>, pieces: PieceStore, tiers: TierService): Boolean {
    val meta = this.itemMeta ?: return false

    if (pieces.setOf(meta) == null) {
        return false
    }

    // Read from the meta rather than the item, as reading from the item writes
    // the default tier back to untiered pieces, which is too expensive to do
    // every time a condition is checked.
    val tier = tiers.tierOf(meta) ?: tiers.defaultTier

    return tierIds.any { it.equals(tier.id, ignoreCase = true) }
}
