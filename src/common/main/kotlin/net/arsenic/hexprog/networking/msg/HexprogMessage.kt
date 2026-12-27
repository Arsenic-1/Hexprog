package net.arsenic.hexprog.networking.msg

import net.arsenic.hexprog.Hexprog
import net.arsenic.hexprog.networking.HexprogNetworking
import net.arsenic.hexprog.networking.handler.applyOnClient
import net.arsenic.hexprog.networking.handler.applyOnServer
import io.wispforest.owo.network.ClientAccess
import io.wispforest.owo.network.OwoNetChannel
import io.wispforest.owo.network.ServerAccess
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.server.level.ServerPlayer

sealed interface HexprogMessage

sealed interface HexprogMessageC2S : HexprogMessage {
    fun <T> T.sendToServer() where T : Record {
        HexprogNetworking.CHANNEL.clientHandle().send(this)
    }
}

sealed interface HexprogMessageS2C : HexprogMessage {
}

fun <T> T.sendToPlayer(player: ServerPlayer) where T : Record {
    HexprogNetworking.CHANNEL.serverHandle(player).send( this)
}

fun <T> T.sendToPlayers(players: Iterable<ServerPlayer>) where T : Record {
    players.forEach { sendToPlayer(it) }
}

sealed interface HexprogMessageCompanion<T> where T : HexprogMessage, T : Record {
    val type: Class<T>

    fun apply(msg: T, access: ServerAccess): Unit {
        Hexprog.LOGGER.debug("Server received packet from {}: {}", access.player().name.string, this)
        when (msg) {
            is HexprogMessageC2S -> msg.applyOnServer(access)
            else -> Hexprog.LOGGER.warn("Message not handled on server: {}", msg::class)
        }
    }

    fun apply(msg: T, access: ClientAccess): Unit {
        Hexprog.LOGGER.debug("Client received packet: {}", this)
        when (msg) {
            is HexprogMessageS2C -> msg.applyOnClient(access)
            else -> Hexprog.LOGGER.warn("Message not handled on client: {}", msg::class)
        }
    }

    fun register(channel: OwoNetChannel) {
        channel.registerServerbound(type) { msg, access -> apply(msg, access) }
    }
}
