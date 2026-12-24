package io.github.nishiki001.rttc.content.mischief;

import io.github.nishiki001.rttc.ServerSettings;
import io.github.nishiki001.rttc.network.BlockNetworks;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;

/**
 * An explosion much too big for vanilla's, which does everything in one tick and drops every block. Rays go out in all directions, all of them
 * one block further a tick (or in a few ticks, where that would break too much at once), until what is in their way has used up their strength. Blocks just vanish. Then the rim gets its updates, a few
 * at a time, so that water flows in and sand falls. Nothing is loaded for it: it ends where the loaded chunks do.
 */
final class Crater {
    /** Rays along the edge of a cube around the middle: less than about a block apart at the end. */
    private static final int EDGE = 144;
    private static final int RAYS = 6 * EDGE * EDGE;
    private static final float[] WAYS = ways();
    /** What a block costs a ray is 1 + (resistance + 2) / 12: 1 for air, 1.2 for dirt, 1.7 for stone, and 101 for obsidian. */
    private static final float SOFTNESS = 12, BASE = 2;
    private static final float UNEVEN = 0.12F;
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
    private static final int RIM_PER_TICK = 4000, BREAK_PER_TICK = 8000;
    private static final int FIRE = 14; // one of so many

    private final ServerLevel level;
    private final Vec3 middle;
    private final Explosion explosion; // other mods and the force fields decide what it may break
    private final boolean allowed;
    private final float[] strength = new float[RAYS];
    private final long[] last = new long[RAYS]; // where each ray is
    private final LongOpenHashSet rim = new LongOpenHashSet();
    @Nullable
    private LongIterator updates;
    private int radius;
    /** The ray that goes on with this block of the way, and whether any before it got through. */
    private int next;
    private boolean more;
    @Nullable
    private LevelChunk chunk;

    Crater(ServerLevel level, @Nullable Entity source, Vec3 middle, float strength) {
        this.level = level;
        this.middle = middle;
        this.explosion = new Explosion(level, source, middle.x, middle.y, middle.z, strength, false, Explosion.BlockInteraction.DESTROY);
        this.allowed = !EventHooks.onExplosionStart(level, this.explosion);
        RandomSource random = level.random;
        for (int i = 0; i < RAYS; i++) {
            this.strength[i] = ServerSettings.BLASTS_BREAK_BLOCKS.get() ? strength * (1 - UNEVEN * random.nextFloat()) : 0;
            this.last[i] = BlockPos.containing(middle).asLong();
        }
    }

    /** Unit vectors through a grid on each side of a cube. */
    private static float[] ways() {
        float[] ways = new float[RAYS * 3];
        int i = 0;
        for (Direction side : Direction.values()) {
            for (int a = 0; a < EDGE; a++) {
                for (int b = 0; b < EDGE; b++) {
                    double u = (a + 0.5) / EDGE * 2 - 1, v = (b + 0.5) / EDGE * 2 - 1, w = side.getAxisDirection().getStep();
                    Vec3 way = switch (side.getAxis()) {
                        case X -> new Vec3(w, u, v);
                        case Y -> new Vec3(u, w, v);
                        case Z -> new Vec3(u, v, w);
                    };
                    way = way.normalize();
                    ways[i++] = (float) way.x;
                    ways[i++] = (float) way.y;
                    ways[i++] = (float) way.z;
                }
            }
        }
        return ways;
    }

    /** Goes on where a saved one was. */
    void load(CompoundTag tag) {
        int[] strengths = tag.getIntArray("strength");
        long[] places = tag.getLongArray("last");
        if (strengths.length != RAYS || places.length != RAYS) {
            return;
        }
        this.radius = tag.getInt("radius");
        this.next = tag.getInt("next");
        this.more = tag.getBoolean("more");
        this.rim.clear();
        for (int i = 0; i < RAYS; i++) {
            this.strength[i] = Float.intBitsToFloat(strengths[i]);
            this.last[i] = places[i];
            if (this.strength[i] <= 0) {
                this.rim.add(places[i]);
            }
        }
    }

