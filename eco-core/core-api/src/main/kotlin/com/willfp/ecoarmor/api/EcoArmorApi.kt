package com.willfp.ecoarmor.api

import com.willfp.ecoarmor.api.set.ArmorPiecesManager
import com.willfp.ecoarmor.api.set.ArmorSetsManager
import com.willfp.ecoarmor.api.tier.TiersManager
import com.willfp.ecoarmor.api.tier.UpgradesManager
import org.bukkit.Bukkit

/** The public EcoArmor API, registered with the Bukkit services manager. */
interface EcoArmorApi {
    /** Every armor set. */
    val sets: ArmorSetsManager

    /** Every tier. */
    val tiers: TiersManager

    /** Set pieces and advancement shards as items. */
    val pieces: ArmorPiecesManager

    /** The tiers on set pieces, and upgrade crystals. */
    val upgrades: UpgradesManager

    /** Access to the registered API. */
    companion object {
        /**
         * Get the registered API.
         *
         * @return The API.
         * @throws IllegalStateException If EcoArmor is not enabled.
         */
        @JvmStatic
        fun get(): EcoArmorApi =
            Bukkit.getServicesManager().load(EcoArmorApi::class.java) ?: error("EcoArmor is not enabled")
    }
}
