package com.willfp.ecoarmor.libreforge.effects

import com.willfp.ecoarmor.libreforge.getArmorSlot
import com.willfp.ecoarmor.libreforge.slotChoices
import com.willfp.ecoarmor.sets.service.ArmorSetService
import com.willfp.ecoarmor.sets.service.PieceStore
import com.willfp.ecoarmor.tiers.service.TierService
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectSetArmorTier(
    private val sets: ArmorSetService,
    private val pieces: PieceStore,
    private val tiers: TierService
) : Effect<NoCompileData>("set_armor_tier") {
    override val description = "Sets the tier of an armor piece."

    override val categories = setOf("inventory")

    override val isPermanent = false

    override val parameters = setOf(
        TriggerParameter.ITEM
    )

    override val additionalInfo = listOf(
        "Does not fire the armor tier upgrade event, so effects using the upgrade_armor_tier "
                + "trigger will not run.",
        "If no slot is specified, the tier is set on the triggering item."
    )

    override val arguments = arguments {
        require(
            "tier",
            "You must specify the tier!",
            description = "The ID of the tier to set.",
            type = ArgType.STRING,
            example = "mythic"
        )
        optional(
            "slot",
            description = "If specified, sets the tier on the armor piece worn in this slot instead.",
            type = ArgType.STRING,
            choices = slotChoices,
            example = "helmet"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val tier = tiers.getTier(config.getString("tier")) ?: return false

        if (config.has("slot")) {
            val slot = config.getArmorSlot() ?: return false
            val player = data.player ?: return false
            val item = sets.itemInSlot(player, slot) ?: return false

            if (pieces.setOf(item) == null) {
                return false
            }

            tiers.setTier(item, tier)
            player.equipment.setItem(slot.slot, item)
            return true
        }

        val item = data.foundItem ?: return false

        if (pieces.setOf(item) == null) {
            return false
        }

        tiers.setTier(item, tier)
        return true
    }
}
