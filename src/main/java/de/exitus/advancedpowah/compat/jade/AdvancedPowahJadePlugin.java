package de.exitus.advancedpowah.compat.jade;

import de.exitus.advancedpowah.block.AdvancedFurnatorBlock;
import de.exitus.advancedpowah.block.AdvancedMagmatorBlock;
import de.exitus.advancedpowah.block.AdvancedReactorBlock;
import de.exitus.advancedpowah.block.AdvancedSolarBlock;
import de.exitus.advancedpowah.block.AdvancedThermoBlock;
import de.exitus.advancedpowah.generator.BioGeneratorBlock;
import de.exitus.advancedpowah.generator.HydroGeneratorBlock;
import de.exitus.advancedpowah.machine.MachineBlock;
import java.util.List;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class AdvancedPowahJadePlugin implements IWailaPlugin {
    private static final List<Class<? extends Block>> GENERATORS = List.of(
            MachineBlock.class,
            AdvancedFurnatorBlock.class,
            AdvancedMagmatorBlock.class,
            AdvancedThermoBlock.class,
            AdvancedSolarBlock.class,
            AdvancedReactorBlock.class,
            BioGeneratorBlock.class,
            HydroGeneratorBlock.class);

    @Override
    public void register(IWailaCommonRegistration registration) {
        for (Class<? extends Block> block : GENERATORS) {
            registration.registerBlockDataProvider(GenerationProvider.INSTANCE, block);
        }
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        for (Class<? extends Block> block : GENERATORS) {
            registration.registerBlockComponent(GenerationProvider.Client.INSTANCE, block);
        }
    }
}