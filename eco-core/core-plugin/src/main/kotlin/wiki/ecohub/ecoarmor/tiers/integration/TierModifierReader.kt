package wiki.ecohub.ecoarmor.tiers.integration

import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import wiki.ecohub.ecoarmor.core.slots.slotGroup
import wiki.ecohub.ecoarmor.tiers.service.TierModifier
import java.util.Locale
import org.bukkit.NamespacedKey
import org.bukkit.attribute.AttributeModifier
import org.bukkit.inventory.EquipmentSlotGroup
import wiki.ecohub.config.Config
import wiki.ecohub.config.ConfigWarning
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.config.toPlainValues
import wiki.ecohub.game.entity.attributeOf

private const val ATTRIBUTE_MODIFIERS = "minecraft:attribute_modifiers"

/**
 * Reads the attribute modifiers a tier's components section configures.
 *
 * Tier modifiers are cleared and rewritten whenever the tier changes,
 * and clearing them means removing everything under this plugin's
 * namespace, so a tier can't put a modifier under anyone else's.
 */
class TierModifierReader {
    /**
     * Read the attribute modifiers a slot's components section configures.
     *
     * Only minecraft:attribute_modifiers is supported here: unlike the item's
     * own components, which are written once when the set is built, a tier's
     * modifiers are rewritten every time the tier changes, and only attribute
     * modifiers can be cleanly removed again.
     *
     * @param config  The tier's config.
     * @param id      The tier's id.
     * @param slot    The armor slot.
     * @param path    The config path of the components section.
     * @param context The context to log config problems to.
     * @return The modifiers.
     */
    fun read(
        config: Config,
        id: String,
        slot: ArmorSlot,
        path: String,
        context: ViolationContext
    ): List<TierModifier> {
        val components = if (config.has(path)) {
            config.getSubsection(path).toPlainValues()
                .mapKeys { (key, _) -> if (":" in key) key else "minecraft:$key" }
        } else {
            emptyMap()
        }

        for (key in components.keys) {
            if (key != ATTRIBUTE_MODIFIERS) {
                context.log(
                    ConfigWarning(
                        param = path,
                        message = "$key can't be set on a tier, only $ATTRIBUTE_MODIFIERS. " +
                            "Set it on the armor piece instead."
                    )
                )
            }
        }

        val configured = components[ATTRIBUTE_MODIFIERS] as? List<*> ?: return emptyList()

        return configured.mapNotNull { entry ->
            if (entry is Map<*, *>) {
                readModifier(id, slot, entry, path, context)
            } else {
                warn(context, path, "a modifier is not a section")
            }
        }
    }

    private fun readModifier(
        id: String,
        slot: ArmorSlot,
        modifier: Map<*, *>,
        path: String,
        context: ViolationContext
    ): TierModifier? {
        val type = modifier["type"]?.toString()
        val attributeKey = type?.let { namespacedKey(it) }
        val resolved = attributeKey?.let { key -> attributeOf(key.toString())?.to(key) }
        val amount = (modifier["amount"] as? Number)?.toDouble()
        val operation = operation(modifier["operation"]?.toString())

        if (resolved == null || amount == null || operation == null) {
            return warn(
                context,
                path,
                problem(modifier, type = type, noAttribute = resolved == null, noAmount = amount == null)
            )
        }

        val (attribute, resolvedKey) = resolved

        val slotGroup = modifier["slot"]?.run { EquipmentSlotGroup.getByName(toString()) }
            ?: slot.slotGroup

        val key = NamespacedKey(
            "ecoarmor",
            modifier["id"]?.run { toString().substringAfter(':') }
                ?: "$id.${resolvedKey.key}.${slot.name.lowercase(Locale.getDefault())}"
        )

        return TierModifier(attribute, key, amount, operation, slotGroup)
    }

    private fun problem(modifier: Map<*, *>, type: String?, noAttribute: Boolean, noAmount: Boolean) = when {
        type == null -> "a modifier is missing its type"
        noAttribute -> "$type is not an attribute"
        noAmount -> "the $type modifier is missing its amount"
        else -> "${modifier["operation"]} is not an operation"
    }

    private fun namespacedKey(key: String) =
        if (":" in key) NamespacedKey.fromString(key) else NamespacedKey.minecraft(key)

    private fun operation(name: String?) = when (name?.lowercase(Locale.getDefault())) {
        null, "add_value" -> AttributeModifier.Operation.ADD_NUMBER
        "add_multiplied_base" -> AttributeModifier.Operation.ADD_SCALAR
        "add_multiplied_total" -> AttributeModifier.Operation.MULTIPLY_SCALAR_1
        else -> null
    }

    private fun warn(context: ViolationContext, path: String, message: String): TierModifier? {
        context.log(ConfigWarning(path, message))
        return null
    }
}
