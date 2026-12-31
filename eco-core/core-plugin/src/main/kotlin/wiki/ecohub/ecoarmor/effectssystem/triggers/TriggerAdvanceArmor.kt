package wiki.ecohub.ecoarmor.effectssystem.triggers

import org.bukkit.event.EventHandler
import wiki.ecohub.ecoarmor.api.event.ArmorAdvanceEvent
import wiki.ecohub.game.entity.toDispatcher
import wiki.ecohub.rules.trigger.Trigger
import wiki.ecohub.rules.trigger.TriggerData
import wiki.ecohub.rules.trigger.TriggerParameter

object TriggerAdvanceArmor : Trigger("advance_armor") {
    override val description = "Fires when the player advances their armor set to its next stage."

    override val categories = setOf("inventory")

    override val parameterDescriptions = mapOf(
        TriggerParameter.ITEM to "The armor piece that was advanced."
    )

    override val parameters = setOf(
        TriggerParameter.PLAYER,
        TriggerParameter.ITEM,
        TriggerParameter.LOCATION,
        TriggerParameter.EVENT
    )

    @EventHandler(ignoreCancelled = true)
    fun handle(event: ArmorAdvanceEvent) {
        val player = event.player

        this.dispatch(
            player.toDispatcher(),
            TriggerData(
                player = player,
                item = event.item,
                location = player.location,
                event = event
            )
        )
    }
}
