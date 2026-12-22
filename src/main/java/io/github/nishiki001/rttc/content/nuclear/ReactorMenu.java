package io.github.nishiki001.rttc.content.nuclear;

import io.github.nishiki001.rttc.machine.MachineMenu;
import io.github.nishiki001.rttc.registry.ModMenus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Shift-clicking only fills the slot for fresh rods: where a part belongs in the core is up to the player. */
public class ReactorMenu extends MachineMenu {
    public static final int CORE_X = 33, CORE_Y = 18;
    public static final int HEIGHT = 224;
    private final Container reactor;
    private final ContainerData data;

    public ReactorMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(ReactorBlockEntity.SLOTS), new SimpleContainerData(ReactorBlockEntity.DATA_SIZE));
    }

    ReactorMenu(int containerId, Inventory inventory, Container reactor, ContainerData data) {
        super(ModMenus.REACTOR.get(), containerId);
        this.reactor = reactor;
        this.data = data;
        addSlot(new PartSlot(reactor, ReactorBlockEntity.FRESH, 130, 27, 64));
        addSlot(new PartSlot(reactor, ReactorBlockEntity.EMPTIED, 130, 81, 64));
        for (int i = 0; i < ReactorCore.SIZE; i++) {
            addSlot(new PartSlot(reactor, ReactorBlockEntity.CORE + i, CORE_X + i % ReactorCore.WIDTH * 18, CORE_Y + i / ReactorCore.WIDTH * 18, 1));
        }
        addPlayerSlots(inventory, 1, 8, HEIGHT - 82);
        addDataSlots(data);
    }

    public ReactorCore core() {
        return new ReactorCore(i -> this.slots.get(ReactorBlockEntity.CORE + i).getItem());
    }

    public int heat() {
        return this.data.get(ReactorBlockEntity.DATA_HEAT) * ReactorBlockEntity.DATA_UNIT;
    }

    /** From 0 to 1. */
    public float water() {
        return (float) this.data.get(ReactorBlockEntity.DATA_WATER) / ReactorBlockEntity.CAPACITY;
    }

    public ReactorBlockEntity.State state() {
        return ReactorBlockEntity.State.values()[this.data.get(ReactorBlockEntity.DATA_STATE)];
    }

    @Override
    public boolean stillValid(Player player) {
        return this.reactor.stillValid(player);
    }

    private static final class PartSlot extends Slot {
        private final int most;

        PartSlot(Container reactor, int slot, int x, int y, int most) {
            super(reactor, slot, x, y);
            this.most = most;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            int slot = getContainerSlot();
            return slot == ReactorBlockEntity.FRESH ? stack.getItem() instanceof FuelRodItem : slot != ReactorBlockEntity.EMPTIED && ReactorCore.fits(stack);
        }

        @Override
        public int getMaxStackSize() {
            return this.most;
        }
    }
}
