package io.github.nishiki001.rttc.content.belt;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/** Where hoppers, pipes and machines lay things onto a belt: in the middle of it, one stack at a time, once the last one has moved on. */
record BeltInlet(ServerLevel level, Vec3 middle) implements IItemHandler {
    /** To all sides of the middle. */
    private static final double ROOM = 0.2;

    /** height is that of the belt in its middle. Nothing gets in from below, or a hopper there would ask here instead of taking what lies on the belt. */
    @Nullable
    static IItemHandler of(Level level, BlockPos pos, double height, @Nullable Direction side) {
        return side != Direction.DOWN && level instanceof ServerLevel server ? new BeltInlet(server, Vec3.upFromBottomCenterOf(pos, height)) : null;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        List<ItemEntity> there = this.level.getEntities(EntityType.ITEM, AABB.ofSize(this.middle, 2 * ROOM, 2 * ROOM, 2 * ROOM), ItemEntity::isAlive);
        if (stack.isEmpty() || !there.isEmpty()) {
            return stack;
        }
        int most = Math.min(stack.getCount(), stack.getMaxStackSize());
        if (!simulate) {
            this.level.addFreshEntity(new ItemEntity(this.level, this.middle.x, this.middle.y, this.middle.z, stack.copyWithCount(most), 0, 0, 0));
        }
        return stack.copyWithCount(stack.getCount() - most);
    }

    @Override
    public int getSlots() {
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.EMPTY;
    }

    @Override
    public int getSlotLimit(int slot) {
        return Item.ABSOLUTE_MAX_STACK_SIZE;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return true;
    }
}
