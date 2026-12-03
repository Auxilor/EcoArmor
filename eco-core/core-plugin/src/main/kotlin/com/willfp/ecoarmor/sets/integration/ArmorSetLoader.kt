package com.willfp.ecoarmor.sets.integration

import com.willfp.ecoarmor.api.set.ArmorSlot
import com.willfp.ecoarmor.core.error.LoadContext
import com.willfp.ecoarmor.core.recipes.RecipeRegistrar
import com.willfp.ecoarmor.core.recipes.RecipeSettings
import com.willfp.ecoarmor.core.registry.ConfigLoader
import com.willfp.ecoarmor.sets.model.SetRules
import com.willfp.ecoarmor.sets.service.ArmorSet
import com.willfp.ecoarmor.sets.service.SetPieces
import com.willfp.ecoarmor.sets.service.SetSounds
import com.willfp.ecoarmor.tiers.service.TierService
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.sound.PlayableSound
import java.util.Locale

class ArmorSetLoader(
    private val plugin: EcoPlugin,
    private val holders: SetHolderCompiler,
    private val pieces: SetPieceFactory,
    private val shards: ShardFactory,
    private val recipes: RecipeRegistrar,
    private val tiers: TierService
) : ConfigLoader<ArmorSet> {
    override fun load(id: String, config: Config, context: LoadContext): ArmorSet {
        val rules = rules(config)

        return ArmorSet(
            id = id,
            rules = rules,
            holders = holders.compile(
                id,
                config,
                config.getBool("partialEffects.enabled"),
                context.violationContext
            ),
            pieces = pieces(id, config, rules),
            sounds = SetSounds(
                equip = PlayableSound.create(config.getSubsection("sounds.equip")),
                advancedEquip = PlayableSound.create(config.getSubsection("sounds.advancedEquip")),
                unequip = PlayableSound.create(config.getSubsection("sounds.unequip"))
            )
        )
    }

    private fun rules(config: Config) = SetRules(
        setRequirements = (config.getIntOrNull("amount_for_set") ?: 4).coerceAtLeast(1),
        elytraEnabled = if (config.has("elytra.enabled")) config.getBool("elytra.enabled") else true,
        advancedEffectsAdditive = config.getString("advancedEffectsMode").equals("additive", ignoreCase = true),
        stackedPartialSets = config.getBool("partialEffects.stacked"),
        fullSetDisablesPartialSet = when {
            config.has("partialEffects.disabledByFull") -> config.getBool("partialEffects.disabledByFull")
            config.has("fullSetDisablesPartialSet") -> config.getBool("fullSetDisablesPartialSet")
            else -> true
        }
    )

    private fun pieces(id: String, config: Config, rules: SetRules): SetPieces {
        val items = mutableMapOf<ArmorSlot, ItemStack>()
        val advancedItems = mutableMapOf<ArmorSlot, ItemStack>()

        for (slot in ArmorSlot.entries) {
            val item = pieces.build(id, config, slot, advanced = false)
            items[slot] = item
            if (slot != ArmorSlot.ELYTRA || rules.elytraEnabled) {
                registerRecipe(id, slot, config.getSubsection(slot.name.lowercase(Locale.ENGLISH)), item)
            }
            advancedItems[slot] = pieces.build(id, config, slot, advanced = true)
        }

        return SetPieces(
            items = items,
            advancedItems = advancedItems,
            lore = ArmorSlot.entries.associateWith { pieces.displayLore(config, it, advanced = false) },
            advancedLore = ArmorSlot.entries.associateWith { pieces.displayLore(config, it, advanced = true) },
            defaultTierIds = ArmorSlot.entries.associateWith {
                config.getSubsection(it.name.lowercase()).getString("defaultTier")
            },
            shard = shards.build(id, config)
        )
    }

    @Suppress("DEPRECATION")
    private fun registerRecipe(id: String, slot: ArmorSlot, slotConfig: Config, out: ItemStack) {
        if (!slotConfig.getBool("craftable")) return

        val recipeStrings = slotConfig.getStrings("recipe")
        if (recipeStrings.isEmpty()) return

        val formattedOut = out.clone()
        val outMeta = formattedOut.itemMeta
        if (outMeta != null) {
            outMeta.lore = outMeta.lore.orEmpty().map {
                it.replace(oldValue = "%tier%", newValue = tiers.defaultTier.displayName)
            }
            formattedOut.itemMeta = outMeta
        }

        val settings = RecipeSettings(
            recipeStrings,
            slotConfig.getStringOrNull("crafting-permission"),
            slotConfig.getBool("shapeless")
        )

        plugin.scheduler.global().run {
            recipes.register("${id}_${slot.name.lowercase(Locale.getDefault())}", formattedOut, settings)
        }
    }
}
