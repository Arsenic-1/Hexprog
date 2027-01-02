package net.arsenic.hexprog.common.casting.actions.spells

import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getItemEntity
import at.petrak.hexcasting.api.casting.iota.Iota
import net.arsenic.hexprog.common.misc.AlchemyProcess
import net.arsenic.hexprog.common.misc.Value

object OpDistillation : TunableSpell(1) {
    override fun execute(args: List<Iota>, env: CastingEnvironment, argc: Int, tuning: Value?): SpellAction.Result {
        val target = args.getItemEntity(env.world, 0, argc)
        return AlchemyCasting.craft(env, AlchemyProcess.DISTILLATION, listOf(target), tuning)
    }
}
