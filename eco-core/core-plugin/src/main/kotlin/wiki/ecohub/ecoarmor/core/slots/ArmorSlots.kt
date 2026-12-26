package wiki.ecohub.ecoarmor.core.slots

import wiki.ecohub.ecoarmor.api.set.ArmorSlot
import org.bukkit.inventory.EquipmentSlotGroup
import org.bukkit.inventory.ItemStack

/** Which armor slot an item or a config name is for. */
object ArmorSlots {
    fun fromItem(itemStack: ItemStack?): ArmorSlot? = itemStack?.let { fromName(it.type.name) }

    fun fromName(name: String): ArmorSlot? = when {
        name.contains("HELMET", true) || name.contains("HEAD", true) ||
            name.contains("SKULL", true) || name.contains("PUMPKIN", true) -> ArmorSlot.HELMET
        name.contains("CHESTPLATE", true) -> ArmorSlot.CHESTPLATE
        name.contains("ELYTRA", true) -> ArmorSlot.ELYTRA
        name.contains("LEGGINGS", true) -> ArmorSlot.LEGGINGS
        name.contains("BOOTS", true) -> ArmorSlot.BOOTS
        else -> null
    }
}

/** The slot group attribute modifiers for this slot apply in. */
val ArmorSlot.slotGroup: EquipmentSlotGroup
    get() = when (this) {
        ArmorSlot.HELMET -> EquipmentSlotGroup.HEAD
        ArmorSlot.CHESTPLATE, ArmorSlot.ELYTRA -> EquipmentSlotGroup.CHEST
        ArmorSlot.LEGGINGS -> EquipmentSlotGroup.LEGS
        ArmorSlot.BOOTS -> EquipmentSlotGroup.FEET
    }
