package wiki.ecohub.ecoarmor.tiers.service

import org.bukkit.NamespacedKey
import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier
import org.bukkit.inventory.EquipmentSlotGroup

/**
 * An attribute modifier a tier applies to an armor piece, read from the tier's
 * components section.
 *
 * @property attribute The attribute the modifier applies to.
 * @property key       The modifier's key, always under the ecoarmor namespace.
 * @property amount    The modifier amount.
 * @property operation The modifier operation.
 * @property slot      The slot group the modifier applies in.
 */
data class TierModifier(
    val attribute: Attribute,
    val key: NamespacedKey,
    val amount: Double,
    val operation: AttributeModifier.Operation,
    val slot: EquipmentSlotGroup
)

/**
 * The Bukkit modifier a tier modifier describes.
 *
 * @receiver The tier modifier.
 * @return The Bukkit modifier.
 */
fun TierModifier.toBukkit() =
    AttributeModifier(this.key, this.amount, this.operation, this.slot)

/**
 * The stats a tier gives an armor piece in one slot.
 *
 * Every option other than [modifiers] is deprecated: they cover a fixed subset
 * of attributes with whole-number values, where a components section can
 * configure any attribute, with decimals, in any slot group.
 */
@Suppress("DEPRECATION")
data class TierProperties(
    /** The attribute modifiers configured through the components section. */
    val modifiers: List<TierModifier> = emptyList(),

    /** flat armor points (e.g. 3) */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val armor: Int? = null,
    /** flat toughness (e.g. 2) */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val toughness: Int? = null,
    /** 0-100 for % */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val knockbackResistance: Int? = null,
    /** e.g. 10 = +10% speed */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val speedPercentage: Int? = null,
    /** e.g. 15 = +15% attack speed */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val attackSpeedPercentage: Int? = null,
    /** e.g. 20 = +20% damage */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val attackDamagePercentage: Int? = null,
    /** e.g. 30 = +30% knockback */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val attackKnockbackPercentage: Int? = null,
    /** flat extra hearts × 2 (e.g. 4 = +2 hearts) */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val maxHealth: Int? = null,
    /** flat extra damage (e.g. 2 = +1 heart per hit) */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val attackDamageFlat: Int? = null,
    /** flat attack speed bonus */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val attackSpeedFlat: Int? = null,
    /** % jump height boost (e.g. 20 = +20%) */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val jumpStrength: Int? = null,
    /** e.g. -30 = 30% less gravity (floatier), +50 = heavier */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val gravityPercentage: Int? = null,
    /** e.g. -50 = 50% less burn time, +100 = double burn */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val burningTimePercentage: Int? = null,
    /** 0-100 for % */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val explosionKnockbackResistance: Int? = null,
    /** extra ticks of breath (e.g. 300 = +15 seconds) */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val oxygenBonus: Int? = null,
    /** 0-100 for % less slow in soul sand/honey/etc. */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val movementEfficiency: Int? = null,
    /** flat extra blocks safe to fall (e.g. 5 = safe from 8 blocks total) */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val safeFallDistance: Int? = null,
    /** e.g. 20 = +20% reach for attacking/interacting entities */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val entityInteractionRangePercentage: Int? = null,
    /** e.g. 15 = +15% block reach */
    @Deprecated("Use a components section with attribute_modifiers instead")
    val blockInteractionRangePercentage: Int? = null
) {
    /** If any of the deprecated stat options are set. */
    val hasLegacyStats: Boolean
        get() = listOf(
            armor, toughness, knockbackResistance, speedPercentage, attackSpeedPercentage,
            attackDamagePercentage, attackKnockbackPercentage, maxHealth, attackDamageFlat,
            attackSpeedFlat, jumpStrength, gravityPercentage, burningTimePercentage,
            explosionKnockbackResistance, oxygenBonus, movementEfficiency, safeFallDistance,
            entityInteractionRangePercentage, blockInteractionRangePercentage
        ).any { it != null }

    companion object {
        /**
         * Sum a list of tier stat blocks into a single combined stat block, treating
         * unset fields as 0. Used so stacked additive tiers show one recalculated
         * attribute modifier per attribute instead of one per application.
         *
         * Modifiers are keyed by modifier, so two tiers configuring the same one don't
         * both try to add it - Bukkit rejects the duplicate key.
         *
         * @param propsList The stat blocks to combine.
         * @return The combined stat block.
         */
        fun combine(propsList: List<TierProperties>): TierProperties {
            fun sum(selector: (TierProperties) -> Int?) = propsList.sumOf { selector(it) ?: 0 }

            return TierProperties(
                modifiers = propsList.flatMap { it.modifiers }.associateBy { it.key }.values.toList(),
                armor = sum { it.armor },
                toughness = sum { it.toughness },
                knockbackResistance = sum { it.knockbackResistance },
                speedPercentage = sum { it.speedPercentage },
                attackSpeedPercentage = sum { it.attackSpeedPercentage },
                attackDamagePercentage = sum { it.attackDamagePercentage },
                attackKnockbackPercentage = sum { it.attackKnockbackPercentage },
                maxHealth = sum { it.maxHealth },
                attackDamageFlat = sum { it.attackDamageFlat },
                attackSpeedFlat = sum { it.attackSpeedFlat },
                jumpStrength = sum { it.jumpStrength },
                gravityPercentage = sum { it.gravityPercentage },
                burningTimePercentage = sum { it.burningTimePercentage },
                explosionKnockbackResistance = sum { it.explosionKnockbackResistance },
                oxygenBonus = sum { it.oxygenBonus },
                movementEfficiency = sum { it.movementEfficiency },
                safeFallDistance = sum { it.safeFallDistance },
                entityInteractionRangePercentage = sum { it.entityInteractionRangePercentage },
                blockInteractionRangePercentage = sum { it.blockInteractionRangePercentage }
            )
        }
    }
}
