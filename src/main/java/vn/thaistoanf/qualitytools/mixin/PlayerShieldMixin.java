package vn.thaistoanf.qualitytools.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import vn.thaistoanf.qualitytools.bridge.CategoryBridge;
import vn.thaistoanf.qualitytools.bridge.StackBridge;
import vn.thaistoanf.qualitytools.core.EquipmentCategory;
import vn.thaistoanf.qualitytools.core.StatType;

@Mixin(Player.class)
public abstract class PlayerShieldMixin extends LivingEntity {
    protected PlayerShieldMixin(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @WrapOperation(
            method = "disableShield(Lnet/minecraft/world/item/ItemStack;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemCooldowns;addCooldown(Lnet/minecraft/world/item/ItemStack;I)V"
            )
    )
    private void quality_tools_vanilla_plus$scaleShieldDisableCooldown(
            ItemCooldowns cooldowns,
            ItemStack blockingStack,
            int cooldownTicks,
            Operation<Void> original
    ) {
        ItemStack shieldStack = this.quality_tools_vanilla_plus$resolveActiveShield(blockingStack);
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
    private ItemStack quality_tools_vanilla_plus$resolveActiveShield(ItemStack blockingStack) {
        if (CategoryBridge.isCategory(blockingStack, EquipmentCategory.SHIELD)) {
            return blockingStack;
        }
        ItemStack using = this.getUseItem();
        if (CategoryBridge.isCategory(using, EquipmentCategory.SHIELD)) {
            return using;
        }
        ItemStack offhand = this.getOffhandItem();
        if (CategoryBridge.isCategory(offhand, EquipmentCategory.SHIELD)) {
            return offhand;
        }
        ItemStack mainhand = this.getMainHandItem();
        if (CategoryBridge.isCategory(mainhand, EquipmentCategory.SHIELD)) {
            return mainhand;
        }
        return ItemStack.EMPTY;
    }
}
