package wiki.ecohub.ecoarmor.api.tier

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** The tiers on set pieces, and upgrade crystals. */
interface UpgradesManager {
    /** The tier of a set piece, the default tier for a piece with none; null for any other item. */
    fun getTier(item: ItemStack): Tier?

    /** Every tier on a piece, oldest first; additive tiers stacked more than once repeat. */
    fun getAppliedTiers(item: ItemStack): List<Tier>

    /** Puts [item] on [tier] without firing an event, as the set_armor_tier effect does. */
    fun setTier(item: ItemStack, tier: Tier)

    /** A new upgrade crystal for [tier]. */
    fun createCrystal(tier: Tier): ItemStack

    /** The tier an upgrade crystal applies; null for any other item. */
    fun getCrystalTier(item: ItemStack): Tier?

    /**
     * Applies [crystal] to [piece] as dropping it on the piece does, firing ArmorTierEvent.
     * The crystal item is not consumed.
     *
     * @return False when the crystal cannot upgrade the piece, or the event was cancelled.
     */
    fun applyCrystal(player: Player, crystal: ItemStack, piece: ItemStack): Boolean
}
