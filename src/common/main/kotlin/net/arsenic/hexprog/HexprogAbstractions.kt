@file:JvmName("HexprogAbstractions")

package net.arsenic.hexprog

import net.arsenic.hexprog.registry.HexprogRegistrar

fun initRegistries(vararg registries: HexprogRegistrar<*>) {
    for (registry in registries) {
        initRegistry(registry)
    }
}

expect fun <T : Any> initRegistry(registrar: HexprogRegistrar<T>)
