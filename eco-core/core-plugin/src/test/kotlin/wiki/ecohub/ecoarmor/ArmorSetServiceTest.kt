package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.sets.service.ArmorSet
import wiki.ecohub.ecoarmor.sets.service.ArmorSetService
import wiki.ecohub.ecoarmor.sets.service.CountedPieceService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.entity.LivingEntity
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ArmorSetServiceTest {
    @Test
    fun `counted pieces from effect`() {
        val entity = mockk<LivingEntity>()
        val set = mockk<ArmorSet>()
        val counted = mockk<CountedPieceService> {
            every { extraPieces(entity, advancedOnly = true) } returns mapOf(set to 2)
        }
        val service = ArmorSetService(mockk(), mockk(), counted)

        assertEquals(mapOf(set to 2), service.getCountedPieces(entity, advancedOnly = true))
    }
}
