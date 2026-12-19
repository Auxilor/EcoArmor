package wiki.ecohub.ecoarmor.api.tier

/** Every loaded tier. */
interface TiersManager {
    /** Every loaded tier. */
    fun getTiers(): Collection<Tier>

    /** The tier with config id [id]; null when none exists. */
    fun getTier(id: String): Tier?

    /** The tier a piece is on when it has none. */
    val defaultTier: Tier
}
