package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.content.storage.CrateBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/** Offers what is in the inventories next to it. The one for storage also takes in whatever has no address. */
public class StorePipeBlockEntity extends StationPipeBlockEntity {
    public StorePipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STORE_PIPE.get(), pos, state);
    }

    /** Whether things may come here. */
    boolean isOpen() {
        return ((ItemPipeBlock) getBlockState().getBlock()).material == PipeMaterial.STORAGE;
    }

    @Override
    void offer(ServerLevel level, Object2IntMap<ItemStack> to, Set<BlockPos> places) {
        for (Direction side : Direction.values()) {
            IItemHandler inventory = inventory(level, side);
            if (inventory == null || !places.add(place(side))) {
                continue;
            }
            if (level.getBlockEntity(this.worldPosition.relative(side)) instanceof CrateBlockEntity crate) { // its one slot shows no more than a stack
                ItemCounts.add(to, crate.content().kind(), crate.content().count());
                continue;
            }
            for (int slot = 0; slot < inventory.getSlots(); slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (!stack.isEmpty() && !inventory.extractItem(slot, 1, true).isEmpty()) {
                    ItemCounts.add(to, stack, stack.getCount());
                }
            }
        }
    }

    @Override
    ItemStack take(ServerLevel level, ItemStack kind, int most, Set<BlockPos> not) {
        int taken = 0;
        for (Direction side : Direction.values()) {
            IItemHandler inventory = taken < most ? inventory(level, side) : null;
            if (inventory == null || not.contains(place(side))) {
                continue;
            }
            for (int slot = 0; slot < inventory.getSlots() && taken < most; slot++) {
                if (ItemStack.isSameItemSameComponents(inventory.getStackInSlot(slot), kind)) {
                    taken += inventory.extractItem(slot, most - taken, false).getCount();
                }
            }
        }
        return taken == 0 ? ItemStack.EMPTY : kind.copyWithCount(taken);
    }

    boolean holds(ServerLevel level, ItemStack kind) {
        for (Direction side : Direction.values()) {
            IItemHandler inventory = inventory(level, side);
            for (int slot = 0; inventory != null && slot < inventory.getSlots(); slot++) {
                if (ItemStack.isSameItem(inventory.getStackInSlot(slot), kind)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** What has no room any more looks for another store. */
    @Override
    protected void arrive(ServerLevel level, PipeItem item) {
        item.stack = insert(level, item.stack, false);
        item.goal = null;
    }

    @Override
    public Component describe() {
        if (!(this.level instanceof ServerLevel server) || !hasInventory(server)) {
            return text("no_chest");
        }
        Object2IntMap<ItemStack> all = ItemCounts.create();
        offer(server, all, new HashSet<>());
        return text(isOpen() ? "stores" : "offers", ItemCounts.total(all), all.size());
    }
}
