package wiki.ecohub.ecoarmor.core.config

import wiki.ecohub.ecoarmor.sets.model.AdvancedLoreRule
import wiki.ecohub.ecoarmor.tiers.model.TierStackFormat
import wiki.ecohub.core.plugin.EcoPlugin

/** The config.yml options, read on every call so a reload takes effect at once. */
class ArmorSettings(private val plugin: EcoPlugin) {
    val updateItemNames: Boolean
        get() = plugin.configYml.getBool("update-item-names")

    val updateLeatherColors: Boolean
        get() = plugin.configYml.getBool("update-leather-colors")

    val advancedLore: AdvancedLoreRule
        get() = AdvancedLoreRule(
            replace = plugin.configYml.getString("per-piece-advanced-lore.mode").equals("replace", ignoreCase = true),
            pieceFirst = plugin.configYml.getString("per-piece-advanced-lore.order")
                .equals("piece-first", ignoreCase = true),
            advancedOnly = plugin.configYml.getBool("advanced-lore-only")
        )

    val tierListSeparator: String
        get() = plugin.configYml.getString("armor-display.tier-list-separator")

    val tierStackFormat: TierStackFormat
        get() = TierStackFormat.from(plugin.configYml.getString("armor-display.tier-stack-format"))
}
