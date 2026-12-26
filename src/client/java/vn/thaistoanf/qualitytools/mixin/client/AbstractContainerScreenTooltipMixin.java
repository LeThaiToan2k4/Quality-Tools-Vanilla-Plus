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
 * Isolated client container slot tooltip context mixin.
 * Captures the hovered slot's {@link net.minecraft.world.item.ItemStack} (including Creative Search tab items)
 * strictly for the duration of {@link AbstractContainerScreen#renderTooltip(GuiGraphics, int, int)}.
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
        AbstractContainerScreen<?> self = (AbstractContainerScreen<?>) (Object) this;
        Slot hovered = this.hoveredSlot;
        if (self.getMenu().getCarried().isEmpty() && hovered != null && hovered.hasItem()) {
            GuiBridge.setActiveTooltipStack(hovered.getItem());
        } else {
            GuiBridge.clearActiveTooltipStack();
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
        GuiBridge.clearActiveTooltipStack();
    }
}
