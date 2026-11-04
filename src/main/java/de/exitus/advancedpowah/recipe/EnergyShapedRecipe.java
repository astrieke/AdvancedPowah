package de.exitus.advancedpowah.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import owmii.powah.components.PowahComponents;
import owmii.powah.lib.item.EnergyBlockItem;
import owmii.powah.lib.item.IEnergyContainingItem;

public class EnergyShapedRecipe extends ShapedRecipe {
    private static final String STORED_KEY = "energy_stored_main_energy";

    public static final MapCodec<EnergyShapedRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
            CraftingBookInfo.MAP_CODEC.forGetter(recipe -> recipe.bookInfo),
            ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.pattern),
            ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result))
            .apply(instance, EnergyShapedRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnergyShapedRecipe> STREAM_CODEC = StreamCodec.composite(
            CommonInfo.STREAM_CODEC, recipe -> recipe.commonInfo,
            CraftingBookInfo.STREAM_CODEC, recipe -> recipe.bookInfo,
            ShapedRecipePattern.STREAM_CODEC, recipe -> recipe.pattern,
            ItemStackTemplate.STREAM_CODEC, recipe -> recipe.result,
            EnergyShapedRecipe::new);

    public static final RecipeSerializer<EnergyShapedRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    private final ItemStackTemplate result;

    public EnergyShapedRecipe(Recipe.CommonInfo commonInfo, CraftingRecipe.CraftingBookInfo bookInfo, ShapedRecipePattern pattern,
            ItemStackTemplate result) {
        super(commonInfo, bookInfo, pattern, result);
        this.result = result;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Override
    public RecipeSerializer<ShapedRecipe> getSerializer() {
        return (RecipeSerializer) SERIALIZER;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        ItemStack output = super.assemble(input);
        if (output.isEmpty() || !(output.getItem() instanceof IEnergyContainingItem energyItem)) {
            return output;
        }
        long total = 0L;
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty() && stack.getItem() instanceof IEnergyContainingItem) {
                total += storedEnergy(stack);
            }
        }
        long energy = Math.min(total, energyItem.getEnergyInfo().capacity());
        if (energy <= 0L) {
            return output;
        }
        if (output.getItem() instanceof EnergyBlockItem<?>) {
            CompoundTag tag = new CompoundTag();
            tag.putLong(STORED_KEY, energy);
            output.set(PowahComponents.STORED_BLOCK_ENTITY_STATE, CustomData.of(tag));
        } else {
            output.set(PowahComponents.ENERGY_STORED, energy);
        }
        return output;
    }

    private static long storedEnergy(ItemStack stack) {
        long energy = Math.max(0L, stack.getOrDefault(PowahComponents.ENERGY_STORED, 0L));
        CustomData state = stack.get(PowahComponents.STORED_BLOCK_ENTITY_STATE);
        if (state != null) {
            energy += Math.max(0L, state.copyTag().getLongOr(STORED_KEY, 0L));
        }
        return energy;
    }
}
