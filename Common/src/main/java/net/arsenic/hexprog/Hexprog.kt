package net.arsenic.hexprog

import net.arsenic.hexprog.api.mod.HexprogConfigs
import net.arsenic.hexprog.common.lib.HexprogBlocks
import net.arsenic.hexprog.common.lib.HexprogDataComponents
import net.arsenic.hexprog.common.lib.HexprogItems
import net.arsenic.hexprog.common.lib.hex.HexprogActions
import net.arsenic.hexprog.common.lib.hex.HexprogImageComponents
import net.arsenic.hexprog.common.lib.recipe.HexprogRecipeSerializers
import net.arsenic.hexprog.common.lib.recipe.HexprogRecipeTypes
import net.arsenic.hexprog.xplat.initRegistries
import net.minecraft.resources.ResourceLocation
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

object Hexprog {
    const val MODID = "hexprog"

    @JvmField
    val LOGGER: Logger = LogManager.getLogger(MODID)

    @JvmStatic
    fun id(path: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MODID, path)

    fun init() {
        initRegistries(
            HexprogDataComponents,
            HexprogImageComponents,
            HexprogBlocks,
            HexprogItems,
            HexprogActions,
            HexprogRecipeSerializers,
            HexprogRecipeTypes,
        )
        HexprogConfigs.init()
    }

    fun initServer() {
    }
}
