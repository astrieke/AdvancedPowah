package de.exitus.advancedpowah.compat.jei;

import de.exitus.advancedpowah.AdvancedPowah;
import de.exitus.advancedpowah.generator.GeneratorTier;
import de.exitus.advancedpowah.registry.ModBlocks;
import java.util.Locale;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import owmii.powah.compat.jei.AbstractCategory;

public class JeiBioFuelCategory extends AbstractCategory<BioFuelRecipe> {
    public static final IRecipeType<BioFuelRecipe> TYPE = IRecipeType.create(AdvancedPowah.MOD_ID, "bio_fuel", BioFuelRecipe.class);

    private static final int WIDTH = 160;
    private static final int HEIGHT = 20;
    private static final int TEXT_X = 22;
    private static final int ROW_1 = 2;
    private static final int ROW_2 = 11;
    private static final int TEXT = 0xFF404040;
    private static final long CYCLE_MS = 1000L;

    public JeiBioFuelCategory(IGuiHelper guiHelper) {
        super(guiHelper, ModBlocks.BIO_GENERATOR.get(GeneratorTier.STARTER).get(),
                Component.translatable("jei.advancedpowah.category.bio_fuel"), WIDTH, HEIGHT);
    }

    @Override
    public IRecipeType<BioFuelRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, BioFuelRecipe recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 1, 2)
                .setStandardSlotBackground()
                .add(recipe.item());
    }

    @Override
    public void draw(BioFuelRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        GeneratorTier[] tiers = GeneratorTier.values();
        int index = (int) ((System.currentTimeMillis() / CYCLE_MS) % tiers.length);
        GeneratorTier tier = tiers[index];
        long generation = Math.max(1L, tier.bioGeneration());
        long energy = Math.max(1L, recipe.energy());
        long rate = Math.min(generation, energy);
        long ticks = (energy + generation - 1L) / generation;

        String name = tierName(tier);
        guiGraphics.text(font, name, TEXT_X, ROW_1, tierColor(tier), false);

        String total = I18n.get("jei.advancedpowah.bio_fuel.energy", formatNumber(energy));
        guiGraphics.text(font, total, WIDTH - font.width(total), ROW_1, TEXT, false);

        String line = I18n.get("jei.advancedpowah.bio_fuel.line", formatNumber(rate), formatTime(ticks));
        guiGraphics.text(font, line, TEXT_X, ROW_2, TEXT, false);
    }

    private static String tierName(GeneratorTier tier) {
        String id = tier.id();
        return id.isEmpty() ? id : Character.toUpperCase(id.charAt(0)) + id.substring(1);
    }

    private static int tierColor(GeneratorTier tier) {
        return switch (tier.id()) {
            case "starter" -> 0xFF6C6C6C;
            case "basic" -> 0xFF53727A;
            case "hardened" -> 0xFF7A6B4E;
            case "blazing" -> 0xFF9F5918;
            case "niotic" -> 0xFF127881;
            case "spirited" -> 0xFF008000;
            case "nitro" -> 0xFF78050A;
            case "voltaic" -> 0xFF00277E;
            case "astral" -> 0xFF6D0D89;
            case "quantum" -> 0xFF95155E;
            default -> TEXT;
        };
    }

    private static String formatNumber(long value) {
        return String.format(Locale.ROOT, "%,d", value);
    }

    private static String formatTime(long ticks) {
        if (ticks < 20L) {
            long hundredths = ticks * 5L;
            String fraction = String.format(Locale.ROOT, "%02d", hundredths);
            if (fraction.endsWith("0")) {
                fraction = fraction.substring(0, 1);
            }
            return "0." + fraction + "s";
        }
        if (ticks < 1200L) {
            long tenths = ticks / 2L;
            long whole = tenths / 10L;
            long rest = tenths % 10L;
            return rest == 0L ? whole + "s" : whole + "." + rest + "s";
        }
        long seconds = ticks / 20L;
        long minutes = seconds / 60L;
        long rest = seconds % 60L;
        return rest == 0L ? minutes + "m" : minutes + "m " + rest + "s";
    }
}
