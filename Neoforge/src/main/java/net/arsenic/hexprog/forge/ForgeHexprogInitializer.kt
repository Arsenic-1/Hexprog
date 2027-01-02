package net.arsenic.hexprog.forge

import net.arsenic.hexprog.Hexprog
import net.arsenic.hexprog.common.lib.HexprogDataComponents
import net.arsenic.hexprog.forge.datagen.ForgeHexprogDataGenerators
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.ModList
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent

@Mod(Hexprog.MODID)
class ForgeHexprogInitializer(modBus: IEventBus, container: ModContainer) {
    init {
        modBus.apply {
            addListener(ForgeHexprogClientInitializer::init)
            addListener(ForgeHexprogDataGenerators::init)
            addListener(ForgeHexprogServerInitializer::init)
        }
        Hexprog.init()
    }

    companion object {
        internal val container: ModContainer
            get() = ModList.get().getModContainerById(Hexprog.MODID).get()
    }
}
