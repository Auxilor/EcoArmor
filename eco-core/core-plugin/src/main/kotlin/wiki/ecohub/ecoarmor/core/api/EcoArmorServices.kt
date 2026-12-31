package wiki.ecohub.ecoarmor.core.api

import wiki.ecohub.ecoarmor.api.EcoArmorApi
import wiki.ecohub.ecoarmor.api.set.ArmorPiecesManager
import wiki.ecohub.ecoarmor.api.set.ArmorSetsManager
import wiki.ecohub.ecoarmor.api.tier.TiersManager
import wiki.ecohub.ecoarmor.api.tier.UpgradesManager

/** The API, as registered with the services manager. */
class EcoArmorServices(
    override val sets: ArmorSetsManager,
    override val tiers: TiersManager,
    override val pieces: ArmorPiecesManager,
    override val upgrades: UpgradesManager
) : EcoArmorApi
