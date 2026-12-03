package com.willfp.ecoarmor.api.tier

interface TiersManager {
    fun getTiers(): Collection<Tier>

    fun getTier(id: String): Tier?

    /** The tier a piece is on when it has none. */
    val defaultTier: Tier
}
