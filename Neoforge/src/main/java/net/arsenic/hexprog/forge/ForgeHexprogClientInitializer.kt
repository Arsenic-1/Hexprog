package net.arsenic.hexprog.forge

import net.arsenic.hexprog.client.HexprogClient
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent

object ForgeHexprogClientInitializer {
    @Suppress("UNUSED_PARAMETER")
    fun init(event: FMLClientSetupEvent) {
        HexprogClient.init()
    }
}
