package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.sets.model.WornSets
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class WornSetsTest {
    @Test
    fun `counts with extra pieces`() {
        val counts = WornSets.count(listOf("a", null, "a", "b"), mapOf("b" to 2, "c" to 1))
        assertEquals(mapOf("a" to 2, "b" to 3, "c" to 1), counts)
    }

    @Test
    fun `counts keep worn order`() {
        assertEquals(listOf("b", "a"), WornSets.count(listOf("b", "a", "b"), emptyMap()).keys.toList())
    }

    @Test
    fun `full set is first reached`() {
        val counts = linkedMapOf("a" to 2, "b" to 4, "c" to 4)
        assertEquals("b", WornSets.fullSet(counts) { 4 })
    }

    @Test
    fun `no full set`() {
        assertNull(WornSets.fullSet(mapOf("a" to 3)) { 4 })
    }
}
