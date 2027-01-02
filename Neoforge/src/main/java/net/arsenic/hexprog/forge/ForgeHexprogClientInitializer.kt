package net.arsenic.hexprog.forge

import net.arsenic.hexprog.client.HexprogClient
import net.arsenic.hexprog.client.AlchemyTooltips
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent

object ForgeHexprogClientInitializer {
    @Suppress("UNUSED_PARAMETER")
    fun init(event: FMLClientSetupEvent) {
        HexprogClient.init()

        NeoForge.EVENT_BUS.addListener { tooltip: ItemTooltipEvent ->
            AlchemyTooltips.append(tooltip.itemStack, tooltip.toolTip)
        }
    }
}
