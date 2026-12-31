package wiki.ecohub.ecoarmor.tiers.service

import wiki.ecohub.ecoarmor.api.tier.UpgradesManager
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.ecoarmor.api.tier.Tier as TierApi

/** The tiers on set pieces, and upgrade crystals, for the API. */
class UpgradeService(
    private val tiers: TierService,
    private val crystals: CrystalService
) : UpgradesManager {
    override fun getTier(item: ItemStack): Tier? = tiers.tierOf(item)

    override fun getAppliedTiers(item: ItemStack): List<Tier> =
        item.itemMeta?.let { tiers.appliedTiers(it) }.orEmpty()

    override fun setTier(item: ItemStack, tier: TierApi) {
        tiers.setTier(item, loaded(tier))
    }

    override fun createCrystal(tier: TierApi): ItemStack = loaded(tier).crystal.clone()

    override fun getCrystalTier(item: ItemStack): Tier? = tiers.crystalTier(item)

    override fun applyCrystal(player: Player, crystal: ItemStack, piece: ItemStack): Boolean =
        crystals.canApply(crystal = crystal, piece = piece) && crystals.apply(player, crystal = crystal, piece = piece)

    private fun loaded(tier: TierApi): Tier =
        requireNotNull(tiers.getTier(tier.id)) { "Tier ${tier.id} is not loaded" }
}
