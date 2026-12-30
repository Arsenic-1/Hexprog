package net.arsenic.hexprog.forge

import net.arsenic.hexprog.Hexprog
import net.neoforged.fml.event.lifecycle.FMLDedicatedServerSetupEvent

object ForgeHexprogServerInitializer {
    @Suppress("UNUSED_PARAMETER")
    fun init(event: FMLDedicatedServerSetupEvent) {
        Hexprog.initServer()
    }
}
