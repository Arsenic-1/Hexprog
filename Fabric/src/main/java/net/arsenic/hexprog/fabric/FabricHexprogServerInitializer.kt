package net.arsenic.hexprog.fabric

import net.arsenic.hexprog.Hexprog
import net.fabricmc.api.DedicatedServerModInitializer

object FabricHexprogServerInitializer : DedicatedServerModInitializer {
    override fun onInitializeServer() {
        Hexprog.initServer()
    }
}
