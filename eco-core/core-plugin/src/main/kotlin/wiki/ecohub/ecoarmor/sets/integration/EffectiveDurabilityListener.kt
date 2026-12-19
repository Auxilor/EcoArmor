package wiki.ecohub.ecoarmor.sets.integration

import wiki.ecohub.ecoarmor.sets.model.EffectiveDurability
import wiki.ecohub.ecoarmor.sets.service.PieceStore
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerItemDamageEvent
import wiki.ecohub.math.NumberUtils

class EffectiveDurabilityListener(private val pieces: PieceStore) : Listener {
    @EventHandler
    fun listener(event: PlayerItemDamageEvent) {
        val itemStack = event.item
        val meta = itemStack.itemMeta ?: return
        val effectiveDurability = pieces.effectiveDurability(meta) ?: return
        val maxDurability = itemStack.type.maxDurability.toInt()
        val roll = NumberUtils.randFloat(min = 0.0, max = 1.0)

        if (EffectiveDurability.skipsDamage(effectiveDurability, maxDurability, roll)) {
            event.isCancelled = true
        }
    }
}
