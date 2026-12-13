package vn.thaistoanf.qualitytools.core;

public final class PitySchedule {
    public static final int HARD_PITY_ROLL = 64;
    public static final int BASIS_POINTS_SCALE = 10_000;

    private static final int EARLY_BP = 5;
    private static final int MID_BP = 45;
    private static final int LATE_BP = 140;
    private static final int SOFT_PITY_STEP_BP = 300;

    private PitySchedule() {
    }

    public static int legendaryBasisPoints(int rollNumber) {
        if (rollNumber <= 0) {
            throw new IllegalArgumentException("rollNumber must be >= 1: " + rollNumber);
        }
        if (rollNumber <= 10) {
            return EARLY_BP;
        }
        if (rollNumber <= 32) {
            return MID_BP;
        }
        if (rollNumber <= 50) {
            return LATE_BP;
        }
        if (rollNumber < HARD_PITY_ROLL) {
            return (rollNumber - 50) * SOFT_PITY_STEP_BP;
        }
        return BASIS_POINTS_SCALE;
    }
}
