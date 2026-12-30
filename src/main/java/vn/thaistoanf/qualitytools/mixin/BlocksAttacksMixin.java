package vn.thaistoanf.qualitytools.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import vn.thaistoanf.qualitytools.bridge.CategoryBridge;
import vn.thaistoanf.qualitytools.bridge.StackBridge;
import vn.thaistoanf.qualitytools.core.EquipmentCategory;
import vn.thaistoanf.qualitytools.core.StatType;

@Mixin(BlocksAttacks.class)
public abstract class BlocksAttacksMixin {
    @WrapOperation(
            method = "disable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;FLnet/minecraft/world/item/ItemStack;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemCooldowns;addCooldown(Lnet/minecraft/world/item/ItemStack;I)V"
            )
    )
    private void quality_tools_vanilla_plus$scaleShieldDisableCooldown(
            ItemCooldowns cooldowns,
            ItemStack blockingStack,
            int cooldownTicks,
            Operation<Void> original,
            ServerLevel level,
            LivingEntity entity,
            float seconds,
            ItemStack passedStack
    ) {
        ItemStack shieldStack = this.quality_tools_vanilla_plus$resolveActiveShield(blockingStack, passedStack, entity);
        int scaledTicks = cooldownTicks;
        if (!shieldStack.isEmpty()) {
            double disablePct = StackBridge.getStatValue(shieldStack, StatType.SHIELD_DISABLE_PCT);
            if (disablePct != 0.0) {
                scaledTicks = Math.max(10, Math.round(cooldownTicks * (float) (1.0 + disablePct)));
            }
        }
        original.call(cooldowns, blockingStack, scaledTicks);
    }

    @Unique
    private ItemStack quality_tools_vanilla_plus$resolveActiveShield(
            ItemStack blockingStack,
            ItemStack passedStack,
            LivingEntity entity
    ) {
        if (CategoryBridge.isCategory(blockingStack, EquipmentCategory.SHIELD)) {
            return blockingStack;
        }
        if (CategoryBridge.isCategory(passedStack, EquipmentCategory.SHIELD)) {
            return passedStack;
        }
        if (entity != null) {
            ItemStack using = entity.getUseItem();
            if (CategoryBridge.isCategory(using, EquipmentCategory.SHIELD)) {
                return using;
            }
            ItemStack offhand = entity.getOffhandItem();
            if (CategoryBridge.isCategory(offhand, EquipmentCategory.SHIELD)) {
                return offhand;
            }
            ItemStack mainhand = entity.getMainHandItem();
            if (CategoryBridge.isCategory(mainhand, EquipmentCategory.SHIELD)) {
                return mainhand;
            }
        }
        return ItemStack.EMPTY;
    }
}
