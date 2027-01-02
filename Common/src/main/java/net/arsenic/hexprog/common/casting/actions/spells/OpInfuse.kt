package net.arsenic.hexprog.common.casting.actions.spells

import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadItem
import net.arsenic.hexprog.common.lib.HexprogDataComponents
import net.arsenic.hexprog.common.misc.AlchemyProcess
import net.arsenic.hexprog.common.misc.Value

object OpInfuse : TunableSpell(2) {
    override fun execute(
        args: List<Iota>,
        env: CastingEnvironment,
        argc: Int,
        tuning: Value?,
    ): SpellAction.Result {
        val transmuted = AlchemyCasting.itemList(args, env, 0, argc)
        val others = AlchemyCasting.itemList(args, env, 1, argc)

        val now = env.world.gameTime
        for (target in transmuted) {
            val active = target.item.get(HexprogDataComponents.ALCHEMICAL_PROPERTIES.value)?.active(now)
            if (active.isNullOrEmpty()) throw MishapBadItem.of(target, "hexprog.transmuted")
        }

        return AlchemyCasting.craft(env, AlchemyProcess.INFUSE, transmuted + others, tuning)
    }
}
