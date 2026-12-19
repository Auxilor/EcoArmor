package wiki.ecohub.ecoarmor.sets.service

import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import wiki.ecohub.rules.holder.Holder

/** The effect holders of one set. */
class SetHolders(
    val regular: Holder,
    val advanced: Holder,
    /** Partial set effects by the number of pieces they need, in config order. */
    val partial: Map<Int, Holder>,
    val slots: Map<ArmorSlot, Holder>,
    val advancedSlots: Map<ArmorSlot, Holder>
) {
    fun fullSet(advanced: Boolean): Holder = if (advanced) this.advanced else regular

    fun slot(slot: ArmorSlot, advanced: Boolean): Holder =
        if (advanced) advancedSlots.getValue(slot) else slots.getValue(slot)

    /** If [holder] gives the full, advanced or partial set effects. */
    fun providesSetEffects(holder: Holder): Boolean =
        holder == regular || holder == advanced || holder in partial.values
}
