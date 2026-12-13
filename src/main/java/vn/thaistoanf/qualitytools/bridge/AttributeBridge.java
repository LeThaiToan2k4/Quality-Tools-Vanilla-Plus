package vn.thaistoanf.qualitytools.bridge;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.jetbrains.annotations.Nullable;
import vn.thaistoanf.qualitytools.QualityToolsMod;
import vn.thaistoanf.qualitytools.core.DurabilityMath;
import vn.thaistoanf.qualitytools.core.EquipmentCategory;
import vn.thaistoanf.qualitytools.core.QualityTier;
import vn.thaistoanf.qualitytools.core.SetBonusType;
import vn.thaistoanf.qualitytools.core.StatModifier;
import vn.thaistoanf.qualitytools.core.StatType;

public final class AttributeBridge {
    private static final String QUALITY_MODIFIER_PREFIX = "quality_";

    private static final Set<ResourceLocation> VANILLA_PROTOTYPE_MODIFIER_IDS = Set.of(
            Item.BASE_ATTACK_DAMAGE_ID,
            Item.BASE_ATTACK_SPEED_ID,
            ResourceLocation.withDefaultNamespace("armor.helmet"),
            ResourceLocation.withDefaultNamespace("armor.chestplate"),
            ResourceLocation.withDefaultNamespace("armor.leggings"),
            ResourceLocation.withDefaultNamespace("armor.boots"),
            ResourceLocation.withDefaultNamespace("armor.body")
    );

    private static final AttributeModifier SET_BONUS_HELMET_OXYGEN = new AttributeModifier(
            ResourceLocation.fromNamespaceAndPath(QualityToolsMod.MOD_ID, "set_bonus_helmet_oxygen"),
            SetBonusType.HELMET_OXYGEN_BONUS.amount(),
            AttributeModifier.Operation.ADD_VALUE
    );

    private static final AttributeModifier SET_BONUS_CHESTPLATE_EXPLOSION_KB = new AttributeModifier(
            ResourceLocation.fromNamespaceAndPath(QualityToolsMod.MOD_ID, "set_bonus_chestplate_explosion_kb"),
            SetBonusType.CHESTPLATE_EXPLOSION_KB_RESISTANCE.amount(),
            AttributeModifier.Operation.ADD_VALUE
    );

    private static final AttributeModifier SET_BONUS_LEGGINGS_BURNING_TIME = new AttributeModifier(
            ResourceLocation.fromNamespaceAndPath(QualityToolsMod.MOD_ID, "set_bonus_leggings_burning_time"),
            SetBonusType.LEGGINGS_BURNING_TIME.amount(),
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE
    );

    private static final AttributeModifier SET_BONUS_BOOTS_MOVEMENT_SPEED = new AttributeModifier(
            ResourceLocation.fromNamespaceAndPath(QualityToolsMod.MOD_ID, "set_bonus_boots_movement_speed"),
            SetBonusType.BOOTS_MOVEMENT_SPEED.amount(),
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE
    );

    private AttributeBridge() {
    }

    public static void applyDurability(ItemStack stack, QualityData data) {
        Objects.requireNonNull(stack, "stack");
        Objects.requireNonNull(data, "data");
        if (stack.isEmpty()) {
            return;
        }

        Integer maxDamage = stack.getItem().components().get(DataComponents.MAX_DAMAGE);
        if (maxDamage == null || maxDamage <= 0) {
            return;
        }
        int baseMax = maxDamage;

        double durabilityPct = data.statValue(StatType.DURABILITY_PCT);
        int scaledMax = DurabilityMath.computeMaxDamage(baseMax, durabilityPct);
        stack.set(DataComponents.MAX_DAMAGE, scaledMax);

        int currentDamage = stack.getDamageValue();
        int clampedDamage = DurabilityMath.clampDamage(currentDamage, scaledMax);
        if (clampedDamage != currentDamage) {
            stack.setDamageValue(clampedDamage);
        }
    }

