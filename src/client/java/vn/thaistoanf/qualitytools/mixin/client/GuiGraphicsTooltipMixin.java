package vn.thaistoanf.qualitytools.mixin.client;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.thaistoanf.qualitytools.bridge.client.GuiBridge;

/**
 * Isolated 1.21.1 client tooltip context mixin.
 * Captures the hovered {@link ItemStack} strictly during item tooltip rendering and guarantees the static
 * reference is cleared immediately after every tooltip draw or when rendering non-item text tooltips.
 */
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsTooltipMixin {
    @Inject(
            method = "renderTooltip(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V",
            at = @At("HEAD")
    )
    private void qualitytools$captureHoveredItemStack(Font font, ItemStack stack, int mouseX, int mouseY, CallbackInfo ci) {
        GuiBridge.setActiveTooltipStack(stack);
    }

    @Inject(
            method = "renderTooltip(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V",
            at = @At("RETURN")
    )
    private void qualitytools$releaseHoveredItemStack(Font font, ItemStack stack, int mouseX, int mouseY, CallbackInfo ci) {
        GuiBridge.clearActiveTooltipStack();
    }

    @Inject(
            method = "renderTooltip(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;II)V",
            at = @At("HEAD")
    )
    private void qualitytools$clearStackForPlainTooltip(Font font, Component text, int mouseX, int mouseY, CallbackInfo ci) {
        GuiBridge.clearActiveTooltipStack();
    }

    @Inject(
            method = "renderComponentTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;II)V",
            at = @At("HEAD")
    )
    private void qualitytools$clearStackForComponentListTooltip(
            Font font,
            List<Component> lines,
            int mouseX,
            int mouseY,
            CallbackInfo ci
    ) {
        GuiBridge.clearActiveTooltipStack();
    }

    @Inject(
            method = "renderTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;II)V",
            at = @At("HEAD")
    )
    private void qualitytools$clearStackForCharSequenceTooltip(
            Font font,
            List<? extends FormattedCharSequence> lines,
            int mouseX,
            int mouseY,
            CallbackInfo ci
    ) {
        GuiBridge.clearActiveTooltipStack();
    }

    @Inject(
            method = "renderTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;II)V",
            at = @At("HEAD")
    )
    private void qualitytools$clearStackForPositionedWidgetTooltip(
            Font font,
            List<FormattedCharSequence> lines,
            ClientTooltipPositioner positioner,
            int mouseX,
            int mouseY,
            CallbackInfo ci
    ) {
        GuiBridge.clearActiveTooltipStack();
    }

    @Inject(
            method = "renderTooltipInternal(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;)V",
            at = @At("RETURN")
    )
    private void qualitytools$alwaysClearStackAfterTooltipRender(
            Font font,
            List<ClientTooltipComponent> components,
            int mouseX,
            int mouseY,
            ClientTooltipPositioner positioner,
            CallbackInfo ci
    ) {
        GuiBridge.clearActiveTooltipStack();
    }
}
