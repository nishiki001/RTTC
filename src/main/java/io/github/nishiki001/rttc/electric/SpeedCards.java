package io.github.nishiki001.rttc.electric;

import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Three slots of an electric machine that make it faster: twice, three times and four times as fast, but each card doubles the power that it takes. Pipes don't see them. */
public final class SpeedCards extends ItemStackHandler {
    /** A block entity with such slots. {@link ElectricBlock} drops what is in them. */
    public interface Holder {
        SpeedCards cards();
    }

    public static final int SLOTS = 3;
    private static final String TAG = "cards";

    private final BlockEntity machine;
    private final EnergyStore store;
    private final double capacity;
    private int count;

    /** store is that of the machine, as large as it is without cards. */
    public SpeedCards(BlockEntity machine, EnergyStore store) {
        super(SLOTS);
        this.machine = machine;
        this.store = store;
        this.capacity = store.capacity();
    }

    /** How many times as fast. */
    public int speed() {
        return 1 + this.count;
    }

    /** How many times as much power. */
    public int power() {
        return 1 << this.count;
    }

    /** How many times as much energy for the same work. */
    public double cost() {
        return (double) power() / speed();
    }

    /** Takes as much as the machine uses now. */
    public StorePort port(Voltage voltage) {
        return new StorePort(this.machine, ElectricPort.Role.MACHINE, voltage, this.store, true) {
            @Override
            protected double rate() {
                return super.rate() * power();
            }
        };
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return stack.is(ModItems.SPEED_CARD);
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    protected void onContentsChanged(int slot) {
        onLoad();
        this.machine.setChanged();
    }

    @Override
    protected void onLoad() {
        this.count = (int) this.stacks.stream().filter(stack -> !stack.isEmpty()).count();
        this.store.resize(this.capacity * power());
    }

    void drop() {
        this.stacks.forEach(card -> Containers.dropItemStack(this.machine.getLevel(), this.machine.getBlockPos().getX(), this.machine.getBlockPos().getY(), this.machine.getBlockPos().getZ(), card));
    }

    public void save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put(TAG, serializeNBT(registries));
    }

    /** With the energy, which had no room before the cards were there. */
    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        deserializeNBT(registries, tag.getCompound(TAG));
        this.store.load(tag);
    }
}
