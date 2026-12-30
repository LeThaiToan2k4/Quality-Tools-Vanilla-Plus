package vn.thaistoanf.qualitytools.bridge;

import java.util.Objects;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.enchantment.Repairable;
import net.minecraft.world.item.equipment.Equippable;
import org.jetbrains.annotations.Nullable;
import vn.thaistoanf.qualitytools.core.EquipmentCategory;

public final class CategoryBridge {
    private CategoryBridge() {
    }

    public static Optional<EquipmentCategory> classify(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return Optional.empty();
        }

        Item item = stack.getItem();
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        if (equippable != null && equippable.slot() == EquipmentSlot.BODY) {
            return Optional.empty();
        }

        if (stack.is(Items.MACE) || item instanceof MaceItem) {
            return Optional.of(EquipmentCategory.MACE);
        }
        if (stack.is(Items.TRIDENT) || item instanceof TridentItem) {
            return Optional.of(EquipmentCategory.TRIDENT);
        }
        if (stack.is(ItemTags.SWORDS)) {
            return Optional.of(EquipmentCategory.SWORD);
        }
        if (stack.is(ItemTags.PICKAXES)
                || stack.is(ItemTags.AXES)
                || stack.is(ItemTags.SHOVELS)
                || stack.is(ItemTags.HOES)
                || stack.is(Items.SHEARS)
                || item instanceof ShearsItem
                || item instanceof AxeItem
                || item instanceof ShovelItem
                || item instanceof HoeItem) {
            return Optional.of(EquipmentCategory.TOOL);
        }
        if (stack.is(Items.BOW)
                || stack.is(Items.CROSSBOW)
                || item instanceof BowItem
                || item instanceof CrossbowItem
                || item instanceof ProjectileWeaponItem) {
            return Optional.of(EquipmentCategory.RANGED);
        }
        if (stack.is(Items.SHIELD) || item instanceof ShieldItem) {
            return Optional.of(EquipmentCategory.SHIELD);
        }
        if (stack.is(Items.ELYTRA) || stack.has(DataComponents.GLIDER)) {
            return Optional.of(EquipmentCategory.ELYTRA);
        }
        if (stack.is(ItemTags.HEAD_ARMOR)) {
            return Optional.of(EquipmentCategory.ARMOR_HELMET);
        }
        if (stack.is(ItemTags.CHEST_ARMOR)) {
            return Optional.of(EquipmentCategory.ARMOR_CHESTPLATE);
        }
        if (stack.is(ItemTags.LEG_ARMOR)) {
            return Optional.of(EquipmentCategory.ARMOR_LEGGINGS);
        }
        if (stack.is(ItemTags.FOOT_ARMOR)) {
            return Optional.of(EquipmentCategory.ARMOR_BOOTS);
        }
        if (stack.is(Items.FISHING_ROD) || item instanceof FishingRodItem) {
            return Optional.of(EquipmentCategory.FISHING_ROD);
        }
        if (stack.is(Items.FLINT_AND_STEEL)
                || stack.is(Items.BRUSH)
                || item instanceof FlintAndSteelItem
                || item instanceof BrushItem) {
            return Optional.of(EquipmentCategory.UTILITY);
        }

