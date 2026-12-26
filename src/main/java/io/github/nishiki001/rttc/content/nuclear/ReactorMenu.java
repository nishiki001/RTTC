package io.github.nishiki001.rttc.content.nuclear;

import io.github.nishiki001.rttc.machine.MachineMenu;
import io.github.nishiki001.rttc.registry.ModMenus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;

/** Shift-clicking only fills the slot for fresh rods: where a part belongs in the core is up to the player. */
public class ReactorMenu extends MachineMenu {
    /** Of the places in the core on the screen; all other places on it depend on how wide the core is. */
    public static final int CORE_Y = 17;
    /** For the steam gauge at the right. */
    private static final int STEAM_WIDTH = 16;
    public final int width, coreX, slotsX, imageWidth, imageHeight;
    private final Container reactor;
    private final ContainerData data;

    public ReactorMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buffer) {
        this(containerId, inventory, new SimpleContainer(ReactorBlockEntity.SLOTS), new SimpleContainerData(ReactorBlockEntity.DATA_SIZE), buffer.readByte());
    }

    ReactorMenu(int containerId, Inventory inventory, Container reactor, ContainerData data, int width) {
        super(ModMenus.REACTOR.get(), containerId);
        this.reactor = reactor;
        this.data = data;
        this.width = width;
        this.imageWidth = Math.max(176, 18 * width + 86) + STEAM_WIDTH;
        this.imageHeight = 18 * width + 122;
        this.coreX = (this.imageWidth - STEAM_WIDTH - 20 - 18 * width) / 2;
        this.slotsX = this.imageWidth - STEAM_WIDTH - 46;
        int middle = CORE_Y + 9 * width - 9, apart = Math.min(27, 9 * width - 9);
        addSlot(new LimitedSlot(reactor, ReactorBlockEntity.FRESH, this.slotsX, middle - apart, 64, s -> s.getItem() instanceof FuelRodItem));
        addSlot(new LimitedSlot(reactor, ReactorBlockEntity.EMPTIED, this.slotsX, middle + apart, 64, s -> false));
        for (int row = 0; row < width; row++) {
            for (int column = 0; column < width; column++) {
                addSlot(new LimitedSlot(reactor, ReactorBlockEntity.CORE + ReactorCore.place(width, row, column), this.coreX + column * 18, CORE_Y + row * 18, 1, ReactorCore::fits));
            }
        }
        addPlayerSlots(inventory, 1, 8 + (this.imageWidth - 176) / 2, this.imageHeight - 82);
        addDataSlots(data);
    }

    public ReactorCore core() {
        return new ReactorCore(i -> this.reactor.getItem(ReactorBlockEntity.CORE + i));
    }

    public int heat() {
        return this.data.get(ReactorBlockEntity.DATA_HEAT) * ReactorBlockEntity.DATA_UNIT;
    }

    /** In mB. */
    public int water() {
        return this.data.get(ReactorBlockEntity.DATA_WATER);
    }

    /** In mB. */
    public int steam() {
        return this.data.get(ReactorBlockEntity.DATA_STEAM);
    }

    public ReactorBlockEntity.State state() {
        return ReactorBlockEntity.State.values()[this.data.get(ReactorBlockEntity.DATA_STATE)];
    }

    @Override
    public boolean stillValid(Player player) {
        return this.reactor.stillValid(player) && !(this.reactor instanceof ReactorBlockEntity entity && entity.width() != this.width); // it was rebuilt
    }
}
