package wiki.ecohub.ecoarmor.sets.service

import wiki.ecohub.ecoarmor.api.set.ArmorSet as ArmorSetApi
import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import wiki.ecohub.ecoarmor.sets.model.SetRules

/** One loaded armor set config. */
class ArmorSet(
    override val id: String,
    val rules: SetRules,
    val holders: SetHolders,
    val pieces: SetPieces,
    val sounds: SetSounds
) : ArmorSetApi {
    override val setRequirements: Int
        get() = rules.setRequirements

    override val elytraEnabled: Boolean
        get() = rules.elytraEnabled

    override val advancedEffectsAdditive: Boolean
        get() = rules.advancedEffectsAdditive

    override val partialAmounts: List<Int>
        get() = holders.partial.keys.toList()

    override val partialSetsStack: Boolean
        get() = rules.stackedPartialSets

    override val fullSetDisablesPartialSet: Boolean
        get() = rules.fullSetDisablesPartialSet

    override fun getDefaultTierId(slot: ArmorSlot): String? = pieces.defaultTierId(slot)

    override fun getLore(slot: ArmorSlot, advanced: Boolean): List<String> = pieces.lore(slot, advanced)

    override fun equals(other: Any?): Boolean = other is ArmorSet && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "ArmorSet{$id}"
}
