package vn.thaistoanf.qualitytools.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.thaistoanf.qualitytools.bridge.CraftingSlotCarrier;
import vn.thaistoanf.qualitytools.bridge.StackBridge;

@Mixin(ResultSlot.class)
public abstract class ResultSlotMixin implements CraftingSlotCarrier {
    @Shadow
    @Final
    private CraftingContainer craftSlots;

    @Shadow
    @Final
    private Player player;

    @Shadow
    private int removeCount;

    @Override
    public CraftingContainer quality_tools_vanilla_plus$getCraftSlots() {
        return this.craftSlots;
    }

    @Inject(method = "checkTakeAchievements(Lnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"))
    private void quality_tools_vanilla_plus$rollQualityOnCraftPickup(ItemStack stack, CallbackInfo ci) {
        if (this.removeCount > 0 && !stack.isEmpty()) {
            StackBridge.rollCraftedOutputIfEligible(this.player, this.craftSlots, stack);
        }
    }
}
