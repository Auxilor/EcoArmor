package wiki.ecohub.ecoarmor.tiers.model

/** How the %tier% placeholder shows a piece with several additive tiers on it. */
enum class TierStackFormat {
    /** Every application, e.g. `ANCIENT, ANCIENT, ANCIENT`. */
    NONE,

    /** Repeats collapsed, e.g. `3x ANCIENT`. */
    MULTIPLE,

    /** Repeats collapsed with a numeral, e.g. `ANCIENT III`. */
    NUMERAL;

    fun <T> format(applied: List<T>, separator: String, name: (T) -> String, numeral: (Int) -> String): String {
        if (this == NONE) {
            return applied.joinToString(separator) { name(it) }
        }

        val counts = applied.groupingBy { it }.eachCount()
        return applied.distinct().joinToString(separator) { tier ->
            val count = counts.getValue(tier)
            when {
                count <= 1 -> name(tier)
                this == MULTIPLE -> "${count}x ${name(tier)}"
                else -> "${name(tier)} ${numeral(count)}"
            }
        }
    }

    companion object {
        fun from(name: String): TierStackFormat = when (name.lowercase()) {
            "multiple" -> MULTIPLE
            "numeral" -> NUMERAL
            else -> NONE
        }
    }
}
