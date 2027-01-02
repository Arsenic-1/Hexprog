package net.arsenic.hexprog.fabric

import net.arsenic.hexprog.Hexprog
import net.arsenic.hexprog.common.lib.HexprogDataComponents
import net.arsenic.hexprog.common.lib.HexprogItemProperties
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents

object FabricHexprogInitializer : ModInitializer {
    override fun onInitialize() {
        Hexprog.init()

        DefaultItemComponentEvents.MODIFY.register { context ->
            HexprogItemProperties.DEFAULTS.forEach { (item, properties) ->
                context.modify(item) { builder ->
                    builder.set(HexprogDataComponents.ALCHEMICAL_PROPERTIES.value, properties)
                }
            }
        }
    }
}
