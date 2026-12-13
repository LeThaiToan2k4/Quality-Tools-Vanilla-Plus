package vn.thaistoanf.qualitytools.content;

import java.util.Optional;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import vn.thaistoanf.qualitytools.bridge.CategoryBridge;
import vn.thaistoanf.qualitytools.bridge.StackBridge;
import vn.thaistoanf.qualitytools.core.EquipmentCategory;
import vn.thaistoanf.qualitytools.core.QualityRoller;
import vn.thaistoanf.qualitytools.core.QualityTier;
import vn.thaistoanf.qualitytools.core.RollOutcome;

public final class ReforgingMenu extends AbstractContainerMenu {
    public static final int SLOT_GEAR = 0;
    public static final int SLOT_MATERIAL = 1;
    public static final int SLOT_AMETHYST = 2;
    public static final int INPUT_SLOT_COUNT = 3;
    public static final int BUTTON_REFORGE = 0;

    public static final int SLOT_GEAR_X = 18;
    public static final int SLOT_GEAR_Y = 43;
    public static final int SLOT_MATERIAL_X = 50;
    public static final int SLOT_MATERIAL_Y = 43;
    public static final int SLOT_AMETHYST_X = 82;
    public static final int SLOT_AMETHYST_Y = 43;

    private static final int PLAYER_INV_START = INPUT_SLOT_COUNT;
    private static final int PLAYER_HOTBAR_START = PLAYER_INV_START + 27;
    private static final int PLAYER_INV_END = PLAYER_HOTBAR_START + 9;

    public enum ReforgeStatus {
        READY,
        MISSING_GEAR,
        UNSUPPORTED_GEAR,
        ALREADY_LEGENDARY,
        GEAR_DAMAGED,
        MISSING_MATERIAL,
        MISSING_AMETHYST
    }

    private final ContainerLevelAccess access;
    private final SimpleContainer inputSlots;

    public ReforgingMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public ReforgingMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(ModMenuTypes.REFORGING_MENU, containerId);
        this.access = access;
        this.inputSlots = new SimpleContainer(INPUT_SLOT_COUNT) {
            @Override
            public void setChanged() {
                super.setChanged();
                ReforgingMenu.this.slotsChanged(this);
            }
        };

