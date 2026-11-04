package de.exitus.advancedpowah.registry;

import de.exitus.advancedpowah.AdvancedPowah;
import de.exitus.advancedpowah.recipe.EnergyShapedRecipe;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(Registries.RECIPE_SERIALIZER,
            AdvancedPowah.MOD_ID);

    public static final Supplier<RecipeSerializer<EnergyShapedRecipe>> ENERGY_SHAPED = SERIALIZERS.register("energy_shaped",
            () -> EnergyShapedRecipe.SERIALIZER);

    private ModRecipes() {
    }
}
