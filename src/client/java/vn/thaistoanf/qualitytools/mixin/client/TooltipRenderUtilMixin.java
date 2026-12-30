package vn.thaistoanf.qualitytools.mixin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.thaistoanf.qualitytools.bridge.client.GuiBridge;

/**
 * Isolated 1.21.5 client tooltip frame mixin.
 * Renders procedural 5-tier ancient/fantasy tooltip frames for supported equipment unless an explicit
 * {@code DataComponents.TOOLTIP_STYLE} resource location was specified on the stack.
 */
@Mixin(TooltipRenderUtil.class)
public abstract class TooltipRenderUtilMixin {
    @Inject(
            method = "renderTooltipBackground(Lnet/minecraft/client/gui/GuiGraphics;IIIIILnet/minecraft/resources/ResourceLocation;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void quality_tools_vanilla_plus$renderTierTooltipBackground(
            GuiGraphics graphics,
            int x,
            int y,
            int width,
            int height,
            int z,
            @Nullable ResourceLocation tooltipStyle,
            CallbackInfo ci
    ) {
        ItemStack hoveredStack = GuiBridge.consumeActiveTooltipStack();
        if (tooltipStyle == null && GuiBridge.renderTierTooltipFrame(graphics, hoveredStack, x, y, width, height, z)) {
            ci.cancel();
        }
    }
}
