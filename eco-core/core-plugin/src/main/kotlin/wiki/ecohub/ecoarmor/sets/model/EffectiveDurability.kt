package wiki.ecohub.ecoarmor.sets.model

/** Effective durability: a piece loses durability less often, as if it had more. */
object EffectiveDurability {
    /**
     * @param effectiveDurability The durability the piece acts as if it had.
     * @param maxDurability The item type's real durability.
     * @param roll A random number from 0 to 1.
     * @return If the durability loss is skipped.
     */
    fun skipsDamage(effectiveDurability: Int, maxDurability: Int, roll: Double): Boolean {
        if (effectiveDurability <= 0 || maxDurability <= 0) {
            return false
        }

        val chance = 1 / (effectiveDurability.toDouble() / maxDurability)
        return roll > chance
    }
}
