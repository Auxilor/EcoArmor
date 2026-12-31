package wiki.ecohub.ecoarmor.effectssystem.conditions

import org.bukkit.entity.LivingEntity
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.config.section.getStrings
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.ecoarmor.effectssystem.isOnTier
import wiki.ecohub.ecoarmor.sets.service.ArmorSetService
import wiki.ecohub.ecoarmor.sets.service.PieceStore
import wiki.ecohub.ecoarmor.tiers.service.TierService
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get

class ConditionIsWearingSet(
    private val sets: ArmorSetService,
    private val pieces: PieceStore,
    private val tierService: TierService
) : Condition<NoCompileData>("is_wearing_set") {
    override val description = "Passes when the entity is wearing the armor set with the given ID."

    override val categories = setOf("inventory")

    override val additionalInfo = listOf(
        "Requires the full set unless an amount is specified.",
        "Pieces given by the count_toward_set effect count towards the set and the amount."
    )

    override val arguments = arguments {
        require(
            name = "set",
            message = "You must specify the set name!",
            description = "The ID of the armor set the entity must be wearing.",
            type = ArgType.STRING
        )
        optional(
            "amount",
            description = "If specified, requires this many pieces of the set to be worn "
                    + "rather than the full set.",
            type = ArgType.INT,
            example = "2"
        )
        optional(
            "advanced",
            description = "If specified, also requires the set's advanced state to match this value.",
            type = ArgType.BOOLEAN
        )
        optional(
            listOf("tiers", "tier"),
            description = "If specified, also requires every worn piece of the set to be on one of these tiers.",
            type = ArgType.STRING_LIST,
            example = listOf("mythic", "ancient")
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val setId = config.getString("set")
        val entity = dispatcher.get<LivingEntity>()
        val setPieces = entity?.equipment?.run {
            armorContents.filterNotNull().filter { pieces.setOf(it)?.id == setId }
        }

        if (entity == null || setPieces == null) {
            return false
        }

        val partial = config.has("amount")

        return isWearingEnough(entity, setId, config, partial) &&
            matchesAdvanced(entity, setPieces, config, partial) &&
            matchesTiers(setPieces, config)
    }

    private fun isWearingEnough(entity: LivingEntity, setId: String, config: Config, partial: Boolean): Boolean =
        if (partial) {
            sets.getSet(setId)?.let { set -> sets.getWornCounts(entity)[set] ?: 0 >= config.getInt("amount") } == true
        } else {
            sets.getWornSet(entity)?.id == setId
        }

    private fun matchesAdvanced(
        entity: LivingEntity,
        setPieces: List<ItemStack>,
        config: Config,
        partial: Boolean
    ): Boolean {
        if (!config.has("advanced")) {
            return true
        }

        val advanced = if (partial) {
            setPieces.isNotEmpty() && setPieces.all { pieces.isAdvanced(it) }
        } else {
            sets.isWearingAdvanced(entity)
        }

        return advanced == config.getBool("advanced")
    }

    private fun matchesTiers(setPieces: List<ItemStack>, config: Config): Boolean {
        if (!config.has("tier") && !config.has("tiers")) {
            return true
        }

        val tiers = config.getStrings(pluralPath = "tiers", singularPath = "tier")

        return setPieces.isNotEmpty() && setPieces.all { it.isOnTier(tiers, pieces, tierService) }
    }
}
