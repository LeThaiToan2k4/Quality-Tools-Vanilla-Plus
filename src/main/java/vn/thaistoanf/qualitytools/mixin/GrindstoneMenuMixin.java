package vn.thaistoanf.qualitytools.mixin;

import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.thaistoanf.qualitytools.bridge.CategoryBridge;
import vn.thaistoanf.qualitytools.bridge.StackBridge;

@Mixin(GrindstoneMenu.class)
public abstract class GrindstoneMenuMixin {
    @Inject(
            method = "mergeItems(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN")
    )
    private void quality_tools_vanilla_plus$resetCombinedOutputToCommon(
            ItemStack first,
            ItemStack second,
            CallbackInfoReturnable<ItemStack> cir
    ) {
        ItemStack result = cir.getReturnValue();
        if (result == null || result.isEmpty() || !CategoryBridge.isSupported(result)) {
            return;
        }
        int remainingFirst = Math.max(0, first.getMaxDamage() - first.getDamageValue());
        int remainingSecond = Math.max(0, second.getMaxDamage() - second.getDamageValue());
        StackBridge.resetToCommon(result);
        int commonMaxDamage = result.getMaxDamage();
        if (commonMaxDamage > 0) {
            int combinedDurability = remainingFirst + remainingSecond + (commonMaxDamage * 5 / 100);
            result.setDamageValue(Math.max(commonMaxDamage - combinedDurability, 0));
        }
    }
}
