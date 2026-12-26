package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.api.set.ArmorPiecesManager
import wiki.ecohub.ecoarmor.api.set.ArmorSetsManager
import wiki.ecohub.ecoarmor.api.tier.TiersManager
import wiki.ecohub.ecoarmor.api.tier.UpgradesManager
import wiki.ecohub.ecoarmor.core.api.EcoArmorServices
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class EcoArmorServicesTest {
    @Test
    fun `api exposes each manager`() {
        val sets = mockk<ArmorSetsManager>()
        val tiers = mockk<TiersManager>()
        val pieces = mockk<ArmorPiecesManager>()
        val upgrades = mockk<UpgradesManager>()

        val api = EcoArmorServices(sets, tiers, pieces, upgrades)

        assertSame(sets, api.sets)
        assertSame(tiers, api.tiers)
        assertSame(pieces, api.pieces)
        assertSame(upgrades, api.upgrades)
    }
}
