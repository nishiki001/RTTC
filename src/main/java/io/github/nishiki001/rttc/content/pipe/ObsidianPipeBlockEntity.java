package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.content.gear.MagnetItem;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Only takes what can go on from here, so nothing piles up in it. */
public class ObsidianPipeBlockEntity extends ItemPipeBlockEntity implements Extractor {
    /** Blocks around it, by itself and with an actuator at its lowest force. Each step of force adds one. */
    static final int NEAR = 1, DRIVEN = 3;
    /** Up and down. */
    private static final int HEIGHT = 3;
    private static final int INTERVAL = 10;

    public ObsidianPipeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.OBSIDIAN_PIPE.get(), pos, state);
    }

    @Override
    void serverTick() {
        super.serverTick();
        ServerLevel level = (ServerLevel) this.level;
        if (!isRemoved() && Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            pickUp(level, NEAR, Integer.MAX_VALUE, false);
        }
    }

    @Override
    public boolean extract(ServerLevel level, int force, boolean simulate) {
        return pickUp(level, DRIVEN + force, ActuatorBlockEntity.ITEMS << force, simulate);
    }

    /** Up to that many items. Returns whether there were any, or simulated whether there are. */
    private boolean pickUp(ServerLevel level, int range, int most, boolean simulate) {
        int left = most;
        if (!hasRoom() || !leadsOn(level)) {
            return false;
        }
        for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(this.worldPosition).inflate(range, Math.min(range, HEIGHT), range),
                item -> item.isAlive() && !item.hasPickUpDelay() && MagnetItem.mayMove(item))) {
            ItemStack stack = item.getItem();
            Direction from = side(level, stack);
            if (from == null) {
                continue;
            }
            if (simulate) {
                return true;
            }
            int count = Math.min(Math.min(stack.getCount(), stack.getMaxStackSize()), left);
            if (!accept(level, stack.copyWithCount(count), from, 0, null)) {
                break;
            }
            level.sendParticles(ParticleTypes.POOF, item.getX(), item.getY() + 0.2, item.getZ(), 2, 0.1, 0.1, 0.1, 0);
            if (count == stack.getCount()) {
                item.discard();
            } else {
                item.setItem(stack.copyWithCount(stack.getCount() - count));
            }
            left -= count;
            if (left <= 0) {
                break;
            }
        }
        return left < most;
    }

    /** As if it came in there: a side that it can't leave at. Null if it can't leave at all. */
    @Nullable
    private Direction side(ServerLevel level, ItemStack stack) {
        Direction from = null;
        boolean way = false;
        for (Direction side : Direction.values()) {
            if (takes(level, side, stack)) {
                way = true;
            } else {
                from = side;
            }
        }
        return !way ? null : from == null ? Direction.UP : from;
    }

    private boolean leadsOn(ServerLevel level) {
        for (Direction side : Direction.values()) {
            if (ItemPipeBlock.isConnected(getBlockState(), side) && (pipe(level, side) != null || this.inventories.at(level, side) != null)) {
                return true;
            }
        }
        return false;
    }

    @Nullable
    @Override
    public Component problem(ServerLevel level) {
        return leadsOn(level) ? null : Extractor.noGoal();
    }
}
