package com.willfp.ecoarmor.libreforge

import com.willfp.ecoarmor.libreforge.conditions.ConditionArmorIsAdvanced
import com.willfp.ecoarmor.libreforge.conditions.ConditionHasArmorTier
import com.willfp.ecoarmor.libreforge.conditions.ConditionIsWearingSet
import com.willfp.ecoarmor.libreforge.effects.EffectCountTowardSet
import com.willfp.ecoarmor.libreforge.effects.EffectSetArmorAdvanced
import com.willfp.ecoarmor.libreforge.effects.EffectSetArmorTier
import com.willfp.ecoarmor.libreforge.filters.FilterArmorSet
import com.willfp.ecoarmor.libreforge.filters.FilterArmorTier
import com.willfp.ecoarmor.libreforge.mutators.MutatorArmorPieceToItem
import com.willfp.ecoarmor.libreforge.triggers.TriggerAdvanceArmor
import com.willfp.ecoarmor.libreforge.triggers.TriggerEquipArmorSet
import com.willfp.ecoarmor.libreforge.triggers.TriggerUnequipArmorSet
import com.willfp.ecoarmor.libreforge.triggers.TriggerUpgradeArmorTier
import com.willfp.ecoarmor.sets.service.ArmorSetService
import com.willfp.ecoarmor.sets.service.CountedPieceService
import com.willfp.ecoarmor.sets.service.PieceStore
import com.willfp.ecoarmor.tiers.service.TierService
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
