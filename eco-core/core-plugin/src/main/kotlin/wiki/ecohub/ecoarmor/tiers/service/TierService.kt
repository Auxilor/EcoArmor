package wiki.ecohub.ecoarmor.tiers.service

import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import wiki.ecohub.ecoarmor.api.tier.TiersManager
import wiki.ecohub.ecoarmor.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecoarmor.core.slots.ArmorSlots
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta

/** Tier lookups, and reading and changing the tier of a piece. */
class TierService(
    private val tiers: ConfigDrivenRegistry<Tier>,
    private val store: TierStore,
    /** If the item is a piece of a loaded set. */
    private val isSetPiece: (ItemMeta) -> Boolean
) : TiersManager {
    override fun getTiers(): Collection<Tier> = tiers.all()

    override fun getTier(id: String): Tier? = tiers.find(id)

    override val defaultTier: Tier
        get() = requireNotNull(tiers.find(DEFAULT_TIER)) { "The default tier is missing" }

    /** The tier with [id], or the default tier when there is none. */
    fun findOrDefault(id: String?): Tier = tiers.find(id) ?: defaultTier

    fun crystalTier(item: ItemStack): Tier? = tiers.find(store.crystalTierId(item))

    /** The tier of a set piece, or the default tier for a piece with none. Null for other items. */
    fun tierOf(item: ItemStack): Tier? {
        val meta = item.itemMeta ?: return null
        return tierOf(meta) ?: defaultTier.takeIf { isSetPiece(meta) }
    }

    /** The stored tier of a set piece, without the default. */
    fun tierOf(meta: ItemMeta): Tier? = if (isSetPiece(meta)) tiers.find(store.tierId(meta)) else null

    /** Every tier on a piece, oldest first; additive tiers stacked more than once repeat. */
    fun appliedTiers(meta: ItemMeta): List<Tier> = store.appliedTierIds(meta).mapNotNull { tiers.find(it) }

    /** If applying [tier] would not go past its stack limit. */
    fun canApplyAdditive(item: ItemStack, tier: Tier): Boolean {
        val meta = item.itemMeta ?: return false
        return tier.stacking.canStack(store.appliedTierIds(meta).count { it == tier.id })
    }

    /** Writes only the tier id, as item lookups do, without changing stats. */
    fun writeTierId(meta: ItemMeta, tier: Tier) {
        store.writeTierId(meta, tier.id)
    }

    /** Puts [item] on [tier] and rewrites its stats; ignored for items that are not set pieces. */
    fun setTier(item: ItemStack, tier: Tier) {
        val meta = item.itemMeta ?: return
        val slot = ArmorSlots.fromItem(item)
        val properties = slot?.let { tier.properties[it] }

        val blocked = !store.hasSetKey(meta) || tier.additive && !canApplyAdditive(item, tier)

        if (slot == null || properties == null || blocked) {
            return
        }

        if (tier.additive) {
            val ids = store.appliedTierIds(meta) + tier.id
            store.writeAppliedTierIds(meta, ids)
            val stacked = ids.mapNotNull { tiers.find(it) }.mapNotNull { it.properties[slot] }
            write(meta, tier, slot, TierProperties.combine(stacked))
        } else {
            store.clearAppliedTierIds(meta)
            write(meta, tier, slot, properties)
        }
        item.itemMeta = meta
    }

    private fun write(meta: ItemMeta, tier: Tier, slot: ArmorSlot, properties: TierProperties) {
        store.writeTierId(meta, tier.id)
        TierModifierWriter.removeAll(meta)
        TierModifierWriter.add(meta, slot, properties)
    }

    private companion object {
        const val DEFAULT_TIER = "default"
    }
}
