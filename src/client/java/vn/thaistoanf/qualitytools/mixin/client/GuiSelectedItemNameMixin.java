package vn.thaistoanf.qualitytools.mixin.client;

import net.minecraft.client.gui.Gui;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import vn.thaistoanf.qualitytools.bridge.StackBridge;

/**
 * Applies tier-prefixed dynamic naming and RGB coloring to the client hotbar selected-item overlay
 * before width centering and rendering, while leaving raw {@link ItemStack#getHoverName()} clean.
 */
@Mixin(Gui.class)
public abstract class GuiSelectedItemNameMixin {
    @Shadow
    private ItemStack lastToolHighlight;

    @ModifyVariable(
            method = "renderSelectedItemName(Lnet/minecraft/client/gui/GuiGraphics;)V",
            at = @At("STORE"),
            ordinal = 0
    )
    private MutableComponent quality_tools_vanilla_plus$styleSelectedItemName(MutableComponent original) {
        return StackBridge.applyStyledDisplayName(this.lastToolHighlight, original);
    }
}
