package net.arsenic.hexprog.common.casting.actions.spells.transmutation

import net.arsenic.hexprog.common.lib.HexprogDataComponents
import net.arsenic.hexprog.common.misc.Transmutations
import net.minecraft.world.entity.item.ItemEntity

internal val ItemEntity.transmutations: Transmutations
    get() = item.get(HexprogDataComponents.TRANSMUTATIONS.value) ?: Transmutations()

internal fun ItemEntity.setTransmutations(value: Transmutations) {
    val type = HexprogDataComponents.TRANSMUTATIONS.value
    val stack = item.copy()
    if (value.entries.isEmpty()) stack.remove(type) else stack.set(type, value)
    item = stack
}
