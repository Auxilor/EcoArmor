package wiki.ecohub.ecoarmor.sets.integration

import wiki.ecohub.ecoarmor.core.persistence.ArmorItemKeys
import wiki.ecohub.ecoarmor.core.recipes.RecipeRegistrar
import wiki.ecohub.ecoarmor.core.recipes.RecipeSettings
import wiki.ecohub.ecoarmor.sets.service.PieceStore
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.ui.display.Display
import java.util.Locale

/** Builds a set's advancement shard, its recipe and its custom item. */
class ShardFactory(
    private val plugin: EcoPlugin,
    private val keys: ArmorItemKeys,
    private val pieces: PieceStore,
    private val recipes: RecipeRegistrar
) {
    fun build(id: String, config: Config): ItemStack {
        val shardLore = config.getStrings("shard.lore").map { Display.PREFIX + it }
        val shard = ItemStackBuilder(
            Items.lookup(config.getString("shard.item"))
        )
            .setDisplayName(config.getFormattedString("shard.name"))
            .addLoreLines(shardLore)
            .writeMetaKey(keys.shard, PersistentDataType.STRING, id)
            .build()

        val recipeStrings = config.getStrings("shard.recipe")
        if (config.getBool("shard.craftable") && recipeStrings.isNotEmpty()) {
            recipes.register(
                "${id}_shard",
                shard,
                RecipeSettings(
                    recipeStrings,
                    config.getStringOrNull("shard.crafting-permission"),
                    config.getBool("shard.shapeless")
                )
            )
        }

        @LookupKey("ecoarmor:shard_<set>")
        CustomItem(
            plugin.namespacedKeyFactory.create("shard_" + id.lowercase(Locale.getDefault())),
            { test: ItemStack? -> test != null && pieces.shardSetOf(test)?.id == id },
            shard
        ).register()

        return shard
    }
}
