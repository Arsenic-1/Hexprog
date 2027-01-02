package net.arsenic.hexprog.client.misc

import net.arsenic.hexprog.common.misc.AlchemicalProperty
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.TextColor
import net.minecraft.util.Mth

object AlchemicalPropertyStyles {

    fun apply(
        property: AlchemicalProperty,
        component: Component,
        time: Long,
    ): Component = when (property) {

        AlchemicalProperty.EXTRACORPOREALITY ->
            solid(component, 0xAA80FF)

        AlchemicalProperty.INTELLIGENIC ->
            gradient(component, time, 0x55FFFF, 0xAA55FF, speed = 1.0)

        AlchemicalProperty.PYROKINETIC ->
            gradient(component, time, 0xFF3300, 0xFFCC00)

        AlchemicalProperty.VOLATILITY ->
            gradient(component, time, 0xFF1100, 0x000000)

        AlchemicalProperty.AEROKINETIC ->
            gradient(component, time, 0xFFFFFF, 0x55CCFF)

        AlchemicalProperty.STABILITY ->
            solid(component, 0x55CC88)

        AlchemicalProperty.CONDUCTIVITY ->
            gradient(component, time, 0xFFFF55, 0xFFFFFF)

        AlchemicalProperty.TRANSMISSIVE ->
            gradient(component, time, 0x55FFFF, 0x2255FF, speed = 0.0)

        AlchemicalProperty.RESONATING ->
            gradient(component, time, 0x29DFEB, 0x009295)

        AlchemicalProperty.REVERBERATING ->
            gradient(component, time, 0x052A32, 0x111B21)

        AlchemicalProperty.ENTROPIC ->
            animatedRainbow(component, time, speed = 10.0)

        AlchemicalProperty.SPATIALITY ->
            gradient(component, time, 0x220066, 0xCC55FF)

        AlchemicalProperty.AURIC ->
            gradient(component, time, 0xFFD700, 0xFFF4AA)

        AlchemicalProperty.PURITY ->
            solid(component, 0xFFFFFF)

        AlchemicalProperty.FERROUS ->
            solid(component, 0x999999)

        AlchemicalProperty.SIDERITIC ->
            gradient(component, time, 0x665544, 0xCCAA77)

        AlchemicalProperty.LONGEVITY ->
            gradient(component, time, 0x228844, 0xAAFF55)

        AlchemicalProperty.METALLOIDIC ->
            gradient(component, time, 0x777777, 0xCCCCCC)
    }

    private fun solid(component: Component, color: Int): Component =
        component.copy().withStyle(
            Style.EMPTY.withColor(TextColor.fromRgb(color))
    )


    private fun gradient(
        component: Component,
        time: Long,
        start: Int,
        end: Int,
        speed: Double = 1.5,
    ): Component {
        val text = component.string
        val result = Component.empty()

        val offset = (time * speed / 200.0) % 1.0

        for (i in text.indices) {
            val progress = if (text.length <= 1) 0.0
            else i.toDouble() / text.length

            val shifted = (progress + offset) % 1.0

            val color = if (shifted <= 0.5) {
                interpolate(start, end, shifted * 2.0)
            } else {
                interpolate(end, start, (shifted - 0.5) * 2.0)
            }

            result.append(
                Component.literal(text[i].toString())
                .withStyle(
                    Style.EMPTY.withColor(TextColor.fromRgb(color))
                )
            )
        }

        return result
    }

    private fun animatedRainbow(
        component: Component,
        time: Long,
        speed: Double = 1.5,
    ): Component {
        val text = component.string
        val result = Component.empty()

        for (i in text.indices) {
            val hue = (
                i.toDouble() / text.length +
                time * speed / 200.0
            ) % 1.0

            val color = Mth.hsvToRgb(
                hue.toFloat(),
                0.8f,
                1.0f,
            )

            result.append(
                Component.literal(text[i].toString())
                    .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(color)))
            )
        }

        return result
    }

    private fun interpolate(
        start: Int,
        end: Int,
        progress: Double,
    ): Int {
        val t = progress.coerceIn(0.0, 1.0)

        val r = ((start shr 16 and 0xFF) * (1 - t) +
            (end shr 16 and 0xFF) * t).toInt()

        val g = ((start shr 8 and 0xFF) * (1 - t) +
            (end shr 8 and 0xFF) * t).toInt()

        val b = ((start and 0xFF) * (1 - t) +
            (end and 0xFF) * t).toInt()

        return (r shl 16) or (g shl 8) or b
    }
}
