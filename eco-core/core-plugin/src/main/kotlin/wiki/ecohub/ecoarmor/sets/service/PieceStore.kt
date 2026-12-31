package wiki.ecohub.ecoarmor.sets.service

import wiki.ecohub.ecoarmor.core.persistence.ArmorItemKeys
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ItemMeta
import org.bukkit.persistence.PersistentDataType

/** Reads and writes the set data stored on pieces and shards. */
class PieceStore(
    private val keys: ArmorItemKeys,
    private val findSet: (String) -> ArmorSet?
) {
    fun setOf(item: ItemStack): ArmorSet? = item.itemMeta?.let { setOf(it) }

    fun setOf(meta: ItemMeta): ArmorSet? =
        meta.persistentDataContainer.get(keys.set, PersistentDataType.STRING)?.let(findSet)

    fun isAdvanced(item: ItemStack): Boolean = item.itemMeta?.let { isAdvanced(it) } == true

    fun isAdvanced(meta: ItemMeta): Boolean =
        meta.persistentDataContainer.get(keys.advanced, PersistentDataType.INTEGER) == 1

    fun setAdvanced(item: ItemStack, advanced: Boolean) {
        val meta = item.itemMeta ?: return
        meta.persistentDataContainer.set(keys.advanced, PersistentDataType.INTEGER, if (advanced) 1 else 0)
        item.itemMeta = meta
    }

    fun shardSetOf(item: ItemStack): ArmorSet? = item.itemMeta?.let { shardSetOf(it) }

    fun shardSetOf(meta: ItemMeta): ArmorSet? =
        meta.persistentDataContainer.get(keys.shard, PersistentDataType.STRING)?.let(findSet)

    fun effectiveDurability(meta: ItemMeta): Int? =
        meta.persistentDataContainer.get(keys.effectiveDurability, PersistentDataType.INTEGER)
}
