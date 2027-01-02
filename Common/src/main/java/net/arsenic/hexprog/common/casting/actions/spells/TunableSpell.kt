package net.arsenic.hexprog.common.casting.actions.spells

import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.iota.Iota
import net.arsenic.hexprog.common.misc.Value

abstract class TunableSpell(
    private val baseArgc: Int,
    private val argsAbove: Int = 0,
) : Action {
    protected abstract fun execute(
        args: List<Iota>,
        env: CastingEnvironment,
        argc: Int,
        tuning: Value?,
    ): SpellAction.Result

    override fun operate(
        env: CastingEnvironment,
        image: CastingImage,
        continuation: SpellContinuation,
    ): OperationResult {
        val stack = image.stack
        val tuned = stack.size > argsAbove &&
            AlchemyCasting.toValue(stack[stack.size - 1 - argsAbove]) != null
        val count = if (tuned) baseArgc + 1 else baseArgc

        val spell = object : SpellAction {
            override val argc = count

            override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
                val tuning = if (tuned) AlchemyCasting.toValue(args[count - 1 - argsAbove]) else null
                return this@TunableSpell.execute(args, env, count, tuning)
            }
        }
        return spell.operate(env, image, continuation)
    }
}
