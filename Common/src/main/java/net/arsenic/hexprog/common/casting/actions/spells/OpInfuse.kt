package net.arsenic.hexprog.common.casting.actions.spells

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getItemEntity
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadItem
import at.petrak.hexcasting.api.misc.MediaConstants
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items

object OpInfuse : SpellAction {
    override val argc = 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val target = args.getItemEntity(env.world, 0, argc)
        env.assertEntityInRange(target)
        if (!target.item.`is`(Items.AMETHYST_SHARD)) {
            throw MishapBadItem.of(target, "amethyst shard")
        }

        return SpellAction.Result(
            Spell(target),
            MediaConstants.DUST_UNIT * 10,
            listOf(ParticleSpray.cloud(target.position().add(0.0, target.eyeHeight / 2.0, 0.0), 1.0))
        )
    }

    private data class Spell(val target: ItemEntity) : RenderedSpell {
        override fun cast(env: CastingEnvironment) {
            val result = BuiltInRegistries.ITEM.get(
                ResourceLocation.parse("minecraft:iron_ingot"))
            target.item.shrink(1)
            if (target.item.isEmpty) target.discard()
            env.world.addFreshEntity(ItemEntity(
                env.world, target.x, target.y, target.z, ItemStack(result)))
        }
    }
}
