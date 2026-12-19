package wiki.ecohub.ecoarmor.sets.service

import wiki.ecohub.ecoarmor.core.slots.ArmorSlots
import wiki.ecohub.ecoarmor.sets.model.WornSets
import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.rules.holder.ItemProvidedHolder
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.SimpleProvidedHolder

/** The effect holders an entity's armor gives it. */
class ArmorHolderService(
    private val sets: ArmorSetService,
    private val pieces: PieceStore,
    private val equipTracker: EquipTracker
) {
    /**
     * Every active armor holder for an entity; also tracks set equips for players.
     *
     * Pre-compute set lookups once for all items to avoid repeated PDC reads
     */
    fun holders(entity: LivingEntity): Collection<ProvidedHolder> {
        val holders = mutableListOf<ProvidedHolder>()

        val equipment = sets.equipment(entity)

        val itemSets = equipment.map { item -> item?.let { pieces.setOf(it) } }

        val setCounts = WornSets.count(itemSets, sets.getCountedPieces(entity))
        val fullSet = sets.fullSet(setCounts)
        val advanced = sets.isWearingAdvanced(equipment, fullSet, entity)

        if (fullSet != null) {
            holders.add(SimpleProvidedHolder(fullSet.holders.fullSet(advanced)))

            if (advanced && fullSet.rules.advancedEffectsAdditive) {
                holders.add(SimpleProvidedHolder(fullSet.holders.regular))
            }
        }

        holders.addAll(partialHolders(setCounts, fullSet))

        for ((index, item) in equipment.withIndex()) {
            val set = itemSets[index]
            if (set != null && item != null) {
                holders.addAll(slotHolders(set, item))
            }
        }

        if (entity is Player) {
            equipTracker.update(entity, fullSet, advanced)
        }

        return holders
    }

    /** The holder for [item]'s own slot effects, regular or advanced to match the item. */
    fun slotHolder(set: ArmorSet, item: ItemStack): ItemProvidedHolder? {
        val slot = ArmorSlots.fromItem(item) ?: return null
        return ItemProvidedHolder(set.holders.slot(slot, pieces.isAdvanced(item)), item)
    }

    private fun partialHolders(setCounts: Map<ArmorSet, Int>, fullSet: ArmorSet?): List<ProvidedHolder> =
        setCounts
            .filterNot { (set, _) -> set == fullSet && set.rules.fullSetDisablesPartialSet }
            .flatMap { (set, count) ->
                set.rules.reachedPartialAmounts(set.holders.partial.keys, count)
                    .map { amount -> SimpleProvidedHolder(set.holders.partial.getValue(amount)) }
            }

    private fun slotHolders(set: ArmorSet, item: ItemStack): List<ItemProvidedHolder> {
        val slot = ArmorSlots.fromItem(item) ?: return emptyList()
        val regularHolder = ItemProvidedHolder(set.holders.slot(slot, advanced = false), item)
        val advancedHolder = ItemProvidedHolder(set.holders.slot(slot, advanced = true), item)

        return when {
            !pieces.isAdvanced(item) -> listOf(regularHolder)
            set.rules.advancedEffectsAdditive -> listOf(regularHolder, advancedHolder)
            else -> listOf(advancedHolder)
        }
    }
}
