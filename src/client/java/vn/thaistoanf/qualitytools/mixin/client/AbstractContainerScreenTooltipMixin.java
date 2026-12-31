package vn.thaistoanf.qualitytools.mixin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.thaistoanf.qualitytools.bridge.client.GuiBridge;

/**
 * Isolated 1.21.6 client container slot tooltip context mixin.
 * Captures the hovered slot's {@link net.minecraft.world.item.ItemStack} (including Creative Search tab items)
 * while {@link AbstractContainerScreen#renderTooltip(GuiGraphics, int, int)} queues a deferred tooltip.
 */
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenTooltipMixin {
    @Shadow
    @Nullable
    protected Slot hoveredSlot;

    @Inject(
            method = "renderTooltip(Lnet/minecraft/client/gui/GuiGraphics;II)V",
            at = @At("HEAD")
    )
    private void quality_tools_vanilla_plus$captureContainerHoveredSlot(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            CallbackInfo ci
    ) {
        Slot hovered = this.hoveredSlot;
        if (hovered != null && hovered.hasItem()) {
            GuiBridge.setPendingTooltipStack(hovered.getItem());
        } else {
            GuiBridge.clearPendingTooltipStack();
        }
    }

    @Inject(
            method = "renderTooltip(Lnet/minecraft/client/gui/GuiGraphics;II)V",
            at = @At("RETURN")
    )
    private void quality_tools_vanilla_plus$releaseContainerHoveredSlot(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            CallbackInfo ci
    ) {
        GuiBridge.clearPendingTooltipStack();
    }
}
