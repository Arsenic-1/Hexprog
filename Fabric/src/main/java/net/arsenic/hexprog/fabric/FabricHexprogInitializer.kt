package net.arsenic.hexprog.fabric

import net.arsenic.hexprog.Hexprog
import net.fabricmc.api.ModInitializer

object FabricHexprogInitializer : ModInitializer {
    override fun onInitialize() {
        Hexprog.init()
    }
}
