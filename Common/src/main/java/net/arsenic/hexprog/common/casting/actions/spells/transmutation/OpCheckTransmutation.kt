package net.arsenic.hexprog.common.casting.actions.spells.transmutation

import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getItemEntity
import at.petrak.hexcasting.api.casting.getPositiveIntUnderInclusive
import at.petrak.hexcasting.api.casting.iota.Iota
import net.arsenic.hexprog.common.misc.TransmutationType

object OpCheckTransmutation : ConstMediaAction {
    override val argc = 2

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val target = args.getItemEntity(env.world, 0, argc)
        val type = TransmutationType.entries[
            args.getPositiveIntUnderInclusive(1, TransmutationType.entries.size - 1, argc),
        ]
        env.assertEntityInRange(target)

        val data = target.transmutations
        val active = data.withoutExpired(env.world.gameTime)
        if (active != data) target.setTransmutations(active)
        return active.entries.any { it.type == type }.asActionResult
    }
}
