package de.exitus.advancedpowah;

import java.util.EnumMap;
import java.util.Map;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class AdvancedConfig {
    private static final long MAX_SCALE = 2_000_000L;

    public static final ModConfigSpec SPEC;

    public static final Map<AdvancedTier, ModConfigSpec.LongValue> SCALE = new EnumMap<>(AdvancedTier.class);
    public static final Map<AdvancedTier, ModConfigSpec.LongValue> PASSIVE_SCALE = new EnumMap<>(AdvancedTier.class);
    public static final Map<AdvancedTier, ModConfigSpec.DoubleValue> REACTOR_FUEL_MULTIPLIER = new EnumMap<>(AdvancedTier.class);

    public static final ModConfigSpec.LongValue LUNAR_PANEL_GENERATION;
    public static final ModConfigSpec.LongValue HYBRID_PANEL_GENERATION;
    public static final ModConfigSpec.DoubleValue BIO_GENERATION_MULTIPLIER;
    public static final ModConfigSpec.DoubleValue HYDRO_GENERATION_MULTIPLIER;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.push("tiers");
        for (AdvancedTier tier : AdvancedTier.values()) {
            builder.push(tier.id());
            SCALE.put(tier, builder.defineInRange("scale", tier.defaultScale(), 1L, MAX_SCALE));
            PASSIVE_SCALE.put(tier, builder.defineInRange("passive_scale", tier.defaultPassiveScale(), 1L, MAX_SCALE));
            REACTOR_FUEL_MULTIPLIER.put(tier,
                    builder.defineInRange("reactor_fuel_multiplier", tier.defaultReactorFuelMultiplier(), 1.0D, 1000.0D));
            builder.pop();
        }
        builder.pop();

        builder.push("machines");
        LUNAR_PANEL_GENERATION = builder
                .defineInRange("lunar_panel_generation", 1_200L, 1L, 1_000_000_000L);
        HYBRID_PANEL_GENERATION = builder
                .defineInRange("hybrid_panel_generation", 2_000L, 1L, 1_000_000_000L);
        BIO_GENERATION_MULTIPLIER = builder
                .defineInRange("bio_generation_multiplier", 1.0D, 0.01D, 100.0D);
        HYDRO_GENERATION_MULTIPLIER = builder
                .defineInRange("hydro_generation_multiplier", 1.5D, 0.01D, 100.0D);
        builder.pop();

        SPEC = builder.build();
    }

    private AdvancedConfig() {
    }

    public static long get(ModConfigSpec.LongValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    public static double get(ModConfigSpec.DoubleValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }
}
