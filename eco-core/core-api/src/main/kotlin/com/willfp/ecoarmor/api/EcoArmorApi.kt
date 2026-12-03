package com.willfp.ecoarmor.api

import com.willfp.ecoarmor.api.set.ArmorSetsManager
import com.willfp.ecoarmor.api.tier.TiersManager
import org.bukkit.Bukkit

interface EcoArmorApi {
    /** Every armor set. */
    val sets: ArmorSetsManager

    /** Every tier. */
    val tiers: TiersManager

    companion object {
        @JvmStatic
        fun get(): EcoArmorApi =
            Bukkit.getServicesManager().load(EcoArmorApi::class.java) ?: error("EcoArmor is not enabled")
    }
}