        return classifyModdedFallback(stack, item, equippable);
    }

    public static boolean isSupported(@Nullable ItemStack stack) {
        return classify(stack).isPresent();
    }

    public static boolean isCategory(@Nullable ItemStack stack, EquipmentCategory expected) {
        Objects.requireNonNull(expected, "expected");
        Optional<EquipmentCategory> category = classify(stack);
        return category.isPresent() && category.get() == expected;
    }

    public static boolean isValidReforgeMaterial(@Nullable ItemStack gear, @Nullable ItemStack material) {
        if (gear == null || material == null || gear.isEmpty() || material.isEmpty() || !isSupported(gear)) {
            return false;
        }

        // 1. Netherite gear -> Netherite Scrap (overrides Vanilla netherite_ingot repair ingredient)
        if (hasRepairTag(gear, ItemTags.NETHERITE_TOOL_MATERIALS)
                || hasRepairTag(gear, ItemTags.REPAIRS_NETHERITE_ARMOR)) {
            return material.is(Items.NETHERITE_SCRAP);
        }
        // 2. Wood tools/sword & Vanilla Shield -> #minecraft:planks
        if (hasRepairTag(gear, ItemTags.WOODEN_TOOL_MATERIALS) || gear.is(Items.SHIELD)) {
            return material.is(ItemTags.PLANKS);
        }
        // 3. Stone tools/sword -> #minecraft:stone_tool_materials
        if (hasRepairTag(gear, ItemTags.STONE_TOOL_MATERIALS)) {
            return material.is(ItemTags.STONE_TOOL_MATERIALS);
        }
        // 4. Leather armor -> Leather
        if (hasRepairTag(gear, ItemTags.REPAIRS_LEATHER_ARMOR)) {
            return material.is(Items.LEATHER);
        }
        // 5. Chainmail, Iron gear, Shears, Flint & Steel -> Iron Ingot
        if (hasRepairTag(gear, ItemTags.REPAIRS_CHAIN_ARMOR)
                || hasRepairTag(gear, ItemTags.IRON_TOOL_MATERIALS)
                || hasRepairTag(gear, ItemTags.REPAIRS_IRON_ARMOR)
                || gear.is(Items.SHEARS)
                || gear.is(Items.FLINT_AND_STEEL)) {
            return material.is(Items.IRON_INGOT);
        }
        // 6. Gold tools/sword/armor -> Gold Ingot
        if (hasRepairTag(gear, ItemTags.GOLD_TOOL_MATERIALS)
                || hasRepairTag(gear, ItemTags.REPAIRS_GOLD_ARMOR)) {
            return material.is(Items.GOLD_INGOT);
        }
        // 7. Diamond tools/sword/armor -> Diamond
        if (hasRepairTag(gear, ItemTags.DIAMOND_TOOL_MATERIALS)
                || hasRepairTag(gear, ItemTags.REPAIRS_DIAMOND_ARMOR)) {
            return material.is(Items.DIAMOND);
        }
        // 8. Turtle Shell -> Turtle Scute
        if (gear.is(Items.TURTLE_HELMET) || hasRepairTag(gear, ItemTags.REPAIRS_TURTLE_HELMET)) {
            return material.is(Items.TURTLE_SCUTE);
        }
        // 9. Elytra -> Phantom Membrane
        if (gear.is(Items.ELYTRA)) {
            return material.is(Items.PHANTOM_MEMBRANE);
        }
        // 10. Mace -> Breeze Rod
        if (gear.is(Items.MACE)) {
            return material.is(Items.BREEZE_ROD);
        }
        // 11. Trident -> Prismarine Shard
        if (gear.is(Items.TRIDENT)) {
            return material.is(Items.PRISMARINE_SHARD);
        }
        // 12. Bow, Crossbow, Fishing Rod -> String
        if (gear.is(Items.BOW) || gear.is(Items.CROSSBOW) || gear.is(Items.FISHING_ROD)) {
            return material.is(Items.STRING);
        }
        // 13. Brush -> Copper Ingot
        if (gear.is(Items.BRUSH)) {
            return material.is(Items.COPPER_INGOT);
        }
        // 14. Modded gear fallback
        return gear.isValidRepairItem(material);
    }

    private static Optional<EquipmentCategory> classifyModdedFallback(
            ItemStack stack,
            Item item,
            @Nullable Equippable equippable
    ) {
        Integer baseMaxDamage = item.components().get(DataComponents.MAX_DAMAGE);
        if (baseMaxDamage == null || baseMaxDamage <= 0) {
            return Optional.empty();
        }

        if (stack.is(ItemTags.MACE_ENCHANTABLE)) {
            return Optional.of(EquipmentCategory.MACE);
        }
        if (stack.is(ItemTags.TRIDENT_ENCHANTABLE)) {
            return Optional.of(EquipmentCategory.TRIDENT);
        }
        if (stack.is(ItemTags.SWORD_ENCHANTABLE)) {
            return Optional.of(EquipmentCategory.SWORD);
        }
        if (stack.is(ItemTags.MINING_ENCHANTABLE)) {
            return Optional.of(EquipmentCategory.TOOL);
        }
        if (stack.is(ItemTags.BOW_ENCHANTABLE) || stack.is(ItemTags.CROSSBOW_ENCHANTABLE)) {
            return Optional.of(EquipmentCategory.RANGED);
        }
        if (stack.is(ItemTags.FISHING_ENCHANTABLE)) {
            return Optional.of(EquipmentCategory.FISHING_ROD);
        }
        if (stack.has(DataComponents.BLOCKS_ATTACKS) && !stack.has(DataComponents.WEAPON)) {
            return Optional.of(EquipmentCategory.SHIELD);
        }

        if (equippable != null) {
            Optional<EquipmentCategory> armorSlot = classifyArmorSlot(equippable.slot());
            if (armorSlot.isPresent()) {
                return armorSlot;
            }
        }

        Tool tool = stack.get(DataComponents.TOOL);
        Weapon weapon = stack.get(DataComponents.WEAPON);
        if (tool != null && tool.canDestroyBlocksInCreative() && (weapon == null || weapon.itemDamagePerAttack() >= 2)) {
            return Optional.of(EquipmentCategory.TOOL);
        }
        if (weapon != null || hasDefaultAttackDamage(item)) {
            return Optional.of(EquipmentCategory.SWORD);
        }
        if (tool != null) {
            return Optional.of(EquipmentCategory.TOOL);
        }
        return Optional.empty();
    }

    private static Optional<EquipmentCategory> classifyArmorSlot(EquipmentSlot slot) {
        return switch (slot) {
            case HEAD -> Optional.of(EquipmentCategory.ARMOR_HELMET);
            case CHEST -> Optional.of(EquipmentCategory.ARMOR_CHESTPLATE);
            case LEGS -> Optional.of(EquipmentCategory.ARMOR_LEGGINGS);
            case FEET -> Optional.of(EquipmentCategory.ARMOR_BOOTS);
            default -> Optional.empty();
        };
    }

    private static boolean hasDefaultAttackDamage(Item item) {
        ItemAttributeModifiers defaults = item.components().get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (defaults == null) {
            return false;
        }
        for (ItemAttributeModifiers.Entry entry : defaults.modifiers()) {
            if (entry.attribute().value() == Attributes.ATTACK_DAMAGE.value()) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasRepairTag(ItemStack gear, TagKey<Item> expectedTag) {
        Repairable repairable = gear.get(DataComponents.REPAIRABLE);
        if (repairable == null) {
            repairable = gear.getItem().components().get(DataComponents.REPAIRABLE);
        }
        return repairable != null && repairable.items().unwrapKey().map(expectedTag::equals).orElse(false);
    }
}
