package wiki.ecohub.ecoarmor.tiers.model

/** If a tier adds to the tiers already on a piece, and how many times it can. */
class TierStacking(
    val additive: Boolean,
    /** -1 for no limit. */
    val stackLimit: Int
) {
    /** If the tier can be applied again to a piece it is already on [applied] times. */
    fun canStack(applied: Int): Boolean = stackLimit < 0 || applied < stackLimit
}
