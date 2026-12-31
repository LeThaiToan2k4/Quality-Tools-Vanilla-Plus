package vn.thaistoanf.qualitytools.content.client;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import vn.thaistoanf.qualitytools.QualityToolsMod;
import vn.thaistoanf.qualitytools.bridge.StackBridge;
import vn.thaistoanf.qualitytools.bridge.client.GuiBridge;
import vn.thaistoanf.qualitytools.client.ClientUiPreferences;
import vn.thaistoanf.qualitytools.content.ReforgingMenu;
import vn.thaistoanf.qualitytools.core.QualityTier;

public final class ReforgingScreen extends AbstractContainerScreen<ReforgingMenu> {
    private static final ResourceLocation LIGHT_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            QualityToolsMod.MOD_ID,
            "textures/gui/reforging_station_light.png"
    );
    private static final ResourceLocation DARK_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            QualityToolsMod.MOD_ID,
            "textures/gui/reforging_station_dark.png"
    );

    private static final int TEXTURE_SIZE = 256;
    private static final int LIGHT_LABEL_COLOR = 0xFF404040;
    private static final int DARK_LABEL_COLOR = 0xFFE4E4EC;

    // Reforge Button bounds & atlas coordinates
    public static final int REFORGE_BUTTON_OFFSET_X = 117;
    public static final int REFORGE_BUTTON_OFFSET_Y = 40;
    public static final int REFORGE_BUTTON_WIDTH = 42;
    public static final int REFORGE_BUTTON_HEIGHT = 22;
    private static final int REFORGE_SPRITE_U = 176;
    private static final int REFORGE_SPRITE_NORMAL_V = 0;
    private static final int REFORGE_SPRITE_HOVER_V = 24;
    private static final int REFORGE_SPRITE_DISABLED_V = 48;

    // Theme Toggle Button bounds & atlas coordinates
    public static final int THEME_BUTTON_OFFSET_X = 148;
    public static final int THEME_BUTTON_OFFSET_Y = 5;
    public static final int THEME_BUTTON_SIZE = 14;
    private static final int THEME_SPRITE_NORMAL_U = 176;
    private static final int THEME_SPRITE_HOVER_U = 192;
    private static final int THEME_SPRITE_V = 110;

    // Active flow arrow overlays & Legendary gear frame atlas coordinates
    private static final int SMALL_ARROW_U = 176;
    private static final int SMALL_ARROW_V = 72;
    private static final int SMALL_ARROW_W = 11;
    private static final int SMALL_ARROW_H = 7;
    private static final int BIG_ARROW_U = 192;
    private static final int BIG_ARROW_V = 72;
    private static final int BIG_ARROW_W = 14;
    private static final int BIG_ARROW_H = 9;
    private static final int LEGENDARY_FRAME_U = 220;
    private static final int LEGENDARY_FRAME_V = 0;
    private static final int LEGENDARY_FRAME_SIZE = 20;

    // Ghost slot icon atlas coordinates (16x16)
    private static final int GHOST_GEAR_U = 176;
    private static final int GHOST_MATERIAL_U = 194;
    private static final int GHOST_AMETHYST_U = 212;
    private static final int GHOST_ICON_V = 88;
    private static final int GHOST_ICON_SIZE = 16;

    private static final long ENTER_REFORGE_COOLDOWN_MS = 200L;

    private boolean darkMode;
    private boolean enterKeyHeld;
    private long lastEnterReforgeMs;
    @Nullable
    private ReforgeIconButton reforgeButton;
    @Nullable
    private ThemeToggleButton themeToggleButton;

    public ReforgingScreen(ReforgingMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = this.imageHeight - 94;
        this.darkMode = ClientUiPreferences.isDarkMode();
    }

    @Override
    protected void init() {
        super.init();
        int titleWidth = this.font.width(this.title);
        int centeredX = (this.imageWidth - titleWidth) / 2;
        int maxTitleX = Math.max(12, THEME_BUTTON_OFFSET_X - 4 - titleWidth);
        this.titleLabelX = Math.max(12, Math.min(centeredX, maxTitleX));
        this.titleLabelY = 8;

        this.reforgeButton = this.addRenderableWidget(new ReforgeIconButton(
                this.leftPos + REFORGE_BUTTON_OFFSET_X,
                this.topPos + REFORGE_BUTTON_OFFSET_Y
        ));
        this.themeToggleButton = this.addRenderableWidget(new ThemeToggleButton(
                this.leftPos + THEME_BUTTON_OFFSET_X,
                this.topPos + THEME_BUTTON_OFFSET_Y
        ));
        this.enterKeyHeld = false;
        this.updateButtonState();
    }

    @Override
    public void removed() {
        this.enterKeyHeld = false;
        super.removed();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (isEnterKey(keyCode)) {
            if (this.getFocused() == this.themeToggleButton) {
                return super.keyPressed(keyCode, scanCode, modifiers);
            }
            if (!this.enterKeyHeld) {
                this.enterKeyHeld = true;
                this.tryEnterReforge();
            }
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (isEnterKey(keyCode)) {
            this.enterKeyHeld = false;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    private static boolean isEnterKey(int keyCode) {
        return keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER;
    }

    private void tryEnterReforge() {
        this.updateButtonState();
        if (!this.menu.canReforge()) {
            return;
        }
        long now = Util.getMillis();
        if (now - this.lastEnterReforgeMs < ENTER_REFORGE_COOLDOWN_MS) {
            return;
        }
        this.lastEnterReforgeMs = now;
        this.handleReforgeClick();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.updateButtonState();
    }

    private void updateButtonState() {
        ReforgeIconButton button = this.reforgeButton;
        if (button != null) {
            button.active = this.menu.canReforge();
        }
    }

    private void handleReforgeClick() {
        Minecraft client = this.minecraft;
        if (client == null) {
            return;
        }
        MultiPlayerGameMode gameMode = client.gameMode;
        if (gameMode != null && this.menu.canReforge()) {
            gameMode.handleInventoryButtonClick(this.menu.containerId, ReforgingMenu.BUTTON_REFORGE);
        }
    }

    private void toggleTheme() {
        this.darkMode = !this.darkMode;
        ClientUiPreferences.setDarkMode(this.darkMode);
    }

    private ResourceLocation getActiveTexture() {
        return this.darkMode ? DARK_TEXTURE : LIGHT_TEXTURE;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        ResourceLocation texture = this.getActiveTexture();

        // Main 176x166 container sheet
        blitGuiAtlas(graphics, texture, x, y, 0, 0, this.imageWidth, this.imageHeight);

        // Glowing flow arrows when ready to reforge
        if (this.menu.canReforge()) {
            blitGuiAtlas(graphics, texture, x + 37, y + 48, SMALL_ARROW_U, SMALL_ARROW_V, SMALL_ARROW_W, SMALL_ARROW_H);
            blitGuiAtlas(graphics, texture, x + 69, y + 48, SMALL_ARROW_U, SMALL_ARROW_V, SMALL_ARROW_W, SMALL_ARROW_H);
            blitGuiAtlas(graphics, texture, x + 101, y + 47, BIG_ARROW_U, BIG_ARROW_V, BIG_ARROW_W, BIG_ARROW_H);
        }

        // Golden highlight frame around Gear slot when Legendary
        ItemStack gear = this.menu.getGearStack();
        if (!gear.isEmpty() && StackBridge.getEffectiveTier(gear) == QualityTier.LEGENDARY) {
            blitGuiAtlas(
                    graphics,
                    texture,
                    x + ReforgingMenu.SLOT_GEAR_X - 2,
                    y + ReforgingMenu.SLOT_GEAR_Y - 2,
                    LEGENDARY_FRAME_U,
                    LEGENDARY_FRAME_V,
                    LEGENDARY_FRAME_SIZE,
                    LEGENDARY_FRAME_SIZE
            );
        }

        // Semi-transparent ghost slot icons (rendered ONLY when empty)
        if (gear.isEmpty()) {
            blitGuiAtlas(
                    graphics,
                    texture,
                    x + ReforgingMenu.SLOT_GEAR_X,
                    y + ReforgingMenu.SLOT_GEAR_Y,
                    GHOST_GEAR_U,
                    GHOST_ICON_V,
                    GHOST_ICON_SIZE,
                    GHOST_ICON_SIZE
            );
        }
        if (this.menu.getMaterialStack().isEmpty()) {
            blitGuiAtlas(
                    graphics,
                    texture,
                    x + ReforgingMenu.SLOT_MATERIAL_X,
                    y + ReforgingMenu.SLOT_MATERIAL_Y,
                    GHOST_MATERIAL_U,
                    GHOST_ICON_V,
                    GHOST_ICON_SIZE,
                    GHOST_ICON_SIZE
            );
        }
        if (this.menu.getAmethystStack().isEmpty()) {
            blitGuiAtlas(
                    graphics,
                    texture,
                    x + ReforgingMenu.SLOT_AMETHYST_X,
                    y + ReforgingMenu.SLOT_AMETHYST_Y,
                    GHOST_AMETHYST_U,
                    GHOST_ICON_V,
                    GHOST_ICON_SIZE,
                    GHOST_ICON_SIZE
            );
        }
    }

    private static void blitGuiAtlas(
            GuiGraphics graphics,
            ResourceLocation texture,
            int x,
            int y,
            int u,
            int v,
            int width,
            int height
    ) {
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                texture,
                x,
                y,
                (float) u,
                (float) v,
                width,
                height,
                TEXTURE_SIZE,
                TEXTURE_SIZE
        );
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        int labelColor = this.darkMode ? DARK_LABEL_COLOR : LIGHT_LABEL_COLOR;
        graphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, labelColor, false);
        graphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, labelColor, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.updateButtonState();
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);

        ThemeToggleButton themeButton = this.themeToggleButton;
        if (themeButton != null && isMouseOverWidget(themeButton, mouseX, mouseY)) {
            Component themeTooltip = Component.translatable(
                    this.darkMode
                            ? "gui.quality_tools_vanilla_plus.theme.to_light"
                            : "gui.quality_tools_vanilla_plus.theme.to_dark"
            );
            graphics.setTooltipForNextFrame(this.font, themeTooltip, mouseX, mouseY);
            return;
        }

        ReforgeIconButton actionButton = this.reforgeButton;
        if (actionButton != null && isMouseOverWidget(actionButton, mouseX, mouseY)) {
            if (!actionButton.active) {
                ReforgingMenu.ReforgeStatus status = this.menu.getReforgeStatus();
                Component reason = getDisabledReason(status);
                if (reason != null) {
                    graphics.setTooltipForNextFrame(this.font, reason, mouseX, mouseY);
                }
            } else {
                GuiBridge.clearPendingTooltipStack();
                graphics.setComponentTooltipForNextFrame(this.font, this.buildReforgeButtonTooltip(), mouseX, mouseY);
            }
            return;
        }

        Slot hovered = this.hoveredSlot;
        if (this.menu.getCarried().isEmpty() && hovered != null && !hovered.hasItem()) {
            Component hint = getEmptySlotHint(hovered.index);
            if (hint != null) {
                graphics.setTooltipForNextFrame(this.font, hint, mouseX, mouseY);
            }
        }
    }

    private List<Component> buildReforgeButtonTooltip() {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("gui.quality_tools_vanilla_plus.reforge_button.hint")
                .withStyle(ChatFormatting.GOLD));

        ItemStack material = this.menu.getMaterialStack();
        ItemStack amethyst = this.menu.getAmethystStack();
        if (!material.isEmpty() && !amethyst.isEmpty()) {
            lines.add(Component.translatable(
                    "gui.quality_tools_vanilla_plus.reforge.cost",
                    material.getHoverName(),
                    amethyst.getHoverName()
            ).withStyle(ChatFormatting.GRAY));
        }

        ItemStack gear = this.menu.getGearStack();
        if (!gear.isEmpty()) {
            lines.add(Component.empty());
            lines.add(Component.translatable("gui.quality_tools_vanilla_plus.reforge.current_label")
                    .withStyle(ChatFormatting.DARK_GRAY));
            lines.add(StackBridge.buildStyledDisplayName(gear));

            List<Component> statLines = GuiBridge.buildQualityStatPreviewLines(gear);
            if (statLines.isEmpty()) {
                lines.add(Component.translatable("gui.quality_tools_vanilla_plus.reforge.no_stats")
                        .withStyle(ChatFormatting.GRAY));
            } else {
                lines.addAll(statLines);
            }
        }
        return lines;
    }

    private static boolean isMouseOverWidget(AbstractButton widget, int mouseX, int mouseY) {
        int wx = widget.getX();
        int wy = widget.getY();
        return mouseX >= wx && mouseX < wx + widget.getWidth()
                && mouseY >= wy && mouseY < wy + widget.getHeight();
    }

    @Nullable
    private static Component getDisabledReason(ReforgingMenu.ReforgeStatus status) {
        return switch (status) {
            case MISSING_GEAR -> Component.translatable("gui.quality_tools_vanilla_plus.reforge.missing_gear")
                    .withStyle(ChatFormatting.GRAY);
            case UNSUPPORTED_GEAR -> Component.translatable("gui.quality_tools_vanilla_plus.reforge.unsupported_gear")
                    .withStyle(ChatFormatting.RED);
            case ALREADY_LEGENDARY -> Component.translatable("gui.quality_tools_vanilla_plus.reforge.already_legendary")
                    .withStyle(ChatFormatting.GOLD);
            case GEAR_DAMAGED -> Component.translatable("gui.quality_tools_vanilla_plus.reforge.gear_damaged")
                    .withStyle(ChatFormatting.RED);
            case MISSING_MATERIAL -> Component.translatable("gui.quality_tools_vanilla_plus.reforge.missing_material")
                    .withStyle(ChatFormatting.RED);
            case MISSING_AMETHYST -> Component.translatable("gui.quality_tools_vanilla_plus.reforge.missing_amethyst")
                    .withStyle(ChatFormatting.LIGHT_PURPLE);
            case READY -> null;
        };
    }

    @Nullable
    private static Component getEmptySlotHint(int slotIndex) {
        return switch (slotIndex) {
            case ReforgingMenu.SLOT_GEAR -> Component.translatable("gui.quality_tools_vanilla_plus.slot.gear_hint")
                    .withStyle(ChatFormatting.GRAY);
            case ReforgingMenu.SLOT_MATERIAL -> Component.translatable("gui.quality_tools_vanilla_plus.slot.material_hint")
                    .withStyle(ChatFormatting.GRAY);
            case ReforgingMenu.SLOT_AMETHYST -> Component.translatable("gui.quality_tools_vanilla_plus.slot.amethyst_hint")
                    .withStyle(ChatFormatting.LIGHT_PURPLE);
            default -> null;
        };
    }

    private final class ReforgeIconButton extends AbstractButton {
        ReforgeIconButton(int x, int y) {
            super(
                    x,
                    y,
                    REFORGE_BUTTON_WIDTH,
                    REFORGE_BUTTON_HEIGHT,
                    Component.translatable("gui.quality_tools_vanilla_plus.reforge_button")
            );
        }

        @Override
        public void onPress() {
            ReforgingScreen.this.handleReforgeClick();
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int v;
            if (!this.active) {
                v = REFORGE_SPRITE_DISABLED_V;
            } else if (this.isHovered()) {
                v = REFORGE_SPRITE_HOVER_V;
            } else {
                v = REFORGE_SPRITE_NORMAL_V;
            }
            blitGuiAtlas(
                    graphics,
                    ReforgingScreen.this.getActiveTexture(),
                    this.getX(),
                    this.getY(),
                    REFORGE_SPRITE_U,
                    v,
                    this.width,
                    this.height
            );
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
            this.defaultButtonNarrationText(narrationElementOutput);
        }
    }

    private final class ThemeToggleButton extends AbstractButton {
        ThemeToggleButton(int x, int y) {
            super(x, y, THEME_BUTTON_SIZE, THEME_BUTTON_SIZE, CommonComponents.EMPTY);
        }

        @Override
        public void onPress() {
            ReforgingScreen.this.toggleTheme();
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            int u = this.isHovered() ? THEME_SPRITE_HOVER_U : THEME_SPRITE_NORMAL_U;
            blitGuiAtlas(
                    graphics,
                    ReforgingScreen.this.getActiveTexture(),
                    this.getX(),
                    this.getY(),
                    u,
                    THEME_SPRITE_V,
                    this.width,
                    this.height
            );
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
            this.defaultButtonNarrationText(narrationElementOutput);
        }
    }
}
