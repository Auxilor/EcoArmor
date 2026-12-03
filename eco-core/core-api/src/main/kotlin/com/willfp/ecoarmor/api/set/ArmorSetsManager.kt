package com.willfp.ecoarmor.api.set

import org.bukkit.entity.LivingEntity

interface ArmorSetsManager {
    fun getSets(): Collection<ArmorSet>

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
