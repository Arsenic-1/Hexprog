package net.arsenic.hexprog.common.casting.actions.spells.transmutation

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
import net.arsenic.hexprog.common.misc.Transmutation
import net.arsenic.hexprog.common.misc.TransmutationType
import net.minecraft.world.entity.item.ItemEntity

object OpApplyTransmutation : SpellAction {
    override val argc = 3

    private const val MAX_SECONDS = 600

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        if (env !is CircleCastEnv) throw MishapNoSpellCircle()

        val target = args.getItemEntity(env.world, 0, argc)
        val typeEntity = args.getItemEntity(env.world, 1, argc)
        val type = TransmutationType.byItem(typeEntity.item.item)
            ?: throw IllegalArgumentException("Invalid transmutation type item")
        val seconds = args.getIntBetween(2, 1, MAX_SECONDS, argc)

        env.assertEntityInRange(target)
        env.assertEntityInRange(typeEntity)

        val minutes = (seconds + 59) / 60

        return SpellAction.Result(
            Spell(target, type, seconds),
            MediaConstants.DUST_UNIT * target.item.count * minutes,
            listOf(ParticleSpray.cloud(target.position().add(0.0, 0.25, 0.0), 1.0)),
        )
    }

    private data class Spell(
        val target: ItemEntity,
        val type: TransmutationType,
        val seconds: Int,
    ) : RenderedSpell {
        override fun cast(env: CastingEnvironment) {
            if (target.isRemoved) return

            val now = env.world.gameTime
            val applied = Transmutation(type, now, now + seconds * 20L, 1.0)
            target.setTransmutations(target.transmutations.with(applied, now))
            target.setExtendedLifetime()
        }
    }
}
