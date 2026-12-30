package net.arsenic.hexprog.common.misc

import net.minecraft.world.item.Item
import net.minecraft.world.item.Items
import java.util.UUID

enum class TransmutationType(val id: String, val item: Item) {
    CHARGED("charged", Items.REDSTONE),
    MAGNETICALLY_ALIGNED("magnetically_aligned", Items.RAW_IRON),
    SPATIALLY_ATTUNED("spatially_attuned", Items.ENDER_PEARL),
    RESONANT("resonant", Items.ECHO_SHARD),
    AMPLIFIED("amplified", Items.GLOWSTONE_DUST);

    companion object {
        fun byId(id: String): TransmutationType? =
            entries.firstOrNull { it.id == id }

        fun byItem(item: Item): TransmutationType? =
            entries.firstOrNull { it.item == item }
    }
}

data class Transmutation(
    val type: TransmutationType,
    val appliedAt: Long,
    val expiresAt: Long,
    val potency: Double,
) {
    fun isActive(now: Long): Boolean = now < expiresAt
}

data class Transmutations(val entries: List<Transmutation> = emptyList()) {
    fun active(now: Long): List<Transmutation> = entries.filter { it.isActive(now) }

    fun has(type: TransmutationType, source: UUID, now: Long): Boolean =
        entries.any { it.type == type && it.isActive(now) }

    fun withoutExpired(now: Long) = Transmutations(active(now))

    fun with(added: Transmutation, now: Long) = Transmutations(
        (active(now).filterNot { it.type == added.type } + added)
            .takeLast(MAX_ENTRIES),
    )

    companion object {
        const val MAX_ENTRIES = 16
    }
}
