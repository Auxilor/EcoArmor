package com.willfp.ecoarmor.tiers.service

import com.willfp.ecoarmor.api.set.ArmorSlot
import org.bukkit.NamespacedKey
import org.bukkit.attribute.AttributeModifier
import org.bukkit.inventory.meta.ItemMeta
import wiki.ecohub.game.entity.attributeOf
import java.util.Locale

/** Writes a tier's stats onto a piece as attribute modifiers. */
@Suppress("DEPRECATION")
class TierModifierWriter {
    /**
     * Remove every attribute modifier this plugin added for a tier, so stats
     * can be recalculated from scratch.
     *
     * Only modifiers under this plugin's namespace are removed: modifiers the
     * item was given by its components section, by the base item, or by another
     * plugin are left alone.
     *
     * @param meta The meta to mutate.
     */
    fun removeAll(meta: ItemMeta) {
        val modifiers = meta.attributeModifiers ?: return

        for ((attribute, modifier) in modifiers.entries()) {
            if (modifier.key.namespace == NAMESPACE) {
                meta.removeAttributeModifier(attribute, modifier)
            }
        }
    }

    /**
     * Attach a tier's attribute modifiers to an item's meta.
     *
     * Modifier keys are per-attribute-per-slot only (not per-tier), so callers
     * must pass the already-combined stat block for every tier applied to the
     * item, and clear any previous modifiers first via
     * [removeAll].
     *
     * @param meta The meta to mutate.
     * @param slot The armor slot the item occupies.
     * @param props The combined stat block for that slot.
     */
    fun add(
        meta: ItemMeta,
        slot: ArmorSlot,
        props: TierProperties
    ) {
        val slotSuffix = slot.name.lowercase(Locale.getDefault())

        for (stat in LEGACY_STATS) {
            val value = stat.value(props)
            if (value != null && value != 0) {
                addLegacy(meta, stat, "${stat.attribute}.$slotSuffix${stat.keySuffix}", value / stat.divisor, slot)
            }
        }

        for (modifier in props.modifiers) {
            meta.addAttributeModifier(modifier.attribute, modifier.toBukkit())
        }
    }

    private fun addLegacy(meta: ItemMeta, stat: LegacyStat, keyName: String, amount: Double, slot: ArmorSlot) {
        val attribute = attributeOf("minecraft:${stat.attribute}") ?: return
        meta.addAttributeModifier(
            attribute,
            AttributeModifier(NamespacedKey(NAMESPACE, keyName), amount, stat.operation, slot.slotGroup)
        )
    }

    private class LegacyStat(
        val attribute: String,
        val operation: AttributeModifier.Operation,
        val keySuffix: String = "",
        val divisor: Double = 1.0,
        val value: (TierProperties) -> Int?
    )

    private companion object {
        /** The namespace every attribute modifier this plugin writes lives under. */
        const val NAMESPACE = "ecoarmor"

        const val PERCENT = 100.0

        val ADD = AttributeModifier.Operation.ADD_NUMBER

        val SCALAR = AttributeModifier.Operation.ADD_SCALAR

        val LEGACY_STATS = listOf(
            LegacyStat("armor", ADD) { it.armor },
            LegacyStat("armor_toughness", ADD) { it.toughness },
            LegacyStat("max_health", ADD) { it.maxHealth },
            LegacyStat("attack_damage", ADD, ".flat") { it.attackDamageFlat },
            LegacyStat("attack_speed", ADD, ".flat") { it.attackSpeedFlat },
            LegacyStat("safe_fall_distance", ADD) { it.safeFallDistance },
            LegacyStat("oxygen_bonus", ADD) { it.oxygenBonus },
            LegacyStat("movement_speed", SCALAR, ".pct", PERCENT) { it.speedPercentage },
            LegacyStat("attack_speed", SCALAR, ".pct", PERCENT) { it.attackSpeedPercentage },
            LegacyStat("attack_damage", SCALAR, ".pct", PERCENT) { it.attackDamagePercentage },
            LegacyStat("attack_knockback", SCALAR, divisor = PERCENT) { it.attackKnockbackPercentage },
            LegacyStat("jump_strength", SCALAR, divisor = PERCENT) { it.jumpStrength },
            LegacyStat("gravity", SCALAR, divisor = PERCENT) { it.gravityPercentage },
            LegacyStat("burning_time", SCALAR, divisor = PERCENT) { it.burningTimePercentage },
            LegacyStat("movement_efficiency", SCALAR, divisor = PERCENT) { it.movementEfficiency },
            LegacyStat("entity_interaction_range", SCALAR, divisor = PERCENT) { it.entityInteractionRangePercentage },
            LegacyStat("block_interaction_range", SCALAR, divisor = PERCENT) { it.blockInteractionRangePercentage },
            LegacyStat("knockback_resistance", ADD, divisor = PERCENT) { it.knockbackResistance },
            LegacyStat("explosion_knockback_resistance", ADD, divisor = PERCENT) { it.explosionKnockbackResistance }
        )
    }
}
