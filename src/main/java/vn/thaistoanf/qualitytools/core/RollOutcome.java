package vn.thaistoanf.qualitytools.core;

import java.util.List;
import java.util.Objects;

public record RollOutcome(QualityTier tier, List<StatModifier> stats, int nextReforgePity) {
    public RollOutcome {
        Objects.requireNonNull(tier, "tier");
        stats = List.copyOf(Objects.requireNonNull(stats, "stats"));
        if (nextReforgePity < 0) {
            throw new IllegalArgumentException("nextReforgePity must be >= 0: " + nextReforgePity);
        }
    }
}
