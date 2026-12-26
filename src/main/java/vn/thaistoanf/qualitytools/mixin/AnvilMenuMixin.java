package vn.thaistoanf.qualitytools.mixin;

import java.util.Optional;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vn.thaistoanf.qualitytools.bridge.CategoryBridge;
import vn.thaistoanf.qualitytools.bridge.QualityData;
import vn.thaistoanf.qualitytools.bridge.StackBridge;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
    protected AnvilMenuMixin(
            @Nullable MenuType<?> type,
            int containerId,
            Inventory playerInventory,
            ContainerLevelAccess access,
            ItemCombinerMenuSlotDefinition slotDefinition
    ) {
        super(type, containerId, playerInventory, access, slotDefinition);
    }

    @Inject(method = "createResult()V", at = @At("TAIL"))
    private void quality_tools_vanilla_plus$preserveLeftInputQuality(CallbackInfo ci) {
        ItemStack result = this.resultSlots.getItem(0);
        ItemStack leftInput = this.inputSlots.getItem(0);
        if (result.isEmpty() || leftInput.isEmpty() || !CategoryBridge.isSupported(result)) {
            return;
        }

        Optional<QualityData> leftQuality = StackBridge.getExplicitQuality(leftInput);
        if (leftQuality.isPresent()) {
            StackBridge.applyQualityData(result, leftQuality.get());
        } else if (StackBridge.getExplicitQuality(result).isPresent()) {
            StackBridge.clearQualityPreview(result);
        }
    }
}
