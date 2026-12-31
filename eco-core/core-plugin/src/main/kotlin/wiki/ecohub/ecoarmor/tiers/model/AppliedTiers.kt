package wiki.ecohub.ecoarmor.tiers.model

/** The stored list of tiers on a piece. */
object AppliedTiers {
    /**
     * The ids of every tier on a piece, oldest first.
     *
     * @param stacked The stored additive list, or null if no additive tier was applied.
     * @param single The stored current tier, or null if none.
     */
    fun parse(stacked: String?, single: String?): List<String> = when {
        stacked != null -> stacked.split(",").filter { it.isNotBlank() }
        single != null -> listOf(single)
        else -> emptyList()
    }

    fun serialize(ids: List<String>): String = ids.joinToString(",")
}
