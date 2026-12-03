package com.willfp.ecoarmor.tiers.service

import com.willfp.ecoarmor.api.event.ArmorTierEvent
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta

/** Upgrading pieces with upgrade crystals. */
class CrystalService(
    private val tiers: TierService,
    /** If the item is a piece of a loaded set. */
    private val isSetPiece: (ItemMeta) -> Boolean
) {
    /** If [crystal] is an upgrade crystal and [piece] is a set piece. */
    fun canApply(crystal: ItemStack, piece: ItemStack): Boolean =
        tiers.crystalTier(crystal) != null && piece.itemMeta?.let(isSetPiece) == true

    /**
     * @return False when the piece is not on a tier the crystal requires, the tier is stacked to
     * its limit, or the tier event was cancelled.
     */
    fun apply(player: Player, crystal: ItemStack, piece: ItemStack): Boolean {
        val crystalTier = tiers.crystalTier(crystal) ?: return false
        val previousTier = tiers.tierOf(piece)

        val applied = canUpgrade(piece, crystalTier, previousTier) &&
            fireTierEvent(player, piece, crystalTier, previousTier)

        if (applied) {
            tiers.setTier(piece, crystalTier)
        }
        return applied
    }

    private fun canUpgrade(piece: ItemStack, tier: Tier, previousTier: Tier?): Boolean {
        val requiredTiers = tier.requiredTierIds.mapNotNull { tiers.getTier(it) }
        val allowed = requiredTiers.isEmpty() || requiredTiers.contains(previousTier)

        return allowed && (!tier.additive || tiers.canApplyAdditive(piece, tier))
    }

    private fun fireTierEvent(player: Player, piece: ItemStack, tier: Tier, previousTier: Tier?): Boolean {
        val tierEvent = ArmorTierEvent(player, piece, tier, previousTier)
        Bukkit.getPluginManager().callEvent(tierEvent)
        return !tierEvent.isCancelled
    }
}
