package vn.thaistoanf.qualitytools.content;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import vn.thaistoanf.qualitytools.QualityToolsMod;

public final class ModBlocks {
    private static final ResourceLocation REFORGING_STATION_ID = ResourceLocation.fromNamespaceAndPath(
            QualityToolsMod.MOD_ID,
            "reforging_station"
    );

    private static final ResourceKey<Block> REFORGING_STATION_BLOCK_KEY = ResourceKey.create(
            Registries.BLOCK,
            REFORGING_STATION_ID
    );

    private static final ResourceKey<Item> REFORGING_STATION_ITEM_KEY = ResourceKey.create(
            Registries.ITEM,
            REFORGING_STATION_ID
    );

    public static final Block REFORGING_STATION = Registry.register(
            BuiltInRegistries.BLOCK,
            REFORGING_STATION_BLOCK_KEY,
            new ReforgingStationBlock(
                    BlockBehaviour.Properties.of()
                            .setId(REFORGING_STATION_BLOCK_KEY)
                            .mapColor(MapColor.METAL)
                            .instrument(NoteBlockInstrument.BASEDRUM)
                            .requiresCorrectToolForDrops()
                            .strength(5.0F, 1200.0F)
                            .sound(SoundType.ANVIL)
                            .noOcclusion()
            )
    );

    public static final Item REFORGING_STATION_ITEM = Registry.register(
            BuiltInRegistries.ITEM,
            REFORGING_STATION_ITEM_KEY,
            new BlockItem(
                    REFORGING_STATION,
                    new Item.Properties()
                            .setId(REFORGING_STATION_ITEM_KEY)
                            .useBlockDescriptionPrefix()
            )
    );

    private ModBlocks() {
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(entries -> entries.accept(REFORGING_STATION_ITEM));
    }
}
