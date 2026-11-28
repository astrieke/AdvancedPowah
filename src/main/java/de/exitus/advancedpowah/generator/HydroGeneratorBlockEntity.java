package de.exitus.advancedpowah.generator;

import de.exitus.advancedpowah.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import owmii.powah.lib.block.IInventoryHolder;
import owmii.powah.lib.block.PowahBaseGeneratorBlockEntity;

public class HydroGeneratorBlockEntity extends PowahBaseGeneratorBlockEntity<HydroGeneratorBlock> implements IInventoryHolder, LiveGeneration {
    public static final int MAX_SIDES = 4;

    private int flowingSides;
    private long currentGeneration;

    public HydroGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HYDRO_GENERATOR.get(), pos, state);
    }

    @Override
    public void readSync(ValueInput input) {
        super.readSync(input);
        this.flowingSides = input.getIntOr("flowing_sides", 0);
        this.currentGeneration = input.getLongOr("advanced_rate", 0L);
    }

    @Override
    public void writeSync(ValueOutput output) {
        output.putInt("flowing_sides", this.flowingSides);
        output.putLong("advanced_rate", this.currentGeneration);
        super.writeSync(output);
    }

    @Override
    protected int postTick(Level world) {
        if (isRemote()) {
            return -1;
        }
        boolean flag = extractFromSides(world) > 0;
        if (this.ticks % 20L == 0L) {
            int sides = countFlowingSides(world);
            if (this.flowingSides != sides) {
                this.flowingSides = sides;
                sync();
            }
        }
        long produced = 0L;
        if (checkRedstone() && this.flowingSides > 0 && !getEnergy().isFull()) {
            long rate = Math.max(1L, getEnergyGeneration() * this.flowingSides / MAX_SIDES);
            produced = Math.min(rate, getEnergy().getEmpty());
            getEnergy().produce(produced);
            flag = true;
        }
        if (this.currentGeneration != produced) {
            this.currentGeneration = produced;
            sync(4);
        }
        return flag ? 5 : -1;
    }

    private int countFlowingSides(Level world) {
        int sides = 0;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            FluidState fluid = world.getFluidState(this.worldPosition.relative(direction));
            if (fluid.is(FluidTags.WATER) && !fluid.isSource()) {
                sides++;
            }
        }
        return sides;
    }

    @Override
    public boolean keepEnergy() {
        return true;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 0;
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack) {
        return false;
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack) {
        return false;
    }

    public int getFlowingSides() {
        return this.flowingSides;
    }

    @Override
    public long getCurrentGeneration() {
        return this.currentGeneration;
    }
}
