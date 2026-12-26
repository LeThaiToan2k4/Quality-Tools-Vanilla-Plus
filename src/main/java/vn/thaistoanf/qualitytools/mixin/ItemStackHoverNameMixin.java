package vn.thaistoanf.qualitytools.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import vn.thaistoanf.qualitytools.bridge.StackBridge;
import vn.thaistoanf.qualitytools.core.QualityTier;

/**
 * Applies tier-prefixed dynamic naming and RGB coloring strictly at display layers
 * ({@link ItemStack#getStyledHoverName} and {@link ItemStack#getDisplayName}), leaving raw
 * {@link ItemStack#getHoverName()} untouched so Anvil rename inputs never bake tier prefixes
 * into {@code DataComponents.CUSTOM_NAME}.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackHoverNameMixin {
    @ModifyReturnValue(
            method = "getStyledHoverName()Lnet/minecraft/network/chat/Component;",
            at = @At("RETURN")
    )
    private Component quality_tools_vanilla_plus$styleHoverName(Component original) {
        ItemStack self = (ItemStack) (Object) this;
        if (!StackBridge.hasStyledNameOverride(self)) {
            return original;
        }
        return StackBridge.buildStyledDisplayName(self);
    }

    @ModifyReturnValue(
            method = "getDisplayName()Lnet/minecraft/network/chat/Component;",
            at = @At("RETURN")
    )
    private Component quality_tools_vanilla_plus$styleDisplayName(Component original) {
        ItemStack self = (ItemStack) (Object) this;
        if (!StackBridge.hasStyledNameOverride(self)) {
            return original;
        }
        QualityTier tier = StackBridge.getEffectiveTier(self);
        TextColor tierColor = TextColor.fromRgb(tier.rgbColor());
        MutableComponent wrapped = ComponentUtils.wrapInSquareBrackets(StackBridge.buildStyledDisplayName(self))
                .withStyle(style -> style
                        .withColor(tierColor)
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new HoverEvent.ItemStackInfo(self)))
                );
        return wrapped;
    }
}
