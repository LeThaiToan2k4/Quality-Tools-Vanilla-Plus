package vn.thaistoanf.qualitytools.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class StatPoolTable {
    private static final Map<EquipmentCategory, Map<QualityTier, List<StatModifier>>> POOLS = buildPools();

    private StatPoolTable() {
    }

    public static List<StatModifier> poolFor(EquipmentCategory category, QualityTier tier) {
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(tier, "tier");
        Map<QualityTier, List<StatModifier>> byTier = POOLS.get(category);
        if (byTier == null) {
            return List.of();
        }
        List<StatModifier> pool = byTier.get(tier);
        return pool != null ? pool : List.of();
    }

    private static Map<EquipmentCategory, Map<QualityTier, List<StatModifier>>> buildPools() {
        EnumMap<EquipmentCategory, Map<QualityTier, List<StatModifier>>> table = new EnumMap<>(EquipmentCategory.class);

        table.put(EquipmentCategory.SWORD, categoryPools(
                List.of(
                        mod(StatType.ATTACK_DAMAGE_PCT, -0.10),
                        mod(StatType.ATTACK_SPEED_PCT, -0.08),
                        mod(StatType.ENTITY_REACH, -0.25),
                        mod(StatType.DURABILITY_PCT, -0.15)
                ),
                List.of(
                        mod(StatType.ATTACK_DAMAGE_PCT, 0.05),
                        mod(StatType.ATTACK_SPEED_PCT, 0.05),
                        mod(StatType.ENTITY_REACH, 0.25),
                        mod(StatType.DURABILITY_PCT, 0.10)
                ),
                List.of(
                        mod(StatType.ATTACK_DAMAGE_PCT, 0.08),
                        mod(StatType.ATTACK_SPEED_PCT, 0.08),
                        mod(StatType.ENTITY_REACH, 0.35),
                        mod(StatType.SWEEPING_DAMAGE_PCT, 0.10)
                ),
                List.of(
                        mod(StatType.ATTACK_DAMAGE_PCT, 0.10),
                        mod(StatType.ENTITY_REACH, 0.5),
                        mod(StatType.SWEEPING_DAMAGE_PCT, 0.15)
                )
        ));

        table.put(EquipmentCategory.MACE, categoryPools(
                List.of(
                        mod(StatType.ATTACK_DAMAGE_PCT, -0.10),
                        mod(StatType.ATTACK_SPEED_PCT, -0.08),
                        mod(StatType.ENTITY_REACH, -0.25),
                        mod(StatType.DURABILITY_PCT, -0.15)
                ),
                List.of(
                        mod(StatType.ATTACK_DAMAGE_PCT, 0.05),
                        mod(StatType.ATTACK_SPEED_PCT, 0.05),
                        mod(StatType.ENTITY_REACH, 0.25),
                        mod(StatType.DURABILITY_PCT, 0.15)
                ),
                List.of(
                        mod(StatType.ATTACK_DAMAGE_PCT, 0.08),
                        mod(StatType.ATTACK_SPEED_PCT, 0.08),
                        mod(StatType.ENTITY_REACH, 0.35),
                        mod(StatType.DURABILITY_PCT, 0.20)
                ),
                List.of(
                        mod(StatType.ATTACK_DAMAGE_PCT, 0.10),
                        mod(StatType.ENTITY_REACH, 0.5),
                        mod(StatType.DURABILITY_PCT, 0.30)
                )
        ));

        table.put(EquipmentCategory.TRIDENT, categoryPools(
                List.of(
                        mod(StatType.ATTACK_DAMAGE_PCT, -0.10),
                        mod(StatType.THROWN_TRIDENT_DAMAGE_PCT, -0.10),
                        mod(StatType.ENTITY_REACH, -0.25),
                        mod(StatType.DURABILITY_PCT, -0.15)
                ),
                List.of(
                        mod(StatType.ATTACK_DAMAGE_PCT, 0.05),
                        mod(StatType.THROWN_TRIDENT_DAMAGE_PCT, 0.05),
                        mod(StatType.ENTITY_REACH, 0.25),
                        mod(StatType.DURABILITY_PCT, 0.15)
                ),
                List.of(
                        mod(StatType.ATTACK_DAMAGE_PCT, 0.08),
                        mod(StatType.THROWN_TRIDENT_DAMAGE_PCT, 0.08),
                        mod(StatType.ENTITY_REACH, 0.35),
                        mod(StatType.DURABILITY_PCT, 0.20)
                ),
                List.of(
                        mod(StatType.ATTACK_DAMAGE_PCT, 0.10),
                        mod(StatType.THROWN_TRIDENT_DAMAGE_PCT, 0.10),
                        mod(StatType.DURABILITY_PCT, 0.30)
                )
        ));

        table.put(EquipmentCategory.TOOL, categoryPools(
                List.of(
                        mod(StatType.MINING_SPEED_PCT, -0.10),
                        mod(StatType.BLOCK_REACH, -0.25),
                        mod(StatType.DURABILITY_PCT, -0.15)
                ),
                List.of(
                        mod(StatType.MINING_SPEED_PCT, 0.07),
                        mod(StatType.BLOCK_REACH, 0.25),
                        mod(StatType.DURABILITY_PCT, 0.15)
                ),
                List.of(
                        mod(StatType.MINING_SPEED_PCT, 0.11),
                        mod(StatType.BLOCK_REACH, 0.35),
                        mod(StatType.DURABILITY_PCT, 0.20)
                ),
                List.of(
                        mod(StatType.MINING_SPEED_PCT, 0.15),
                        mod(StatType.BLOCK_REACH, 0.5),
                        mod(StatType.DURABILITY_PCT, 0.30)
                )
        ));

        table.put(EquipmentCategory.RANGED, categoryPools(
                List.of(
                        mod(StatType.ARROW_DAMAGE_PCT, -0.10),
                        mod(StatType.DRAW_SPEED_PCT, -0.10),
                        mod(StatType.DURABILITY_PCT, -0.15)
                ),
                List.of(
                        mod(StatType.ARROW_DAMAGE_PCT, 0.05),
                        mod(StatType.DRAW_SPEED_PCT, 0.05),
                        mod(StatType.DURABILITY_PCT, 0.15)
                ),
                List.of(
                        mod(StatType.ARROW_DAMAGE_PCT, 0.08),
                        mod(StatType.DRAW_SPEED_PCT, 0.08),
                        mod(StatType.DURABILITY_PCT, 0.20)
                ),
                List.of(
                        mod(StatType.ARROW_DAMAGE_PCT, 0.10),
                        mod(StatType.DRAW_SPEED_PCT, 0.10),
                        mod(StatType.DURABILITY_PCT, 0.30)
                )
        ));

        table.put(EquipmentCategory.SHIELD, categoryPools(
                List.of(
                        mod(StatType.ARMOR_TOUGHNESS, -0.5),
                        mod(StatType.SHIELD_DISABLE_PCT, 0.20),
                        mod(StatType.DURABILITY_PCT, -0.15)
                ),
                List.of(
                        mod(StatType.ARMOR_TOUGHNESS, 0.5),
                        mod(StatType.SHIELD_DISABLE_PCT, -0.10),
                        mod(StatType.DURABILITY_PCT, 0.15)
                ),
                List.of(
                        mod(StatType.ARMOR_TOUGHNESS, 0.75),
                        mod(StatType.SHIELD_DISABLE_PCT, -0.15),
                        mod(StatType.DURABILITY_PCT, 0.20)
                ),
                List.of(
                        mod(StatType.ARMOR_TOUGHNESS, 1.0),
                        mod(StatType.SHIELD_DISABLE_PCT, -0.20),
                        mod(StatType.DURABILITY_PCT, 0.30)
                )
        ));

        Map<QualityTier, List<StatModifier>> armorPools = categoryPools(
                List.of(
                        mod(StatType.ARMOR, -0.5),
                        mod(StatType.ARMOR_TOUGHNESS, -0.25),
                        mod(StatType.DURABILITY_PCT, -0.15)
                ),
                List.of(
                        mod(StatType.ARMOR, 0.5),
                        mod(StatType.ARMOR_TOUGHNESS, 0.25),
                        mod(StatType.DURABILITY_PCT, 0.15)
                ),
                List.of(
                        mod(StatType.ARMOR, 0.75),
                        mod(StatType.ARMOR_TOUGHNESS, 0.35),
                        mod(StatType.DURABILITY_PCT, 0.20)
                ),
                List.of(
                        mod(StatType.ARMOR, 1.0),
                        mod(StatType.ARMOR_TOUGHNESS, 0.5),
                        mod(StatType.DURABILITY_PCT, 0.30)
                )
        );
        table.put(EquipmentCategory.ARMOR_HELMET, armorPools);
        table.put(EquipmentCategory.ARMOR_CHESTPLATE, armorPools);
        table.put(EquipmentCategory.ARMOR_LEGGINGS, armorPools);
        table.put(EquipmentCategory.ARMOR_BOOTS, armorPools);

        table.put(EquipmentCategory.ELYTRA, categoryPools(
                List.of(
                        mod(StatType.DURABILITY_PCT, -0.15),
                        mod(StatType.ARMOR, -1.0),
                        mod(StatType.ELYTRA_FLIGHT_SPEED_PCT, -0.08)
                ),
                List.of(
                        mod(StatType.DURABILITY_PCT, 0.15),
                        mod(StatType.ARMOR, 1.0),
                        mod(StatType.ELYTRA_FLIGHT_SPEED_PCT, 0.05)
                ),
                List.of(
                        mod(StatType.DURABILITY_PCT, 0.20),
                        mod(StatType.ARMOR, 1.5),
                        mod(StatType.ELYTRA_FLIGHT_SPEED_PCT, 0.08)
                ),
                List.of(
                        mod(StatType.DURABILITY_PCT, 0.30),
                        mod(StatType.ARMOR, 2.0),
                        mod(StatType.ELYTRA_FLIGHT_SPEED_PCT, 0.10)
                )
        ));

        table.put(EquipmentCategory.FISHING_ROD, categoryPools(
                List.of(
                        mod(StatType.LUCK, -1.0),
                        mod(StatType.FISHING_WAIT_TIME_PCT, 0.15),
                        mod(StatType.DURABILITY_PCT, -0.15)
                ),
                List.of(
                        mod(StatType.LUCK, 0.5),
                        mod(StatType.FISHING_WAIT_TIME_PCT, -0.07),
                        mod(StatType.DURABILITY_PCT, 0.15)
                ),
                List.of(
                        mod(StatType.LUCK, 1.0),
                        mod(StatType.FISHING_WAIT_TIME_PCT, -0.11),
                        mod(StatType.DURABILITY_PCT, 0.20)
                ),
                List.of(
                        mod(StatType.LUCK, 1.5),
                        mod(StatType.FISHING_WAIT_TIME_PCT, -0.15),
                        mod(StatType.DURABILITY_PCT, 0.30)
                )
        ));

        table.put(EquipmentCategory.UTILITY, categoryPools(
                List.of(
                        mod(StatType.DURABILITY_PCT, -0.15),
                        mod(StatType.BLOCK_REACH, -0.25),
                        mod(StatType.BURNING_TIME_PCT, 0.15)
                ),
                List.of(
                        mod(StatType.DURABILITY_PCT, 0.15),
                        mod(StatType.BLOCK_REACH, 0.25),
                        mod(StatType.BURNING_TIME_PCT, -0.10)
                ),
                List.of(
                        mod(StatType.DURABILITY_PCT, 0.20),
                        mod(StatType.BLOCK_REACH, 0.35),
                        mod(StatType.BURNING_TIME_PCT, -0.15)
                ),
                List.of(
                        mod(StatType.DURABILITY_PCT, 0.30),
                        mod(StatType.BLOCK_REACH, 0.5),
                        mod(StatType.BURNING_TIME_PCT, -0.20)
                )
        ));

        for (EquipmentCategory category : EquipmentCategory.values()) {
            if (!table.containsKey(category)) {
                throw new IllegalStateException("Missing stat pools for category: " + category);
            }
        }
        return table;
    }

    private static Map<QualityTier, List<StatModifier>> categoryPools(
            List<StatModifier> poor,
            List<StatModifier> uncommon,
            List<StatModifier> epic,
            List<StatModifier> legendary
    ) {
        EnumMap<QualityTier, List<StatModifier>> byTier = new EnumMap<>(QualityTier.class);
        byTier.put(QualityTier.POOR, validateAndSort(QualityTier.POOR, poor));
        byTier.put(QualityTier.COMMON, List.of());
        byTier.put(QualityTier.UNCOMMON, validateAndSort(QualityTier.UNCOMMON, uncommon));
        byTier.put(QualityTier.EPIC, validateAndSort(QualityTier.EPIC, epic));
        byTier.put(QualityTier.LEGENDARY, validateAndSort(QualityTier.LEGENDARY, legendary));
        return byTier;
    }

    private static List<StatModifier> validateAndSort(QualityTier tier, List<StatModifier> raw) {
        if (raw.size() < tier.statCount()) {
            throw new IllegalStateException("Pool too small for tier " + tier + ": " + raw.size());
        }
        if (tier == QualityTier.LEGENDARY && raw.size() != tier.statCount()) {
            throw new IllegalStateException("LEGENDARY pool must have exactly " + tier.statCount() + " stats");
        }
        EnumSet<StatType> seen = EnumSet.noneOf(StatType.class);
        for (StatModifier modifier : raw) {
            if (!seen.add(modifier.type())) {
                throw new IllegalStateException("Duplicate StatType in " + tier + " pool: " + modifier.type());
            }
            if (tier.isNegative() == modifier.isBeneficial()) {
                throw new IllegalStateException("Sign mismatch for " + modifier + " in tier " + tier);
            }
        }
        List<StatModifier> sorted = new ArrayList<>(raw);
        sorted.sort(Comparator.comparingInt(m -> m.type().ordinal()));
        return List.copyOf(sorted);
    }

    private static StatModifier mod(StatType type, double value) {
        return new StatModifier(type, value);
    }
}
