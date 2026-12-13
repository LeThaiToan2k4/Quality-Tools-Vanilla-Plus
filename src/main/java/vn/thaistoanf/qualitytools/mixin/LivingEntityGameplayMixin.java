package vn.thaistoanf.qualitytools.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.thaistoanf.qualitytools.bridge.AttributeBridge;
import vn.thaistoanf.qualitytools.bridge.CategoryBridge;
import vn.thaistoanf.qualitytools.bridge.StackBridge;
import vn.thaistoanf.qualitytools.core.EquipmentCategory;
import vn.thaistoanf.qualitytools.core.QualityTier;
import vn.thaistoanf.qualitytools.core.SetBonusType;
import vn.thaistoanf.qualitytools.core.StatType;

@Mixin(LivingEntity.class)
public abstract class LivingEntityGameplayMixin extends Entity {
    @Shadow
    protected int useItemRemaining;

    @Shadow
    public abstract boolean isFallFlying();

    @Shadow
    public abstract ItemStack getItemBySlot(EquipmentSlot slot);

    @Unique
    private float qualitytools$drawSpeedAccumulator;

    protected LivingEntityGameplayMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "startUsingItem(Lnet/minecraft/world/InteractionHand;)V", at = @At("HEAD"))
    private void qualitytools$resetDrawSpeedAccumulator(InteractionHand hand, CallbackInfo ci) {
        this.qualitytools$drawSpeedAccumulator = 0.0F;
    }

    @Inject(method = "updateUsingItem(Lnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"))
    private void qualitytools$accumulateRangedDrawSpeed(ItemStack usingItem, CallbackInfo ci) {
        if (usingItem.isEmpty() || !CategoryBridge.isCategory(usingItem, EquipmentCategory.RANGED)) {
            return;
        }
        double drawSpeedPct = StackBridge.getStatValue(usingItem, StatType.DRAW_SPEED_PCT);
        if (drawSpeedPct == 0.0) {
            return;
        }

        LivingEntity self = (LivingEntity) (Object) this;
        this.qualitytools$drawSpeedAccumulator += (float) drawSpeedPct;

        while (this.qualitytools$drawSpeedAccumulator >= 1.0F && this.useItemRemaining > 1) {
            usingItem.onUseTick(this.level(), self, this.useItemRemaining);
            this.useItemRemaining--;
            this.qualitytools$drawSpeedAccumulator -= 1.0F;
        }

        int maxDuration = usingItem.getUseDuration(self);
        while (this.qualitytools$drawSpeedAccumulator <= -1.0F) {
            if (this.useItemRemaining < maxDuration) {
                this.useItemRemaining++;
            }
            this.qualitytools$drawSpeedAccumulator += 1.0F;
        }
    }

    @ModifyArg(
            method = "travel(Lnet/minecraft/world/phys/Vec3;)V",
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lnet/minecraft/world/entity/LivingEntity;isFallFlying()Z"
                    )
            ),
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;move(Lnet/minecraft/world/entity/MoverType;Lnet/minecraft/world/phys/Vec3;)V",
                    ordinal = 0
            ),
            index = 1
    )
    private Vec3 qualitytools$scaleElytraGlideDisplacement(Vec3 movement) {
        if (!this.isFallFlying()) {
            return movement;
        }
        ItemStack chestStack = this.getItemBySlot(EquipmentSlot.CHEST);
        if (chestStack.isEmpty() || !CategoryBridge.isCategory(chestStack, EquipmentCategory.ELYTRA)) {
            return movement;
        }
        double flightSpeedPct = StackBridge.getStatValue(chestStack, StatType.ELYTRA_FLIGHT_SPEED_PCT);
        if (flightSpeedPct == 0.0) {
            return movement;
        }
        double factor = Math.max(0.0, 1.0 + flightSpeedPct);
        return new Vec3(movement.x * factor, movement.y, movement.z * factor);
    }

    @ModifyVariable(
            method = "hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private float qualitytools$reduceElytraWallImpactDamage(float amount, DamageSource source) {
        if (amount <= 0.0F || !source.is(DamageTypes.FLY_INTO_WALL)) {
            return amount;
        }
        LivingEntity self = (LivingEntity) (Object) this;
        ItemStack chestStack = this.getItemBySlot(EquipmentSlot.CHEST);
        if (!CategoryBridge.isCategory(chestStack, EquipmentCategory.ELYTRA)) {
            return amount;
        }
        if (StackBridge.getEffectiveTier(chestStack) != QualityTier.LEGENDARY) {
            return amount;
        }
        if (AttributeBridge.countEquippedLegendarySetPieces(self) < SetBonusType.REQUIRED_PIECES) {
            return amount;
        }
        return Math.max(0.0F, (float) (amount * (1.0 + SetBonusType.ELYTRA_WALL_DAMAGE_REDUCTION.amount())));
    }
}
