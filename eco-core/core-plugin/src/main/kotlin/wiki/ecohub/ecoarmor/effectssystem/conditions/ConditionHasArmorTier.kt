package wiki.ecohub.ecoarmor.effectssystem.conditions

import org.bukkit.entity.LivingEntity
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoarmor.effectssystem.getArmorSlot
import wiki.ecohub.ecoarmor.effectssystem.isOnTier
import wiki.ecohub.ecoarmor.effectssystem.slotChoices
import wiki.ecohub.ecoarmor.sets.service.ArmorSetService
import wiki.ecohub.ecoarmor.sets.service.PieceStore
import wiki.ecohub.ecoarmor.tiers.service.TierService
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.rules.holder.getProvider

class ConditionHasArmorTier(
    private val sets: ArmorSetService,
    private val pieces: PieceStore,
    private val tierService: TierService
) : Condition<NoCompileData>("has_armor_tier") {
    override val description = "Passes when the entity's armor is on one of the given tiers."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf(
        "If a slot is specified, only the piece in that slot is checked.",
        "Otherwise, effects on a single armor piece check that piece, and effects on a whole "
                + "set require every worn piece of the set to be on one of the tiers."
    )

    override val arguments = arguments {
        require(
            listOf("tiers", "tier"),
            message = "You must specify the tier(s)!",
            description = "The IDs of the tiers the armor may be on.",
            type = ArgType.STRING_LIST,
            example = listOf("mythic", "ancient")
        )
        optional(
            "slot",
            description = "If specified, only checks the armor piece worn in this slot.",
            type = ArgType.STRING,
            choices = slotChoices,
            example = "helmet"
        )
    }

    /**
     * Effects attached to a single armor piece are provided that piece.
     */
    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val entity = dispatcher.get<LivingEntity>() ?: return false
        val tiers = config.getStrings(pluralPath = "tiers", singularPath = "tier")

        return if (config.has("slot")) {
            config.getArmorSlot()?.let { slot -> sets.itemInSlot(entity, slot) }
                ?.isOnTier(tiers, pieces, tierService) == true
        } else {
            holder.getProvider<ItemStack>()?.isOnTier(tiers, pieces, tierService) ?: isFullSetOnTier(entity, tiers)
        }
    }

    private fun isFullSetOnTier(entity: LivingEntity, tiers: Collection<String>): Boolean {
        val equipment = entity.equipment?.run { armorContents.toList() } ?: return false
        val setPieces = sets.fullSet(equipment)
            ?.let { set -> equipment.filterNotNull().filter { pieces.setOf(it) == set } }
            .orEmpty()

        return setPieces.isNotEmpty() && setPieces.all { it.isOnTier(tiers, pieces, tierService) }
    }
}
