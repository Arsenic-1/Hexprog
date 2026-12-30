@file:JvmName("HexprogAbstractionsActual")

package net.arsenic.hexprog.xplat

import net.arsenic.hexprog.common.lib.HexprogRegistrar
import net.arsenic.hexprog.forge.ForgeHexprogInitializer
import net.msrandom.multiplatform.annotations.Actual
import net.neoforged.neoforge.registries.RegisterEvent

actual fun <T : Any> initRegistry(registrar: HexprogRegistrar<T>) {
        ForgeHexprogInitializer.container.eventBus!!.addListener { event: RegisterEvent ->
            event.register(registrar.registryKey) { helper ->
                registrar.init(helper::register)
            }
        }
}
