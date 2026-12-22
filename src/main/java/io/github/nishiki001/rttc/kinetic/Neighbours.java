package io.github.nishiki001.rttc.kinetic;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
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
        LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
        if (chunk == null) {
            return null;
        }
        BlockState state = chunk.getBlockState(pos);
        if (state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            // the cache would keep the other half after its chunk was loaded again: NeoForge only clears it for the chunk of this half
            return KineticNetworks.loadedChunk(level, pos.relative(ChestBlock.getConnectedDirection(state))) == null ? null
                    : level.getCapability(this.capability, pos, state, null, side.getOpposite());
        }
        BlockCapabilityCache<T, Direction> cache = this.caches.get(side);
        if (cache == null) {
            cache = BlockCapabilityCache.create(this.capability, level, pos, side.getOpposite(), () -> !this.owner.isRemoved(), () -> {});
            this.caches.put(side, cache);
        }
        return cache.getCapability();
    }
}
