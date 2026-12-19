package wiki.ecohub.ecoarmor.sets.service

import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import org.bukkit.inventory.ItemStack

/** The items of one set, and the lore its pieces show. */
class SetPieces(
    private val items: Map<ArmorSlot, ItemStack>,
    private val advancedItems: Map<ArmorSlot, ItemStack>,
    /** Unformatted, so placeholders in it are filled in when shown. */
    private val lore: Map<ArmorSlot, List<String>>,
    private val advancedLore: Map<ArmorSlot, List<String>>,
    private val defaultTierIds: Map<ArmorSlot, String>,
    val shard: ItemStack
) {
    fun item(slot: ArmorSlot, advanced: Boolean): ItemStack =
        if (advanced) advancedItems.getValue(slot) else items.getValue(slot)

    fun lore(slot: ArmorSlot, advanced: Boolean): List<String> =
        if (advanced) advancedLore.getValue(slot) else lore.getValue(slot)

    fun defaultTierId(slot: ArmorSlot): String? = defaultTierIds[slot]
}
