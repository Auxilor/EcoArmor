package wiki.ecohub.ecoarmor.api.event

import wiki.ecohub.ecoarmor.api.set.ArmorSet

/** An event about an armor set. */
interface ArmorSetEvent {
    /** The set the event is about. */
    val set: ArmorSet
    /** If the advanced version of the set is involved. */
    val advanced: Boolean
}
