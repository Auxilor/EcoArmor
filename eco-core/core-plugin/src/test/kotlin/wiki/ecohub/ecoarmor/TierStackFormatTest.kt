package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.tiers.model.TierStackFormat
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TierStackFormatTest {
    private val applied = listOf("ancient", "ancient", "mythic", "ancient")

    private fun format(format: TierStackFormat) =
        format.format(applied, ", ", { it.uppercase() }, { "N$it" })

    @Test
    fun `none lists every tier`() {
        assertEquals("ANCIENT, ANCIENT, MYTHIC, ANCIENT", format(TierStackFormat.NONE))
    }

    @Test
    fun `multiple collapses repeats`() {
        assertEquals("3x ANCIENT, MYTHIC", format(TierStackFormat.MULTIPLE))
    }

    @Test
    fun `numeral collapses repeats`() {
        assertEquals("ANCIENT N3, MYTHIC", format(TierStackFormat.NUMERAL))
    }

    @Test
    fun `unknown name is none`() {
        assertEquals(TierStackFormat.NONE, TierStackFormat.from("something"))
        assertEquals(TierStackFormat.NUMERAL, TierStackFormat.from("Numeral"))
    }
}
