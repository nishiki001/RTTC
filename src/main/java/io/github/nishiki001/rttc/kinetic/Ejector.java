package io.github.nishiki001.rttc.kinetic;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Puts what a machine made into the inventory in front of it, or out into the open. Each machine keeps one. */
public final class Ejector {
    public static final int INTERVAL = 8; // like a hopper

    private final BlockEntity machine;
    private final Neighbours<IItemHandler> inventories;

    public Ejector(BlockEntity machine) {
        this.machine = machine;
        this.inventories = new Neighbours<>(machine, Capabilities.ItemHandler.BLOCK);
    }

    /** Returns what is left; the given stack stays as it is. */
    public ItemStack eject(ServerLevel level, Direction facing, ItemStack stack) {
        BlockPos pos = this.machine.getBlockPos(), target = pos.relative(facing);
        if (KineticNetworks.loadedChunk(level, target) == null) {
            return stack;
        }
        IItemHandler inventory = this.inventories.at(level, facing);
        if (inventory != null) {
            return ItemHandlerHelper.insertItemStacked(inventory, stack.copy(), false);
        }
        BlockState front = level.getBlockState(target);
        if (front.isFaceSturdy(level, target, facing.getOpposite())) {
            return stack;
        }
        VoxelShape floor = front.getCollisionShape(level, target);
        if (!floor.isEmpty() && floor.max(Direction.Axis.Y) < 1) { // laid onto a slab or belt: thrown, it would fly over it
            Vec3 middle = Vec3.atBottomCenterOf(target);
            level.addFreshEntity(new ItemEntity(level, middle.x, middle.y + floor.max(Direction.Axis.Y), middle.z, stack.copy(), 0, 0, 0));
        } else {
            DefaultDispenseItemBehavior.spawnItem(level, stack.copy(), 2, facing, Vec3.atCenterOf(pos).relative(facing, 0.7));
        }
        return ItemStack.EMPTY;
    }
}
