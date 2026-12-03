package com.willfp.ecoarmor.api.event

import com.willfp.ecoarmor.api.set.ArmorSet

interface ArmorSetEvent {
    val set: ArmorSet
    val advanced: Boolean
}
