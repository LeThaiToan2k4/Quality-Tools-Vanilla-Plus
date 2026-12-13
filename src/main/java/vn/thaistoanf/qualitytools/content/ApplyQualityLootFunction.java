package vn.thaistoanf.qualitytools.content;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import org.jetbrains.annotations.Nullable;
import vn.thaistoanf.qualitytools.bridge.CategoryBridge;
import vn.thaistoanf.qualitytools.bridge.StackBridge;
import vn.thaistoanf.qualitytools.core.EquipmentCategory;
import vn.thaistoanf.qualitytools.core.QualityRoller;
import vn.thaistoanf.qualitytools.core.RollOutcome;
import vn.thaistoanf.qualitytools.core.RollSource;

public final class ApplyQualityLootFunction implements LootItemFunction {
    private static final ResourceLocation END_CITY_TREASURE = ResourceLocation.withDefaultNamespace("chests/end_city_treasure");
    private static final ResourceLocation ANCIENT_CITY = ResourceLocation.withDefaultNamespace("chests/ancient_city");

    public static final MapCodec<ApplyQualityLootFunction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("loot_table").forGetter(ApplyQualityLootFunction::lootTableId)
    ).apply(instance, ApplyQualityLootFunction::new));

    private final ResourceLocation lootTableId;

    public ApplyQualityLootFunction(ResourceLocation lootTableId) {
        this.lootTableId = Objects.requireNonNull(lootTableId, "lootTableId");
    }

    public ResourceLocation lootTableId() {
        return this.lootTableId;
    }

    public static LootItemFunction.Builder builder(ResourceLocation lootTableId) {
        Objects.requireNonNull(lootTableId, "lootTableId");
        return () -> new ApplyQualityLootFunction(lootTableId);
    }

    @Override
    public LootItemFunctionType<ApplyQualityLootFunction> getType() {
        return ModLootFunctions.APPLY_QUALITY;
    }

    @Override
    public ItemStack apply(@Nullable ItemStack stack, @Nullable LootContext context) {
        if (stack == null || stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (context == null || stack.has(ModDataComponents.QUALITY_DATA)) {
            return stack;
        }

        Optional<EquipmentCategory> categoryOpt = CategoryBridge.classify(stack);
        if (categoryOpt.isEmpty()) {
            return stack;
        }

        RollSource rollSource = resolveChestRollSource(this.lootTableId, stack);
        RandomSource random = context.getRandom();
        RollOutcome outcome = QualityRoller.rollAcquisition(rollSource, categoryOpt.get(), random::nextInt);
        StackBridge.applyRollOutcome(stack, outcome);
        return stack;
    }

    private static RollSource resolveChestRollSource(ResourceLocation tableId, ItemStack stack) {
        if (END_CITY_TREASURE.equals(tableId)) {
            return RollSource.LOOT_CHEST_HIGH_TIER;
        }
        if (ANCIENT_CITY.equals(tableId) && stack.is(ItemTags.PICKAXES)) {
            return RollSource.LOOT_CHEST_HIGH_TIER;
        }
        return RollSource.LOOT_CHEST_STANDARD;
    }
}
