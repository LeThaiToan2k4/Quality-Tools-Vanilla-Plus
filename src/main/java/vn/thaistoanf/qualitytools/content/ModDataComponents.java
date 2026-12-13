package vn.thaistoanf.qualitytools.content;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import vn.thaistoanf.qualitytools.QualityToolsMod;
import vn.thaistoanf.qualitytools.bridge.QualityData;

public final class ModDataComponents {
    public static final DataComponentType<QualityData> QUALITY_DATA = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            ResourceLocation.fromNamespaceAndPath(QualityToolsMod.MOD_ID, "quality_data"),
            DataComponentType.<QualityData>builder()
                    .persistent(QualityData.CODEC)
                    .networkSynchronized(QualityData.STREAM_CODEC)
                    .cacheEncoding()
                    .build()
    );

    private ModDataComponents() {
    }

    public static void register() {
        // Static initializer registers QUALITY_DATA into BuiltInRegistries.DATA_COMPONENT_TYPE.
    }
}
