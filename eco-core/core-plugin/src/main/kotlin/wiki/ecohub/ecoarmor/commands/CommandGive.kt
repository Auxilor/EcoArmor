package wiki.ecohub.ecoarmor.commands

import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import wiki.ecohub.ecoarmor.core.slots.ArmorSlots
import wiki.ecohub.ecoarmor.sets.service.ArmorSet
import wiki.ecohub.ecoarmor.sets.service.ArmorSetService
import wiki.ecohub.ecoarmor.tiers.service.TierService
import org.bukkit.command.CommandSender
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.command.itemAmountCompletions
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.giveOrDrop
import wiki.ecohub.game.entity.runOwned

private val booleanCompletions = listOf("true", "false")

private const val SLOT_INDEX = 2
private const val ADVANCED_INDEX = 3
private const val TIER_INDEX = 4
private const val SET_AMOUNT_INDEX = 5

private class Gift(val name: String, val items: List<ItemStack>, val amount: Int)

/**
 * `give <player> set:<id> [slot|full] [advanced] [tier] [amount]`, or `crystal:<tier>` /
 * `shard:<set>` with an optional amount. Gives on the receiver's region, as the console runs off
 * it on Folia.
 */
internal fun CommandBuilder<CommandSender>.giveCommand(
    plugin: EcoPlugin,
    sets: ArmorSetService,
    tiers: TierService
) = subcommand(
    name = "give",
    permission = "ecoarmor.command.give"
) {
    executes {
        val receiver = player(0, "needs-player")
        val itemArg = argument(1, "needs-item")

        val split = itemArg.split(":").takeIf { it.size > 1 } ?: fail("invalid-item")
        val gift = when (split[0].lowercase()) {
            "set" -> setGift(split[1], sets, tiers)
            "crystal" -> crystalGift(split[1], tiers)
            "shard" -> shardGift(split[1], sets)
            else -> fail("invalid-item")
        }

        reply("give-success", "item" to gift.name, "recipient" to receiver.name)

        receiver.runOwned(plugin) {
            for (item in gift.items) {
                item.amount = gift.amount
            }

            receiver.giveOrDrop(gift.items)
        }
    }

    completes {
        when {
            args.size == 1 -> playerNames()
            args.size == 2 -> itemCompletions(sets, tiers)
            args[1].startsWith("set:") -> setCompletions(args.size, sets.getSet(args[1].removePrefix("set:")), tiers)
            args.size == SLOT_INDEX + 1 -> itemAmountCompletions
            else -> emptyList()
        }
    }
}

private fun itemCompletions(sets: ArmorSetService, tiers: TierService): List<String> =
    sets.getSets().map { "set:${it.id}" } +
        sets.getSets().map { "shard:${it.id}" } +
        tiers.getTiers().map { "crystal:${it.id}" }

private fun setCompletions(size: Int, set: ArmorSet?, tiers: TierService): List<String> = when (size) {
    SLOT_INDEX + 1 -> {
        ArmorSlot.entries
            .filter { it != ArmorSlot.ELYTRA || set == null || set.elytraEnabled }
            .map { it.name.lowercase() } + "full"
    }

    ADVANCED_INDEX + 1 -> {
        booleanCompletions
    }

    TIER_INDEX + 1 -> {
        tiers.getTiers().map { it.id }
    }

    SET_AMOUNT_INDEX + 1 -> {
        itemAmountCompletions
    }

    else -> {
        emptyList()
    }
}

private fun ArmorSet.slotsFor(arg: String?, fail: () -> Nothing): List<ArmorSlot> {
    val all = ArmorSlot.entries.filter { it != ArmorSlot.ELYTRA || elytraEnabled }
    val slot = arg?.let { ArmorSlots.fromName(it) }

    return when {
        arg == null || slot == null && arg.equals("full", ignoreCase = true) -> all
        slot == null || slot == ArmorSlot.ELYTRA && !elytraEnabled -> fail()
        else -> listOf(slot)
    }
}

private fun CommandContext<CommandSender>.setGift(id: String, sets: ArmorSetService, tiers: TierService): Gift {
    val set = sets.getSet(id) ?: fail("invalid-item")
    val slots = set.slotsFor(args.getOrNull(SLOT_INDEX)) { fail("invalid-item") }
    val advanced = args.getOrNull(ADVANCED_INDEX).toBoolean()
    val tier = args.getOrNull(TIER_INDEX)?.let { tiers.getTier(it) }

    val items = slots.map { slot ->
        val item = set.pieces.item(slot, advanced).clone()
        val defaultTierId = ArmorSlots.fromItem(item)?.let { set.pieces.defaultTierId(it) }
        tiers.setTier(item, tier ?: tiers.findOrDefault(defaultTierId))
        item
    }

    return Gift("${set.id} Set", items, intOrDefault(SET_AMOUNT_INDEX, default = 1))
}

@Suppress("DEPRECATION")
private fun CommandContext<CommandSender>.crystalGift(id: String, tiers: TierService): Gift {
    val tier = tiers.getTier(id) ?: fail("invalid-item")
    return Gift(tier.crystal.itemMeta!!.displayName, listOf(tier.crystal.clone()), amountAt(SLOT_INDEX))
}

@Suppress("DEPRECATION")
private fun CommandContext<CommandSender>.shardGift(id: String, sets: ArmorSetService): Gift {
    val set = sets.getSet(id) ?: fail("invalid-item")
    val shard = set.pieces.shard
    return Gift(shard.itemMeta!!.displayName, listOf(shard.clone()), amountAt(SLOT_INDEX))
}

private fun CommandContext<CommandSender>.amountAt(index: Int): Int = intOrDefault(index, 1)
