package com.willfp.ecoarmor.api.tier

import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier

/** One attribute modifier a tier gives a piece. */
data class TierAttribute(
    val attribute: Attribute,
    val modifier: AttributeModifier
)
