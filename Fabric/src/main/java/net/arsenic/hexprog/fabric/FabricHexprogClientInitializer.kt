package net.arsenic.hexprog.fabric

import net.arsenic.hexprog.client.HexprogClient
import net.fabricmc.api.ClientModInitializer

object FabricHexprogClientInitializer : ClientModInitializer {
    override fun onInitializeClient() {
        HexprogClient.init()
    }
}
