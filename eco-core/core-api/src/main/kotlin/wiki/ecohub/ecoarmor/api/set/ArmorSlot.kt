package wiki.ecohub.ecoarmor.api.set

import org.bukkit.inventory.EquipmentSlot

/**
 * An armor slot a set piece can go in.
 *
 * @property slot The equipment slot the piece is worn in.
 */
enum class ArmorSlot(
    val slot: EquipmentSlot
) {
    /** The helmet. */
    HELMET(EquipmentSlot.HEAD),
    /** The chestplate. */
    CHESTPLATE(EquipmentSlot.CHEST),
    /** The elytra, worn in the chest slot. */
    ELYTRA(EquipmentSlot.CHEST),
    /** The leggings. */
    LEGGINGS(EquipmentSlot.LEGS),
    /** The boots. */
    BOOTS(EquipmentSlot.FEET)
}
