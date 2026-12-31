package wiki.ecohub.ecoarmor.effectssystem.effects

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoarmor.effectssystem.editArmorPiece
import wiki.ecohub.ecoarmor.effectssystem.slotChoices
import wiki.ecohub.ecoarmor.sets.service.ArmorSetService
import wiki.ecohub.ecoarmor.sets.service.PieceStore
import wiki.ecohub.rules.effect.Effect
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class EffectSetArmorAdvanced(
    private val sets: ArmorSetService,
    private val pieces: PieceStore
) : Effect<NoCompileData>("set_armor_advanced") {
    override val description = "Advances an armor piece, or reverts it to its regular form."

    override val categories = setOf("inventory")

    override val isPermanent = false

    override val parameters = setOf(
        TriggerParameter.ITEM
    )

    override val additionalInfo = listOf(
        "Does not fire the armor advance event, so effects using the advance_armor trigger "
                + "will not run.",
        "If no slot is specified, the triggering item is advanced."
    )

    override val arguments = arguments {
        optional(
            "slot",
            description = "If specified, advances the armor piece worn in this slot instead.",
            type = ArgType.STRING,
            choices = slotChoices,
            example = "helmet"
        )
        optional(
            "advanced",
            description = "The advanced state to set. Set to false to revert the piece to its regular form.",
            type = ArgType.BOOLEAN,
            default = "true"
        )
    }

    override fun onTrigger(config: Config, data: TriggerData, compileData: NoCompileData): Boolean {
        val advanced = if (config.has("advanced")) config.getBool("advanced") else true

        return data.editArmorPiece(config, sets, pieces) { pieces.setAdvanced(it, advanced) }
    }
}
