package vn.thaistoanf.qualitytools.content;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import vn.thaistoanf.qualitytools.QualityToolsMod;

public final class ModLootFunctions {
    public static final LootItemFunctionType<ApplyQualityLootFunction> APPLY_QUALITY = Registry.register(
            BuiltInRegistries.LOOT_FUNCTION_TYPE,
            ResourceLocation.fromNamespaceAndPath(QualityToolsMod.MOD_ID, "apply_quality"),
            new LootItemFunctionType<>(ApplyQualityLootFunction.CODEC)
    );

    private ModLootFunctions() {
    }

    public static void register() {
        // Static initializer registers APPLY_QUALITY into BuiltInRegistries.LOOT_FUNCTION_TYPE.
    }
}
