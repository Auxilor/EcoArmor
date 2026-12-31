package wiki.ecohub.ecoarmor.effectssystem.mutators

import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoarmor.effectssystem.getArmorSlot
import wiki.ecohub.ecoarmor.effectssystem.slotChoices
import wiki.ecohub.ecoarmor.sets.service.ArmorSetService
import wiki.ecohub.rules.mutator.Mutator
import wiki.ecohub.rules.mutator.parameterTransformers
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

class MutatorArmorPieceToItem(
    private val sets: ArmorSetService
) : Mutator<NoCompileData>("armor_piece_to_item") {
    override val description = "Sets the item to the armor piece worn in a given slot."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf(
        "Sets the item to nothing if the slot is empty, which stops item effects from running."
    )

    override val parameterTransformers = parameterTransformers {
        TriggerParameter.PLAYER becomes TriggerParameter.ITEM
    }

    override val arguments = arguments {
        require(
            name = "slot",
            message = "You must specify the slot!",
            description = "The slot to take the armor piece from.",
            type = ArgType.STRING,
            choices = slotChoices,
            example = "helmet"
        )
    }

    override fun mutate(data: TriggerData, config: Config, compileData: NoCompileData): TriggerData {
        val slot = config.getArmorSlot()
        val player = data.player

        return if (slot != null && player != null) data.copy(item = sets.itemInSlot(player, slot)) else data
    }
}
