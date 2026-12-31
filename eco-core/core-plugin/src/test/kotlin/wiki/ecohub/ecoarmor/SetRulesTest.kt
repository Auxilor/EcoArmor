package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.sets.model.SetRules
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SetRulesTest {
    private fun rules(stacked: Boolean) = SetRules(
        setRequirements = 4,
        elytraEnabled = true,
        advancedEffectsAdditive = false,
        stackedPartialSets = stacked,
        fullSetDisablesPartialSet = true
    )

    @Test
    fun `stacked gives every reached`() {
        assertEquals(listOf(2, 3), rules(stacked = true).reachedPartialAmounts(listOf(2, 3, 4), 3))
    }

    @Test
    fun `stacked keeps config order`() {
        assertEquals(listOf(3, 2), rules(stacked = true).reachedPartialAmounts(listOf(3, 2), 3))
    }

    @Test
    fun `unstacked gives highest`() {
        assertEquals(listOf(3), rules(stacked = false).reachedPartialAmounts(listOf(2, 3, 4), 3))
    }

    @Test
    fun `nothing reached`() {
        assertEquals(emptyList<Int>(), rules(stacked = false).reachedPartialAmounts(listOf(2, 3), 1))
    }
}
