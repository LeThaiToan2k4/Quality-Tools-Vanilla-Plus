package vn.thaistoanf.qualitytools.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;
import vn.thaistoanf.qualitytools.bridge.client.GuiBridge;
import vn.thaistoanf.qualitytools.content.ModBlocks;
import vn.thaistoanf.qualitytools.content.ModMenuTypes;
import vn.thaistoanf.qualitytools.content.client.ReforgingScreen;

public final class QualityToolsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockRenderLayerMap.INSTANCE.putBlock(ModBlocks.REFORGING_STATION, RenderType.cutout());
        MenuScreens.register(ModMenuTypes.REFORGING_MENU, ReforgingScreen::new);
        GuiBridge.registerClientTooltipHooks();
    }
}
