package vn.thaistoanf.qualitytools.bridge.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.Nullable;
import vn.thaistoanf.qualitytools.bridge.AttributeBridge;
import vn.thaistoanf.qualitytools.bridge.CategoryBridge;
import vn.thaistoanf.qualitytools.bridge.QualityData;
import vn.thaistoanf.qualitytools.bridge.StackBridge;
import vn.thaistoanf.qualitytools.core.EquipmentCategory;
import vn.thaistoanf.qualitytools.core.QualityTier;
import vn.thaistoanf.qualitytools.core.SetBonusType;
import vn.thaistoanf.qualitytools.core.StatModifier;

public final class GuiBridge {
    private static final int INACTIVE_SET_RGB = 0x808080;

    private static ItemStack pendingTooltipStack = ItemStack.EMPTY;
    private static ItemStack activeTooltipStack = ItemStack.EMPTY;

    private GuiBridge() {
    }

    public static void registerClientTooltipHooks() {
        ItemTooltipCallback.EVENT.register(GuiBridge::onItemTooltip);
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            ScreenEvents.beforeRender(screen).register((s, graphics, mouseX, mouseY, tickDelta) ->
                    clearAllTooltipStacks()
            );
            ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, tickDelta) ->
                    clearAllTooltipStacks()
            );
            ScreenEvents.remove(screen).register(s -> clearAllTooltipStacks());
        });
    }

    public static void setPendingTooltipStack(@Nullable ItemStack stack) {
        pendingTooltipStack = (stack == null || stack.isEmpty()) ? ItemStack.EMPTY : stack;
    }

    public static ItemStack consumePendingTooltipStack() {
        ItemStack stack = pendingTooltipStack;
        pendingTooltipStack = ItemStack.EMPTY;
        return stack;
    }

    public static void clearPendingTooltipStack() {
        pendingTooltipStack = ItemStack.EMPTY;
    }

    public static void setActiveTooltipStack(@Nullable ItemStack stack) {
        activeTooltipStack = (stack == null || stack.isEmpty()) ? ItemStack.EMPTY : stack;
    }

    public static ItemStack consumeActiveTooltipStack() {
        ItemStack stack = activeTooltipStack;
        activeTooltipStack = ItemStack.EMPTY;
        return stack;
    }

    public static void clearActiveTooltipStack() {
        activeTooltipStack = ItemStack.EMPTY;
    }

    public static void clearAllTooltipStacks() {
        pendingTooltipStack = ItemStack.EMPTY;
        activeTooltipStack = ItemStack.EMPTY;
    }

    private static void onItemTooltip(
            ItemStack stack,
            Item.TooltipContext tooltipContext,
            TooltipFlag tooltipFlag,
            List<Component> lines
    ) {
        if (lines.isEmpty()) {
            return;
        }
        Optional<EquipmentCategory> categoryOpt = CategoryBridge.classify(stack);
        if (categoryOpt.isEmpty()) {
            return;
        }
        EquipmentCategory category = categoryOpt.get();

        List<Component> extraLines = new ArrayList<>();

        Optional<QualityData> dataOpt = StackBridge.getExplicitQuality(stack);
        if (dataOpt.isPresent()) {
            List<Component> nonAttributeStatLines = new ArrayList<>();
            for (StatModifier modifier : dataOpt.get().stats()) {
                if (modifier.type().isNativeAttribute() || modifier.value() == 0.0) {
                    continue;
                }
                nonAttributeStatLines.add(formatNonAttributeStatLine(modifier));
            }
            if (!nonAttributeStatLines.isEmpty()) {
                if (!hasDisplayedAttributeSection(stack)) {
                    extraLines.add(Component.empty());
                }
                extraLines.addAll(nonAttributeStatLines);
            }
        }

        if (category.countsForLegendarySet()
                && StackBridge.getEffectiveTier(stack) == QualityTier.LEGENDARY
                && category.setBonus().isPresent()) {
            LocalPlayer player = Minecraft.getInstance().player;
            int equipped = player != null ? AttributeBridge.countEquippedLegendarySetPieces(player) : 0;
            boolean active = equipped >= SetBonusType.REQUIRED_PIECES;
            TextColor color = TextColor.fromRgb(active ? QualityTier.LEGENDARY.rgbColor() : INACTIVE_SET_RGB);
            Component header = Component.translatable("tooltip.quality_tools_vanilla_plus.set_bonus.header", equipped)
                    .withStyle(style -> style.withColor(color));
            Component bonusLine = Component.literal(" ")
                    .append(getSetBonusDescription(category.setBonus().get()))
                    .withStyle(style -> style.withColor(color));
            extraLines.add(header);
            extraLines.add(bonusLine);
        }

        if (extraLines.isEmpty()) {
            return;
        }

        int insertIndex = findInsertIndexBeforeAdvancedLines(stack, tooltipFlag, lines);
        lines.addAll(insertIndex, extraLines);
    }

    public static List<Component> buildQualityStatPreviewLines(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty() || !CategoryBridge.isSupported(stack)) {
            return List.of();
        }
        Optional<QualityData> dataOpt = StackBridge.getExplicitQuality(stack);
        if (dataOpt.isEmpty() || dataOpt.get().stats().isEmpty()) {
            return List.of();
        }
        List<Component> lines = new ArrayList<>();
        for (StatModifier modifier : dataOpt.get().stats()) {
            if (modifier.value() == 0.0) {
                continue;
            }
            lines.add(formatQualityStatLine(modifier));
        }
        return lines;
    }

    public static Component formatQualityStatLine(StatModifier modifier) {
        if (!modifier.type().isNativeAttribute()) {
            return formatNonAttributeStatLine(modifier);
        }
        Optional<AttributeBridge.NativeAttributeSpec> specOpt = AttributeBridge.resolveNativeAttribute(modifier.type());
        if (specOpt.isEmpty()) {
            return formatNonAttributeStatLine(modifier);
        }
        AttributeBridge.NativeAttributeSpec spec = specOpt.get();
        double rawValue = modifier.value();
        double displayMagnitude = spec.operation() == AttributeModifier.Operation.ADD_VALUE
                ? Math.abs(rawValue)
                : Math.abs(rawValue) * 100.0;
        String formattedValue = ItemAttributeModifiers.ATTRIBUTE_MODIFIER_FORMAT.format(displayMagnitude);
        int operationId = switch (spec.operation()) {
            case ADD_VALUE -> 0;
            case ADD_MULTIPLIED_BASE -> 1;
            case ADD_MULTIPLIED_TOTAL -> 2;
        };
        String modifierKey = (rawValue > 0.0 ? "attribute.modifier.plus." : "attribute.modifier.take.") + operationId;
        ChatFormatting color = modifier.type().isBeneficial(rawValue) ? ChatFormatting.BLUE : ChatFormatting.RED;
        return Component.translatable(
                modifierKey,
                formattedValue,
                Component.translatable("tooltip.quality_tools_vanilla_plus.stat." + modifier.type().serializedName())
        ).withStyle(color);
    }

    private static Component formatNonAttributeStatLine(StatModifier modifier) {
        int pct = (int) Math.round(Math.abs(modifier.value()) * 100.0);
        String signedPct = (modifier.value() > 0.0 ? "+" : "-") + pct + "%";
        ChatFormatting color = modifier.type().isBeneficial(modifier.value()) ? ChatFormatting.BLUE : ChatFormatting.RED;
        return Component.translatable(
                "tooltip.quality_tools_vanilla_plus.stat." + modifier.type().serializedName(),
                signedPct
        ).withStyle(color);
    }

    private static Component getSetBonusDescription(SetBonusType setBonus) {
        return switch (setBonus) {
            case HELMET_OXYGEN_BONUS ->
                    Component.translatable("tooltip.quality_tools_vanilla_plus.set_bonus.helmet_oxygen_bonus");
            case CHESTPLATE_EXPLOSION_KB_RESISTANCE ->
                    Component.translatable("tooltip.quality_tools_vanilla_plus.set_bonus.chestplate_explosion_kb_resistance");
            case LEGGINGS_BURNING_TIME ->
                    Component.translatable("tooltip.quality_tools_vanilla_plus.set_bonus.leggings_burning_time");
            case BOOTS_MOVEMENT_SPEED ->
                    Component.translatable("tooltip.quality_tools_vanilla_plus.set_bonus.boots_movement_speed");
            case ELYTRA_WALL_DAMAGE_REDUCTION ->
                    Component.translatable("tooltip.quality_tools_vanilla_plus.set_bonus.elytra_wall_damage_reduction");
        };
    }

    private static boolean hasDisplayedAttributeSection(ItemStack stack) {
        TooltipDisplay display = stack.getOrDefault(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT);
        if (!display.shows(DataComponents.ATTRIBUTE_MODIFIERS)) {
            return false;
        }
        ItemAttributeModifiers mods = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        return !mods.modifiers().isEmpty();
    }

    private static int findInsertIndexBeforeAdvancedLines(ItemStack stack, TooltipFlag tooltipFlag, List<Component> lines) {
        if (!tooltipFlag.isAdvanced() || lines.isEmpty()) {
            return lines.size();
        }
        String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        int idx = lines.size();
        while (idx > 1) {
            Component line = lines.get(idx - 1);
            if (isVanillaAdvancedLine(line, itemId)) {
                idx--;
            } else {
                break;
            }
        }
        return idx;
    }

    private static boolean isVanillaAdvancedLine(Component line, String itemId) {
        if (line.getContents() instanceof TranslatableContents translatable) {
            String key = translatable.getKey();
            return "item.durability".equals(key) || "item.components".equals(key);
        }
        return itemId.equals(line.getString());
    }

    /**
     * Renders the 5-tier ancient/fantasy tooltip frame for supported equipment only.
     *
     * @return {@code true} if a custom gear tooltip frame was drawn; {@code false} to keep Vanilla rendering.
     */
    public static boolean renderTierTooltipFrame(
            GuiGraphics graphics,
            @Nullable ItemStack stack,
            int x,
            int y,
            int width,
            int height
    ) {
        if (stack == null || stack.isEmpty() || !CategoryBridge.isSupported(stack)) {
            return false;
        }

        QualityTier tier = StackBridge.getEffectiveTier(stack);
        int left = x - 4;
        int top = y - 4;
        int right = x + width + 4;
        int bottom = y + height + 4;

        switch (tier) {
            case POOR -> renderPoorFrame(graphics, left, top, right, bottom);
            case COMMON -> renderCommonFrame(graphics, left, top, right, bottom);
            case UNCOMMON -> renderUncommonFrame(graphics, left, top, right, bottom);
            case EPIC -> renderEpicFrame(graphics, left, top, right, bottom);
            case LEGENDARY -> renderLegendaryFrame(graphics, left, top, right, bottom);
        }
        return true;
    }

    private static void renderPoorFrame(GuiGraphics g, int l, int t, int r, int b) {
        // Dark weathered charcoal-rust background
        fillRoundedPanel(g, l, t, r, b, 0xF20C0A0A, 0xF2171413, 0xF21E1714);

        // Tarnished cracked iron border
        drawBorderGradient(g, l + 1, t + 1, r - 1, b - 1, 0xFF8C8987, 0xFF565352);

        // Subtle rust patches along the iron frame
        int w = r - l;
        if (w >= 24) {
            g.fill(l + 6, t + 1, l + 11, t + 2, 0xFF7B4A2D);
            g.fill(r - 12, b - 2, r - 7, b - 1, 0xFF6B3D24);
            // Cracks notched into the rusted border
            pixel(g, r - 8, t + 1, 0xFF141110);
            pixel(g, r - 8, t + 2, 0xFF2B2523);
            pixel(g, l + 9, b - 2, 0xFF141110);
            pixel(g, l + 10, b - 3, 0xFF2B2523);
        }

        // Cobweb threads in top-left and bottom-right inner corners
        pixel(g, l + 2, t + 2, 0x99C4C4C4);
        pixel(g, l + 3, t + 2, 0x66A8A8A8);
        pixel(g, l + 2, t + 3, 0x66A8A8A8);
        pixel(g, l + 4, t + 2, 0x449E9E9E);
        pixel(g, l + 2, t + 4, 0x449E9E9E);
        pixel(g, l + 3, t + 3, 0x55B8B8B8);

        pixel(g, r - 3, b - 3, 0x88BDBDBD);
        pixel(g, r - 4, b - 3, 0x559E9E9E);
        pixel(g, r - 3, b - 4, 0x559E9E9E);
        pixel(g, r - 4, b - 4, 0x449E9E9E);

        // Dull iron corner caps
        drawCornerPixel(g, l, t, r, b, 0xFF9E9E9E, 0xFF4A4645);
    }

    private static void renderCommonFrame(GuiGraphics g, int l, int t, int r, int b) {
        // Dark ancient slate background
        fillRoundedPanel(g, l, t, r, b, 0xF2080A0E, 0xF2151920, 0xF20E1117);

        // Beveled slate frame + recessed inner hairline
        drawBorderGradient(g, l + 1, t + 1, r - 1, b - 1, 0xFF7B8794, 0xFF46505C);
        drawBorderSolid(g, l + 2, t + 2, r - 2, b - 2, 0x66252B34);

        // Metallic corner rivets at all 4 corners
        drawRivet(g, l + 1, t + 1);
        drawRivet(g, r - 3, t + 1);
        drawRivet(g, l + 1, b - 3);
        drawRivet(g, r - 3, b - 3);
    }

    private static void renderUncommonFrame(GuiGraphics g, int l, int t, int r, int b) {
        // Deep forest-jade background
        fillRoundedPanel(g, l, t, r, b, 0xF206100A, 0xF20D1F15, 0xF208150E);

        // Mossy emerald border + dark jade inner hairline
        drawBorderGradient(g, l + 1, t + 1, r - 1, b - 1, 0xFF55FF55, 0xFF1D8F40);
        drawBorderSolid(g, l + 2, t + 2, r - 2, b - 2, 0x88144D26);

        // Moss accents along outer edges
        int w = r - l;
        if (w >= 26) {
            g.fill(l + 5, t + 1, l + 8, t + 2, 0xFF2D7A3E);
            g.fill(r - 8, b - 2, r - 5, b - 1, 0xFF246633);
        }

        // Carved emerald corner rune brackets
        drawCornerBracket(g, l, t, r, b, 0xFF8CFF8C, 0xFF24A84B);

        // Centered carved emerald rune ticks on top and bottom borders
        if (w >= 24) {
            int cx = (l + r) / 2;
            g.fill(cx - 2, t, cx + 3, t + 1, 0xFF24A84B);
            pixel(g, cx, t, 0xFFA8FFA8);
            pixel(g, cx, t + 1, 0xFF55FF55);

            g.fill(cx - 2, b - 1, cx + 3, b, 0xFF1A7836);
            pixel(g, cx, b - 1, 0xFF70FF70);
        }
    }

    private static void renderEpicFrame(GuiGraphics g, int l, int t, int r, int b) {
        // Deep void-amethyst background
        fillRoundedPanel(g, l, t, r, b, 0xF20B0514, 0xF21B0F2B, 0xF211081E);

        // Luminous amethyst gradient border + glowing violet inner hairline
        drawBorderGradient(g, l + 1, t + 1, r - 1, b - 1, 0xFFD8B4FE, 0xFF8B3FE8);
        drawBorderSolid(g, l + 2, t + 2, r - 2, b - 2, 0xAA581C87);

        // Faceted glowing amethyst crystals at all 4 corners
        drawCornerGem(g, l, t, r, b, 0xFFF5EBFF, 0xFFC084FC, 0xFF6B21A8);

        // Glowing arcane rune chevrons centered on top and bottom borders
        int w = r - l;
        if (w >= 28) {
            int cx = (l + r) / 2;
            g.fill(cx - 4, t, cx + 5, t + 1, 0xFF7E22CE);
            g.fill(cx - 2, t, cx + 3, t + 1, 0xFFC084FC);
            pixel(g, cx, t, 0xFFF3E8FF);
            pixel(g, cx, t + 1, 0xFFD8B4FE);

            g.fill(cx - 4, b - 1, cx + 5, b, 0xFF6B21A8);
            g.fill(cx - 2, b - 1, cx + 3, b, 0xFFA855F7);
            pixel(g, cx, b - 1, 0xFFE9D5FF);
        }
    }

    private static void renderLegendaryFrame(GuiGraphics g, int l, int t, int r, int b) {
        // Regal deep warm bronze-obsidian background
        fillRoundedPanel(g, l, t, r, b, 0xF2140B02, 0xF2241809, 0xF2150D04);

        // Outer antique bronze shadow trim + embossed burnished gold main border + inner gilt filigree
        drawBorderSolid(g, l, t, r, b, 0xFF6E4105);
        drawBorderGradient(g, l + 1, t + 1, r - 1, b - 1, 0xFFFFE57F, 0xFFCC7A00);
        drawBorderSolid(g, l + 2, t + 2, r - 2, b - 2, 0x88FFAA00);

        // Ornate stepped gold filigree corners with embedded glowing amber-ruby gems
        drawCornerGem(g, l, t, r, b, 0xFFFFF6C2, 0xFFFFAA00, 0xFF8C4A00);
        // Inner filigree gold dots
        pixel(g, l + 3, t + 3, 0xFFFFD54F);
        pixel(g, r - 4, t + 3, 0xFFFFD54F);
        pixel(g, l + 3, b - 4, 0xFFFFD54F);
        pixel(g, r - 4, b - 4, 0xFFFFD54F);

        // Embossed ancient gold crest centered on top and bottom edges
        int w = r - l;
        if (w >= 30) {
            int cx = (l + r) / 2;
            g.fill(cx - 5, t, cx + 6, t + 1, 0xFFB86B00);
            g.fill(cx - 3, t, cx + 4, t + 1, 0xFFFFCC33);
            g.fill(cx - 1, t - 1, cx + 2, t, 0xFFFFAA00);
            pixel(g, cx, t - 1, 0xFFFFF6C2);
            pixel(g, cx, t, 0xFFFFE066);
            pixel(g, cx, t + 1, 0xFFFFAA00);

            g.fill(cx - 4, b - 1, cx + 5, b, 0xFF9E5800);
            g.fill(cx - 2, b - 1, cx + 3, b, 0xFFFFAA00);
            pixel(g, cx, b, 0xFFFFCC33);
            pixel(g, cx, b - 1, 0xFFFFE57F);
        }
    }

    private static void fillRoundedPanel(
            GuiGraphics g,
            int l,
            int t,
            int r,
            int b,
            int outerShadow,
            int bgTop,
            int bgBottom
    ) {
        // Outer 1px silhouette with 1px beveled corners (matches Vanilla TooltipRenderUtil shape)
        g.fill(l + 1, t, r - 1, t + 1, outerShadow);
        g.fill(l + 1, b - 1, r - 1, b, outerShadow);
        g.fill(l, t + 1, l + 1, b - 1, outerShadow);
        g.fill(r - 1, t + 1, r, b - 1, outerShadow);
        // Main vertical gradient interior
        g.fillGradient(l + 1, t + 1, r - 1, b - 1, bgTop, bgBottom);
    }

    private static void drawBorderGradient(GuiGraphics g, int l, int t, int r, int b, int topColor, int bottomColor) {
        g.fill(l, t, r, t + 1, topColor);
        g.fill(l, b - 1, r, b, bottomColor);
        g.fillGradient(l, t + 1, l + 1, b - 1, topColor, bottomColor);
        g.fillGradient(r - 1, t + 1, r, b - 1, topColor, bottomColor);
    }

    private static void drawBorderSolid(GuiGraphics g, int l, int t, int r, int b, int color) {
        g.fill(l, t, r, t + 1, color);
        g.fill(l, b - 1, r, b, color);
        g.fill(l, t + 1, l + 1, b - 1, color);
        g.fill(r - 1, t + 1, r, b - 1, color);
    }

    private static void drawRivet(GuiGraphics g, int x, int y) {
        pixel(g, x, y, 0xFFB8C4D0);
        pixel(g, x + 1, y, 0xFF6B7785);
        pixel(g, x, y + 1, 0xFF6B7785);
        pixel(g, x + 1, y + 1, 0xFF282E38);
    }

    private static void drawCornerPixel(GuiGraphics g, int l, int t, int r, int b, int topColor, int bottomColor) {
        pixel(g, l + 1, t + 1, topColor);
        pixel(g, r - 2, t + 1, topColor);
        pixel(g, l + 1, b - 2, bottomColor);
        pixel(g, r - 2, b - 2, bottomColor);
    }

    private static void drawCornerBracket(GuiGraphics g, int l, int t, int r, int b, int bright, int mid) {
        // Top-left
        g.fill(l, t, l + 3, t + 1, mid);
        g.fill(l, t, l + 1, t + 3, mid);
        pixel(g, l + 1, t + 1, bright);
        // Top-right
        g.fill(r - 3, t, r, t + 1, mid);
        g.fill(r - 1, t, r, t + 3, mid);
        pixel(g, r - 2, t + 1, bright);
        // Bottom-left
        g.fill(l, b - 1, l + 3, b, mid);
        g.fill(l, b - 3, l + 1, b, mid);
        pixel(g, l + 1, b - 2, bright);
        // Bottom-right
        g.fill(r - 3, b - 1, r, b, mid);
        g.fill(r - 1, b - 3, r, b, mid);
        pixel(g, r - 2, b - 2, bright);
    }

    private static void drawCornerGem(GuiGraphics g, int l, int t, int r, int b, int specular, int gem, int bezel) {
        // Top-left
        g.fill(l, t, l + 4, t + 1, bezel);
        g.fill(l, t, l + 1, t + 4, bezel);
        g.fill(l + 1, t + 1, l + 3, t + 3, gem);
        pixel(g, l + 1, t + 1, specular);

        // Top-right
        g.fill(r - 4, t, r, t + 1, bezel);
        g.fill(r - 1, t, r, t + 4, bezel);
        g.fill(r - 3, t + 1, r - 1, t + 3, gem);
        pixel(g, r - 2, t + 1, specular);

        // Bottom-left
        g.fill(l, b - 1, l + 4, b, bezel);
        g.fill(l, b - 4, l + 1, b, bezel);
        g.fill(l + 1, b - 3, l + 3, b - 1, gem);
        pixel(g, l + 1, b - 2, specular);

        // Bottom-right
        g.fill(r - 4, b - 1, r, b, bezel);
        g.fill(r - 1, b - 4, r, b, bezel);
        g.fill(r - 3, b - 3, r - 1, b - 1, gem);
        pixel(g, r - 2, b - 2, specular);
    }

    private static void pixel(GuiGraphics g, int x, int y, int color) {
        g.fill(x, y, x + 1, y + 1, color);
    }
}
