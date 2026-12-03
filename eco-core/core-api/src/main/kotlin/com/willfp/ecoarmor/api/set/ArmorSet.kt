package com.willfp.ecoarmor.api.set

interface ArmorSet {
    val id: String

    /** How many pieces of the set must be worn for its full set effects. */
    val setRequirements: Int

    /** If the set has an elytra piece. */
    val elytraEnabled: Boolean
}
