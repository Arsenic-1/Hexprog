package net.arsenic.hexprog.client

import net.arsenic.hexprog.client.misc.AlchemicalPropertyStyles
import net.arsenic.hexprog.common.lib.HexprogDataComponents
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack

object AlchemyTooltips {
    fun append(stack: ItemStack, lines: MutableList<Component>) {

        val now = Minecraft.getInstance().level?.gameTime ?: return
        val active = stack.get(HexprogDataComponents.ALCHEMICAL_PROPERTIES.value)
            ?.active(now)
            .orEmpty()

        if (active.isNotEmpty()) {
            lines.add(
                Component.translatable("hexprog.tooltip.properties")
                .withStyle(ChatFormatting.GRAY)
            )

            for (property in active) {
                val seconds = (property.expiresAt - now + 19) / 20
                val time = "%d:%02d".format(seconds / 60, seconds % 60)

                val name = Component.translatable(
                    "hexprog.property.${property.property.id}"
                )

                val styledName = AlchemicalPropertyStyles.apply(
                    property.property,
                    name,
                    now,
                )

                lines.add(
                    entry(styledName)
                    .append(" ($time)")
                    .withStyle(ChatFormatting.GRAY)
                )
            }
        }
    }

    private fun entry(name: Component) = Component.literal("  ").append(name)
}
