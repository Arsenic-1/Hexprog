package net.arsenic.hexprog.common.lib

import net.arsenic.hexprog.Hexprog
import net.minecraft.core.Registry
import net.minecraft.resources.ResourceKey
import net.minecraft.resources.ResourceLocation

abstract class HexprogRegistrar<T : Any>(
    val registryKey: ResourceKey<Registry<T>>,
    getRegistry: () -> Registry<T>,
) {
    val registry by lazy(getRegistry)

    private var isInitialized = false

    private val mutableEntries = mutableSetOf<Entry<out T>>()
    val entries: Set<Entry<out T>> = mutableEntries

    fun init(registerer: (ResourceLocation, T) -> Unit) {
        if (isInitialized) throw IllegalStateException("$this has already been initialized!")
        isInitialized = true
        for (entry in entries) {
            registerer(entry.id, entry.value)
        }
    }

    fun <V : T> register(name: String, builder: () -> V): Entry<V> {
        val id = Hexprog.id(name)
        val entry = Entry(id, lazy {
            if (!isInitialized) throw IllegalStateException("$this has not been initialized!")
            builder()
        })
        if (!mutableEntries.add(entry)) {
            throw IllegalArgumentException("Duplicate id: $id")
        }
        return entry
    }

    inner class Entry<V : T>(
        val id: ResourceLocation,
        lazyValue: Lazy<V>,
    ) {
        val key: ResourceKey<T> = ResourceKey.create(registryKey, id)

        val value by lazyValue

        override fun equals(other: Any?) =
            other is HexprogRegistrar<*>.Entry<*> && key.registry() == other.key.registry() && id == other.id

        override fun hashCode() = 31 * key.registry().hashCode() + id.hashCode()
    }
}
