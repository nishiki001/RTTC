package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** What is in the row of a side goes there and nowhere else. Everything else goes to the sides whose row is empty. */
public class SortingPipeBlockEntity extends ItemPipeBlockEntity implements MenuProvider {
    public static final int PER_SIDE = 9;

    /** A row for each side, in the order of {@link Direction}. Only pictures: no items are kept there. */
    final SimpleContainer wanted = new SimpleContainer(Direction.values().length * PER_SIDE) {
        @Override
        public void setChanged() {
            super.setChanged();
            sort();
            SortingPipeBlockEntity.this.setChanged();
        }

        @Override
        public boolean stillValid(Player player) {
            return Container.stillValidBlockEntity(SortingPipeBlockEntity.this, player);
        }
    };
    /** The sides for each item, a bit each. */
    private final Reference2IntMap<Item> sides = new Reference2IntOpenHashMap<>();

    public SortingPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SORTING_PIPE.get(), pos, state);
        sort();
    }

    private void sort() {
        this.sides.clear();
        int free = 0b111111;
        for (int i = 0; i < this.wanted.getContainerSize(); i++) {
            ItemStack stack = this.wanted.getItem(i);
            if (!stack.isEmpty()) {
                int side = 1 << i / PER_SIDE;
                this.sides.mergeInt(stack.getItem(), side, (a, b) -> a | b);
                free &= ~side;
            }
        }
        this.sides.defaultReturnValue(free);
    }

    @Override
    protected boolean lets(Direction side, ItemStack stack) {
        return (this.sides.getInt(stack.getItem()) >> side.ordinal() & 1) != 0;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new SortingPipeMenu(id, inventory, this.wanted);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("wanted", ContainerHelper.saveAllItems(new CompoundTag(), this.wanted.getItems(), registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("wanted")) { // not in what clients are sent
            this.wanted.getItems().clear();
            ContainerHelper.loadAllItems(tag.getCompound("wanted"), this.wanted.getItems(), registries);
            sort();
        }
    }
}
