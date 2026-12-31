package wiki.ecohub.ecoarmor.api.set

/** An armor set loaded from config. */
interface ArmorSet {
    /** The set's config id. */
    val id: String

    /** How many pieces of the set must be worn for its full set effects. */
    val setRequirements: Int

    /** If the set has an elytra piece. */
    val elytraEnabled: Boolean

    /** If advanced effects are given on top of the regular ones instead of replacing them. */
    val advancedEffectsAdditive: Boolean

    /** The piece counts that have partial set effects, in config order. */
    val partialAmounts: List<Int>

    /** If every reached partial amount applies, not only the highest. */
    val partialSetsStack: Boolean

    /** If wearing the full set turns its partial set effects off. */
    val fullSetDisablesPartialSet: Boolean

    /** The id of the tier a new piece in [slot] is on; null when not configured. */
    fun getDefaultTierId(slot: ArmorSlot): String?

    /** The configured lore of the piece in [slot], unformatted; empty when its components set the lore. */
    fun getLore(slot: ArmorSlot, advanced: Boolean): List<String>
}
