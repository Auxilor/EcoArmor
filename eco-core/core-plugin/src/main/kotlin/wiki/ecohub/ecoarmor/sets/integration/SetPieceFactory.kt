package wiki.ecohub.ecoarmor.sets.integration

import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import wiki.ecohub.ecoarmor.core.config.ArmorSettings
import wiki.ecohub.ecoarmor.core.persistence.ArmorItemKeys
import wiki.ecohub.ecoarmor.core.slots.ArmorSlots
import wiki.ecohub.ecoarmor.sets.service.PieceStore
import wiki.ecohub.ecoarmor.tiers.service.TierService
import wiki.ecohub.game.lookup.LookupKey
import java.util.Locale
import org.bukkit.Bukkit
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.config.Config
import wiki.ecohub.config.toPlainValues
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.item.withComponents
import wiki.ecohub.ui.display.Display

/** Builds a set's piece items and registers them as custom items. */
class SetPieceFactory(
    private val plugin: EcoPlugin,
    private val keys: ArmorItemKeys,
    private val pieces: PieceStore,
    private val tiers: TierService,
    private val settings: ArmorSettings
) {
    fun build(id: String, setConfig: Config, slot: ArmorSlot, advanced: Boolean): ItemStack {
        val slotConfig = setConfig.getSubsection(slot.name.lowercase(Locale.ENGLISH))
        val name = slotConfig.getFormattedString(if (advanced) "advancedName" else "name")

        var itemStack = ItemStackBuilder(Items.lookup(slotConfig.getString("item")).getItem()).apply {
            setDisplayName(name)
            addLoreLines(pieceLore(setConfig, slotConfig, advanced, formatted = true).map { Display.PREFIX + it })
            setDisplayName {
                if (advanced) slotConfig.getFormattedString("advancedName") else slotConfig.getFormattedString("name")
            }
        }
            .writeMetaKey(keys.set, PersistentDataType.STRING, id)
            .writeMetaKey(
                keys.effectiveDurability,
                PersistentDataType.INTEGER,
                slotConfig.getInt("effectiveDurability")
            )
            .build()

        pieces.setAdvanced(itemStack, advanced)

        val defaultTier = tiers.getTier(slotConfig.getString("defaultTier"))
        if (defaultTier == null) {
            Bukkit.getLogger().warning(
                "Default tier specified in " + id + " " + slot.name.lowercase(Locale.getDefault()) +
                    " is invalid! Defaulting to 'default'"
            )
            tiers.setTier(itemStack, tiers.defaultTier)
        } else {
            tiers.setTier(itemStack, defaultTier)
        }

        itemStack = itemStack.withComponents(id, slotConfig, advanced)

        val built = itemStack
        @LookupKey("ecoarmor:set_<set>_<slot>")
        @LookupKey("ecoarmor:set_<set>_<slot>_advanced")
        CustomItem(
            plugin.namespacedKeyFactory.create(customItemKey(id, slot, advanced)),
            { test -> matches(test, built, id, advanced) },
            built
        ).register()

        return built
    }

    /**
     * The lore a piece shows when nothing replaces it: unformatted so placeholders in it are
     * filled in on display, and empty when the piece's components set its lore.
     */
    fun displayLore(setConfig: Config, slot: ArmorSlot, advanced: Boolean): List<String> {
        val slotConfig = setConfig.getSubsection(slot.name.lowercase(Locale.ENGLISH))
        val componentKeys = slotConfig.getSubsection("components").getKeys(false) +
            if (advanced) slotConfig.getSubsection("advancedComponents").getKeys(false) else emptyList()

        return if (componentKeys.any { it == "lore" || it == "minecraft:lore" }) {
            emptyList()
        } else {
            pieceLore(setConfig, slotConfig, advanced, formatted = false)
        }
    }

    private fun matches(test: ItemStack, built: ItemStack, id: String, advanced: Boolean): Boolean =
        ArmorSlots.fromItem(test) === ArmorSlots.fromItem(built) &&
            pieces.isAdvanced(test) == advanced &&
            pieces.setOf(test)?.id == id

    private fun customItemKey(id: String, slot: ArmorSlot, advanced: Boolean): String {
        val key = "set_" + id.lowercase(Locale.getDefault()) + "_" + slot.name.lowercase(Locale.getDefault())
        return if (advanced) key + "_advanced" else key
    }

    private fun pieceLore(setConfig: Config, slotConfig: Config, advanced: Boolean, formatted: Boolean): List<String> {
        val regularLore = slotConfig.loreStrings("lore", formatted)

        if (!advanced) {
            return regularLore
        }

        return settings.advancedLore.compose(
            regularLore = regularLore,
            setLore = setConfig.loreStrings("advancedLore", formatted),
            pieceLore = slotConfig.loreStrings("advancedLore", formatted)
        )
    }

    private fun Config.loreStrings(path: String, formatted: Boolean): List<String> =
        if (formatted) getFormattedStrings(path) else getStrings(path)

    /**
     * Apply the components a slot configures to the piece it built.
     *
     * Keys without a namespace are minecraft components, which saves quoting
     * them in config. Advanced pieces apply advancedComponents on top of
     * components, so a set can share most of its components and override the
     * few that differ.
     *
     * @receiver The armor piece.
     * @param id         The set's id.
     * @param slotConfig The slot's config.
     * @param advanced   If the piece is the advanced variant.
     * @return The piece with its components applied.
     */
    fun ItemStack.withComponents(
        id: String,
        slotConfig: Config,
        advanced: Boolean
    ): ItemStack {
        val components = slotConfig.getSubsection("components").toPlainValues().toMutableMap()

        if (advanced) {
            components.putAll(slotConfig.getSubsection("advancedComponents").toPlainValues())
        }

        if (components.isEmpty()) {
            return this
        }

        val result = this.withComponents(
            components.mapKeys { (key, _) -> if (":" in key) key else "minecraft:$key" }
        )

        for (error in result.errors) {
            plugin.logger.warning("Invalid component on armor set $id: $error")
        }

        return result.item
    }
}
