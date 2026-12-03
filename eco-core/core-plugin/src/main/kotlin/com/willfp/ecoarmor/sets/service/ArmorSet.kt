package com.willfp.ecoarmor.sets.service

import com.willfp.ecoarmor.api.set.ArmorSet as ArmorSetApi
import com.willfp.ecoarmor.sets.model.SetRules

/** One loaded armor set config. */
class ArmorSet(
    override val id: String,
    val rules: SetRules,
    val holders: SetHolders,
    val pieces: SetPieces,
    val sounds: SetSounds
) : ArmorSetApi {
    override val setRequirements: Int
        get() = rules.setRequirements

    override val elytraEnabled: Boolean
        get() = rules.elytraEnabled

    override fun equals(other: Any?): Boolean = other is ArmorSet && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "ArmorSet{$id}"
}
