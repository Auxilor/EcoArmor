package wiki.ecohub.ecoarmor.sets.service

import wiki.ecohub.ecoarmor.api.set.ArmorSetsManager
import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import wiki.ecohub.ecoarmor.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecoarmor.core.slots.ArmorSlots
import wiki.ecohub.ecoarmor.sets.model.WornSets
import org.bukkit.entity.LivingEntity
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.getEquippedItem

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
        entity.getEquippedItem(slot.slot)?.takeIf { !it.type.isAir && ArmorSlots.fromItem(it) == slot }

    fun equipment(entity: LivingEntity): List<ItemStack?> = entity.equipment?.run { armorContents.toList() }.orEmpty()

    override fun getWornCounts(entity: LivingEntity): Map<ArmorSet, Int> =
        WornSets.count(equipment(entity).map { item -> item?.let { pieces.setOf(it) } }, getCountedPieces(entity))

    override fun getCountedPieces(entity: LivingEntity, advancedOnly: Boolean): Map<ArmorSet, Int> =
        counted.extraPieces(entity, advancedOnly)

    fun fullSet(counts: Map<ArmorSet, Int>): ArmorSet? = WornSets.fullSet(counts) { it.setRequirements }

    override fun getWornSet(entity: LivingEntity): ArmorSet? = fullSet(getWornCounts(entity))

    /** The full set worn in [items], without count_toward_set pieces. */
    fun fullSet(items: List<ItemStack?>): ArmorSet? =
        fullSet(WornSets.count(items.map { item -> item?.let { pieces.setOf(it) } }, emptyMap()))

    override fun isWearingAdvanced(entity: LivingEntity): Boolean =
        entity.equipment != null && isWearingAdvanced(equipment(entity), getWornSet(entity), entity)

    /**
     * Check advanced status using pre-computed full set and item list (avoids redundant PDC reads).
     *
     * When the count_toward_set effect gives pieces of the full set, empty armor slots are allowed,
     * and only advanced pieces count towards the set requirement.
     */
    fun isWearingAdvanced(items: List<ItemStack?>, fullSet: ArmorSet?, entity: LivingEntity): Boolean {
        fullSet ?: return false

        val setPieces = items.filterNotNull().filter { pieces.setOf(it) == fullSet }
        val extraPieces = getCountedPieces(entity, advancedOnly = true)[fullSet] ?: 0

        return setPieces.all { pieces.isAdvanced(it) } && setPieces.size + extraPieces >= fullSet.setRequirements
    }
}
