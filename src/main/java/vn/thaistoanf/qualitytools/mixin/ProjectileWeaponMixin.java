package vn.thaistoanf.qualitytools.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.thaistoanf.qualitytools.bridge.StackBridge;
import vn.thaistoanf.qualitytools.core.StatType;

@Mixin(ProjectileWeaponItem.class)
public abstract class ProjectileWeaponMixin {
    @Inject(
            method = "createProjectile(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Z)Lnet/minecraft/world/entity/projectile/Projectile;",
            at = @At("RETURN")
    )
    private void quality_tools_vanilla_plus$scaleArrowBaseDamage(
            Level level,
            LivingEntity shooter,
            ItemStack weapon,
            ItemStack ammo,
            boolean isCrit,
            CallbackInfoReturnable<Projectile> cir
    ) {
        if (cir.getReturnValue() instanceof AbstractArrow arrow) {
            double arrowDamagePct = StackBridge.getStatValue(weapon, StatType.ARROW_DAMAGE_PCT);
            if (arrowDamagePct != 0.0) {
                double baseDamage = ((AbstractArrowAccessor) arrow).quality_tools_vanilla_plus$getBaseDamage();
                arrow.setBaseDamage(Math.max(0.0, baseDamage * (1.0 + arrowDamagePct)));
            }
        }
    }
}
