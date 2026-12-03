package com.willfp.ecoarmor.commands

import com.willfp.ecoarmor.sets.service.ArmorSetService
import com.willfp.ecoarmor.tiers.service.TierService
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.ecoArmorCommand(
    sets: ArmorSetService,
    tiers: TierService
) = command(name = "ecoarmor", permission = "ecoarmor.command.ecoarmor") {
    reloadSubcommand(
        "ecoarmor.command.reload",
        "sets" to { sets.getSets().size },
        "tiers" to { tiers.getTiers().size }
    )
    giveCommand(this@ecoArmorCommand, sets, tiers)
}
