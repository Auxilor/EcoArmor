package wiki.ecohub.ecoarmor.sets.model

/** Counting worn pieces per set. */
object WornSets {
    /**
     * Counts the pieces of each set, in the order they are first worn, then adds [extra] pieces.
     *
     * @param T The set type.
     * @param wornSets The set of each worn piece, null for a piece in no set.
     * @param extra The extra pieces of each set.
     */
    fun <T : Any> count(wornSets: List<T?>, extra: Map<T, Int>): Map<T, Int> {
        val counts = wornSets.filterNotNull().groupingBy { it }.eachCountTo(LinkedHashMap())
        for ((set, amount) in extra) {
            counts.merge(set, amount, Int::plus)
        }
        return counts
    }

    /** The first set worn with at least [requirement] pieces. */
    fun <T : Any> fullSet(counts: Map<T, Int>, requirement: (T) -> Int): T? =
        counts.entries.firstOrNull { (set, count) -> count >= requirement(set) }?.key
}
