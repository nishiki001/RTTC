package io.github.nishiki001.rttc.kinetic;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

/** What a machine has dug and not got rid of yet. While there is something in it, it should wait. */
public final class Output {
    private final BlockEntity machine;
    private final Ejector ejector;
    private final List<ItemStack> stacks = new ArrayList<>();
    private int ejectIn;

    public Output(BlockEntity machine) {
        this.machine = machine;
        this.ejector = new Ejector(machine);
    }

    public boolean isEmpty() {
        return this.stacks.isEmpty();
    }

    /** Out at this side; it keeps what has no room there. */
    public void put(ServerLevel level, Direction side, List<ItemStack> dug) {
        dug.stream().filter(s -> !s.isEmpty()).forEach(this.stacks::add);
        eject(level, side);
    }

    /** Every tick while it isn't empty. */
    public void tick(ServerLevel level, Direction side) {
        if (--this.ejectIn <= 0) {
            eject(level, side);
        }
    }

    private void eject(ServerLevel level, Direction side) {
        this.ejectIn = Ejector.INTERVAL;
        boolean changed = false;
        for (int i = this.stacks.size() - 1; i >= 0; i--) {
            ItemStack stack = this.stacks.get(i), rest = this.ejector.eject(level, side, stack);
            changed |= rest.getCount() != stack.getCount();
            if (rest.isEmpty()) {
                this.stacks.remove(i);
            } else {
                this.stacks.set(i, rest);
            }
        }
        if (changed) {
            this.machine.setChanged();
        }
    }

    /** When the machine is broken. */
    public void drop() {
        this.stacks.forEach(s -> Block.popResource(this.machine.getLevel(), this.machine.getBlockPos(), s));
    }

    public void save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag items = new ListTag();
        this.stacks.forEach(s -> items.add(s.save(registries)));
        tag.put("dug", items);
    }

    public void load(CompoundTag tag, HolderLookup.Provider registries) {
        this.stacks.clear();
        tag.getList("dug", Tag.TAG_COMPOUND).forEach(t -> ItemStack.parse(registries, t).ifPresent(this.stacks::add));
    }
}
