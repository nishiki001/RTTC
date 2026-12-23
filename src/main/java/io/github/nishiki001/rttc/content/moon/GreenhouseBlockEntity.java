package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModTags;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.longs.LongSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Looks after everything that grows in a closed room with a roof of glass, in whatever shape somebody builds it. Plants grow faster by getting more random
 * ticks, as many as they would get anyway times {@link #FASTER} - 1. On a planet without air it makes air instead, and they grow as at home.
 */
public class GreenhouseBlockEntity extends OxygenVentBlockEntity {
    public static final int WATTS = 500;
    public static final int MAX_BLOCKS = 8192;
    /** Of the roof that must be glass, in percent. */
    public static final int GLASS = 75;
    public static final int FASTER = 3;
    /** Seconds between two random ticks of a block in vanilla. */
    private static final float VANILLA = 4096 / 3F / 20;
    /** On Earth nobody suffocates when a wall breaks. */
    private static final int SCAN = 10;

    private LongList plants = new LongArrayList();

    public GreenhouseBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GREENHOUSE.get(), WATTS, pos, state);
    }

    @Override
    protected int most() {
        return MAX_BLOCKS;
    }

    @Override
    protected boolean needsOxygen() {
        return this.level instanceof ServerLevel server && Planet.of(server) != null;
    }

    @Override
    protected int scanEvery() {
        return needsOxygen() ? super.scanEvery() : SCAN;
    }

    /** Also counts the plants, as it goes through the whole room anyway. */
    @Nullable
    @Override
    protected Component inspect(ServerLevel level, LongSet room) {
        Long2IntMap tops = new Long2IntOpenHashMap();
        tops.defaultReturnValue(Integer.MIN_VALUE);
        LongList plants = new LongArrayList();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        room.forEach(at -> {
            pos.set(at);
            long column = BlockPos.asLong(pos.getX(), 0, pos.getZ());
            tops.put(column, Math.max(tops.get(column), pos.getY()));
            LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
            if (chunk != null && isPlant(chunk.getBlockState(pos))) {
                plants.add(at);
            }
        });
        int glass = 0;
        for (Long2IntMap.Entry top : tops.long2IntEntrySet()) {
            pos.set(BlockPos.getX(top.getLongKey()), top.getIntValue(), BlockPos.getZ(top.getLongKey()));
            LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
            // what is in the wall itself, such as a pipe, belongs to the room
            glass += chunk == null || chunk.getBlockState(pos).is(ModTags.GREENHOUSE_GLASS) || chunk.getBlockState(pos.move(0, 1, 0)).is(ModTags.GREENHOUSE_GLASS) ? 1 : 0;
        }
        this.plants = plants;
        int percent = 100 * glass / tops.size();
        return percent >= GLASS ? null : Component.translatable("message.rttc.greenhouse.roof", percent, GLASS);
    }

    private static boolean isPlant(BlockState state) {
        return state.isRandomlyTicking() && state.is(ModTags.GREENHOUSE_PLANTS);
    }

    @Override
    protected void work(ServerLevel level, LongSet room) {
        if (needsOxygen() || this.plants.isEmpty()) {
            return;
        }
        float ticks = this.plants.size() * (FASTER - 1) / VANILLA;
        for (int left = (int) ticks + (level.random.nextFloat() < ticks % 1 ? 1 : 0); left > 0; left--) {
            BlockPos pos = BlockPos.of(this.plants.getLong(level.random.nextInt(this.plants.size())));
            LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
            BlockState state = chunk == null ? null : chunk.getBlockState(pos);
            if (state != null && isPlant(state)) {
                state.randomTick(level, pos, level.random);
            }
        }
    }

    @Override
    protected Component running(int blocks) {
        return Component.translatable("message.rttc.greenhouse." + (needsOxygen() ? "air" : "faster"), this.plants.size(), FASTER);
    }
}
