package vn.thaistoanf.qualitytools.core;

import java.util.Objects;

public record StatModifier(StatType type, double value) {
    public StatModifier {
        Objects.requireNonNull(type, "type");
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Stat value must be finite: " + value);
        }
        if (Double.compare(value, -0.0) == 0) {
            value = 0.0;
        }
    }

    public boolean isBeneficial() {
        return this.type.isBeneficial(this.value);
    }
}
