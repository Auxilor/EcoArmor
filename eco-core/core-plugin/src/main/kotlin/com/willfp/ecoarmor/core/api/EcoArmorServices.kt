package com.willfp.ecoarmor.core.api

import com.willfp.ecoarmor.api.EcoArmorApi
import com.willfp.ecoarmor.api.set.ArmorPiecesManager
import com.willfp.ecoarmor.api.set.ArmorSetsManager
import com.willfp.ecoarmor.api.tier.TiersManager
import com.willfp.ecoarmor.api.tier.UpgradesManager

/** The API, as registered with the services manager. */
class EcoArmorServices(
    override val sets: ArmorSetsManager,
    override val tiers: TiersManager,
    override val pieces: ArmorPiecesManager,
    override val upgrades: UpgradesManager
) : EcoArmorApi
