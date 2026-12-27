package net.arsenic.hexprog

import net.fabricmc.api.ModInitializer

object FabricHexprog : ModInitializer {
    override fun onInitialize() {
        Hexprog.init()
    }
}
