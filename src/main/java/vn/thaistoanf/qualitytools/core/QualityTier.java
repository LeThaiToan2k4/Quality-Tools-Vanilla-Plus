package vn.thaistoanf.qualitytools.core;

import java.util.Optional;

public enum QualityTier {
    POOR("poor", 0x9E9E9E, 2, true),
    COMMON("common", 0xFFFFFF, 0, false),
    UNCOMMON("uncommon", 0x55FF55, 1, false),
    EPIC("epic", 0xC084FC, 2, false),
    LEGENDARY("legendary", 0xFFAA00, 3, false);

    private static final QualityTier[] VALUES = values();

    private final String serializedName;
    private final int rgbColor;
    private final int statCount;
    private final boolean negative;

    QualityTier(String serializedName, int rgbColor, int statCount, boolean negative) {
        this.serializedName = serializedName;
        this.rgbColor = rgbColor;
        this.statCount = statCount;
        this.negative = negative;
    }

    public String serializedName() {
        return this.serializedName;
    }

    public int rgbColor() {
        return this.rgbColor;
    }

    public int statCount() {
        return this.statCount;
    }

    public boolean isNegative() {
        return this.negative;
    }

    public boolean hasStats() {
        return this.statCount > 0;
    }

    public static Optional<QualityTier> bySerializedName(String name) {
        if (name == null) {
            return Optional.empty();
        }
        for (QualityTier tier : VALUES) {
            if (tier.serializedName.equals(name)) {
                return Optional.of(tier);
            }
        }
        return Optional.empty();
    }

    public static QualityTier byOrdinal(int ordinal) {
        if (ordinal < 0 || ordinal >= VALUES.length) {
            throw new IllegalArgumentException("Invalid QualityTier ordinal: " + ordinal);
        }
        return VALUES[ordinal];
    }
}
