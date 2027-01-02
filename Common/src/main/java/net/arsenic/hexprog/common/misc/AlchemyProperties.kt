package net.arsenic.hexprog.common.misc

import com.mojang.serialization.Codec
import com.mojang.serialization.DataResult
import com.mojang.serialization.codecs.RecordCodecBuilder
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec

enum class AlchemicalProperty(val id: String) {
    EXTRACORPOREALITY("extracorporeality"),
    INTELLIGENIC("intelligenic"),

    PYROKINETIC("pyrokinetic"),
    VOLATILITY("volatility"),

    AEROKINETIC("aerokinetic"),
    STABILITY("stability"),

    CONDUCTIVITY("conductivity"),
    TRANSMISSIVE("transmissive"),
    RESONATING("resonating"),
    REVERBERATING("reverberating"),

    ENTROPIC("entropic"),
    SPATIALITY("spatiality"),

    AURIC("auric"),
    PURITY("purity"),

    FERROUS("ferrous"),
    SIDERITIC("sideritic"),

    LONGEVITY("longevity"),
    METALLOIDIC("metalloidic");

    companion object {
        private val BY_ID: Map<String, AlchemicalProperty> = entries.associateBy { it.id }

        fun byId(id: String): AlchemicalProperty? = BY_ID[id]

        val CODEC: Codec<AlchemicalProperty> = Codec.STRING.comapFlatMap(
            { id ->
                byId(id)?.let { DataResult.success(it) }
                    ?: DataResult.error { "Unknown alchemical property: $id" }
            },
            { it.id },
        )
    }
}

data class AlchemicalPropertyEntry(
    val property: AlchemicalProperty,
    val expiresAt: Long,
) {
    fun isActive(now: Long): Boolean = now < expiresAt

    companion object {
        val CODEC: Codec<AlchemicalPropertyEntry> =
            RecordCodecBuilder.create { instance ->
                instance.group(
                    AlchemicalProperty.CODEC.fieldOf("property")
                        .forGetter { it.property },
                    Codec.LONG.fieldOf("expires_at")
                        .forGetter { it.expiresAt },
                ).apply(instance, ::AlchemicalPropertyEntry)
            }
    }
}

data class AlchemicalProperties(
    val entries: List<AlchemicalPropertyEntry> = emptyList(),
) {
    fun active(now: Long): List<AlchemicalPropertyEntry> =
        entries.filter { it.isActive(now) }

    fun has(property: AlchemicalProperty, now: Long): Boolean =
        entries.any { it.property == property && it.isActive(now) }

    fun get(
        property: AlchemicalProperty,
        now: Long,
    ): AlchemicalPropertyEntry? =
        entries.firstOrNull {
            it.property == property && it.isActive(now)
        }

    fun withoutExpired(now: Long) =
        AlchemicalProperties(active(now))

    fun with(
        added: AlchemicalPropertyEntry,
        now: Long,
    ) = AlchemicalProperties(
        (
            active(now).filterNot { it.property == added.property } + added
        ).takeLast(MAX_ENTRIES),
    )

    fun without(
        property: AlchemicalProperty,
        now: Long,
    ) = AlchemicalProperties(
        active(now).filterNot { it.property == property },
    )

    companion object {
        val MAX_ENTRIES = AlchemicalProperty.entries.size

        val CODEC: Codec<AlchemicalProperties> =
            AlchemicalPropertyEntry.CODEC.listOf()
                .xmap(
                    { AlchemicalProperties(it) },
                    { it.entries },
                )

        val STREAM_CODEC: StreamCodec<
            RegistryFriendlyByteBuf,
            AlchemicalProperties,
        > = ByteBufCodecs.fromCodecWithRegistries(CODEC)
    }
}
