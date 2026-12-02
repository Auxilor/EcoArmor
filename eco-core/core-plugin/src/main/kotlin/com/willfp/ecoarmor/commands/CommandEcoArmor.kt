package com.willfp.ecoarmor.commands

import com.willfp.ecoarmor.EcoArmorPlugin
import com.willfp.ecoarmor.sets.ArmorSets
import com.willfp.ecoarmor.upgrades.Tiers
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand

internal fun EcoArmorPlugin.ecoArmorCommand() = command(name = "ecoarmor", permission = "ecoarmor.command.ecoarmor") {
    reloadSubcommand(
        "ecoarmor.command.reload",
        "sets" to { ArmorSets.values().size },
        "tiers" to { Tiers.values().size }
    )
    giveCommand()
}
