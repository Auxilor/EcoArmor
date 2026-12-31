package wiki.ecohub.ecoarmor.api.set

import org.bukkit.entity.LivingEntity

/** Every loaded armor set. */
interface ArmorSetsManager {
    /** Every loaded set. */
    fun getSets(): Collection<ArmorSet>

    /** The set with config id [id]; null when none exists. */
    fun getSet(id: String): ArmorSet?

    /** The full set [entity] is wearing, counting pieces given by the count_toward_set effect; null for none. */
    fun getWornSet(entity: LivingEntity): ArmorSet?

    /** If [entity] is wearing the advanced version of its full set. */
    fun isWearingAdvanced(entity: LivingEntity): Boolean

    /** The pieces of each set [entity] counts as wearing, including pieces given by the count_toward_set effect. */
    fun getWornCounts(entity: LivingEntity): Map<out ArmorSet, Int>

    /** Pieces [entity] counts as wearing from the count_toward_set effect only. */
    fun getCountedPieces(entity: LivingEntity, advancedOnly: Boolean = false): Map<out ArmorSet, Int>
}
