package io.github.nishiki001.rttc.kinetic;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import org.jetbrains.annotations.Nullable;

/** The inventories or tanks around a block entity, through NeoForge's caches. Each block entity keeps its own. Never loads anything. */
public final class Neighbours<T> {
    private final BlockEntity owner;
    private final BlockCapability<T, Direction> capability;
    private final Map<Direction, BlockCapabilityCache<T, Direction>> caches = new EnumMap<>(Direction.class);

    public Neighbours(BlockEntity owner, BlockCapability<T, Direction> capability) {
        this.owner = owner;
        this.capability = capability;
    }

    /** What is at that side, or null if there is nothing or it isn't loaded. */
    @Nullable
    public T at(ServerLevel level, Direction side) {
        BlockPos pos = this.owner.getBlockPos().relative(side);
        if (KineticNetworks.loadedChunk(level, pos) == null) {
            return null;
        }
        BlockCapabilityCache<T, Direction> cache = this.caches.get(side);
        if (cache == null) {
            cache = BlockCapabilityCache.create(this.capability, level, pos, side.getOpposite(), () -> !this.owner.isRemoved(), () -> {});
            this.caches.put(side, cache);
        }
        return cache.getCapability();
    }
}
