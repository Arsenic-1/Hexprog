package net.arsenic.hexprog.networking

import net.arsenic.hexprog.Hexprog
import net.arsenic.hexprog.networking.msg.HexprogMessageCompanion
import io.wispforest.owo.network.OwoNetChannel

object HexprogNetworking {
    val CHANNEL: OwoNetChannel = OwoNetChannel.create(Hexprog.id("networking_channel"))

    fun init() {
        for (subclass in HexprogMessageCompanion::class.sealedSubclasses) {
            subclass.objectInstance?.register(CHANNEL)
        }
    }
}
