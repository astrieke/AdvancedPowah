package de.exitus.advancedpowah.compat.jade;

import de.exitus.advancedpowah.AdvancedPowah;
import de.exitus.advancedpowah.generator.LiveGeneration;
import de.exitus.advancedpowah.machine.MachineBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import owmii.powah.block.reactor.ReactorBlockEntity;
import owmii.powah.block.reactor.ReactorPartBlockEntity;
import owmii.powah.lib.block.PowahBaseGeneratorBlockEntity;
import owmii.powah.util.Util;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum GenerationProvider implements IServerDataProvider<BlockAccessor> {
    INSTANCE;

    private static final Identifier UID = AdvancedPowah.id("generation");
    private static final String CURRENT = "advancedpowah_generation";
    private static final String MAX = "advancedpowah_max_generation";

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        BlockEntity blockEntity = accessor.getBlockEntity();
        if (blockEntity instanceof ReactorPartBlockEntity part && accessor.getLevel().getBlockEntity(part.getCorePos()) instanceof ReactorBlockEntity core) {
            blockEntity = core;
        }
        if (blockEntity instanceof LiveGeneration live) {
            data.putLong(CURRENT, live.getCurrentGeneration());
        } else if (blockEntity instanceof MachineBlockEntity machine) {
            data.putLong(CURRENT, machine.getCurrentRate());
        } else if (blockEntity instanceof ReactorBlockEntity reactor) {
            data.putLong(CURRENT, reactor.isRunning() ? (long) reactor.calcProduction() : 0L);
        } else if (blockEntity instanceof PowahBaseGeneratorBlockEntity<?> generator) {
            data.putLong(MAX, generator.getEnergyGeneration());
        }
    }

    @Override
    public Identifier getUid() {
        return UID;
    }

    public enum Client implements IBlockComponentProvider {
        INSTANCE;

        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            CompoundTag data = accessor.getServerData();
            if (data.contains(CURRENT)) {
                tooltip.add(line(Component.translatable("info.lollipop.generates"), data.getLongOr(CURRENT, 0L)));
            } else if (data.contains(MAX)) {
                tooltip.add(line(Component.translatable("jade.advancedpowah.max_generation"), data.getLongOr(MAX, 0L)));
            }
        }

        private static Component line(Component label, long rate) {
            return label.copy()
                    .withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(": "))
                    .append(Component.translatable("info.lollipop.fe.pet.tick", Util.numFormat(rate)).withStyle(ChatFormatting.WHITE));
        }

        @Override
        public Identifier getUid() {
            return UID;
        }
    }
}