@file:JvmName("HexprogAbstractionsActual")

package net.arsenic.hexprog.xplat

import net.arsenic.hexprog.common.lib.HexprogRegistrar
import net.minecraft.core.Registry
import net.msrandom.multiplatform.annotations.Actual

actual fun <T : Any> initRegistry(registrar: HexprogRegistrar<T>) {
    val registry = registrar.registry
    registrar.init { id, value -> Registry.register(registry, id, value) }
}
