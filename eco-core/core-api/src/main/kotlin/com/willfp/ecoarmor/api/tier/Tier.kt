package com.willfp.ecoarmor.api.tier

interface Tier {
    val id: String

    val displayName: String

    /** If applying the tier adds to the tiers already on a piece instead of replacing them. */
    val additive: Boolean

    /** How many times an additive tier can be stacked on one piece; -1 for no limit. */
    val stackLimit: Int
}
