package com.willfp.ecoarmor.api.set

import org.bukkit.inventory.EquipmentSlot

enum class ArmorSlot(
    val slot: EquipmentSlot
) {
    HELMET(EquipmentSlot.HEAD),
    CHESTPLATE(EquipmentSlot.CHEST),
    ELYTRA(EquipmentSlot.CHEST),
    LEGGINGS(EquipmentSlot.LEGS),
    BOOTS(EquipmentSlot.FEET)
}
