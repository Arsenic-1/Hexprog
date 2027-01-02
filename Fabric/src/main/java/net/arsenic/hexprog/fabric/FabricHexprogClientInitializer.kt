package net.arsenic.hexprog.fabric

import net.arsenic.hexprog.client.HexprogClient
import net.arsenic.hexprog.client.AlchemyTooltips
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback

object FabricHexprogClientInitializer : ClientModInitializer {
    override fun onInitializeClient() {
        HexprogClient.init()

        ItemTooltipCallback.EVENT.register { stack, _, _, lines ->
            AlchemyTooltips.append(stack, lines)
        }
    }
}
