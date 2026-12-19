package wiki.ecohub.ecoarmor.libreforge

import wiki.ecohub.ecoarmor.libreforge.conditions.ConditionArmorIsAdvanced
import wiki.ecohub.ecoarmor.libreforge.conditions.ConditionHasArmorTier
import wiki.ecohub.ecoarmor.libreforge.conditions.ConditionIsWearingSet
import wiki.ecohub.ecoarmor.libreforge.effects.EffectCountTowardSet
import wiki.ecohub.ecoarmor.libreforge.effects.EffectSetArmorAdvanced
import wiki.ecohub.ecoarmor.libreforge.effects.EffectSetArmorTier
import wiki.ecohub.ecoarmor.libreforge.filters.FilterArmorSet
import wiki.ecohub.ecoarmor.libreforge.filters.FilterArmorTier
import wiki.ecohub.ecoarmor.libreforge.mutators.MutatorArmorPieceToItem
import wiki.ecohub.ecoarmor.libreforge.triggers.TriggerAdvanceArmor
import wiki.ecohub.ecoarmor.libreforge.triggers.TriggerEquipArmorSet
import wiki.ecohub.ecoarmor.libreforge.triggers.TriggerUnequipArmorSet
import wiki.ecohub.ecoarmor.libreforge.triggers.TriggerUpgradeArmorTier
import wiki.ecohub.ecoarmor.sets.service.ArmorSetService
import wiki.ecohub.ecoarmor.sets.service.CountedPieceService
import wiki.ecohub.ecoarmor.sets.service.PieceStore
import wiki.ecohub.ecoarmor.tiers.service.TierService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.rules.filter.Filters
import wiki.ecohub.rules.mutator.Mutators
import wiki.ecohub.rules.trigger.Triggers

/** Every libreforge node EcoArmor adds. */
class LibreforgeRegistrations(
    private val plugin: EcoPlugin,
    private val sets: ArmorSetService,
    private val pieces: PieceStore,
    private val tiers: TierService,
    private val counted: CountedPieceService
) {
    fun register() {
        Conditions.register(ConditionIsWearingSet(sets, pieces, tiers))
        Conditions.register(ConditionHasArmorTier(sets, pieces, tiers))
        Conditions.register(ConditionArmorIsAdvanced(sets, pieces))
        Triggers.register(TriggerAdvanceArmor)
        Triggers.register(TriggerUpgradeArmorTier)
        Triggers.register(TriggerEquipArmorSet)
        Triggers.register(TriggerUnequipArmorSet)
        Effects.register(EffectSetArmorTier(sets, pieces, tiers))
        Effects.register(EffectSetArmorAdvanced(sets, pieces))
        Effects.register(EffectCountTowardSet(plugin, sets, counted))
        Mutators.register(MutatorArmorPieceToItem(sets))
        Filters.register(FilterArmorSet(pieces))
        Filters.register(FilterArmorTier)
    }
}
