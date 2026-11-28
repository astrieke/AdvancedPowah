package de.exitus.advancedpowah.generator;

import de.exitus.advancedpowah.AdvancedConfig;
import de.exitus.advancedpowah.AdvancedTier;
import java.util.Locale;
import org.jspecify.annotations.Nullable;
import owmii.powah.Powah;
import owmii.powah.block.Tier;

public enum GeneratorTier {
    STARTER(Tier.STARTER, null),
    BASIC(Tier.BASIC, null),
    HARDENED(Tier.HARDENED, null),
    BLAZING(Tier.BLAZING, null),
    NIOTIC(Tier.NIOTIC, null),
    SPIRITED(Tier.SPIRITED, null),
    NITRO(Tier.NITRO, null),
    VOLTAIC(Tier.NITRO, AdvancedTier.VOLTAIC),
    ASTRAL(Tier.NITRO, AdvancedTier.ASTRAL),
    QUANTUM(Tier.NITRO, AdvancedTier.QUANTUM);

    private final Tier powahTier;
    @Nullable
    private final AdvancedTier advancedTier;
    private final String id = name().toLowerCase(Locale.ROOT);

    GeneratorTier(Tier powahTier, @Nullable AdvancedTier advancedTier) {
        this.powahTier = powahTier;
        this.advancedTier = advancedTier;
    }

    public String id() {
        return id;
    }

    public Tier powahTier() {
        return powahTier;
    }

    @Nullable
    public AdvancedTier advancedTier() {
        return advancedTier;
    }

    public long bioCapacity() {
        return advancedTier != null ? advancedTier.generatorCapacity() : Powah.config().generators.furnators.getCapacity(powahTier);
    }

    public long bioTransfer() {
        return advancedTier != null ? advancedTier.generatorTransfer() : Powah.config().generators.furnators.getTransfer(powahTier);
    }

    public long bioGeneration() {
        long base = advancedTier != null ? advancedTier.activeGeneration() : Powah.config().generators.furnators.getGeneration(powahTier);
        return scaled(base, AdvancedConfig.get(AdvancedConfig.BIO_GENERATION_MULTIPLIER));
    }

    public long hydroCapacity() {
        return advancedTier != null ? advancedTier.generatorCapacity() : Powah.config().generators.solar_panels.getCapacity(powahTier);
    }

    public long hydroTransfer() {
        return advancedTier != null ? advancedTier.generatorTransfer() : Powah.config().generators.solar_panels.getTransfer(powahTier);
    }

    public long hydroGeneration() {
        long base = advancedTier != null ? advancedTier.passiveGeneration() : Powah.config().generators.solar_panels.getGeneration(powahTier);
        return scaled(base, AdvancedConfig.get(AdvancedConfig.HYDRO_GENERATION_MULTIPLIER));
    }

    private static long scaled(long base, double multiplier) {
        return Math.max(1L, Math.round(base * multiplier));
    }
}
