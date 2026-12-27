package net.arsenic.hexprog

import net.arsenic.hexprog.config.HexprogConfigs
import net.minecraft.resources.ResourceLocation
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import net.arsenic.hexprog.networking.HexprogNetworking
import net.arsenic.hexprog.registry.HexprogActions

object Hexprog {
    const val MODID = "hexprog"

    @JvmField
    val LOGGER: Logger = LogManager.getLogger(MODID)



    @JvmStatic
    fun id(path: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MODID, path)

    fun init() {
        initRegistries(
            HexprogActions,
        )
        HexprogNetworking.init()
        HexprogConfigs.init()
    }

    fun initServer() {
    }
}
