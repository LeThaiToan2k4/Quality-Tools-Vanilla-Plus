package vn.thaistoanf.qualitytools.core;

public enum SetBonusType {
    HELMET_OXYGEN_BONUS(1.0),
    CHESTPLATE_EXPLOSION_KB_RESISTANCE(0.30),
    LEGGINGS_BURNING_TIME(-0.25),
    BOOTS_MOVEMENT_SPEED(0.10),
    ELYTRA_WALL_DAMAGE_REDUCTION(-0.20);

    public static final int REQUIRED_PIECES = 3;

    private final double amount;

    SetBonusType(double amount) {
        this.amount = amount;
    }

    public double amount() {
        return this.amount;
    }
}
