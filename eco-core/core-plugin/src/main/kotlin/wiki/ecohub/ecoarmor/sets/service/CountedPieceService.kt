package wiki.ecohub.ecoarmor.sets.service

import org.bukkit.entity.LivingEntity
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** The set pieces entities count as wearing from the count_toward_set effect. */
class CountedPieceService(private val findSet: (String) -> ArmorSet?) {
    private class CountedPiece(val setId: String, val amount: Int, val advanced: Boolean)

    private val pieces = ConcurrentHashMap<UUID, MutableMap<UUID, CountedPiece>>()

    /**
     * Get the extra set pieces an entity counts as having.
     *
     * @param entity The entity.
     * @param advancedOnly If only pieces that count towards the advanced set should be included.
     * @return The sets mapped to their extra piece count.
     */
    fun extraPieces(entity: LivingEntity, advancedOnly: Boolean = false): Map<ArmorSet, Int> {
        val entityPieces = pieces[entity.uniqueId] ?: return emptyMap()
        val extraPieces = mutableMapOf<ArmorSet, Int>()

        for (piece in entityPieces.values.filter { !advancedOnly || it.advanced }) {
            findSet(piece.setId)?.let { set -> extraPieces.merge(set, piece.amount, Int::plus) }
        }

        return extraPieces
    }

    /** Records one active count_toward_set effect, keyed by the effect's own id. */
    fun add(entity: UUID, effect: UUID, setId: String, amount: Int, advanced: Boolean) {
        pieces.computeIfAbsent(entity) { ConcurrentHashMap() }[effect] = CountedPiece(setId, amount, advanced)
    }

    /** @return False when the effect was not recorded. */
    fun remove(entity: UUID, effect: UUID): Boolean {
        val entityPieces = pieces[entity]
        val removed = entityPieces?.remove(effect) != null

        if (removed && entityPieces.isEmpty()) {
            pieces.remove(entity)
        }

        return removed
    }
}
