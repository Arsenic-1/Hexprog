package net.arsenic.hexprog.common.casting.actions.debug

import at.petrak.hexcasting.api.casting.*
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadCaster
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer

object OpPrintSignature : ConstMediaAction {
    override val argc = 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val pattern = args.getPattern(0, argc)
        val player = env.castingEntity as? ServerPlayer
            ?: throw MishapBadCaster()

        val text = "${pattern.orientation} ${pattern.signature}"
        player.displayClientMessage(Component.literal(text), false)
        return emptyList()
    }
}
