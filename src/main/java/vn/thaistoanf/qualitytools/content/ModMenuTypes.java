package vn.thaistoanf.qualitytools.content;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import vn.thaistoanf.qualitytools.QualityToolsMod;

public final class ModMenuTypes {
    public static final MenuType<ReforgingMenu> REFORGING_MENU = Registry.register(
            BuiltInRegistries.MENU,
            ResourceLocation.fromNamespaceAndPath(QualityToolsMod.MOD_ID, "reforging_station"),
            new MenuType<>(ReforgingMenu::new, FeatureFlags.VANILLA_SET)
    );

    private ModMenuTypes() {
    }

    public static void register() {
        // Static initializer registers REFORGING_MENU into BuiltInRegistries.MENU.
    }
}