        // Slot 0: Supported Equipment (Gear)
        this.addSlot(new Slot(this.inputSlots, SLOT_GEAR, SLOT_GEAR_X, SLOT_GEAR_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return CategoryBridge.isSupported(stack);
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }
        });

        // Slot 1: Reforging Material
        this.addSlot(new Slot(this.inputSlots, SLOT_MATERIAL, SLOT_MATERIAL_X, SLOT_MATERIAL_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                if (stack.isEmpty()) {
                    return false;
                }
                ItemStack gear = ReforgingMenu.this.inputSlots.getItem(SLOT_GEAR);
                if (!gear.isEmpty()) {
                    return CategoryBridge.isValidReforgeMaterial(gear, stack);
                }
                return !stack.is(Items.AMETHYST_SHARD) && !CategoryBridge.isSupported(stack);
            }
        });

        // Slot 2: Amethyst Shard Catalyst
        this.addSlot(new Slot(this.inputSlots, SLOT_AMETHYST, SLOT_AMETHYST_X, SLOT_AMETHYST_Y) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(Items.AMETHYST_SHARD);
            }
        });

        // Player Inventory (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        // Player Hotbar (1x9)
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
        }
    }

    public ItemStack getGearStack() {
        return this.inputSlots.getItem(SLOT_GEAR);
    }

    public ItemStack getMaterialStack() {
        return this.inputSlots.getItem(SLOT_MATERIAL);
    }

    public ItemStack getAmethystStack() {
        return this.inputSlots.getItem(SLOT_AMETHYST);
    }

    public ReforgeStatus getReforgeStatus() {
        ItemStack gear = this.inputSlots.getItem(SLOT_GEAR);
        if (gear.isEmpty()) {
            return ReforgeStatus.MISSING_GEAR;
        }
        if (gear.getCount() != 1 || !CategoryBridge.isSupported(gear)) {
            return ReforgeStatus.UNSUPPORTED_GEAR;
        }
        if (StackBridge.getEffectiveTier(gear) == QualityTier.LEGENDARY) {
            return ReforgeStatus.ALREADY_LEGENDARY;
        }
        if (gear.isDamaged()) {
            return ReforgeStatus.GEAR_DAMAGED;
        }
        ItemStack material = this.inputSlots.getItem(SLOT_MATERIAL);
        if (material.isEmpty() || !CategoryBridge.isValidReforgeMaterial(gear, material)) {
            return ReforgeStatus.MISSING_MATERIAL;
        }
        ItemStack amethyst = this.inputSlots.getItem(SLOT_AMETHYST);
        if (amethyst.isEmpty() || !amethyst.is(Items.AMETHYST_SHARD)) {
            return ReforgeStatus.MISSING_AMETHYST;
        }
        return ReforgeStatus.READY;
    }

    public boolean canReforge() {
        return getReforgeStatus() == ReforgeStatus.READY;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id != BUTTON_REFORGE || player.isSpectator() || !this.stillValid(player) || !canReforge()) {
            return false;
        }

        boolean[] executed = new boolean[] {false};
        this.access.execute((level, pos) -> {
            if (level.isClientSide() || !canReforge()) {
                return;
            }

            ItemStack gear = this.inputSlots.getItem(SLOT_GEAR);
            ItemStack material = this.inputSlots.getItem(SLOT_MATERIAL);
            ItemStack amethyst = this.inputSlots.getItem(SLOT_AMETHYST);
            Optional<EquipmentCategory> categoryOpt = CategoryBridge.classify(gear);
            if (categoryOpt.isEmpty()) {
                return;
            }

            int currentPity = StackBridge.getReforgePity(gear);
            RollOutcome outcome = QualityRoller.rollReforge(
                    categoryOpt.get(),
                    currentPity,
                    level.getRandom()::nextInt
            );

            material.shrink(1);
            amethyst.shrink(1);
            StackBridge.applyRollOutcome(gear, outcome);

            this.inputSlots.setChanged();
            this.broadcastChanges();

            double cx = pos.getX() + 0.5;
            double cy = pos.getY() + 1.05;
            double cz = pos.getZ() + 0.5;

            if (outcome.tier() == QualityTier.LEGENDARY) {
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.2F);
                level.playSound(null, pos, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 0.85F, 1.25F);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.END_ROD, cx, cy, cz, 18, 0.45, 0.45, 0.45, 0.08);
                    serverLevel.sendParticles(ParticleTypes.ENCHANT, cx, cy + 0.15, cz, 24, 0.5, 0.35, 0.5, 0.6);
                    serverLevel.sendParticles(ParticleTypes.WAX_ON, cx, cy, cz, 12, 0.35, 0.35, 0.35, 0.1);
                }
            } else {
                float pitch = 0.92F + level.getRandom().nextFloat() * 0.16F;
                level.playSound(null, pos, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.85F, pitch);
                if (level instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.CRIT, cx, cy, cz, 6, 0.25, 0.15, 0.25, 0.08);
                }
            }

            executed[0] = true;
        });

        return executed[0];
    }

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.access.execute((level, pos) -> this.clearContainer(player, this.inputSlots));
        if (!player.level().isClientSide()) {
            this.clearContainer(player, this.inputSlots);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return AbstractContainerMenu.stillValid(this.access, player, ModBlocks.REFORGING_STATION);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= this.slots.size()) {
            return ItemStack.EMPTY;
        }
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack slotStack = slot.getItem();
        ItemStack copy = slotStack.copy();

        if (index < INPUT_SLOT_COUNT) {
            if (!this.moveItemStackTo(slotStack, PLAYER_INV_START, PLAYER_INV_END, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            boolean moved = false;
            ItemStack currentGear = this.inputSlots.getItem(SLOT_GEAR);

            if (CategoryBridge.isSupported(slotStack) && currentGear.isEmpty()) {
                moved = this.moveItemStackTo(slotStack, SLOT_GEAR, SLOT_GEAR + 1, false);
            } else if (slotStack.is(Items.AMETHYST_SHARD)) {
                moved = this.moveItemStackTo(slotStack, SLOT_AMETHYST, SLOT_AMETHYST + 1, false);
            } else if (!currentGear.isEmpty() && CategoryBridge.isValidReforgeMaterial(currentGear, slotStack)) {
                moved = this.moveItemStackTo(slotStack, SLOT_MATERIAL, SLOT_MATERIAL + 1, false);
            } else if (currentGear.isEmpty() && isCommonReforgeMaterial(slotStack)) {
                moved = this.moveItemStackTo(slotStack, SLOT_MATERIAL, SLOT_MATERIAL + 1, false);
            }

            if (!moved) {
                if (index < PLAYER_HOTBAR_START) {
                    if (!this.moveItemStackTo(slotStack, PLAYER_HOTBAR_START, PLAYER_INV_END, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(slotStack, PLAYER_INV_START, PLAYER_HOTBAR_START, false)) {
                    return ItemStack.EMPTY;
                }
            }
        }

        if (slotStack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        if (slotStack.getCount() == copy.getCount()) {
            return ItemStack.EMPTY;
        }

        slot.onTake(player, slotStack);
        return copy;
    }

    private static boolean isCommonReforgeMaterial(ItemStack stack) {
        return stack.is(Items.NETHERITE_SCRAP)
                || stack.is(ItemTags.PLANKS)
                || stack.is(ItemTags.STONE_TOOL_MATERIALS)
                || stack.is(Items.LEATHER)
                || stack.is(Items.IRON_INGOT)
                || stack.is(Items.GOLD_INGOT)
                || stack.is(Items.DIAMOND)
                || stack.is(Items.TURTLE_SCUTE)
                || stack.is(Items.PHANTOM_MEMBRANE)
                || stack.is(Items.BREEZE_ROD)
                || stack.is(Items.PRISMARINE_SHARD)
                || stack.is(Items.STRING)
                || stack.is(Items.COPPER_INGOT);
    }
}
