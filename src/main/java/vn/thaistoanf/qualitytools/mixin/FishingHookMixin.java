package vn.thaistoanf.qualitytools.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.thaistoanf.qualitytools.bridge.CategoryBridge;
import vn.thaistoanf.qualitytools.bridge.StackBridge;
import vn.thaistoanf.qualitytools.core.EquipmentCategory;
import vn.thaistoanf.qualitytools.core.StatType;

@Mixin(FishingHook.class)
public abstract class FishingHookMixin {
    @Shadow
    private int timeUntilLured;

    @Shadow
    @Nullable
    public abstract Player getPlayerOwner();

    @Inject(
            method = "catchingFish(Lnet/minecraft/core/BlockPos;)V",
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/world/entity/projectile/FishingHook;timeUntilLured:I",
                    opcode = Opcodes.PUTFIELD,
                    shift = At.Shift.AFTER,
                    ordinal = 3
            )
    )
    private void quality_tools_vanilla_plus$scaleFishingWaitTime(BlockPos pos, CallbackInfo ci) {
        if (this.timeUntilLured <= 0) {
            return;
        }
        ItemStack rod = this.quality_tools_vanilla_plus$resolveActiveFishingRod();
        if (rod.isEmpty()) {
            return;
        }
        double waitTimePct = StackBridge.getStatValue(rod, StatType.FISHING_WAIT_TIME_PCT);
        if (waitTimePct != 0.0) {
            this.timeUntilLured = Math.max(20, Math.round(this.timeUntilLured * (float) (1.0 + waitTimePct)));
        }
    }

    @ModifyArg(
            method = "retrieve(Lnet/minecraft/world/item/ItemStack;)I",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/storage/loot/LootParams$Builder;withLuck(F)Lnet/minecraft/world/level/storage/loot/LootParams$Builder;"
            ),
            index = 0
    )
    private float quality_tools_vanilla_plus$applyOffhandFishingRodLuck(float luck) {
        Player owner = this.getPlayerOwner();
        if (owner == null) {
            return luck;
        }
        // Mainhand fishing rod LUCK is already applied via EquipmentSlotGroup.MAINHAND on Attributes.LUCK.
        if (CategoryBridge.isCategory(owner.getMainHandItem(), EquipmentCategory.FISHING_ROD)) {
            return luck;
        }
        ItemStack offhand = owner.getOffhandItem();
        if (CategoryBridge.isCategory(offhand, EquipmentCategory.FISHING_ROD)) {
            double offhandLuck = StackBridge.getStatValue(offhand, StatType.LUCK);
            if (offhandLuck != 0.0) {
                return (float) (luck + offhandLuck);
            }
        }
        return luck;
    }

    @Unique
    private ItemStack quality_tools_vanilla_plus$resolveActiveFishingRod() {
        Player owner = this.getPlayerOwner();
        if (owner == null) {
            return ItemStack.EMPTY;
        }
        ItemStack mainHand = owner.getMainHandItem();
        if (CategoryBridge.isCategory(mainHand, EquipmentCategory.FISHING_ROD)) {
            return mainHand;
        }
        ItemStack offHand = owner.getOffhandItem();
        if (CategoryBridge.isCategory(offHand, EquipmentCategory.FISHING_ROD)) {
            return offHand;
        }
        return ItemStack.EMPTY;
    }
}
