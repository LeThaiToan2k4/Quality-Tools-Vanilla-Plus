package vn.thaistoanf.qualitytools.mixin;

import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.thaistoanf.qualitytools.bridge.CategoryBridge;
import vn.thaistoanf.qualitytools.bridge.StackBridge;

@Mixin(RepairItemRecipe.class)
public abstract class RepairItemRecipeMixin {
    @Inject(
            method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN")
    )
    private void quality_tools_vanilla_plus$hideRepairPreviewQuality(
            CraftingInput input,
            HolderLookup.Provider registries,
            CallbackInfoReturnable<ItemStack> cir
    ) {
        ItemStack result = cir.getReturnValue();
        if (result == null || result.isEmpty()) {
            return;
        }
        StackBridge.clearQualityPreview(result);
        if (!CategoryBridge.isSupported(result)) {
            return;
        }

        ItemStack first = ItemStack.EMPTY;
        ItemStack second = ItemStack.EMPTY;
        for (int i = 0; i < input.size(); i++) {
            ItemStack slotStack = input.getItem(i);
            if (slotStack.isEmpty()) {
                continue;
            }
            if (first.isEmpty()) {
                first = slotStack;
            } else if (second.isEmpty()) {
                second = slotStack;
            } else {
                return;
            }
        }

        int commonMaxDamage = result.getMaxDamage();
        if (!first.isEmpty() && !second.isEmpty() && commonMaxDamage > 0) {
            int remainingFirst = Math.max(0, first.getMaxDamage() - first.getDamageValue());
            int remainingSecond = Math.max(0, second.getMaxDamage() - second.getDamageValue());
            int combinedDurability = remainingFirst + remainingSecond + (commonMaxDamage * 5 / 100);
            result.setDamageValue(Math.max(commonMaxDamage - combinedDurability, 0));
        }
    }
}
