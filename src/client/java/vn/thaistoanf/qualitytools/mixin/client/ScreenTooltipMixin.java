package vn.thaistoanf.qualitytools.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.thaistoanf.qualitytools.bridge.client.GuiBridge;

/**
 * Isolated 1.21.1 screen item tooltip helper mixin.
 * Covers callers such as {@code RecipeBookPage} that build item lines via {@link Screen#getTooltipFromItem}
 * before passing them to {@code GuiGraphics#renderTooltip(Font, List, Optional, int, int)}.
 */
@Mixin(Screen.class)
public abstract class ScreenTooltipMixin {
    @Inject(
            method = "getTooltipFromItem(Lnet/minecraft/client/Minecraft;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;",
            at = @At("HEAD")
    )
    private static void qualitytools$captureScreenTooltipItem(
            Minecraft minecraft,
            ItemStack item,
            CallbackInfoReturnable<List<Component>> cir
    ) {
        if (RenderSystem.isOnRenderThread() && minecraft != null && minecraft.screen != null) {
            GuiBridge.setActiveTooltipStack(item);
        }
    }
}
