package vn.thaistoanf.qualitytools.content;

import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.minecraft.resources.ResourceLocation;

public final class QualityLootHandler {
    private static final String CHEST_LOOT_PREFIX = "chests/";

    private QualityLootHandler() {
    }

    public static void register() {
        LootTableEvents.MODIFY.register((key, tableBuilder, source, registries) -> {
            ResourceLocation tableId = key.location();
            if (tableId.getPath().startsWith(CHEST_LOOT_PREFIX)) {
                tableBuilder.apply(ApplyQualityLootFunction.builder(tableId));
            }
        });
    }
}
