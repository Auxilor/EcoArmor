package wiki.ecohub.ecoarmor.tiers.service

import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import wiki.ecohub.ecoarmor.api.tier.TierAttribute
import wiki.ecohub.ecoarmor.api.tier.Tier as TierApi
import wiki.ecohub.ecoarmor.tiers.model.TierStacking
import org.bukkit.inventory.ItemStack

/** One loaded tier config. */
class Tier(
    override val id: String,
    override val displayName: String,
    val stacking: TierStacking,
    override val requiredTierIds: List<String>,
    val crystal: ItemStack,
    val properties: Map<ArmorSlot, TierProperties>
) : TierApi {
    override val additive: Boolean
        get() = stacking.additive

    override val stackLimit: Int
        get() = stacking.stackLimit

    override fun getAttributes(slot: ArmorSlot): List<TierAttribute> =
        properties[slot]?.let { TierModifierWriter.attributes(slot, it) }.orEmpty()

    /** If any slot uses the deprecated stat options. */
    val usesLegacyStats: Boolean
        get() = properties.values.any { it.hasLegacyStats }

    override fun equals(other: Any?): Boolean = other is Tier && other.id == id

    override fun hashCode(): Int = id.hashCode()
}
