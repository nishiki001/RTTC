package io.github.nishiki001.rttc.electric;

import io.github.nishiki001.rttc.machine.MachineMenu;
import io.github.nishiki001.rttc.machine.RecipeMachineBlockEntity;
import io.github.nishiki001.rttc.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

/** The same for every {@link ElectricProcessorBlockEntity}. */
public class ElectricMenu extends MachineMenu {
    private final Container machine;
    private final ContainerData data;

    public ElectricMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(2), new SimpleContainerData(ElectricProcessorBlockEntity.DATA_SIZE));
    }

    ElectricMenu(int containerId, Inventory inventory, Container machine, ContainerData data) {
        super(ModMenus.ELECTRIC_MACHINE.get(), containerId);
        this.machine = machine;
        this.data = data;
        // the client doesn't know which machine it is; the server puts back what doesn't fit
        addSlot(new LimitedSlot(machine, RecipeMachineBlockEntity.INPUT, 56, 35, machine.getMaxStackSize(), s -> machine.canPlaceItem(RecipeMachineBlockEntity.INPUT, s)));
        addSlot(new LimitedSlot(machine, RecipeMachineBlockEntity.OUTPUT, 116, 35, machine.getMaxStackSize(), s -> false));
        addPlayerSlots(inventory, 1, 8, 84);
        addDataSlots(data);
    }

    /** From 0 to 1. */
    public float progress() {
        return this.data.get(ElectricProcessorBlockEntity.DATA_PROGRESS) / 1000F;
    }

    /** In W. */
    public int received() {
        return watts(ElectricProcessorBlockEntity.DATA_RECEIVED);
    }

    /** In W. */
    public int power() {
        return watts(ElectricProcessorBlockEntity.DATA_POWER);
    }

    private int watts(int index) {
        return this.data.get(index) | this.data.get(index + 1) << ElectricProcessorBlockEntity.DATA_BITS;
    }

    /** In percent. */
    public int loss() {
        return this.data.get(ElectricProcessorBlockEntity.DATA_LOSS);
    }

    public boolean isWorking() {
        return this.data.get(ElectricProcessorBlockEntity.DATA_WORKING) != 0;
    }

    @Override
    public boolean stillValid(Player player) {
        return this.machine.stillValid(player);
    }
}
