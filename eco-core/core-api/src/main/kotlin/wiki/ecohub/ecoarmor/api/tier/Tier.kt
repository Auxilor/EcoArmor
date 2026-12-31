package wiki.ecohub.ecoarmor.api.tier

import wiki.ecohub.ecoarmor.api.set.ArmorSlot

/** An armor tier loaded from config. */
interface Tier {
    /** The tier's config id. */
    val id: String

    /** The tier's display name. */
    val displayName: String

    /** If applying the tier adds to the tiers already on a piece instead of replacing them. */
    val additive: Boolean

    /** How many times an additive tier can be stacked on one piece; -1 for no limit. */
    val stackLimit: Int

    /** The tiers a piece must be on for this tier's crystal to apply; empty for any. */
    val requiredTierIds: List<String>

    /** The attribute modifiers this tier gives a piece in [slot]. */
    fun getAttributes(slot: ArmorSlot): List<TierAttribute>
}
