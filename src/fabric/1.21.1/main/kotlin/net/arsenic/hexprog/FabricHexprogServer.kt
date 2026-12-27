package net.arsenic.hexprog

import net.fabricmc.api.DedicatedServerModInitializer

object FabricHexprogServer : DedicatedServerModInitializer {
    override fun onInitializeServer() {
        Hexprog.initServer()
    }
}
