package com.willfp.ecoarmor.api

import com.willfp.ecoarmor.api.set.ArmorPiecesManager
import com.willfp.ecoarmor.api.set.ArmorSetsManager
import com.willfp.ecoarmor.api.tier.TiersManager
import com.willfp.ecoarmor.api.tier.UpgradesManager
import org.bukkit.Bukkit

interface EcoArmorApi {
    /** Every armor set. */
    val sets: ArmorSetsManager

    /** Every tier. */
    val tiers: TiersManager

    /** Set pieces and advancement shards as items. */
    val pieces: ArmorPiecesManager

    /** The tiers on set pieces, and upgrade crystals. */
    val upgrades: UpgradesManager

    companion object {
        @JvmStatic
        fun get(): EcoArmorApi =
            Bukkit.getServicesManager().load(EcoArmorApi::class.java) ?: error("EcoArmor is not enabled")
    }
}
