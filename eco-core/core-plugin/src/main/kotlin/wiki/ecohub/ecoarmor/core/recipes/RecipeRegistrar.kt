package wiki.ecohub.ecoarmor.core.recipes

import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.recipe.crafting.Recipes
import java.util.concurrent.ConcurrentHashMap

/**
 * Owns one folder's crafting recipes, so the recipes of a config that was removed or
 * made uncraftable stop working on the next reload.
 */
class RecipeRegistrar(private val plugin: EcoPlugin) {
    private val keys = ConcurrentHashMap.newKeySet<String>()

    fun register(key: String, output: ItemStack, recipe: RecipeSettings) {
        keys += key
        Recipes.createAndRegisterRecipe(plugin, key, output, recipe.strings, recipe.permission, recipe.shapeless)
    }

    fun unregisterAll() {
        for (key in keys) {
            Recipes.unregister(plugin.createNamespacedKey(key))
        }
        keys.clear()
    }
}

/** A recipe as configured: the matrix, an optional crafting permission, and its shape. */
class RecipeSettings(
    val strings: List<String>,
    val permission: String?,
    val shapeless: Boolean
)
