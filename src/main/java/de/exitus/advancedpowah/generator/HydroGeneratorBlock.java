package de.exitus.advancedpowah.generator;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import org.jspecify.annotations.Nullable;
import owmii.powah.lib.block.PowahBaseBlockEntity;
import owmii.powah.lib.block.PowahBaseGeneratorBlock;
import owmii.powah.lib.item.EnergyBlockItem;
import owmii.powah.lib.logistics.inventory.BaseMenu;

public class HydroGeneratorBlock extends PowahBaseGeneratorBlock<HydroGeneratorBlock> {
    private final GeneratorTier generatorTier;

    public HydroGeneratorBlock(Properties properties, GeneratorTier tier) {
        super(properties, tier.powahTier(), tier::hydroCapacity, tier::hydroTransfer, tier::hydroGeneration);
        this.generatorTier = tier;
    }

    public GeneratorTier getGeneratorTier() {
        return generatorTier;
    }

    @Override
    public EnergyBlockItem<HydroGeneratorBlock> getBlockItem(Item.Properties properties, @Nullable ResourceKey<CreativeModeTab> group) {
        return super.getBlockItem(properties.stacksTo(1), group);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HydroGeneratorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public BaseMenu getContainer(int id, Inventory inventory, PowahBaseBlockEntity te, BlockHitResult result) {
        if (te instanceof HydroGeneratorBlockEntity generator) {
            return new HydroGeneratorMenu(id, inventory, generator);
        }
        return null;
    }

    @Override
    protected Facing getFacing() {
        return Facing.HORIZONTAL;
    }

    @Override
    protected boolean isPlacerFacing() {
        return true;
    }

    @Override
    public void additionalEnergyInfo(ItemStack stack, EnergyHandler energy, Consumer<Component> tooltip) {
        super.additionalEnergyInfo(stack, energy, tooltip);
        tooltip.accept(Component.translatable("info.advancedpowah.hydro_generator").withStyle(ChatFormatting.DARK_AQUA));
    }
}
