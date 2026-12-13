package vn.thaistoanf.qualitytools.core;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.IntUnaryOperator;

public final class QualityRoller {
    private static final int WEIGHT_SCALE = 100;

    private QualityRoller() {
    }

    public static RollOutcome rollAcquisition(RollSource source, EquipmentCategory category, IntUnaryOperator boundedRandom) {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(boundedRandom, "boundedRandom");

        if (source == RollSource.REFORGE) {
            return rollReforge(category, 0, boundedRandom);
        }

        int roll = nextBound(boundedRandom, WEIGHT_SCALE);
        QualityTier tier = switch (source) {
            case CRAFT_NEW -> pickTier(roll, 15, 52, 23, 10);
            case CRAFT_REPAIR -> pickTier(roll, 10, 50, 28, 12);
            case LOOT_CHEST_STANDARD -> pickTier(roll, 5, 38, 35, 22);
            case LOOT_CHEST_HIGH_TIER -> pickTier(roll, 5, 33, 32, 20);
            case REFORGE -> throw new AssertionError("Handled above");
        };
        List<StatModifier> stats = rollStatsForTier(category, tier, boundedRandom);
        return new RollOutcome(tier, stats, 0);
    }

    public static RollOutcome rollAcquisition(RollSource source, EquipmentCategory category, Random random) {
        Objects.requireNonNull(random, "random");
        return rollAcquisition(source, category, random::nextInt);
    }

    public static RollOutcome rollReforge(EquipmentCategory category, int currentPity, IntUnaryOperator boundedRandom) {
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(boundedRandom, "boundedRandom");
        if (currentPity < 0) {
            throw new IllegalArgumentException("currentPity must be >= 0: " + currentPity);
        }

        int nextRoll = currentPity >= PitySchedule.HARD_PITY_ROLL ? PitySchedule.HARD_PITY_ROLL : currentPity + 1;
        int legendaryBp = PitySchedule.legendaryBasisPoints(nextRoll);

        boolean hitLegendary = legendaryBp >= PitySchedule.BASIS_POINTS_SCALE
                || nextBound(boundedRandom, PitySchedule.BASIS_POINTS_SCALE) < legendaryBp;
        if (hitLegendary) {
            List<StatModifier> stats = rollStatsForTier(category, QualityTier.LEGENDARY, boundedRandom);
            return new RollOutcome(QualityTier.LEGENDARY, stats, 0);
        }

        int nonLegendaryRoll = nextBound(boundedRandom, WEIGHT_SCALE);
        QualityTier tier = pickTier(nonLegendaryRoll, 12, 44, 29, 15);
        List<StatModifier> stats = rollStatsForTier(category, tier, boundedRandom);
        return new RollOutcome(tier, stats, nextRoll);
    }

    public static RollOutcome rollReforge(EquipmentCategory category, int currentPity, Random random) {
        Objects.requireNonNull(random, "random");
        return rollReforge(category, currentPity, random::nextInt);
    }

    public static List<StatModifier> rollStatsForTier(EquipmentCategory category, QualityTier tier, IntUnaryOperator boundedRandom) {
        Objects.requireNonNull(category, "category");
        Objects.requireNonNull(tier, "tier");
        Objects.requireNonNull(boundedRandom, "boundedRandom");

        int count = tier.statCount();
        if (count == 0) {
            return List.of();
        }

        List<StatModifier> pool = StatPoolTable.poolFor(category, tier);
        if (count >= pool.size()) {
            return pool;
        }
        if (count == 1) {
            return List.of(pool.get(nextBound(boundedRandom, pool.size())));
        }

        List<StatModifier> candidates = new ArrayList<>(pool);
        List<StatModifier> picked = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            int remaining = candidates.size() - i;
            int chosenIndex = i + nextBound(boundedRandom, remaining);
            StatModifier chosen = candidates.get(chosenIndex);
            candidates.set(chosenIndex, candidates.get(i));
            candidates.set(i, chosen);
            picked.add(chosen);
        }
        picked.sort(Comparator.comparingInt(m -> m.type().ordinal()));
        return List.copyOf(picked);
    }

    public static List<StatModifier> rollStatsForTier(EquipmentCategory category, QualityTier tier, Random random) {
        Objects.requireNonNull(random, "random");
        return rollStatsForTier(category, tier, random::nextInt);
    }

    private static QualityTier pickTier(int roll, int poorWeight, int commonWeight, int uncommonWeight, int epicWeight) {
        int threshold = poorWeight;
        if (roll < threshold) {
            return QualityTier.POOR;
        }
        threshold += commonWeight;
        if (roll < threshold) {
            return QualityTier.COMMON;
        }
        threshold += uncommonWeight;
        if (roll < threshold) {
            return QualityTier.UNCOMMON;
        }
        threshold += epicWeight;
        if (roll < threshold) {
            return QualityTier.EPIC;
        }
        return QualityTier.LEGENDARY;
    }

    private static int nextBound(IntUnaryOperator boundedRandom, int bound) {
        int value = boundedRandom.applyAsInt(bound);
        if (value < 0 || value >= bound) {
            throw new IllegalArgumentException("boundedRandom(" + bound + ") returned out-of-range value: " + value);
        }
        return value;
    }
}
