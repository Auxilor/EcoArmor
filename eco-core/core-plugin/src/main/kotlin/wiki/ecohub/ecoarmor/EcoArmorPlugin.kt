package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.api.EcoArmorApi
import wiki.ecohub.ecoarmor.commands.ecoArmorCommand
import wiki.ecohub.ecoarmor.core.api.EcoArmorServices
import wiki.ecohub.ecoarmor.core.config.ArmorSettings
import wiki.ecohub.ecoarmor.core.error.LoadReport
import wiki.ecohub.ecoarmor.core.event.BukkitEventDispatcher
import wiki.ecohub.ecoarmor.core.persistence.ArmorItemKeys
import wiki.ecohub.ecoarmor.core.recipes.RecipeRegistrar
import wiki.ecohub.ecoarmor.core.registry.CategoryOptions
import wiki.ecohub.ecoarmor.core.registry.ConfigDrivenRegistry
import wiki.ecohub.ecoarmor.display.ArmorDisplay
import wiki.ecohub.ecoarmor.libreforge.LibreforgeRegistrations
import wiki.ecohub.ecoarmor.sets.integration.AdvancementShardHandler
import wiki.ecohub.ecoarmor.sets.integration.ArmorSetLoader
import wiki.ecohub.ecoarmor.sets.integration.EffectiveDurabilityListener
import wiki.ecohub.ecoarmor.sets.integration.EquipTrackerListener
import wiki.ecohub.ecoarmor.sets.integration.SetHolderCompiler
import wiki.ecohub.ecoarmor.sets.integration.SetPieceFactory
import wiki.ecohub.ecoarmor.sets.integration.ShardFactory
import wiki.ecohub.ecoarmor.sets.service.AdvancementService
import wiki.ecohub.ecoarmor.sets.service.ArmorHolderService
import wiki.ecohub.ecoarmor.sets.service.ArmorPieceService
import wiki.ecohub.ecoarmor.sets.service.ArmorSet
import wiki.ecohub.ecoarmor.sets.service.ArmorSetService
import wiki.ecohub.ecoarmor.sets.service.CountedPieceService
import wiki.ecohub.ecoarmor.sets.service.EquipTracker
import wiki.ecohub.ecoarmor.sets.service.PieceStore
import wiki.ecohub.ecoarmor.sets.ui.EquipSounds
import wiki.ecohub.ecoarmor.tiers.integration.CrystalHandler
import wiki.ecohub.ecoarmor.tiers.integration.TierArgParser
import wiki.ecohub.ecoarmor.tiers.integration.TierLoader
import wiki.ecohub.ecoarmor.tiers.service.CrystalService
import wiki.ecohub.ecoarmor.tiers.service.Tier
import wiki.ecohub.ecoarmor.tiers.service.TierService
import wiki.ecohub.ecoarmor.tiers.service.TierStore
import wiki.ecohub.ecoarmor.tiers.service.UpgradeService
import org.bukkit.entity.LivingEntity
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.LegacyLocation
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.block.guard.preventPlacing
import wiki.ecohub.game.item.Items
import wiki.ecohub.modules.menus.drag.DragAndDropHandlers
import wiki.ecohub.modules.menus.drag.DragAndDropSettings
import wiki.ecohub.rules.holder.registerSpecificHolderProvider
import wiki.ecohub.ui.display.DisplayModule

/** Composition root: wiring only. */
class EcoArmorPlugin : EcoPlugin() {
    private val report = LoadReport().apply { quiet = true }
    private val settings = ArmorSettings(this)
    private val keys = ArmorItemKeys(this)
    private val tierRecipes = RecipeRegistrar(this)
    private val setRecipes = RecipeRegistrar(this)

    private val pieces = PieceStore(keys, ::findSet)
    private val tierStore = TierStore(keys)

