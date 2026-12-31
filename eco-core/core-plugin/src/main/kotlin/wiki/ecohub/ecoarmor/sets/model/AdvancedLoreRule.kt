package wiki.ecohub.ecoarmor.sets.model

/**
 * How an advanced piece's lore is put together from its regular lore, the set's
 * advancedLore and the piece's own advancedLore.
 */
class AdvancedLoreRule(
    /** The piece's advancedLore replaces the set's instead of being added to it. */
    val replace: Boolean,
    /** When both are shown, the piece's advancedLore comes first. */
    val pieceFirst: Boolean,
    /** Advanced pieces show only their advanced lore. */
    val advancedOnly: Boolean
) {
    fun compose(regularLore: List<String>, setLore: List<String>, pieceLore: List<String>): List<String> {
        val advancedLore = when {
            pieceLore.isEmpty() -> setLore
            replace -> pieceLore
            pieceFirst -> pieceLore + setLore
            else -> setLore + pieceLore
        }

        return if (advancedOnly) advancedLore else regularLore + advancedLore
    }
}
