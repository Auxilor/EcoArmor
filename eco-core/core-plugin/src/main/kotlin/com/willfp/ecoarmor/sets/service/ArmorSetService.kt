package com.willfp.ecoarmor.sets.service

import com.willfp.ecoarmor.api.set.ArmorSetsManager
import com.willfp.ecoarmor.api.set.ArmorSlot
import com.willfp.ecoarmor.core.registry.ConfigDrivenRegistry
import com.willfp.ecoarmor.sets.model.WornSets
import org.bukkit.entity.LivingEntity
import org.bukkit.inventory.ItemStack

/** Set lookups, and which sets an entity is wearing. */
class ArmorSetService(
    private val sets: ConfigDrivenRegistry<ArmorSet>,
    private val pieces: PieceStore,
    private val counted: CountedPieceService
) : ArmorSetsManager {
    override fun getSets(): Collection<ArmorSet> = sets.all()

    override fun getSet(id: String): ArmorSet? = sets.find(id)

    /**
     * Get the item an entity is wearing in an armor slot.
     *
     * Distinguishes elytras from chestplates, which share an equipment slot.
     *
     * @return The item, or null if the slot is empty or holds a different kind of item.
     */
    fun itemInSlot(entity: LivingEntity, slot: ArmorSlot): ItemStack? =
        entity.equipment?.run { getItem(slot.slot).takeIf { !it.type.isAir && ArmorSlot.getSlot(it) == slot } }

    fun equipment(entity: LivingEntity): List<ItemStack?> = entity.equipment?.run { armorContents.toList() }.orEmpty()

    /**
     * The number of pieces of each set an entity counts as wearing,
     * including pieces given by the count_toward_set effect.
     */
    fun wornCounts(entity: LivingEntity): Map<ArmorSet, Int> =
        wornCounts(equipment(entity).map { item -> item?.let { pieces.setOf(it) } }, entity)

    /** Counts pre-computed per-item set lookups, plus pieces given by the count_toward_set effect. */
    fun wornCounts(itemSets: List<ArmorSet?>, entity: LivingEntity): Map<ArmorSet, Int> =
        WornSets.count(itemSets, counted.extraPieces(entity))

    fun fullSet(counts: Map<ArmorSet, Int>): ArmorSet? = WornSets.fullSet(counts) { it.setRequirements }

    /** The full set an entity is wearing, or null. */
    fun fullSet(entity: LivingEntity): ArmorSet? = fullSet(wornCounts(entity))

    /** The full set worn in [items], without count_toward_set pieces. */
    fun fullSet(items: List<ItemStack?>): ArmorSet? =
        fullSet(WornSets.count(items.map { item -> item?.let { pieces.setOf(it) } }, emptyMap()))

    fun isWearingAdvanced(entity: LivingEntity): Boolean =
        entity.equipment != null && isWearingAdvanced(equipment(entity), fullSet(entity), entity)

    /**
     * Check advanced status using pre-computed full set and item list (avoids redundant PDC reads).
     *
     * When the count_toward_set effect gives pieces of the full set, empty armor slots are allowed,
     * and only advanced pieces count towards the set requirement.
     */
    fun isWearingAdvanced(items: List<ItemStack?>, fullSet: ArmorSet?, entity: LivingEntity): Boolean {
        fullSet ?: return false

        val setPieces = items.filterNotNull().filter { pieces.setOf(it) == fullSet }
        val extraPieces = counted.extraPieces(entity, advancedOnly = true)[fullSet] ?: 0

        return setPieces.all { pieces.isAdvanced(it) } && setPieces.size + extraPieces >= fullSet.setRequirements
    }
}
