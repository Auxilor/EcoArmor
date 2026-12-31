package wiki.ecohub.ecoarmor.tiers.integration

import wiki.ecohub.ecoarmor.tiers.service.TierService
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import wiki.ecohub.game.item.editItemMeta
import wiki.ecohub.game.item.lookup.LookupArgParser
import wiki.ecohub.game.lookup.LookupArg
import java.util.function.Predicate

@LookupArg(
    usage = "tier:<id>",
    description = "Sets the armor tier.",
    example = "ecoarmor:set_reaper_helmet tier:diamond",
    appliesTo = "Set armor"
)
class TierArgParser(private val tiers: TierService) : LookupArgParser {
    override fun parseArguments(
        args: Array<out String>,
        item: ItemStack
    ): Predicate<ItemStack>? {
        val tier = args.asSequence()
            .map { it.split(":") }
            .filter { it.size > 1 && it[0].equals("tier", ignoreCase = true) }
            .firstNotNullOfOrNull { tiers.getTier(it[1].lowercase()) }
            ?: return null

        item.editItemMeta<ItemMeta> { tiers.writeTierId(it, tier) }

        return Predicate { test -> tier == test.itemMeta?.let { tiers.tierOf(it) } }
    }

    override fun serializeBack(item: ItemStack): String? {
        val tier = item.itemMeta?.let { tiers.tierOf(it) } ?: return null

        return "tier:${tier.id}"
    }
}
