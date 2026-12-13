package vn.thaistoanf.qualitytools.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import vn.thaistoanf.qualitytools.bridge.CategoryBridge;
import vn.thaistoanf.qualitytools.bridge.StackBridge;
import vn.thaistoanf.qualitytools.core.EquipmentCategory;
import vn.thaistoanf.qualitytools.core.StatType;

@Mixin(Player.class)
public abstract class PlayerShieldMixin extends LivingEntity {
    protected PlayerShieldMixin(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @ModifyArg(
            method = "disableShield()V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemCooldowns;addCooldown(Lnet/minecraft/world/item/Item;I)V"
            ),
            index = 1
    )
    private int qualitytools$scaleShieldDisableCooldown(int cooldownTicks) {
        ItemStack shieldStack = this.qualitytools$resolveActiveShield();
        if (shieldStack.isEmpty()) {
            return cooldownTicks;
        }
        double disablePct = StackBridge.getStatValue(shieldStack, StatType.SHIELD_DISABLE_PCT);
        if (disablePct == 0.0) {
            return cooldownTicks;
        }
        return Math.max(10, Math.round(cooldownTicks * (float) (1.0 + disablePct)));
    }

    @Unique
    private ItemStack qualitytools$resolveActiveShield() {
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