    /** That is one and a half MB before it is packed, but only for the seconds that it takes. */
    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        int[] strengths = new int[RAYS];
        for (int i = 0; i < RAYS; i++) {
            strengths[i] = Float.floatToIntBits(this.strength[i]);
        }
        tag.putIntArray("strength", strengths);
        tag.putLongArray("last", this.last);
        tag.putInt("radius", this.radius);
        tag.putInt("next", this.next);
        tag.putBoolean("more", this.more);
        return tag;
    }

    /** Whom it may hurt, according to whoever protects them. */
    List<Entity> victims(List<Entity> near, double reach) {
        List<Entity> victims = new ArrayList<>(near);
        victims.removeIf(entity -> entity.ignoreExplosion(this.explosion));
        this.explosion.clearToBlow();
        EventHooks.onExplosionDetonate(this.level, this.explosion, victims, 2 * reach);
        return victims;
    }

    boolean isAllowed() {
        return this.allowed;
    }

    /** One tick of work. Returns whether there is more. */
    boolean step() {
        if (!this.allowed) {
            return false;
        }
        if (this.updates == null) {
            if (grow()) {
                return true;
            }
            this.updates = this.rim.iterator();
        }
        List<BlockPos> burning = new ArrayList<>();
        for (int i = 0; i < RIM_PER_TICK && this.updates.hasNext(); i++) {
            settle(BlockPos.of(this.updates.nextLong()), burning);
        }
        this.explosion.clearToBlow();
        this.explosion.getToBlow().addAll(burning);
        EventHooks.onExplosionDetonate(this.level, this.explosion, new ArrayList<>(), 0); // no fire in protected places either
        for (BlockPos pos : this.explosion.getToBlow()) {
            if (BaseFireBlock.canBePlacedAt(this.level, pos, Direction.UP)) {
                this.level.setBlockAndUpdate(pos, BaseFireBlock.getState(this.level, pos));
            }
        }
        return this.updates.hasNext();
    }

    private boolean grow() {
        LongOpenHashSet broken = new LongOpenHashSet();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (; this.next < RAYS && broken.size() < BREAK_PER_TICK; this.next++) {
            int i = this.next;
            if (this.strength[i] <= 0) {
                continue;
            }
            pos.set(this.middle.x + WAYS[3 * i] * this.radius, this.middle.y + WAYS[3 * i + 1] * this.radius, this.middle.z + WAYS[3 * i + 2] * this.radius);
            BlockState state = stateAt(pos);
            float cost = state == null ? Float.MAX_VALUE : state.isAir() || state.getBlock() instanceof LiquidBlock ? 1 : 1 + (state.getBlock().getExplosionResistance() + BASE) / SOFTNESS;
            this.strength[i] -= cost;
            if (this.strength[i] <= 0) {
                this.rim.add(this.last[i]);
                continue;
            }
            this.more = true;
            this.last[i] = pos.asLong();
            if (!state.isAir()) {
                broken.add(this.last[i]);
            }
        }
        clear(broken);
        this.chunk = null;
        if (this.next < RAYS) {
            return true;
        }
        boolean goesOn = this.more;
        this.radius++;
        this.next = 0;
        this.more = false;
        return goesOn;
    }

    /** Null where nothing is loaded. Air outside of the world. */
    @Nullable
    private BlockState stateAt(BlockPos pos) {
        int x = SectionPos.blockToSectionCoord(pos.getX()), z = SectionPos.blockToSectionCoord(pos.getZ());
        if (this.chunk == null || this.chunk.getPos().x != x || this.chunk.getPos().z != z) {
            this.chunk = BlockNetworks.loadedChunk(this.level, pos);
        }
        return this.chunk == null ? null : this.chunk.getBlockState(pos);
    }

    private void clear(LongOpenHashSet broken) {
        this.explosion.clearToBlow();
        broken.forEach(pos -> this.explosion.getToBlow().add(BlockPos.of(pos)));
        EventHooks.onExplosionDetonate(this.level, this.explosion, new ArrayList<>(), 0);
        for (BlockPos pos : this.explosion.getToBlow()) {
            this.level.removeBlockEntity(pos); // first, or chests would spill all they hold
            this.level.setBlock(pos, Blocks.AIR.defaultBlockState(), FLAGS);
        }
    }

    /** What stands next to the hole notices it, and here and there it burns. */
    private void settle(BlockPos pos, List<BlockPos> burning) {
        if (BlockNetworks.loadedChunk(this.level, pos) == null) {
            return;
        }
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (BlockNetworks.loadedChunk(this.level, pos.relative(side)) == null) {
                return;
            }
        }
        BlockState state = this.level.getBlockState(pos);
        this.level.updateNeighborsAt(pos, state.getBlock());
        state.updateNeighbourShapes(this.level, pos, Block.UPDATE_ALL);
        if (state.isAir() && this.level.random.nextInt(FIRE) == 0) {
            burning.add(pos);
        }
    }
}
