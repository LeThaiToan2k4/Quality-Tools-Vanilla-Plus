package vn.thaistoanf.qualitytools.mixin.client;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.thaistoanf.qualitytools.bridge.client.GuiBridge;

/**
 * Isolated 1.21.6 client deferred tooltip context mixin.
 * Binds any hovered {@link ItemStack} to {@link GuiGraphics}'s scheduled {@code deferredTooltip} only when
 * accepted by {@code setTooltipForNextFrameInternal}, activates it strictly during {@code renderDeferredTooltip},
 * and clears all tooltip references immediately after drawing or when plain UI text tooltips are scheduled.
 */
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsTooltipMixin {
    @Shadow
    @Nullable
    private Runnable deferredTooltip;

    @Unique
    private ItemStack quality_tools_vanilla_plus$deferredTooltipStack = ItemStack.EMPTY;

    @Inject(
            method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V",
            at = @At("HEAD")
    )
    private void quality_tools_vanilla_plus$captureHoveredItemStack(
            Font font,
            ItemStack stack,
            int mouseX,
            int mouseY,
            CallbackInfo ci
    ) {
        GuiBridge.setPendingTooltipStack(stack);
    }

    @Inject(
            method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;II)V",
            at = @At("RETURN")
    )
    private void quality_tools_vanilla_plus$releaseHoveredItemStack(
            Font font,
            ItemStack stack,
            int mouseX,
            int mouseY,
            CallbackInfo ci
    ) {
        GuiBridge.clearPendingTooltipStack();
    }

    @Inject(
            method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;IILnet/minecraft/resources/ResourceLocation;)V",
            at = @At("HEAD")
    )
    private void quality_tools_vanilla_plus$clearStackForPlainTooltip(
            Font font,
            Component text,
            int mouseX,
            int mouseY,
            @Nullable ResourceLocation tooltipStyle,
            CallbackInfo ci
    ) {
        GuiBridge.clearPendingTooltipStack();
    }

    @Inject(
            method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/resources/ResourceLocation;)V",
            at = @At("HEAD")
    )
    private void quality_tools_vanilla_plus$clearStackForCharSequenceTooltip(
            Font font,
            List<? extends FormattedCharSequence> lines,
            int mouseX,
            int mouseY,
            @Nullable ResourceLocation tooltipStyle,
            CallbackInfo ci
    ) {
        GuiBridge.clearPendingTooltipStack();
    }

    @Inject(
            method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;IIZ)V",
            at = @At("HEAD")
    )
    private void quality_tools_vanilla_plus$clearStackForPositionedWidgetTooltip(
            Font font,
            List<FormattedCharSequence> lines,
            ClientTooltipPositioner positioner,
            int mouseX,
            int mouseY,
            boolean override,
            CallbackInfo ci
    ) {
        GuiBridge.clearPendingTooltipStack();
    }

    @Inject(
            method = "setTooltipForNextFrameInternal(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/ResourceLocation;Z)V",
            at = @At("HEAD")
    )
    private void quality_tools_vanilla_plus$bindPendingStackToDeferredTooltip(
            Font font,
            List<ClientTooltipComponent> components,
            int mouseX,
            int mouseY,
            ClientTooltipPositioner positioner,
            @Nullable ResourceLocation tooltipStyle,
            boolean override,
            CallbackInfo ci
    ) {
        if (!components.isEmpty() && (this.deferredTooltip == null || override)) {
            this.quality_tools_vanilla_plus$deferredTooltipStack = GuiBridge.consumePendingTooltipStack();
        } else {
            GuiBridge.clearPendingTooltipStack();
        }
    }

    @Inject(
            method = "renderDeferredTooltip()V",
            at = @At("HEAD")
    )
    private void quality_tools_vanilla_plus$activateDeferredTooltipStack(CallbackInfo ci) {
        if (this.deferredTooltip != null) {
            GuiBridge.setActiveTooltipStack(this.quality_tools_vanilla_plus$deferredTooltipStack);
        }
        this.quality_tools_vanilla_plus$deferredTooltipStack = ItemStack.EMPTY;
    }

    @Inject(
            method = "renderDeferredTooltip()V",
            at = @At("RETURN")
    )
    private void quality_tools_vanilla_plus$clearAfterDeferredTooltip(CallbackInfo ci) {
        this.quality_tools_vanilla_plus$deferredTooltipStack = ItemStack.EMPTY;
        GuiBridge.clearActiveTooltipStack();
    }

    @Inject(
            method = "renderTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;IILnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Lnet/minecraft/resources/ResourceLocation;)V",
            at = @At("RETURN")
    )
    private void quality_tools_vanilla_plus$alwaysClearStackAfterTooltipRender(
            Font font,
            List<ClientTooltipComponent> components,
            int mouseX,
            int mouseY,
            ClientTooltipPositioner positioner,
            @Nullable ResourceLocation tooltipStyle,
            CallbackInfo ci
    ) {
        GuiBridge.clearActiveTooltipStack();
    }
}