    public static void applyAttributes(ItemStack stack, EquipmentCategory category, QualityData data) {
        Objects.requireNonNull(stack, "stack");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(data, "data");
        if (stack.isEmpty()) {
            return;
        }

        applyDurability(stack, data);

        ItemAttributeModifiers defaultMods = getPrototypeAttributeModifiers(stack.getItem());
        ItemAttributeModifiers currentComponent = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        boolean showInTooltip = currentComponent != null ? currentComponent.showInTooltip() : defaultMods.showInTooltip();

        List<ItemAttributeModifiers.Entry> mergedEntries = new ArrayList<>(defaultMods.modifiers());
        List<ItemAttributeModifiers.Entry> preservedCustomEntries = new ArrayList<>();

        if (currentComponent != null) {
            for (ItemAttributeModifiers.Entry entry : currentComponent.modifiers()) {
                ResourceLocation id = entry.modifier().id();
                if (isQualityModifierId(id) || isPrototypeBaseEntry(entry, defaultMods)) {
                    continue;
                }
                preservedCustomEntries.add(entry);
            }
            mergedEntries.addAll(preservedCustomEntries);
        }

        SlotMapping slotMapping = slotMappingFor(category);
        int injectedQualityCount = 0;
        for (StatModifier stat : data.stats()) {
            if (!stat.type().isNativeAttribute() || stat.value() == 0.0) {
                continue;
            }
            Optional<NativeAttributeSpec> targetOpt = resolveNativeAttribute(stat.type());
            if (targetOpt.isEmpty()) {
                continue;
            }
            NativeAttributeSpec target = targetOpt.get();
            ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                    QualityToolsMod.MOD_ID,
                    QUALITY_MODIFIER_PREFIX + stat.type().serializedName() + "_" + slotMapping.suffix()
            );
            AttributeModifier modifier = new AttributeModifier(modifierId, stat.value(), target.operation());
            mergedEntries.add(new ItemAttributeModifiers.Entry(target.attribute(), modifier, slotMapping.slotGroup()));
            injectedQualityCount++;
        }

