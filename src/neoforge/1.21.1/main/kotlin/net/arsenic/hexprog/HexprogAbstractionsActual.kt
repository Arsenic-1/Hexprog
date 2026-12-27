@file:JvmName("HexprogAbstractionsActual")

package net.arsenic.hexprog

import net.arsenic.hexprog.registry.HexprogRegistrar
import net.msrandom.multiplatform.annotations.Actual
import net.neoforged.neoforge.registries.RegisterEvent

actual fun <T : Any> initRegistry(registrar: HexprogRegistrar<T>) {
        NeoForgeHexprog.container.eventBus!!.addListener { event: RegisterEvent ->
            event.register(registrar.registryKey) { helper ->
                registrar.init(helper::register)
            }
        }
}