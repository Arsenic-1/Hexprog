package net.arsenic.hexprog.api.casting.mishaps.circle

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import net.minecraft.network.chat.Component

class MishapNoParentCircle : CircleMishap() {
    override fun errorMessage(env: CastingEnvironment, errorCtx: Context): Component =
        error("hexprog.no_parent_circle")
}
