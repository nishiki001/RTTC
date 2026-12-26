package io.github.nishiki001.rttc.content.pipe;

import java.util.function.Predicate;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** A row for each side of a sorting pipe, in the order of {@link Direction}. Only pictures: no items are kept there. */
final class SidePictures extends SimpleContainer {
    static final int PER_SIDE = 9;
    private final BlockEntity pipe;
    private final Predicate<ItemStack> allowed;
    private final Runnable changed;

    /** changed runs after every change, and after loading. */
    SidePictures(BlockEntity pipe, Predicate<ItemStack> allowed, Runnable changed) {
        super(Direction.values().length * PER_SIDE);
        this.pipe = pipe;
        this.allowed = allowed;
        this.changed = changed;
    }

    static int side(int slot) {
        return 1 << slot / PER_SIDE;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return stack.isEmpty() || this.allowed.test(stack);
    }

    @Override
    public void setChanged() {
        super.setChanged();
        this.changed.run();
        this.pipe.setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this.pipe, player);
    }

    void save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.put("wanted", ContainerHelper.saveAllItems(new CompoundTag(), getItems(), registries));
    }

    void load(CompoundTag tag, HolderLookup.Provider registries) {
        if (tag.contains("wanted")) { // not in what clients are sent
            getItems().clear();
            ContainerHelper.loadAllItems(tag.getCompound("wanted"), getItems(), registries);
            this.changed.run();
        }
    }
}
