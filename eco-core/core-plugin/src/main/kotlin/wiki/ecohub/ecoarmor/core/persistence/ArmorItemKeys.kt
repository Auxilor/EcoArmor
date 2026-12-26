package wiki.ecohub.ecoarmor.core.persistence

import org.bukkit.NamespacedKey
import wiki.ecohub.core.plugin.EcoPlugin

/** Every persistent data key the plugin writes on items, created in one place. */
class ArmorItemKeys(plugin: EcoPlugin) {
    /** The id of the set a piece belongs to. */
    val set: NamespacedKey = plugin.namespacedKeyFactory.create("set")

    /** 1 on an advanced piece, 0 otherwise. */
    val advanced: NamespacedKey = plugin.namespacedKeyFactory.create("advanced")

    /** The id of the tier a piece is on. */
    val tier: NamespacedKey = plugin.namespacedKeyFactory.create("tier")

    /** Every additive tier applied to a piece, comma separated, oldest first. */
    val appliedTiers: NamespacedKey = plugin.namespacedKeyFactory.create("tiers")

    val effectiveDurability: NamespacedKey = plugin.namespacedKeyFactory.create("effective-durability")

    /** The id of the tier an upgrade crystal applies. */
    val crystal: NamespacedKey = plugin.namespacedKeyFactory.create("upgrade_crystal")

    /** The id of the set an advancement shard advances. */
    val shard: NamespacedKey = plugin.namespacedKeyFactory.create("advancement-shard")
}
