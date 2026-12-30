package net.arsenic.hexprog.common.misc

import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec

object TransmutationCodecs {
    private val TYPE: Codec<TransmutationType> = Codec.STRING.comapFlatMap(
        { id ->
            TransmutationType.byId(id)?.let { DataResult.success(it) }
                ?: DataResult.error { "Unknown transmutation type: $id" }
        },
        { it.id },
    )

    private val ENTRY: Codec<Transmutation> = RecordCodecBuilder.create { instance ->
        instance.group(
            TYPE.fieldOf("type").forGetter { it.type },
            Codec.LONG.fieldOf("applied").forGetter { it.appliedAt },
            Codec.LONG.fieldOf("expires").forGetter { it.expiresAt },
            Codec.DOUBLE.optionalFieldOf("potency", 1.0).forGetter { it.potency },
        ).apply(instance, ::Transmutation)
    }

    val CODEC: Codec<Transmutations> = ENTRY.listOf().xmap(::Transmutations) { it.entries }

    val STREAM_CODEC: StreamCodec<RegistryFriendlyByteBuf, Transmutations> =
        ByteBufCodecs.fromCodecWithRegistries(CODEC)
}
