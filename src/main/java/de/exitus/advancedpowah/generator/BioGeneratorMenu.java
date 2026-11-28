package de.exitus.advancedpowah.generator;

import de.exitus.advancedpowah.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import owmii.powah.lib.logistics.inventory.BaseEnergyMenu;
import owmii.powah.lib.logistics.inventory.slot.SlotBase;

public class BioGeneratorMenu extends BaseEnergyMenu<BioGeneratorBlockEntity> {
    public BioGeneratorMenu(int id, Inventory inventory, FriendlyByteBuf buffer) {
        super(ModMenus.BIO_GENERATOR.get(), id, inventory, buffer);
    }

    public BioGeneratorMenu(int id, Inventory inventory, BioGeneratorBlockEntity te) {
        super(ModMenus.BIO_GENERATOR.get(), id, inventory, te);
    }

    public static BioGeneratorMenu create(int id, Inventory inventory, FriendlyByteBuf buffer) {
        return new BioGeneratorMenu(id, inventory, buffer);
    }

    @Override
    protected void init(Inventory inventory, BioGeneratorBlockEntity te) {
        super.init(inventory, te);
        addSlot(new SlotBase(te.getInventory(), BioGeneratorBlockEntity.CHARGE_SLOT, 4, 54));
        addSlot(new SlotBase(te.getInventory(), BioGeneratorBlockEntity.FUEL_SLOT, 87, 18));
        addPlayerInventory(inventory, 8, 84, 4);
    }
}
