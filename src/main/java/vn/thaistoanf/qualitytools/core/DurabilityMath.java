package vn.thaistoanf.qualitytools.core;

public final class DurabilityMath {
    private DurabilityMath() {
    }

    public static int computeMaxDamage(int baseMaxDamage, double durabilityPct) {
        if (baseMaxDamage <= 0) {
            throw new IllegalArgumentException("baseMaxDamage must be positive: " + baseMaxDamage);
        }
        if (!Double.isFinite(durabilityPct)) {
            throw new IllegalArgumentException("durabilityPct must be finite: " + durabilityPct);
        }
        long scaled = Math.round(baseMaxDamage * (1.0 + durabilityPct));
        return Math.clamp(scaled, 1, Integer.MAX_VALUE);
    }

    public static int clampDamage(int currentDamage, int scaledMaxDamage) {
        if (scaledMaxDamage <= 0) {
            throw new IllegalArgumentException("scaledMaxDamage must be positive: " + scaledMaxDamage);
        }
        if (currentDamage <= 0) {
            return 0;
        }
        return Math.min(currentDamage, scaledMaxDamage - 1);
    }
}
