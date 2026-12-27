package net.arsenic.hexprog.client

import net.arsenic.hexprog.client.HexprogClient
import net.fabricmc.api.ClientModInitializer

object FabricHexprogClient : ClientModInitializer {
    override fun onInitializeClient() {
        HexprogClient.init()
    }
}