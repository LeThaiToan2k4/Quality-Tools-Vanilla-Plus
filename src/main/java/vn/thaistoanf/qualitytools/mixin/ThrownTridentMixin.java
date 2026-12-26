package vn.thaistoanf.qualitytools.mixin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import vn.thaistoanf.qualitytools.bridge.StackBridge;
import vn.thaistoanf.qualitytools.core.StatType;

@Mixin(ThrownTrident.class)
public abstract class ThrownTridentMixin extends AbstractArrow {
    protected ThrownTridentMixin(EntityType<? extends AbstractArrow> entityType, Level level) {
        super(entityType, level);
    }

    @ModifyArg(
            method = "onHitEntity(Lnet/minecraft/world/phys/EntityHitResult;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;modifyDamage(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;F)F"
            ),
            index = 4
    )
    private float quality_tools_vanilla_plus$scaleThrownTridentDamage(float baseDamage) {
        double thrownDamagePct = StackBridge.getStatValue(this.getWeaponItem(), StatType.THROWN_TRIDENT_DAMAGE_PCT);
        if (thrownDamagePct == 0.0) {
            return baseDamage;
        }
        return Math.max(0.0F, (float) (baseDamage * (1.0 + thrownDamagePct)));
    }
}
