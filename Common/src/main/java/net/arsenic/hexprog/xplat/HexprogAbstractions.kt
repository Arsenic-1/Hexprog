@file:JvmName("HexprogAbstractions")

package net.arsenic.hexprog.xplat

import net.arsenic.hexprog.common.lib.HexprogRegistrar

fun initRegistries(vararg registries: HexprogRegistrar<*>) {
    for (registry in registries) {
        initRegistry(registry)
    }
}

expect fun <T : Any> initRegistry(registrar: HexprogRegistrar<T>)
