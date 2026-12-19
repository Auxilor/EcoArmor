package wiki.ecohub.ecoarmor.api.tier

import org.bukkit.attribute.Attribute
import org.bukkit.attribute.AttributeModifier

/** One attribute modifier a tier gives a piece. */
data class TierAttribute(
    /** The attribute modified. */
    val attribute: Attribute,
    /** The modifier applied. */
    val modifier: AttributeModifier
)
