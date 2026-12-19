package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.sets.model.AdvancedLoreRule
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AdvancedLoreRuleTest {
    private val regular = listOf("regular")
    private val set = listOf("set")
    private val piece = listOf("piece")

    @Test
    fun `set lore without piece lore`() {
        val rule = AdvancedLoreRule(replace = true, pieceFirst = true, advancedOnly = false)
        assertEquals(
            listOf("regular", "set"),
            rule.compose(regularLore = regular, setLore = set, pieceLore = emptyList())
        )
    }

    @Test
    fun `piece replaces set lore`() {
        val rule = AdvancedLoreRule(replace = true, pieceFirst = false, advancedOnly = false)
        assertEquals(listOf("regular", "piece"), rule.compose(regularLore = regular, setLore = set, pieceLore = piece))
    }

    @Test
    fun `piece lore first`() {
        val rule = AdvancedLoreRule(replace = false, pieceFirst = true, advancedOnly = false)
        assertEquals(
            listOf("regular", "piece", "set"),
            rule.compose(regularLore = regular, setLore = set, pieceLore = piece)
        )
    }

    @Test
    fun `set lore first`() {
        val rule = AdvancedLoreRule(replace = false, pieceFirst = false, advancedOnly = false)
        assertEquals(
            listOf("regular", "set", "piece"),
            rule.compose(regularLore = regular, setLore = set, pieceLore = piece)
        )
    }

    @Test
    fun `advanced only drops regular`() {
        val rule = AdvancedLoreRule(replace = false, pieceFirst = false, advancedOnly = true)
        assertEquals(listOf("set", "piece"), rule.compose(regularLore = regular, setLore = set, pieceLore = piece))
    }
}
