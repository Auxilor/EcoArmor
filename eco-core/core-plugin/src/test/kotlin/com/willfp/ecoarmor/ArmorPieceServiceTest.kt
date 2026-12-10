package com.willfp.ecoarmor

import com.willfp.ecoarmor.api.set.ArmorSlot
import com.willfp.ecoarmor.sets.service.AdvancementService
import com.willfp.ecoarmor.sets.service.ArmorPieceService
import com.willfp.ecoarmor.sets.service.ArmorSet
import com.willfp.ecoarmor.sets.service.ArmorSetService
import com.willfp.ecoarmor.sets.service.PieceStore
import com.willfp.ecoarmor.tiers.service.Tier
import com.willfp.ecoarmor.tiers.service.TierService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ArmorPieceServiceTest {
    private val pieces = mockk<PieceStore>(relaxed = true)
    private val sets = mockk<ArmorSetService>()
    private val tiers = mockk<TierService>(relaxed = true)
    private val advancement = mockk<AdvancementService>()
    private val service = ArmorPieceService(pieces, sets, tiers, advancement)

    private val built = mockk<ItemStack>()
    private val copy = mockk<ItemStack>()
    private val set = mockk<ArmorSet> {
        every { id } returns "reaper"
        every { pieces.item(ArmorSlot.HELMET, advanced = false) } returns built
        every { pieces.defaultTierId(ArmorSlot.HELMET) } returns "iron"
    }

    init {
        every { sets.getSet("reaper") } returns set
        every { built.clone() } returns copy
    }

    @Test
    fun `piece is a copy on default`() {
        val iron = mockk<Tier>()
        every { tiers.findOrDefault("iron") } returns iron

        assertSame(copy, service.createPiece(set, ArmorSlot.HELMET, advanced = false))
        verify { tiers.setTier(copy, iron) }
    }

    @Test
    fun `non piece not advanced`() {
        val item = mockk<ItemStack>()
        every { pieces.setOf(item) } returns null

        service.setAdvanced(item, advanced = true)

        verify(exactly = 0) { pieces.setAdvanced(any(), any()) }
    }

    @Test
    fun `shard is a copy`() {
        val shard = mockk<ItemStack>()
        every { set.pieces.shard } returns shard
        every { shard.clone() } returns copy

        assertSame(copy, service.createShard(set))
    }

    @Test
    fun `reads delegate to store`() {
        val item = mockk<ItemStack>()
        every { pieces.setOf(item) } returns set
        every { pieces.shardSetOf(item) } returns set
        every { pieces.isAdvanced(item) } returns true

        assertSame(set, service.getSet(item))
        assertSame(set, service.getShardSet(item))
        assertTrue(service.isAdvanced(item))
    }

    @Test
    fun `advance uses advancement`() {
        val player = mockk<Player>()
        every { advancement.advance(player, built) } returns true

        assertTrue(service.advance(player, built))
    }

    @Test
    fun `slot comes from material`() {
        val item = mockk<ItemStack> {
            every { type } returns Material.DIAMOND_BOOTS
        }

        assertSame(ArmorSlot.BOOTS, service.getSlot(item))
    }
}
