package wiki.ecohub.ecoarmor.sets.service

import wiki.ecohub.game.sound.AbstractPlayableSound

/** The sounds a set plays; null when not configured. */
class SetSounds(
    val equip: AbstractPlayableSound<*>?,
    val advancedEquip: AbstractPlayableSound<*>?,
    val unequip: AbstractPlayableSound<*>?
)
