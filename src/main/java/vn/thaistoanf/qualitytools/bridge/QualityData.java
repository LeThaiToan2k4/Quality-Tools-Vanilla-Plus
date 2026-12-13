package vn.thaistoanf.qualitytools.bridge;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import vn.thaistoanf.qualitytools.core.PitySchedule;
import vn.thaistoanf.qualitytools.core.QualityTier;
import vn.thaistoanf.qualitytools.core.RollOutcome;
import vn.thaistoanf.qualitytools.core.StatModifier;
import vn.thaistoanf.qualitytools.core.StatType;

public record QualityData(QualityTier tier, List<StatModifier> stats, int reforgePity, int schemaVersion) {
    public static final int CURRENT_SCHEMA = 1;
    public static final QualityData DEFAULT_COMMON = new QualityData(QualityTier.COMMON, List.of(), 0, CURRENT_SCHEMA);
    public static final QualityData DEFAULT = DEFAULT_COMMON;

    public static final Codec<StatModifier> STAT_MODIFIER_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.comapFlatMap(QualityData::decodeStatType, StatType::serializedName)
                    .fieldOf("type")
                    .forGetter(StatModifier::type),
            Codec.DOUBLE.validate(QualityData::validateFiniteDouble)
                    .fieldOf("value")
                    .forGetter(StatModifier::value)
    ).apply(instance, StatModifier::new));

    public static final Codec<QualityData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.comapFlatMap(QualityData::decodeTier, QualityTier::serializedName)
                    .fieldOf("tier")
                    .forGetter(QualityData::tier),
            STAT_MODIFIER_CODEC.listOf()
                    .validate(QualityData::validateDistinctStats)
                    .optionalFieldOf("stats", List.of())
                    .forGetter(QualityData::stats),
            Codec.intRange(0, PitySchedule.HARD_PITY_ROLL)
                    .optionalFieldOf("reforge_pity", 0)
                    .forGetter(QualityData::reforgePity),
            Codec.intRange(1, Integer.MAX_VALUE)
                    .optionalFieldOf("schema_version", CURRENT_SCHEMA)
                    .forGetter(QualityData::schemaVersion)
    ).apply(instance, QualityData::new));

    public static final StreamCodec<ByteBuf, StatModifier> STAT_MODIFIER_STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.idMapper(StatType::byOrdinal, Enum::ordinal), StatModifier::type,
            ByteBufCodecs.DOUBLE, StatModifier::value,
            StatModifier::new
    );

    public static final StreamCodec<ByteBuf, QualityData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.idMapper(QualityTier::byOrdinal, Enum::ordinal), QualityData::tier,
            STAT_MODIFIER_STREAM_CODEC.apply(ByteBufCodecs.list(3)), QualityData::stats,
            ByteBufCodecs.VAR_INT, QualityData::reforgePity,
            ByteBufCodecs.VAR_INT, QualityData::schemaVersion,
            QualityData::new
    );

    public QualityData {
        Objects.requireNonNull(tier, "tier");
        Objects.requireNonNull(stats, "stats");
        if (reforgePity < 0) {
            throw new IllegalArgumentException("reforgePity must be >= 0: " + reforgePity);
        }
        if (schemaVersion <= 0) {
            throw new IllegalArgumentException("schemaVersion must be >= 1: " + schemaVersion);
        }
        if (stats.isEmpty()) {
            stats = List.of();
        } else {
            List<StatModifier> normalized = new ArrayList<>(stats.size());
            for (StatModifier modifier : stats) {
                normalized.add(Objects.requireNonNull(modifier, "stats element"));
            }
            normalized.sort(Comparator.comparingInt(m -> m.type().ordinal()));
            for (int i = 1; i < normalized.size(); i++) {
                if (normalized.get(i).type() == normalized.get(i - 1).type()) {
                    throw new IllegalArgumentException("Duplicate StatType in QualityData: " + normalized.get(i).type());
                }
            }
            stats = List.copyOf(normalized);
        }
    }

    public static QualityData of(QualityTier tier, List<StatModifier> stats, int reforgePity) {
        return new QualityData(tier, stats, reforgePity, CURRENT_SCHEMA);
    }

    public static QualityData fromOutcome(RollOutcome outcome) {
        Objects.requireNonNull(outcome, "outcome");
        return new QualityData(outcome.tier(), outcome.stats(), outcome.nextReforgePity(), CURRENT_SCHEMA);
    }

    public double statValue(StatType type) {
        Objects.requireNonNull(type, "type");
        for (StatModifier modifier : this.stats) {
            if (modifier.type() == type) {
                return modifier.value();
            }
        }
        return 0.0;
    }

    private static DataResult<QualityTier> decodeTier(String name) {
        return QualityTier.bySerializedName(name)
                .map(DataResult::success)
                .orElseGet(() -> DataResult.error(() -> "Unknown quality tier: " + name));
    }

    private static DataResult<StatType> decodeStatType(String name) {
        return StatType.bySerializedName(name)
                .map(DataResult::success)
                .orElseGet(() -> DataResult.error(() -> "Unknown stat type: " + name));
    }

    private static DataResult<Double> validateFiniteDouble(Double value) {
        if (value == null || !Double.isFinite(value)) {
            return DataResult.error(() -> "Stat value must be finite: " + value);
        }
        return DataResult.success(value);
    }

    private static DataResult<List<StatModifier>> validateDistinctStats(List<StatModifier> stats) {
        EnumSet<StatType> seen = EnumSet.noneOf(StatType.class);
        for (StatModifier modifier : stats) {
            if (!seen.add(modifier.type())) {
                return DataResult.error(() -> "Duplicate stat type: " + modifier.type().serializedName());
            }
        }
        return DataResult.success(stats);
    }
}
