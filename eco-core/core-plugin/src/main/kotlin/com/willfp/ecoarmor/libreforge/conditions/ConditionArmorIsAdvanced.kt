package com.willfp.ecoarmor.libreforge.conditions

import com.willfp.ecoarmor.libreforge.getArmorSlot
import com.willfp.ecoarmor.libreforge.slotChoices
import com.willfp.ecoarmor.sets.service.ArmorSetService
import com.willfp.ecoarmor.sets.service.PieceStore
import org.bukkit.entity.LivingEntity
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.getProvider

class ConditionArmorIsAdvanced(
    private val sets: ArmorSetService,
    private val pieces: PieceStore
) : Condition<NoCompileData>("armor_is_advanced") {
    override val description = "Passes when the entity's armor is advanced."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf(
        "If a slot is specified, only the piece in that slot is checked, and the condition "
                + "fails when that slot is empty.",
        "Otherwise, effects on a single armor piece check that piece, and effects on a whole "
                + "set require the full set to be advanced."
    )

    override val arguments = arguments {
        optional(
            "slot",
            description = "If specified, only checks the armor piece worn in this slot.",
            type = ArgType.STRING,
            choices = slotChoices,
            example = "helmet"
        )
        optional(
            "advanced",
            description = "The advanced state to require. Set to false to require armor that is not advanced.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val entity = dispatcher.get<LivingEntity>() ?: return false
        val required = if (config.has("advanced")) config.getBool("advanced") else true

        if (config.has("slot")) {
            val slot = config.getArmorSlot() ?: return false
            val item = sets.itemInSlot(entity, slot) ?: return false
            return pieces.isAdvanced(item) == required
        }

        // Effects attached to a single armor piece are provided that piece.
        val provided = holder.getProvider<ItemStack>()
        if (provided != null) {
            return pieces.isAdvanced(provided) == required
        }

        return sets.isWearingAdvanced(entity) == required
    }
}
