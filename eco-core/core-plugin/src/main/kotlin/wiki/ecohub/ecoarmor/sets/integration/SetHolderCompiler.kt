package wiki.ecohub.ecoarmor.sets.integration

import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import wiki.ecohub.ecoarmor.sets.service.SetHolders
import wiki.ecohub.config.Config
import wiki.ecohub.config.ViolationContext
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.holder.Holder
import wiki.ecohub.rules.holder.SimpleHolder
import java.util.Locale

/** Compiles a set's effects and conditions into its holders. */
class SetHolderCompiler(private val plugin: EcoPlugin) {
    fun compile(id: String, config: Config, partialEnabled: Boolean, violations: ViolationContext): SetHolders {
        val conditions = Conditions.compile(config.getSubsections("conditions"), violations.with("conditions"))

        return SetHolders(
            regular = SimpleHolder(
                plugin.namespacedKeyFactory.create(id),
                Effects.compile(config.getSubsections("effects"), violations.with("effects")),
                conditions
            ),
            advanced = SimpleHolder(
                plugin.namespacedKeyFactory.create("${id}_advanced"),
                Effects.compile(config.getSubsections("advancedEffects"), violations.with("advancedEffects")),
                conditions
            ),
            partial = if (partialEnabled) partial(id, config, conditions, violations) else emptyMap(),
            slots = ArmorSlot.entries.associateWith { slot(id, config, it, advanced = false, violations) },
            advancedSlots = ArmorSlot.entries.associateWith { slot(id, config, it, advanced = true, violations) }
        )
    }

    private fun partial(
        id: String,
        config: Config,
        conditions: ConditionList,
        violations: ViolationContext
    ): Map<Int, Holder> {
        val holders = LinkedHashMap<Int, Holder>()
        val amountsConfig = config.getSubsection("partialEffects.amounts")

        for (key in amountsConfig.getKeys(false)) {
            val amount = key.toIntOrNull() ?: continue

            val partialEffects = Effects.compile(
                amountsConfig.getSubsection(key).getSubsections("effects"),
                violations.with("partial-set-$amount")
            )

            if (partialEffects.isNotEmpty()) {
                holders[amount] = SimpleHolder(
                    plugin.namespacedKeyFactory.create("${id}_partial_set_$amount"),
                    partialEffects,
                    conditions
                )
            }
        }

        return holders
    }

    private fun slot(
        id: String,
        config: Config,
        slot: ArmorSlot,
        advanced: Boolean,
        violations: ViolationContext
    ): Holder {
        val slotName = slot.name.lowercase(Locale.ENGLISH)
        val slotConfig = config.getSubsection(slotName)
        val slotViolations = violations.with(slotName)
        val effectsKey = if (advanced) "advancedEffects" else "effects"

        return SimpleHolder(
            plugin.createNamespacedKey(if (advanced) "${id}_${slotName}_advanced" else "${id}_$slotName"),
            Effects.compile(slotConfig.getSubsections(effectsKey), slotViolations.with(effectsKey)),
            Conditions.compile(slotConfig.getSubsections("conditions"), slotViolations.with("conditions"))
        )
    }
}
