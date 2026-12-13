package vn.thaistoanf.qualitytools.mixin;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.thaistoanf.qualitytools.bridge.StackBridge;
import vn.thaistoanf.qualitytools.core.QualityTier;

/**
 * Applies tier-prefixed dynamic naming and RGB coloring strictly at display layers
 * ({@link ItemStack#getTooltipLines} and {@link ItemStack#getDisplayName}), leaving raw
 * {@link ItemStack#getHoverName()} untouched so Anvil rename inputs never bake tier prefixes
 * into {@code DataComponents.CUSTOM_NAME}.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackHoverNameMixin {
    @Inject(
            method = "getTooltipLines(Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/TooltipFlag;)Ljava/util/List;",
            at = @At("RETURN")
    )
    private void qualitytools$styleTooltipHeader(
            Item.TooltipContext tooltipContext,
            @Nullable Player player,
            TooltipFlag tooltipFlag,
            CallbackInfoReturnable<List<Component>> cir
    ) {
        ItemStack self = (ItemStack) (Object) this;
        if (!StackBridge.hasStyledNameOverride(self)) {
            return;
        }
        List<Component> lines = cir.getReturnValue();
        if (lines != null && !lines.isEmpty()) {
            lines.set(0, StackBridge.buildStyledDisplayName(self));
        }
    }

    @Inject(
            method = "getDisplayName()Lnet/minecraft/network/chat/Component;",
            at = @At("RETURN"),
            cancellable = true
    )
    private void qualitytools$styleDisplayName(CallbackInfoReturnable<Component> cir) {
        ItemStack self = (ItemStack) (Object) this;
        if (!StackBridge.hasStyledNameOverride(self)) {
            return;
        }
        QualityTier tier = StackBridge.getEffectiveTier(self);
        TextColor tierColor = TextColor.fromRgb(tier.rgbColor());
        MutableComponent wrapped = ComponentUtils.wrapInSquareBrackets(StackBridge.buildStyledDisplayName(self))
                .withStyle(style -> style
                        .withColor(tierColor)
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_ITEM, new HoverEvent.ItemStackInfo(self)))
                );
        cir.setReturnValue(wrapped);
    }
}
