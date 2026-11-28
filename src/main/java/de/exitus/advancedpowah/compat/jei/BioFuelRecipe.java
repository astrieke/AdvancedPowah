package de.exitus.advancedpowah.compat.jei;

import de.exitus.advancedpowah.generator.BioFuel;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

public record BioFuelRecipe(Item item, long energy) {
    public static List<BioFuelRecipe> getAll() {
        List<BioFuelRecipe> result = new ArrayList<>();
        for (var entry : BuiltInRegistries.ITEM.getDataMap(BioFuel.DATA_MAP_TYPE).entrySet()) {
            long energy = entry.getValue().energy();
            if (energy <= 0L) {
                continue;
            }
            Item item = BuiltInRegistries.ITEM.getValue(entry.getKey().identifier());
            result.add(new BioFuelRecipe(item, energy));
        }
        result.sort(Comparator.comparingLong(BioFuelRecipe::energy).reversed()
                .thenComparing(recipe -> BuiltInRegistries.ITEM.getKey(recipe.item()).toString()));
        return result;
    }
}
