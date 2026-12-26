package vn.thaistoanf.qualitytools.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vn.thaistoanf.qualitytools.bridge.CategoryBridge;
import vn.thaistoanf.qualitytools.bridge.CraftingSlotCarrier;
import vn.thaistoanf.qualitytools.bridge.StackBridge;
import vn.thaistoanf.qualitytools.content.ModDataComponents;

@Mixin({CraftingMenu.class, InventoryMenu.class})
public abstract class CraftingQuickMoveMixin {
    @Unique
    @Nullable
    private ItemStack quality_tools_vanilla_plus$previewBackup;

    @Inject(
            method = "quickMoveStack(Lnet/minecraft/world/entity/player/Player;I)Lnet/minecraft/world/item/ItemStack;",
            at = @At("HEAD")
    )
    private void quality_tools_vanilla_plus$prepareQuickMoveRoll(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
        this.quality_tools_vanilla_plus$previewBackup = null;
        if (index != 0 || player.level().isClientSide()) {
            return;
        }
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        if (menu.slots.isEmpty() || !(menu.slots.get(0) instanceof ResultSlot resultSlot) || !resultSlot.hasItem()) {
            return;
        }
        ItemStack preview = resultSlot.getItem();
        if (!CategoryBridge.isSupported(preview) || preview.has(ModDataComponents.QUALITY_DATA)) {
            return;
        }
        ItemStack backup = preview.copy();
        CraftingContainer craftSlots = ((CraftingSlotCarrier) resultSlot).quality_tools_vanilla_plus$getCraftSlots();
        if (StackBridge.rollCraftedOutputIfEligible(player, craftSlots, preview)) {
            this.quality_tools_vanilla_plus$previewBackup = backup;
        }
    }

    @Inject(
            method = "quickMoveStack(Lnet/minecraft/world/entity/player/Player;I)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN")
    )
    private void quality_tools_vanilla_plus$restorePreviewIfNotMoved(Player player, int index, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack backup = this.quality_tools_vanilla_plus$previewBackup;
        this.quality_tools_vanilla_plus$previewBackup = null;
        ItemStack returnValue = cir.getReturnValue();
        if (backup != null && (returnValue == null || returnValue.isEmpty())) {
            AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
            if (!menu.slots.isEmpty() && menu.slots.get(0) instanceof ResultSlot resultSlot && resultSlot.hasItem()) {
                resultSlot.set(backup);
            }
        }
    }
}
