package de.exitus.advancedpowah.generator;

import de.exitus.advancedpowah.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import owmii.powah.lib.block.IInventoryHolder;
import owmii.powah.lib.block.PowahBaseGeneratorBlockEntity;
import owmii.powah.util.ChargeUtil;
import owmii.powah.util.Ticker;

public class BioGeneratorBlockEntity extends PowahBaseGeneratorBlockEntity<BioGeneratorBlock> implements IInventoryHolder, LiveGeneration {
    public static final int CHARGE_SLOT = 0;
    public static final int FUEL_SLOT = 1;

    private final Ticker biomass = Ticker.empty();
    private boolean burning;
    private long currentGeneration;
    private float fuelLevel;
    private int litTicks;

    public BioGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BIO_GENERATOR.get(), pos, state);
    }

    @Override
    protected int getInternalInventorySize() {
        return 2;
    }

    @Override
    public void readStorable(ValueInput input) {
        super.readStorable(input);
        this.biomass.read(input, "biomass");
    }

    @Override
    public void writeStorable(ValueOutput output) {
        this.biomass.write(output, "biomass");
        super.writeStorable(output);
    }

    @Override
    public void readSync(ValueInput input) {
        super.readSync(input);
        this.burning = input.getBooleanOr("burning", false);
        this.currentGeneration = input.getLongOr("advanced_rate", 0L);
        this.fuelLevel = input.getFloatOr("fuel_level", 0.0F);
    }

    @Override
    public void writeSync(ValueOutput output) {
        output.putBoolean("burning", this.burning);
        output.putLong("advanced_rate", this.currentGeneration);
        output.putFloat("fuel_level", this.fuelLevel);
        super.writeSync(output);
    }

    @Override
    protected int postTick(Level world) {
        if (!isRemote()) {
            float level = currentFuelLevel();
            if (Math.abs(level - this.fuelLevel) > 0.001F) {
                this.fuelLevel = level;
                sync(4);
            }
            if (!checkRedstone() && (this.burning || this.currentGeneration != 0L)) {
                this.burning = false;
                this.currentGeneration = 0L;
                sync(4);
            }
        }
        if (!isRemote() && checkRedstone()) {
            long produced = 0L;
            if (this.biomass.isEmpty()) {
                ItemStack stack = this.inv.getStackInSlot(FUEL_SLOT);
                BioFuel fuel = BioFuel.of(stack);
                if (fuel != null) {
                    this.biomass.setAll(fuel.energy());
                    if (stack.getCraftingRemainder() != null) {
                        this.inv.setStackInSlot(FUEL_SLOT, stack.getCraftingRemainder().create());
                    } else {
                        stack.shrink(1);
                    }
                    sync(4);
                }
            }
            if (!this.biomass.isEmpty() && !getEnergy().isFull()) {
                produced = Math.min(getEnergy().getEmpty(), Math.min(getEnergyGeneration(), (long) this.biomass.getTicks()));
                getEnergy().produce(produced);
                this.biomass.back(produced);
                if (this.biomass.isEmpty()) {
                    this.biomass.setAll(0);
                }
                sync(4);
            }
            boolean flag = produced > 0L;
            if (this.burning != flag || this.currentGeneration != produced) {
                this.burning = flag;
                this.currentGeneration = produced;
                sync(4);
            }
        }
        if (!isRemote()) {
            if (this.burning) {
                this.litTicks = 20;
            } else if (this.litTicks > 0) {
                this.litTicks--;
            }
            updateLit(world, this.litTicks > 0);
        }
        return chargeItems(CHARGE_SLOT + 1) + extractFromSides(world) > 0 ? 10 : -1;
    }

    @Override
    public boolean keepEnergy() {
        return true;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 64;
    }

    @Override
    public boolean canInsert(int slot, ItemStack stack) {
        return slot == FUEL_SLOT && BioFuel.of(stack) != null || slot == CHARGE_SLOT && ChargeUtil.isChargeableItem(stack);
    }

    @Override
    public boolean canExtract(int slot, ItemStack stack) {
        return slot != FUEL_SLOT || BioFuel.of(stack) == null;
    }

    private void updateLit(Level world, boolean lit) {
        BlockState state = getBlockState();
        if (state.hasProperty(BlockStateProperties.LIT) && state.getValue(BlockStateProperties.LIT) != lit) {
            world.setBlock(getBlockPos(), state.setValue(BlockStateProperties.LIT, lit), Block.UPDATE_CLIENTS);
        }
    }

    private float currentFuelLevel() {
        ItemStack stack = this.inv.getStackInSlot(FUEL_SLOT);
        if (stack.isEmpty()) {
            return 0.0F;
        }
        return Math.min(1.0F, stack.getCount() / (float) stack.getMaxStackSize());
    }

    public float getFuelLevel() {
        return this.fuelLevel;
    }

    public Ticker getBiomass() {
        return this.biomass;
    }

    public boolean isBurning() {
        return this.burning;
    }

    @Override
    public long getCurrentGeneration() {
        return this.currentGeneration;
    }
}
