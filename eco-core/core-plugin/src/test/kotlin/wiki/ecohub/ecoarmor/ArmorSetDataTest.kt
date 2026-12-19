package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import wiki.ecohub.ecoarmor.sets.model.SetRules
import wiki.ecohub.ecoarmor.sets.service.ArmorSet
import wiki.ecohub.ecoarmor.sets.service.SetHolders
import wiki.ecohub.ecoarmor.sets.service.SetPieces
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.ecoarmor.api.set.ArmorSet as ArmorSetApi

class ArmorSetDataTest {
    private val holders = mockk<SetHolders> {
        every { partial } returns mapOf(3 to mockk(), 2 to mockk())
    }
    private val pieces = mockk<SetPieces> {
        every { defaultTierId(ArmorSlot.BOOTS) } returns "iron"
        every { lore(ArmorSlot.BOOTS, advanced = true) } returns listOf("%tier%")
    }

    private val set: ArmorSetApi = ArmorSet(
        id = "reaper",
        rules = SetRules(
            setRequirements = 4,
            elytraEnabled = false,
            advancedEffectsAdditive = true,
            stackedPartialSets = true,
            fullSetDisablesPartialSet = false
        ),
        holders = holders,
        pieces = pieces,
        sounds = mockk()
    )

    @Test
    fun `rules are exposed`() {
        assertTrue(set.advancedEffectsAdditive)
        assertTrue(set.partialSetsStack)
        assertFalse(set.fullSetDisablesPartialSet)
    }

    @Test
    fun `partial amounts keep order`() {
        assertEquals(listOf(3, 2), set.partialAmounts)
    }

    @Test
    fun `piece data is exposed`() {
        assertEquals("iron", set.getDefaultTierId(ArmorSlot.BOOTS))
        assertEquals(listOf("%tier%"), set.getLore(ArmorSlot.BOOTS, advanced = true))
    }
}
