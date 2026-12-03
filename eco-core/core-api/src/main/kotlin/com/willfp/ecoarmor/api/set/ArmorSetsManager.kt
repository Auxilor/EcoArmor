package com.willfp.ecoarmor.api.set

interface ArmorSetsManager {
    fun getSets(): Collection<ArmorSet>

    fun getSet(id: String): ArmorSet?
}
