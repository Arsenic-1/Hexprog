package net.arsenic.hexprog.common.lib.hex

import at.petrak.hexcasting.api.casting.eval.vm.ImageComponentType
import at.petrak.hexcasting.common.lib.HexRegistries
import at.petrak.hexcasting.common.lib.hex.HexImageComponents
import net.arsenic.hexprog.api.casting.circles.CircleCallStackCodecs
import net.arsenic.hexprog.common.lib.HexprogRegistrar
import net.minecraft.network.codec.ByteBufCodecs

object HexprogImageComponents : HexprogRegistrar<ImageComponentType<*>>(
    HexRegistries.IMAGE_COMPONENT,
    { HexImageComponents.REGISTRY },
) {
    val CALL_STACK = register("circle_call_stack") {
        ImageComponentType(
            CircleCallStackCodecs.CODEC,
            ByteBufCodecs.fromCodecWithRegistries(CircleCallStackCodecs.CODEC),
            false,
        )
    }
}
