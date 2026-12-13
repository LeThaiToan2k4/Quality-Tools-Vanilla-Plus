package vn.thaistoanf.qualitytools.mixin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.thaistoanf.qualitytools.bridge.client.GuiBridge;

/**
 * Isolated 1.21.1 client tooltip frame mixin.
 * On 1.21.2+, remove this mixin and assign {@code DataComponents.TOOLTIP_STYLE} via {@code StackBridge}.
 */
@Mixin(TooltipRenderUtil.class)
public abstract class TooltipRenderUtilMixin {
    @Inject(
            method = "renderTooltipBackground(Lnet/minecraft/client/gui/GuiGraphics;IIIII)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void qualitytools$renderTierTooltipBackground(
            GuiGraphics graphics,
            int x,
            int y,
            int width,
            int height,
            int z,
            CallbackInfo ci
    ) {
        ItemStack hoveredStack = GuiBridge.consumeActiveTooltipStack();
        if (GuiBridge.renderTierTooltipFrame(graphics, hoveredStack, x, y, width, height, z)) {
            ci.cancel();
        }
    }
}
