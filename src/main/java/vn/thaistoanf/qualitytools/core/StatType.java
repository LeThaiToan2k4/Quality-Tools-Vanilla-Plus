package vn.thaistoanf.qualitytools.core;

import java.util.Arrays;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

public enum StatType {
    DURABILITY_PCT("durability_pct", false, false),
    ATTACK_DAMAGE_PCT("attack_damage_pct", true, false),
    ATTACK_SPEED_PCT("attack_speed_pct", true, false),
    ENTITY_REACH("entity_reach", true, false),
    SWEEPING_DAMAGE_PCT("sweeping_damage_pct", true, false),
    MINING_SPEED_PCT("mining_speed_pct", true, false),
    BLOCK_REACH("block_reach", true, false),
    ARMOR("armor", true, false),
    ARMOR_TOUGHNESS("armor_toughness", true, false),
    LUCK("luck", true, false),
    BURNING_TIME_PCT("burning_time_pct", true, true),
    ARROW_DAMAGE_PCT("arrow_damage_pct", false, false),
    DRAW_SPEED_PCT("draw_speed_pct", false, false),
    THROWN_TRIDENT_DAMAGE_PCT("thrown_trident_damage_pct", false, false),
    SHIELD_DISABLE_PCT("shield_disable_pct", false, true),
    FISHING_WAIT_TIME_PCT("fishing_wait_time_pct", false, true),
    ELYTRA_FLIGHT_SPEED_PCT("elytra_flight_speed_pct", false, false);

    private static final StatType[] VALUES = values();
    private static final Map<String, StatType> BY_NAME = Arrays.stream(VALUES)
            .collect(Collectors.toUnmodifiableMap(StatType::serializedName, Function.identity()));

    private final String serializedName;
    private final boolean nativeAttribute;
    private final boolean lowerIsBetter;

    StatType(String serializedName, boolean nativeAttribute, boolean lowerIsBetter) {
        this.serializedName = serializedName;
        this.nativeAttribute = nativeAttribute;
        this.lowerIsBetter = lowerIsBetter;
    }

    public String serializedName() {
        return this.serializedName;
    }

    public boolean isNativeAttribute() {
        return this.nativeAttribute;
    }

    public boolean lowerIsBetter() {
        return this.lowerIsBetter;
    }

    public boolean isBeneficial(double value) {
        return this.lowerIsBetter ? value < 0.0 : value > 0.0;
    }

    public static Optional<StatType> bySerializedName(String name) {
        if (name == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(BY_NAME.get(name));
    }

    public static StatType byOrdinal(int ordinal) {
        if (ordinal < 0 || ordinal >= VALUES.length) {
            throw new IllegalArgumentException("Invalid StatType ordinal: " + ordinal);
        }
        return VALUES[ordinal];
    }
}
