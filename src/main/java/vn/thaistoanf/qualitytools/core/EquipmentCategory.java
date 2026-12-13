package vn.thaistoanf.qualitytools.core;

import java.util.Optional;

public enum EquipmentCategory {
    SWORD(null),
    MACE(null),
    TRIDENT(null),
    TOOL(null),
    RANGED(null),
    SHIELD(null),
    ARMOR_HELMET(SetBonusType.HELMET_OXYGEN_BONUS),
    ARMOR_CHESTPLATE(SetBonusType.CHESTPLATE_EXPLOSION_KB_RESISTANCE),
    ARMOR_LEGGINGS(SetBonusType.LEGGINGS_BURNING_TIME),
    ARMOR_BOOTS(SetBonusType.BOOTS_MOVEMENT_SPEED),
    ELYTRA(SetBonusType.ELYTRA_WALL_DAMAGE_REDUCTION),
    FISHING_ROD(null),
    UTILITY(null);

    private final SetBonusType setBonus;

    EquipmentCategory(SetBonusType setBonus) {
        this.setBonus = setBonus;
    }

    public boolean countsForLegendarySet() {
        return this.setBonus != null;
    }

    public Optional<SetBonusType> setBonus() {
        return Optional.ofNullable(this.setBonus);
    }
}
