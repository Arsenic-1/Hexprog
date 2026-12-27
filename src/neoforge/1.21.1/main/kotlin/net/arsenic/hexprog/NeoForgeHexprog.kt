package net.arsenic.hexprog

import net.arsenic.hexprog.client.NeoForgeHexprogClient
import net.arsenic.hexprog.datagen.NeoForgeHexprogDatagen
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.ModList
import net.neoforged.fml.common.Mod

@Mod(Hexprog.MODID)
class NeoForgeHexprog(modBus: IEventBus, container: ModContainer) {
    init {
        modBus.apply {
            addListener(NeoForgeHexprogClient::init)
            addListener(NeoForgeHexprogDatagen::init)
            addListener(NeoForgeHexprogServer::init)
        }
        Hexprog.init()
    }

    companion object {
        internal val container: ModContainer
            get() = ModList.get().getModContainerById(Hexprog.MODID).get()
    }
}
