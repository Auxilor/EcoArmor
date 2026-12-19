package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.tiers.model.AppliedTiers
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AppliedTiersTest {
    @Test
    fun `stacked list wins`() {
        assertEquals(listOf("a", "a", "b"), AppliedTiers.parse(stacked = "a,a,,b", single = "b"))
    }

    @Test
    fun `single tier`() {
        assertEquals(listOf("b"), AppliedTiers.parse(stacked = null, single = "b"))
    }

    @Test
    fun `no tier`() {
        assertEquals(emptyList<String>(), AppliedTiers.parse(stacked = null, single = null))
    }

    @Test
    fun `serialize round trip`() {
        assertEquals(
            listOf("a", "b"),
            AppliedTiers.parse(stacked = AppliedTiers.serialize(listOf("a", "b")), single = null)
        )
    }
}