    private val tiers: ConfigDrivenRegistry<Tier> = ConfigDrivenRegistry(
        id = "tier",
        directory = "tiers",
        displayName = "tiers",
        loader = TierLoader(this, tierStore, tierRecipes),
        report = report,
        options = CategoryOptions(
            legacyLocation = LegacyLocation(filename = "ecoarmor.yml", section = "tiers"),
            supportsSharing = false,
            onBeforeReload = tierRecipes::unregisterAll
        )
    )

    private val tierService = TierService(tiers, tierStore, ::isSetPiece)

    private val sets: ConfigDrivenRegistry<ArmorSet> = ConfigDrivenRegistry(
        id = "set",
        directory = "sets",
        displayName = "sets",
        loader = ArmorSetLoader(
            this,
            SetHolderCompiler(this),
            SetPieceFactory(this, keys, pieces, tierService, settings),
            ShardFactory(this, keys, pieces, setRecipes),
            setRecipes,
            tierService
        ),
        report = report,
        options = CategoryOptions(
            legacyLocation = LegacyLocation(filename = "ecoarmor.yml", section = "sets"),
            onBeforeReload = setRecipes::unregisterAll
        )
    )

    private val counted = CountedPieceService(::findSet)
    private val setService = ArmorSetService(sets, pieces, counted)
    private val equipTracker = EquipTracker(this, BukkitEventDispatcher)
    private val holderService = ArmorHolderService(setService, pieces, equipTracker)
    private val crystals = CrystalService(tierService, BukkitEventDispatcher, ::isSetPiece)
    private val advancement = AdvancementService(pieces, BukkitEventDispatcher)

    private val crystalHandler = CrystalHandler(crystals, tierService)
    private val shardHandler = AdvancementShardHandler(advancement)
    private val display = ArmorDisplay(this, pieces, tierService, holderService, settings)

    private val api = EcoArmorServices(
        sets = setService,
        tiers = tierService,
        pieces = ArmorPieceService(pieces, setService, tierService, advancement),
        upgrades = UpgradeService(tierService, crystals)
    )

    override fun handleLoad() {
        Items.registerArgParser(TierArgParser(tierService))
        LibreforgeRegistrations(this, setService, pieces, tierService, counted).register()
    }

    override fun handleEnable() {
        registerSpecificHolderProvider<LivingEntity> { holderService.holders(it) }

        DragAndDropHandlers.register(crystalHandler, DragAndDropSettings(allowCraftingTableNonResultSlot = true))
        DragAndDropHandlers.register(shardHandler, DragAndDropSettings(allowCraftingTableNonResultSlot = true))

        preventPlacing(EventPriority.HIGHEST) { pieces.setOf(it) != null }
        preventPlacing { tierService.crystalTier(it) != null }

        server.servicesManager.register(EcoArmorApi::class.java, api, this, ServicePriority.Normal)
    }

    override fun handleReload() {
        equipTracker.clear()

        val legacyTierIds = tierService.getTiers()
            .mapNotNull { tier -> tier.id.takeIf { tier.usesLegacyStats } }
            .sorted()
        if (legacyTierIds.isNotEmpty()) {
            logger.warning(
                "Tiers using deprecated stat options: ${legacyTierIds.joinToString()}. " +
                    "They still work but will be removed in a future version; " +
                    "move them to components with attribute_modifiers."
            )
        }

        if (!report.quiet) {
            logger.info(report.summary())
        }
        report.reset()
    }

    override fun handleAfterLoad() {
        report.quiet = false
    }

    override fun handleDisable() {
        DragAndDropHandlers.unregisterAll("ecoarmor")
    }

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(tiers, sets)

    override fun loadPluginCommands(): List<EcoCommand> = listOf(ecoArmorCommand(setService, tierService))

    override fun loadListeners(): List<Listener> = listOf(
        crystalHandler,
        EffectiveDurabilityListener(pieces),
        EquipSounds(),
        EquipTrackerListener(equipTracker)
    )

    private fun findSet(id: String): ArmorSet? = sets.find(id)

    private fun isSetPiece(meta: ItemMeta): Boolean = pieces.setOf(meta) != null

    @Suppress("OVERRIDE_DEPRECATION")
    override fun createDisplayModule(): DisplayModule = display
}
