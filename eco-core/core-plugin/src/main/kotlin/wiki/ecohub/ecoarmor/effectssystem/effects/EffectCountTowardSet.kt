package wiki.ecohub.ecoarmor.effectssystem.effects

import org.bukkit.entity.LivingEntity
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoarmor.sets.service.ArmorSetService
import wiki.ecohub.ecoarmor.sets.service.CountedPieceService
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.effect.Identifiers
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.HolderStates
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

class EffectCountTowardSet(
    private val plugin: EcoPlugin,
    private val sets: ArmorSetService,
    private val counted: CountedPieceService
) : Effect<NoCompileData>("count_toward_set") {
    override val description = "Counts as pieces of an armor set while active."

    override val categories = setOf("inventory")

    override val shouldReload = false

    override val additionalInfo = listOf(
        "Counts towards full and partial set effects, and towards the advanced set only if advanced is true.",
        "Ignored when given by the effects or partial effects of an armor set."
    )

    override val arguments = arguments {
        require(
            name = "set",
            message = "You must specify the set!",
            description = "The ID of the armor set to count towards.",
            type = ArgType.STRING,
            example = "reaver"
        )
        optional(
            "amount",
            description = "The number of pieces to count as.",
            type = ArgType.INT,
            default = "1",
            example = "2"
        )
        optional(
            "advanced",
            description = "If true, also counts as advanced pieces towards the advanced set.",
            type = ArgType.BOOLEAN,
            default = "false"
        )
    }

    private val pendingRefreshes: MutableSet<UUID> = ConcurrentHashMap.newKeySet()

    override fun onEnable(
        dispatcher: Dispatcher<*>,
        config: Config,
        identifiers: Identifiers,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ) {
        if (dispatcher.get<LivingEntity>() == null ||
            sets.getSets().any { it.holders.providesSetEffects(holder.holder) }
        ) {
            return
        }

        val amount = if (config.has("amount")) config.getInt("amount") else 1

        if (amount <= 0) {
            return
        }

        counted.add(
            entity = dispatcher.uuid,
            effect = identifiers.uuid,
            setId = config.getString("set"),
            amount = amount,
            advanced = config.getBool("advanced")
        )

        scheduleRefresh(dispatcher)
    }

    override fun onDisable(dispatcher: Dispatcher<*>, identifiers: Identifiers, holder: ProvidedHolder) {
        if (!counted.remove(entity = dispatcher.uuid, effect = identifiers.uuid)) {
            return
        }

        scheduleRefresh(dispatcher)
    }

    private fun scheduleRefresh(dispatcher: Dispatcher<*>) {
        val entity = dispatcher.get<LivingEntity>() ?: return

        if (!pendingRefreshes.add(dispatcher.uuid)) {
            return
        }

        plugin.scheduler.onEntity(entity)
            .onRetired { pendingRefreshes.remove(dispatcher.uuid) }
            .run {
                pendingRefreshes.remove(dispatcher.uuid)

                if (entity.isValid) {
                    HolderStates.forceMarkAllProviders(dispatcher)
                }
            }
    }
}
