package wiki.ecohub.ecoarmor.display

import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import wiki.ecohub.ecoarmor.core.config.ArmorSettings
import wiki.ecohub.ecoarmor.core.slots.ArmorSlots
import wiki.ecohub.ecoarmor.sets.service.ArmorHolderService
import wiki.ecohub.ecoarmor.sets.service.ArmorSet
import wiki.ecohub.ecoarmor.sets.service.PieceStore
import wiki.ecohub.ecoarmor.tiers.service.TierService
import net.kyori.adventure.text.Component
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.inventory.meta.LeatherArmorMeta
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.fast
import wiki.ecohub.math.NumberUtils
import wiki.ecohub.rules.holder.SimpleProvidedHolder
import wiki.ecohub.ui.display.Display
import wiki.ecohub.ui.display.DisplayContext
import wiki.ecohub.ui.display.DisplayModule
import wiki.ecohub.ui.display.DisplayPriority
import wiki.ecohub.ui.text.StringUtils

/** Shows set pieces, upgrade crystals and advancement shards as configured. */
class ArmorDisplay(
    plugin: EcoPlugin,
    private val pieces: PieceStore,
    private val tiers: TierService,
    private val holders: ArmorHolderService,
    private val settings: ArmorSettings
) : DisplayModule(plugin, DisplayPriority.LOWEST) {
    override fun display(context: DisplayContext) {
        val itemStack = context.getItemStack()
        val meta = itemStack.itemMeta ?: return
        val set = pieces.setOf(meta)

        if (set == null) {
            displayUpgradeItem(context, itemStack, meta)
        } else {
            displayPiece(context, itemStack, meta, set)
        }
    }

    private fun displayPiece(context: DisplayContext, itemStack: ItemStack, meta: ItemMeta, set: ArmorSet) {
        val slot = ArmorSlots.fromItem(itemStack) ?: return
        val advanced = pieces.isAdvanced(meta)
        val slotMeta = set.pieces.item(slot, advanced).itemMeta ?: return
        val tierPlaceholder = tierPlaceholder(set, slot, meta)

        context.getLore().prepend(
            set.pieces.lore(slot, advanced)
                .map { it.replace(oldValue = "%tier%", newValue = tierPlaceholder) }
                .map { StringUtils.formatToRichComponent(it, context.getPlaceholderContext()) }
        )

        slotMeta.itemFlags.forEach { meta.addItemFlags(it) }

        val player = context.getPlayer()

        if (player != null) {
            val lines = mutableListOf<Component>()

            lines.addAll(SimpleProvidedHolder(set.holders.fullSet(advanced)).getNotMetLineComponents(player))

            lines.addAll(holders.slotHolder(set, itemStack)?.getNotMetLineComponents(player).orEmpty())

            if (lines.isNotEmpty()) {
                context.getLore().append(listOf(Component.empty()) + lines)
            }
        }

        if (settings.updateItemNames) {
            @Suppress("DEPRECATION")
            meta.setDisplayName(slotMeta.displayName)
        }

        if (meta is LeatherArmorMeta && slotMeta is LeatherArmorMeta && settings.updateLeatherColors) {
            meta.setColor(slotMeta.color)
        }

        itemStack.itemMeta = meta
    }

    private fun displayUpgradeItem(context: DisplayContext, itemStack: ItemStack, meta: ItemMeta) {
        val crystalTier = tiers.crystalTier(itemStack)
        if (crystalTier != null) {
            context.getLore().append(crystalTier.crystal.storedLore())
        }

        val shardSet = pieces.shardSetOf(meta)
        if (shardSet != null) {
            context.getLore().append(shardSet.pieces.shard.storedLore())
            itemStack.itemMeta = shardSet.pieces.shard.itemMeta
        }
    }

    private fun tierPlaceholder(set: ArmorSet, slot: ArmorSlot, meta: ItemMeta): String {
        val appliedTiers = tiers.appliedTiers(meta)

        if (appliedTiers.size <= 1) {
            return (tiers.tierOf(meta) ?: tiers.findOrDefault(set.pieces.defaultTierId(slot))).displayName
        }

        return settings.tierStackFormat.format(
            appliedTiers,
            settings.tierListSeparator,
            { it.displayName },
            { NumberUtils.toNumeral(it) }
        )
    }

    private fun ItemStack.storedLore(): List<Component> =
        this.fast().getLoreComponents().map { Display.stripDisplayMarker(it) }
}
