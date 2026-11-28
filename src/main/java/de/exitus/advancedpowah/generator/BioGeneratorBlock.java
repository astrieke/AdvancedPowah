package de.exitus.advancedpowah.generator;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import org.jspecify.annotations.Nullable;
import owmii.powah.lib.block.PowahBaseBlockEntity;
import owmii.powah.lib.block.PowahBaseGeneratorBlock;
import owmii.powah.lib.item.EnergyBlockItem;
import owmii.powah.lib.logistics.inventory.BaseMenu;

public class BioGeneratorBlock extends PowahBaseGeneratorBlock<BioGeneratorBlock> {
    private final GeneratorTier generatorTier;

    public BioGeneratorBlock(Properties properties, GeneratorTier tier) {
        super(properties, tier.powahTier(), tier::bioCapacity, tier::bioTransfer, tier::bioGeneration);
        this.generatorTier = tier;
    }

    public GeneratorTier getGeneratorTier() {
        return generatorTier;
    }

    @Override
    public EnergyBlockItem<BioGeneratorBlock> getBlockItem(Item.Properties properties, @Nullable ResourceKey<CreativeModeTab> group) {
        return super.getBlockItem(properties.stacksTo(1), group);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BioGeneratorBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public BaseMenu getContainer(int id, Inventory inventory, PowahBaseBlockEntity te, BlockHitResult result) {
        if (te instanceof BioGeneratorBlockEntity generator) {
            return new BioGeneratorMenu(id, inventory, generator);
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
    protected boolean hasLitProp() {
        return true;
    }

    @Override
    public void additionalEnergyInfo(ItemStack stack, EnergyHandler energy, Consumer<Component> tooltip) {
        super.additionalEnergyInfo(stack, energy, tooltip);
        tooltip.accept(Component.translatable("info.advancedpowah.bio_generator").withStyle(ChatFormatting.DARK_AQUA));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (level.getBlockEntity(pos) instanceof BioGeneratorBlockEntity generator && generator.isBurning() && random.nextDouble() < 0.4D) {
            Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            double x = pos.getX() + 0.5D + facing.getStepX() * 0.52D + (facing.getAxis() == Direction.Axis.Z ? random.nextDouble() * 0.6D - 0.3D : 0.0D);
            double y = pos.getY() + 0.3D + random.nextDouble() * 0.4D;
            double z = pos.getZ() + 0.5D + facing.getStepZ() * 0.52D + (facing.getAxis() == Direction.Axis.X ? random.nextDouble() * 0.6D - 0.3D : 0.0D);
            level.addParticle(ParticleTypes.HAPPY_VILLAGER, x, y, z, 0.0D, 0.0D, 0.0D);
        }
    }
}
