package net.arsenic.hexprog.common.casting.actions.spells

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv
import at.petrak.hexcasting.api.casting.getIntBetween
import at.petrak.hexcasting.api.casting.getItemEntity
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.circle.MishapNoSpellCircle
import at.petrak.hexcasting.api.misc.MediaConstants
import net.arsenic.hexprog.api.casting.mishaps.MishapInvalidTransmutationItem
import net.arsenic.hexprog.common.lib.HexprogDataComponents
import net.arsenic.hexprog.common.misc.AlchemicalProperties
import net.arsenic.hexprog.common.misc.AlchemicalProperty
import net.arsenic.hexprog.common.misc.AlchemicalPropertyEntry
import net.arsenic.hexprog.common.misc.AlchemyProcess
import net.arsenic.hexprog.common.misc.Value
import net.minecraft.world.entity.item.ItemEntity

object OpApplyTransmutation : TunableSpell(3, argsAbove = 1) {
    private const val MAX_SECONDS = 600

    override fun execute(
        args: List<Iota>,
        env: CastingEnvironment,
        argc: Int,
        tuning: Value?,
    ): SpellAction.Result {
        if (env !is CircleCastEnv) throw MishapNoSpellCircle()

        val target = args.getItemEntity(env.world, 0, argc)
        val catalyst = args.getItemEntity(env.world, 1, argc)
        val seconds = args.getIntBetween(argc - 1, 1, MAX_SECONDS, argc)

        if (target == catalyst) throw MishapInvalidTransmutationItem()

        env.assertEntityInRange(target)
        env.assertEntityInRange(catalyst)

        val recipes = AlchemyCasting.candidates(env, AlchemyProcess.TRANSMUTE, listOf(target), catalyst)
        if (recipes.isEmpty()) throw MishapInvalidTransmutationItem()

        val recipe = AlchemyCasting.select(env, recipes, listOf(target), tuning, catalyst)
        val property = recipe.property.orElse(null)
            ?: return AlchemyCasting.result(recipe, listOf(target), catalyst)

        val minutes = (seconds + 59) / 60

        return SpellAction.Result(
            Spell(target, property, seconds),
            MediaConstants.DUST_UNIT * recipe.dust * target.item.count * minutes,
            listOf(ParticleSpray.cloud(target.position().add(0.0, 0.25, 0.0), 1.0)),
        )
    }

    private data class Spell(
        val target: ItemEntity,
        val property: AlchemicalProperty,
        val seconds: Int,
    ) : RenderedSpell {
        override fun cast(env: CastingEnvironment) {
            if (target.isRemoved) return

            val now = env.world.gameTime
            val applied = AlchemicalPropertyEntry(property, now + seconds * 20L)
            val component = HexprogDataComponents.ALCHEMICAL_PROPERTIES.value

            target.item = target.item.copy().apply {
                set(component, (get(component) ?: AlchemicalProperties()).with(applied, now))
            }
            target.setExtendedLifetime()
        }
    }
}
