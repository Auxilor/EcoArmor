package wiki.ecohub.ecoarmor.sets.model

/** When a set's full, advanced and partial effects apply. */
class SetRules(
    /** Pieces needed for the full set. */
    val setRequirements: Int,
    val elytraEnabled: Boolean,
    /** Advanced effects are given on top of the regular ones instead of replacing them. */
    val advancedEffectsAdditive: Boolean,
    /** Every reached partial amount applies, not only the highest. */
    val stackedPartialSets: Boolean,
    val fullSetDisablesPartialSet: Boolean
) {
    /**
     * The partial amounts whose effects apply when [worn] pieces are worn.
     *
     * @param amounts The configured partial amounts, in config order.
     * @param worn The pieces of the set worn.
     */
    fun reachedPartialAmounts(amounts: Collection<Int>, worn: Int): List<Int> =
        if (stackedPartialSets) {
            amounts.filter { worn >= it }
        } else {
            listOfNotNull(amounts.filter { it <= worn }.maxOrNull())
        }
}
