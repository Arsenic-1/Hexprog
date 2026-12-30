package net.arsenic.hexprog.api.casting.circles

import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction

typealias HexCircleCallStack = CircleCallStack<BlockPos, Direction, CastingImage>

object CircleCallStackCodecs {
    private val FRAME: Codec<CircleFrame<BlockPos, Direction, CastingImage>> =
        RecordCodecBuilder.create { instance ->
            instance.group(
                BlockPos.CODEC.fieldOf("site").forGetter { it.site },
                Direction.CODEC.fieldOf("called_from").forGetter { it.calledFrom },
                Codec.lazyInitialized { CastingImage.CODEC }.fieldOf("image").forGetter { it.context },
            ).apply(instance) { site, calledFrom, image -> CircleFrame(site, calledFrom, image) }
        }

    val CODEC: Codec<HexCircleCallStack> =
        FRAME.listOf().xmap({ CircleCallStack(it) }, { it.frames })
}