        if (injectedQualityCount == 0 && preservedCustomEntries.isEmpty() && showInTooltip == defaultMods.showInTooltip()) {
            restorePrototypeAttributeModifiers(stack);
        } else {
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, new ItemAttributeModifiers(List.copyOf(mergedEntries), showInTooltip));
        }
    }

    public static void restorePrototypeStats(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }

        Integer maxDamage = stack.getItem().components().get(DataComponents.MAX_DAMAGE);
        if (maxDamage != null && maxDamage > 0) {
            int baseMax = maxDamage;
            stack.set(DataComponents.MAX_DAMAGE, baseMax);
            int currentDamage = stack.getDamageValue();
            int clampedDamage = DurabilityMath.clampDamage(currentDamage, baseMax);
            if (clampedDamage != currentDamage) {
                stack.setDamageValue(clampedDamage);
            }
        }

        ItemAttributeModifiers currentComponent = stack.get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (currentComponent == null) {
            return;
        }

        ItemAttributeModifiers defaultMods = getPrototypeAttributeModifiers(stack.getItem());
        List<ItemAttributeModifiers.Entry> preservedCustomEntries = new ArrayList<>();
        for (ItemAttributeModifiers.Entry entry : currentComponent.modifiers()) {
            if (!isQualityModifierId(entry.modifier().id()) && !isPrototypeBaseEntry(entry, defaultMods)) {
                preservedCustomEntries.add(entry);
            }
        }

        if (preservedCustomEntries.isEmpty() && currentComponent.showInTooltip() == defaultMods.showInTooltip()) {
            restorePrototypeAttributeModifiers(stack);
        } else {
            List<ItemAttributeModifiers.Entry> rebuilt = new ArrayList<>(defaultMods.modifiers());
            rebuilt.addAll(preservedCustomEntries);
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, new ItemAttributeModifiers(List.copyOf(rebuilt), currentComponent.showInTooltip()));
        }
    }

    public static int countEquippedLegendarySetPieces(@Nullable LivingEntity entity) {
        if (entity == null) {
            return 0;
        }
        int count = 0;
        if (hasEquippedLegendaryCategory(entity, EquipmentSlot.HEAD, EquipmentCategory.ARMOR_HELMET)) {
            count++;
        }
        if (hasEquippedLegendaryChestPiece(entity)) {
            count++;
        }
        if (hasEquippedLegendaryCategory(entity, EquipmentSlot.LEGS, EquipmentCategory.ARMOR_LEGGINGS)) {
            count++;
        }
        if (hasEquippedLegendaryCategory(entity, EquipmentSlot.FEET, EquipmentCategory.ARMOR_BOOTS)) {
            count++;
        }
        return count;
    }

    public static void syncPlayerSetBonuses(@Nullable LivingEntity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }

        int legendaryCount = countEquippedLegendarySetPieces(entity);
        boolean setActive = legendaryCount >= SetBonusType.REQUIRED_PIECES;

        boolean helmetActive = setActive && hasEquippedLegendaryCategory(entity, EquipmentSlot.HEAD, EquipmentCategory.ARMOR_HELMET);
        boolean chestplateActive = setActive && hasEquippedLegendaryCategory(entity, EquipmentSlot.CHEST, EquipmentCategory.ARMOR_CHESTPLATE);
        boolean leggingsActive = setActive && hasEquippedLegendaryCategory(entity, EquipmentSlot.LEGS, EquipmentCategory.ARMOR_LEGGINGS);
        boolean bootsActive = setActive && hasEquippedLegendaryCategory(entity, EquipmentSlot.FEET, EquipmentCategory.ARMOR_BOOTS);

        updateTransientModifier(entity, Attributes.OXYGEN_BONUS, SET_BONUS_HELMET_OXYGEN, helmetActive);
        updateTransientModifier(entity, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, SET_BONUS_CHESTPLATE_EXPLOSION_KB, chestplateActive);
        updateTransientModifier(entity, Attributes.BURNING_TIME, SET_BONUS_LEGGINGS_BURNING_TIME, leggingsActive);
        updateTransientModifier(entity, Attributes.MOVEMENT_SPEED, SET_BONUS_BOOTS_MOVEMENT_SPEED, bootsActive);
    }

    private static boolean hasEquippedLegendaryCategory(LivingEntity entity, EquipmentSlot slot, EquipmentCategory expectedCategory) {
        ItemStack stack = entity.getItemBySlot(slot);
        if (stack.isEmpty() || StackBridge.getEffectiveTier(stack) != QualityTier.LEGENDARY) {
            return false;
        }
        return CategoryBridge.isCategory(stack, expectedCategory);
    }

    private static boolean hasEquippedLegendaryChestPiece(LivingEntity entity) {
        ItemStack stack = entity.getItemBySlot(EquipmentSlot.CHEST);
        if (stack.isEmpty() || StackBridge.getEffectiveTier(stack) != QualityTier.LEGENDARY) {
            return false;
        }
        Optional<EquipmentCategory> category = CategoryBridge.classify(stack);
        return category.isPresent()
                && (category.get() == EquipmentCategory.ARMOR_CHESTPLATE || category.get() == EquipmentCategory.ELYTRA);
    }

    private static void updateTransientModifier(
            LivingEntity entity,
            Holder<Attribute> attribute,
            AttributeModifier modifier,
            boolean active
    ) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        if (active) {
            if (!instance.hasModifier(modifier.id())) {
                instance.addTransientModifier(modifier);
            }
        } else if (instance.hasModifier(modifier.id())) {
            instance.removeModifier(modifier.id());
        }
    }

    private static ItemAttributeModifiers getPrototypeAttributeModifiers(Item item) {
        ItemAttributeModifiers prototype = item.components().get(DataComponents.ATTRIBUTE_MODIFIERS);
        return prototype != null ? prototype : ItemAttributeModifiers.EMPTY;
    }

    private static void restorePrototypeAttributeModifiers(ItemStack stack) {
        ItemAttributeModifiers prototype = stack.getItem().components().get(DataComponents.ATTRIBUTE_MODIFIERS);
        if (prototype != null) {
            stack.set(DataComponents.ATTRIBUTE_MODIFIERS, prototype);
        } else {
            stack.remove(DataComponents.ATTRIBUTE_MODIFIERS);
        }
    }

    private static boolean isQualityModifierId(ResourceLocation id) {
        return QualityToolsMod.MOD_ID.equals(id.getNamespace()) && id.getPath().startsWith(QUALITY_MODIFIER_PREFIX);
    }

    private static boolean isPrototypeBaseEntry(ItemAttributeModifiers.Entry candidate, ItemAttributeModifiers defaultMods) {
        ResourceLocation id = candidate.modifier().id();
        if (VANILLA_PROTOTYPE_MODIFIER_IDS.contains(id)) {
            return true;
        }
        for (ItemAttributeModifiers.Entry defaultEntry : defaultMods.modifiers()) {
            if (defaultEntry.modifier().id().equals(id)
                    && defaultEntry.attribute().value() == candidate.attribute().value()
                    && defaultEntry.slot() == candidate.slot()) {
                return true;
            }
        }
        return false;
    }

    private static SlotMapping slotMappingFor(EquipmentCategory category) {
        return switch (category) {
            case SWORD, MACE, TRIDENT, TOOL, RANGED, FISHING_ROD, UTILITY -> new SlotMapping(EquipmentSlotGroup.MAINHAND, "mainhand");
            case SHIELD -> new SlotMapping(EquipmentSlotGroup.OFFHAND, "offhand");
            case ARMOR_HELMET -> new SlotMapping(EquipmentSlotGroup.HEAD, "head");
            case ARMOR_CHESTPLATE, ELYTRA -> new SlotMapping(EquipmentSlotGroup.CHEST, "chest");
            case ARMOR_LEGGINGS -> new SlotMapping(EquipmentSlotGroup.LEGS, "legs");
            case ARMOR_BOOTS -> new SlotMapping(EquipmentSlotGroup.FEET, "feet");
        };
    }

    public static Optional<NativeAttributeSpec> resolveNativeAttribute(@Nullable StatType type) {
        if (type == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(switch (type) {
            case ATTACK_DAMAGE_PCT -> new NativeAttributeSpec(Attributes.ATTACK_DAMAGE, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            case ATTACK_SPEED_PCT -> new NativeAttributeSpec(Attributes.ATTACK_SPEED, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            case ENTITY_REACH -> new NativeAttributeSpec(Attributes.ENTITY_INTERACTION_RANGE, AttributeModifier.Operation.ADD_VALUE);
            case SWEEPING_DAMAGE_PCT -> new NativeAttributeSpec(Attributes.SWEEPING_DAMAGE_RATIO, AttributeModifier.Operation.ADD_VALUE);
            case MINING_SPEED_PCT -> new NativeAttributeSpec(Attributes.BLOCK_BREAK_SPEED, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            case BLOCK_REACH -> new NativeAttributeSpec(Attributes.BLOCK_INTERACTION_RANGE, AttributeModifier.Operation.ADD_VALUE);
            case ARMOR -> new NativeAttributeSpec(Attributes.ARMOR, AttributeModifier.Operation.ADD_VALUE);
            case ARMOR_TOUGHNESS -> new NativeAttributeSpec(Attributes.ARMOR_TOUGHNESS, AttributeModifier.Operation.ADD_VALUE);
            case LUCK -> new NativeAttributeSpec(Attributes.LUCK, AttributeModifier.Operation.ADD_VALUE);
            case BURNING_TIME_PCT -> new NativeAttributeSpec(Attributes.BURNING_TIME, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
            case DURABILITY_PCT,
                 ARROW_DAMAGE_PCT,
                 DRAW_SPEED_PCT,
                 THROWN_TRIDENT_DAMAGE_PCT,
                 SHIELD_DISABLE_PCT,
                 FISHING_WAIT_TIME_PCT,
                 ELYTRA_FLIGHT_SPEED_PCT -> null;
        });
    }

    private record SlotMapping(EquipmentSlotGroup slotGroup, String suffix) {
    }

    public record NativeAttributeSpec(Holder<Attribute> attribute, AttributeModifier.Operation operation) {
    }
}
