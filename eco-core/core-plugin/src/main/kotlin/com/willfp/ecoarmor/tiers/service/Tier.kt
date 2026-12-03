package com.willfp.ecoarmor.tiers.service

import com.willfp.ecoarmor.api.set.ArmorSlot
import com.willfp.ecoarmor.api.tier.Tier as TierApi
import com.willfp.ecoarmor.tiers.model.TierStacking
import org.bukkit.inventory.ItemStack

/** One loaded tier config. */
class Tier(
    override val id: String,
    override val displayName: String,
    val stacking: TierStacking,
    /** The ids of the tiers a piece must be on for this tier's crystal to apply; empty for any. */
    val requiredTierIds: List<String>,
    val crystal: ItemStack,
    val properties: Map<ArmorSlot, TierProperties>
) : TierApi {
    override val additive: Boolean
        get() = stacking.additive

    override val stackLimit: Int
        get() = stacking.stackLimit

    /** If any slot uses the deprecated stat options. */
    val usesLegacyStats: Boolean
        get() = properties.values.any { it.hasLegacyStats }

    override fun equals(other: Any?): Boolean = other is Tier && other.id == id

    override fun hashCode(): Int = id.hashCode()
}
