package wiki.ecohub.ecoarmor

import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import wiki.ecohub.ecoarmor.core.slots.ArmorSlots
import wiki.ecohub.ecoarmor.core.slots.slotGroup
import org.bukkit.inventory.EquipmentSlotGroup
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class ArmorSlotsTest {
    @Test
    fun `material names map to slots`() {
        assertEquals(ArmorSlot.HELMET, ArmorSlots.fromName("DIAMOND_HELMET"))
        assertEquals(ArmorSlot.HELMET, ArmorSlots.fromName("CARVED_PUMPKIN"))
        assertEquals(ArmorSlot.CHESTPLATE, ArmorSlots.fromName("NETHERITE_CHESTPLATE"))
        assertEquals(ArmorSlot.ELYTRA, ArmorSlots.fromName("ELYTRA"))
        assertEquals(ArmorSlot.LEGGINGS, ArmorSlots.fromName("leggings"))
        assertEquals(ArmorSlot.BOOTS, ArmorSlots.fromName("IRON_BOOTS"))
    }

    @Test
    fun `other names have no slot`() {
        assertNull(ArmorSlots.fromName("DIAMOND_SWORD"))
        assertNull(ArmorSlots.fromItem(null))
    }

    @Test
    fun `elytra uses chest group`() {
        assertEquals(EquipmentSlotGroup.CHEST, ArmorSlot.ELYTRA.slotGroup)
        assertEquals(EquipmentSlotGroup.FEET, ArmorSlot.BOOTS.slotGroup)
    }
}
