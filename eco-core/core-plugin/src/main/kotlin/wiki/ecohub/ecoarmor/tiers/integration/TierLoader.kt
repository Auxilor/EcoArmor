package wiki.ecohub.ecoarmor.tiers.integration

import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import wiki.ecohub.ecoarmor.core.error.LoadContext
import wiki.ecohub.ecoarmor.core.recipes.RecipeRegistrar
import wiki.ecohub.ecoarmor.core.recipes.RecipeSettings
import wiki.ecohub.ecoarmor.core.registry.ConfigLoader
import wiki.ecohub.ecoarmor.tiers.model.TierStacking
import wiki.ecohub.ecoarmor.tiers.service.Tier
import wiki.ecohub.ecoarmor.tiers.service.TierProperties
import wiki.ecohub.ecoarmor.tiers.service.TierStore
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.ui.display.Display
import wiki.ecohub.ui.text.StringUtils
import java.util.Locale

class TierLoader(
    private val plugin: EcoPlugin,
    private val store: TierStore,
    private val recipes: RecipeRegistrar
) : ConfigLoader<Tier> {
    private val modifiers = TierModifierReader()

    override fun load(id: String, config: Config, context: LoadContext): Tier {
        val crystal = crystal(id, config)

        @LookupKey("ecoarmor:upgrade_crystal_<tier>")
        CustomItem(
            plugin.namespacedKeyFactory.create("upgrade_crystal_" + id.lowercase(Locale.getDefault())),
            { test: ItemStack? -> test != null && store.crystalTierId(test) == id },
            crystal
        ).register()

        registerRecipeAfterLoad(id, config, crystal)

        return Tier(
            id = id,
            displayName = config.getFormattedString("display"),
            stacking = TierStacking(
                additive = config.getBool("additive"),
                stackLimit = config.getIntOrNull("stack-limit") ?: -1
            ),
            requiredTierIds = config.getStrings("requiresTiers"),
            crystal = crystal,
            properties = ArmorSlot.entries.associateWith { properties(config, id, it, context.violationContext) }
        )
    }

    @Suppress("DEPRECATION")
    private fun crystal(id: String, config: Config): ItemStack {
        val out = Items.lookup(config.getString("crystal.item")).getItem()
        val outMeta = out.itemMeta!!
        store.writeCrystalTierId(outMeta, id)
        outMeta.setDisplayName(config.getFormattedString("crystal.name"))
        outMeta.lore = config.getStrings("crystal.lore").map { Display.PREFIX + StringUtils.format(it) }
        out.itemMeta = outMeta
        out.amount = 1
        return out
    }

    private fun registerRecipeAfterLoad(id: String, config: Config, crystal: ItemStack) {
        if (!config.getBool("crystal.craftable")) {
            return
        }

        val recipeStrings = config.getStrings("crystal.recipe")
        if (recipeStrings.isEmpty()) {
            return
        }

        val output = crystal.clone().apply { amount = config.getInt("crystal.giveAmount") }
        val settings = RecipeSettings(
            recipeStrings,
            config.getStringOrNull("crystal.crafting-permission"),
            config.getBool("crystal.shapeless")
        )

        plugin.scheduler.global().run {
            recipes.register("upgrade_crystal_$id", output, settings)
        }
    }

    @Suppress("DEPRECATION")
    private fun properties(config: Config, id: String, slot: ArmorSlot, context: ViolationContext): TierProperties {
        val path = "properties.${slot.name.lowercase(Locale.getDefault())}"

        return TierProperties(
            modifiers = modifiers.read(config, id, slot, "$path.components", context),
            armor = config.getIntOrNull("$path.armor"),
            toughness = config.getIntOrNull("$path.toughness"),
            knockbackResistance = config.getIntOrNull("$path.knockbackResistance")
                ?: config.getIntOrNull("$path.knockback"),
            speedPercentage = config.getIntOrNull("$path.speedPercentage"),
            attackSpeedPercentage = config.getIntOrNull("$path.attackSpeedPercentage"),
            attackDamagePercentage = config.getIntOrNull("$path.attackDamagePercentage"),
            attackKnockbackPercentage = config.getIntOrNull("$path.attackKnockbackPercentage"),
            maxHealth = config.getIntOrNull("$path.maxHealth"),
            attackDamageFlat = config.getIntOrNull("$path.attackDamageFlat"),
            attackSpeedFlat = config.getIntOrNull("$path.attackSpeedFlat"),
            jumpStrength = config.getIntOrNull("$path.jumpStrength"),
            gravityPercentage = config.getIntOrNull("$path.gravityPercentage"),
            burningTimePercentage = config.getIntOrNull("$path.burningTimePercentage"),
            explosionKnockbackResistance = config.getIntOrNull("$path.explosionKnockbackResistance"),
            oxygenBonus = config.getIntOrNull("$path.oxygenBonus"),
            movementEfficiency = config.getIntOrNull("$path.movementEfficiency"),
            safeFallDistance = config.getIntOrNull("$path.safeFallDistance"),
            entityInteractionRangePercentage = config.getIntOrNull("$path.entityReachPercentage")
                ?: config.getIntOrNull("$path.entityInteractionRangePercentage"),
            blockInteractionRangePercentage = config.getIntOrNull("$path.blockReachPercentage")
                ?: config.getIntOrNull("$path.blockInteractionRangePercentage")
        )
    }
}
