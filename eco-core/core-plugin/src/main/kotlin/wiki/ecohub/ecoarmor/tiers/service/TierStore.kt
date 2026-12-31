package wiki.ecohub.ecoarmor.tiers.service

import wiki.ecohub.ecoarmor.core.persistence.ArmorItemKeys
import wiki.ecohub.ecoarmor.tiers.model.AppliedTiers
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.persistence.PersistentDataType

/** Reads and writes the tier data stored on pieces and crystals. */
class TierStore(private val keys: ArmorItemKeys) {
    fun crystalTierId(item: ItemStack): String? = item.itemMeta?.let { crystalTierId(it) }

    fun crystalTierId(meta: ItemMeta): String? =
        meta.persistentDataContainer.get(keys.crystal, PersistentDataType.STRING)

    /** The stored tier id, which is only meaningful on a set piece. */
    fun tierId(meta: ItemMeta): String? = meta.persistentDataContainer.get(keys.tier, PersistentDataType.STRING)

    fun appliedTierIds(meta: ItemMeta): List<String> = AppliedTiers.parse(
        stacked = meta.persistentDataContainer.get(keys.appliedTiers, PersistentDataType.STRING),
        single = tierId(meta)
    )

    /** If the item carries a set id, whether or not that set is still loaded. */
    fun hasSetKey(meta: ItemMeta): Boolean = meta.persistentDataContainer.has(keys.set, PersistentDataType.STRING)

    /** Writes the current tier id, on set pieces only. */
    fun writeTierId(meta: ItemMeta, tierId: String) {
        if (!hasSetKey(meta)) {
            return
        }
        meta.persistentDataContainer.set(keys.tier, PersistentDataType.STRING, tierId)
    }

    fun writeAppliedTierIds(meta: ItemMeta, ids: List<String>) {
        meta.persistentDataContainer.set(keys.appliedTiers, PersistentDataType.STRING, AppliedTiers.serialize(ids))
    }

    fun clearAppliedTierIds(meta: ItemMeta) {
        meta.persistentDataContainer.remove(keys.appliedTiers)
    }

    fun writeCrystalTierId(meta: ItemMeta, tierId: String) {
        meta.persistentDataContainer.set(keys.crystal, PersistentDataType.STRING, tierId)
    }
}
