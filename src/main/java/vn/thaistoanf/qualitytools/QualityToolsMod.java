package vn.thaistoanf.qualitytools;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import vn.thaistoanf.qualitytools.content.ModBlocks;
import vn.thaistoanf.qualitytools.content.ModDataComponents;
import vn.thaistoanf.qualitytools.content.ModLootFunctions;
import vn.thaistoanf.qualitytools.content.ModMenuTypes;
import vn.thaistoanf.qualitytools.content.QualityLootHandler;
import vn.thaistoanf.qualitytools.content.SetBonusEquipmentHandler;

public final class QualityToolsMod implements ModInitializer {
    public static final String MOD_ID = "quality_tools_vanilla_plus";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModDataComponents.register();
        ModBlocks.register();
        ModMenuTypes.register();
        ModLootFunctions.register();
        QualityLootHandler.register();
        SetBonusEquipmentHandler.register();
    }
}
