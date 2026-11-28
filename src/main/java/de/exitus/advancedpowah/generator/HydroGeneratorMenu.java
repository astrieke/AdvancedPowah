package de.exitus.advancedpowah.generator;

import de.exitus.advancedpowah.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import owmii.powah.lib.logistics.inventory.BaseEnergyMenu;

public class HydroGeneratorMenu extends BaseEnergyMenu<HydroGeneratorBlockEntity> {
    public HydroGeneratorMenu(int id, Inventory inventory, FriendlyByteBuf buffer) {
        super(ModMenus.HYDRO_GENERATOR.get(), id, inventory, buffer);
    }

    public HydroGeneratorMenu(int id, Inventory inventory, HydroGeneratorBlockEntity te) {
        super(ModMenus.HYDRO_GENERATOR.get(), id, inventory, te);
    }

    public static HydroGeneratorMenu create(int id, Inventory inventory, FriendlyByteBuf buffer) {
        return new HydroGeneratorMenu(id, inventory, buffer);
    }

    @Override
    protected void init(Inventory inventory, HydroGeneratorBlockEntity te) {
        super.init(inventory);
        addPlayerInventory(inventory, 8, 59, 4);
    }
}
