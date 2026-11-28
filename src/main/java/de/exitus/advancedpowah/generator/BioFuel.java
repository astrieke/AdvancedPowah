package de.exitus.advancedpowah.generator;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.exitus.advancedpowah.AdvancedPowah;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import org.jspecify.annotations.Nullable;

public record BioFuel(long energy) {
    public static final Codec<BioFuel> CODEC = RecordCodecBuilder.create(instance -> instance
            .group(Codec.LONG.fieldOf("energy").forGetter(BioFuel::energy))
            .apply(instance, BioFuel::new));

    public static final DataMapType<Item, BioFuel> DATA_MAP_TYPE = DataMapType.builder(AdvancedPowah.id("bio_fuel"), Registries.ITEM, CODEC)
            .synced(CODEC, true)
            .build();

    @Nullable
    public static BioFuel of(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        BioFuel fuel = stack.getItem().builtInRegistryHolder().getData(DATA_MAP_TYPE);
        return fuel != null && fuel.energy() > 0L ? fuel : null;
    }
}
