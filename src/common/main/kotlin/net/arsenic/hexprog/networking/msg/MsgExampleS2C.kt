package net.arsenic.hexprog.networking.msg

@JvmRecord
data class MsgExampleS2C(val payload: Int) : HexprogMessageS2C {
   companion object : HexprogMessageCompanion<MsgExampleS2C> {
       override val type = MsgExampleS2C::class.java
   }
}
