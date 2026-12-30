package net.arsenic.hexprog.api.casting.mishaps.circle

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import net.minecraft.core.BlockPos
import net.minecraft.network.chat.Component

class MishapCircleNesting(val reason: String, val pos: BlockPos) : CircleMishap() {
    override fun errorMessage(env: CastingEnvironment, errorCtx: Context): Component =
        error("hexprog.circle.$reason", pos.toShortString())
}
