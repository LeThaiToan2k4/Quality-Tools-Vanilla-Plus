package vn.thaistoanf.qualitytools.bridge;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import vn.thaistoanf.qualitytools.QualityToolsMod;
import vn.thaistoanf.qualitytools.content.ModDataComponents;
import vn.thaistoanf.qualitytools.core.EquipmentCategory;
import vn.thaistoanf.qualitytools.core.QualityRoller;
import vn.thaistoanf.qualitytools.core.QualityTier;
import vn.thaistoanf.qualitytools.core.RollOutcome;
import vn.thaistoanf.qualitytools.core.RollSource;
import vn.thaistoanf.qualitytools.core.StatType;

public final class StackBridge {
    private StackBridge() {
    }

    public static Optional<QualityData> getExplicitQuality(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(stack.get(ModDataComponents.QUALITY_DATA));
    }

    public static QualityTier getEffectiveTier(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty() || !CategoryBridge.isSupported(stack)) {
            return QualityTier.COMMON;
        }
        QualityData data = stack.get(ModDataComponents.QUALITY_DATA);
        return data != null ? data.tier() : QualityTier.COMMON;
    }

    public static int getReforgePity(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        QualityData data = stack.get(ModDataComponents.QUALITY_DATA);
        return data != null ? data.reforgePity() : 0;
    }

    public static double getStatValue(@Nullable ItemStack stack, StatType type) {
        Objects.requireNonNull(type, "type");
        if (stack == null || stack.isEmpty() || !CategoryBridge.isSupported(stack)) {
            return 0.0;
        }
        QualityData data = stack.get(ModDataComponents.QUALITY_DATA);
        return data != null ? data.statValue(type) : 0.0;
    }

    public static void applyRollOutcome(ItemStack stack, RollOutcome outcome) {
        Objects.requireNonNull(stack, "stack");
        Objects.requireNonNull(outcome, "outcome");
        applyQualityData(stack, QualityData.fromOutcome(outcome));
    }

    public static void applyQualityData(ItemStack stack, QualityData data) {
        Objects.requireNonNull(stack, "stack");
        Objects.requireNonNull(data, "data");
        if (stack.isEmpty()) {
            return;
        }
        Optional<EquipmentCategory> categoryOpt = CategoryBridge.classify(stack);
        if (categoryOpt.isEmpty()) {
            return;
        }
        stack.set(ModDataComponents.QUALITY_DATA, data);
        AttributeBridge.applyAttributes(stack, categoryOpt.get(), data);
    }

    public static void applyQuality(ItemStack stack, QualityData data) {
        applyQualityData(stack, data);
    }

    public static void reapplyQualityEffects(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        Optional<EquipmentCategory> categoryOpt = CategoryBridge.classify(stack);
        if (categoryOpt.isEmpty()) {
            return;
        }
        Optional<QualityData> explicit = getExplicitQuality(stack);
        if (explicit.isPresent()) {
            AttributeBridge.applyAttributes(stack, categoryOpt.get(), explicit.get());
        }
    }

    public static void recalculateForUpgrade(@Nullable ItemStack stack) {
        reapplyQualityEffects(stack);
    }

    public static void resetToCommon(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty() || !CategoryBridge.isSupported(stack)) {
            return;
        }
        applyQualityData(stack, QualityData.DEFAULT_COMMON);
    }

    public static void clearQualityPreview(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        stack.remove(ModDataComponents.QUALITY_DATA);
        if (CategoryBridge.isSupported(stack)) {
            AttributeBridge.restorePrototypeStats(stack);
        }
    }

    public static int countEquippedLegendaryPieces(@Nullable LivingEntity entity) {
        return AttributeBridge.countEquippedLegendarySetPieces(entity);
    }

    public static boolean hasStyledNameOverride(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty() || !CategoryBridge.isSupported(stack)) {
            return false;
        }
        return getEffectiveTier(stack) != QualityTier.COMMON;
    }

    public static String tierPrefixTranslationKey(QualityTier tier) {
        Objects.requireNonNull(tier, "tier");
        return "quality." + QualityToolsMod.MOD_ID + ".prefix." + tier.serializedName();
    }

    /**
     * Builds the display-layer item name without mutating {@link DataComponents#CUSTOM_NAME}
     * or polluting raw {@link ItemStack#getHoverName()}.
     * <ul>
     *     <li>{@code COMMON} or unsupported items keep untouched Vanilla name and rarity color.</li>
     *     <li>Non-{@code COMMON} default names prepend the localized tier prefix + space in tier RGB color.</li>
     *     <li>Non-{@code COMMON} Anvil-renamed items omit the prefix, keep italic, and force tier RGB color.</li>
     * </ul>
     */
    public static MutableComponent buildStyledDisplayName(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return Component.empty();
        }
        Component baseHoverName = stack.getHoverName();
        if (!hasStyledNameOverride(stack)) {
            MutableComponent vanilla = Component.empty()
                    .append(baseHoverName)
                    .withStyle(stack.getRarity().color());
            if (stack.has(DataComponents.CUSTOM_NAME)) {
                vanilla.withStyle(ChatFormatting.ITALIC);
            }
            return vanilla;
        }

        QualityTier tier = getEffectiveTier(stack);
        TextColor tierColor = TextColor.fromRgb(tier.rgbColor());

        if (stack.has(DataComponents.CUSTOM_NAME)) {
            MutableComponent styledCustom = recolorComponent(baseHoverName, tierColor);
            styledCustom.setStyle(styledCustom.getStyle().withItalic(true));
            return styledCustom;
        }

        Style tierStyle = Style.EMPTY.withColor(tierColor);
        MutableComponent prefixed = Component.empty().setStyle(tierStyle);
        prefixed.append(Component.translatable(tierPrefixTranslationKey(tier)).setStyle(tierStyle));
        prefixed.append(Component.literal(" ").setStyle(tierStyle));
        prefixed.append(recolorComponent(baseHoverName, tierColor));
        return prefixed;
    }

    public static MutableComponent applyStyledDisplayName(@Nullable ItemStack stack, MutableComponent original) {
        if (!hasStyledNameOverride(stack)) {
            return original;
        }
        return buildStyledDisplayName(stack);
    }

    public static Component applyStyledHoverName(@Nullable ItemStack stack, @Nullable Component baseHoverName) {
        if (baseHoverName == null) {
            return Component.empty();
        }
        if (!hasStyledNameOverride(stack)) {
            return baseHoverName;
        }
        return buildStyledDisplayName(stack);
    }

    public static boolean rollCraftedOutputIfEligible(
            @Nullable Player player,
            @Nullable CraftingContainer craftSlots,
            @Nullable ItemStack output
    ) {
        if (player == null
                || craftSlots == null
                || output == null
                || output.isEmpty()
                || player.level().isClientSide()
                || output.has(ModDataComponents.QUALITY_DATA)) {
            return false;
        }
        Optional<EquipmentCategory> categoryOpt = CategoryBridge.classify(output);
        if (categoryOpt.isEmpty()) {
            return false;
        }
        RollSource source = isTwoItemCraftingRepair(craftSlots, output) ? RollSource.CRAFT_REPAIR : RollSource.CRAFT_NEW;
        RollOutcome outcome = QualityRoller.rollAcquisition(source, categoryOpt.get(), player.getRandom()::nextInt);
        applyRollOutcome(output, outcome);
        return true;
    }

    public static boolean isTwoItemCraftingRepair(CraftingContainer craftSlots, ItemStack output) {
        ItemStack first = ItemStack.EMPTY;
        ItemStack second = ItemStack.EMPTY;
        for (int i = 0; i < craftSlots.getContainerSize(); i++) {
            ItemStack slotStack = craftSlots.getItem(i);
            if (slotStack.isEmpty()) {
                continue;
            }
            if (first.isEmpty()) {
                first = slotStack;
            } else if (second.isEmpty()) {
                second = slotStack;
            } else {
                return false;
            }
        }
        if (first.isEmpty() || second.isEmpty()) {
            return false;
        }
        return first.is(second.getItem())
                && first.is(output.getItem())
                && first.getCount() == 1
                && second.getCount() == 1
                && first.has(DataComponents.MAX_DAMAGE)
                && second.has(DataComponents.MAX_DAMAGE);
    }

    private static MutableComponent recolorComponent(Component source, TextColor color) {
        MutableComponent copy = source.plainCopy().setStyle(source.getStyle().withColor(color));
        for (Component sibling : source.getSiblings()) {
            copy.append(recolorComponent(sibling, color));
        }
        return copy;
    }
}
