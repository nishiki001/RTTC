package io.github.nishiki001.rttc.content.carrier;

import io.github.nishiki001.rttc.content.cover.PipeCovers;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.multiblock.MultiblockController;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlocks;
import io.github.nishiki001.rttc.registry.ModTags;
import io.github.nishiki001.rttc.rope.RopeEnd;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.ticks.LevelChunkTicks;
import net.minecraft.world.ticks.ScheduledTick;
import net.neoforged.neoforge.common.Tags;

/**
 * All blocks that a {@link CarrierMotorBlock} moves at once: its frames, and what touches one of them. The server puts them at their new places in one
 * go, with what is in them, so there is nothing half done that could get lost. Only the players' screens take their time.
 */
final class Carried {
    static final int MOST = 512;
    /** The players see it slide first, see {@link #show}. */
    private static final int QUIET = Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_MOVE_BY_PISTON;

    enum Problem { NO_RAIL, END_OF_RAIL, TOO_MANY, STUCK, IN_THE_WAY, NOT_LOADED, AGAINST }

    /** Why it can't move, and because of which block. */
    record Obstacle(Problem problem, @Nullable BlockPos at) {
        Component text(ServerLevel level) {
            String key = "message.rttc.carrier_motor." + this.problem.name().toLowerCase(Locale.ROOT);
            return this.at == null ? Component.translatable(key, MOST) : Component.translatable(key, level.getBlockState(this.at).getBlock().getName(), this.at.getX(), this.at.getY(), this.at.getZ());
        }
    }

    private final Direction way;
    private final Set<BlockPos> blocks = new LinkedHashSet<>();
    @Nullable
    private Obstacle obstacle;

    private Carried(Direction way) {
        this.way = way;
    }

    static Carried find(ServerLevel level, BlockPos motor, Direction way) {
        Carried carried = new Carried(way);
        carried.obstacle = lookForRail(level, motor, way); // first: it is quick, and a motor may stand at the end of its rail for days
        if (carried.obstacle == null) {
            carried.obstacle = carried.gather(level, motor);
        }
        if (carried.obstacle == null) {
            carried.obstacle = carried.lookAhead(level);
        }
        return carried;
    }

    Set<BlockPos> blocks() {
        return this.blocks;
    }

    @Nullable
    Obstacle obstacle() {
        return this.obstacle;
    }

    private static boolean isFrame(BlockState state) {
        return state.is(ModBlocks.CARRIER_FRAME) || state.is(ModBlocks.CARRIER_MOTOR);
    }

    /** From frame to frame. Everything else comes along, but holds nothing itself. */
    @Nullable
    private Obstacle gather(ServerLevel level, BlockPos motor) {
        Deque<BlockPos> frames = new ArrayDeque<>(List.of(motor));
        this.blocks.add(motor);
        while (!frames.isEmpty()) {
            BlockPos frame = frames.remove();
            for (Direction side : Direction.values()) {
                BlockPos pos = frame.relative(side);
                if (this.blocks.contains(pos)) {
                    continue;
                }
                LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
                if (chunk == null) {
                    return new Obstacle(Problem.NOT_LOADED, null);
                }
                BlockState state = chunk.getBlockState(pos);
                if (givesWay(state) && !state.hasBlockEntity() && state.canBeReplaced() || state.is(ModTags.CARRIERS_LET_GO)) {
                    continue;
                }
                if (!canMove(level, pos, state)) {
                    return new Obstacle(Problem.STUCK, pos);
                }
                if (level.getBlockEntity(pos) instanceof CarrierMotorBlockEntity other && other.heading() == this.way.getOpposite()) {
                    return new Obstacle(Problem.AGAINST, pos);
                }
                this.blocks.add(pos);
                if (isFrame(state)) {
                    frames.add(pos);
                }
                BlockPos other = otherHalf(pos, state);
                if (other != null && BlockNetworks.loadedChunk(level, other) == null) {
                    return new Obstacle(Problem.NOT_LOADED, null);
                }
                if (other != null && level.getBlockState(other).is(state.getBlock())) {
                    this.blocks.add(other);
                }
                if (this.blocks.size() > MOST) {
                    return new Obstacle(Problem.TOO_MANY, null);
                }
            }
        }
        return null;
    }

    /** Large machines, ropes and all that is linked to a place would be broken afterwards. */
    private static boolean canMove(ServerLevel level, BlockPos pos, BlockState state) {
        return state.getDestroySpeed(level, pos) >= 0 && !state.is(Tags.Blocks.RELOCATION_NOT_SUPPORTED) && !state.is(Blocks.PISTON_HEAD) && !state.is(Blocks.MOVING_PISTON)
                && !(state.getBlock() instanceof PistonBaseBlock && state.getValue(PistonBaseBlock.EXTENDED)) && !(state.getBlock() instanceof MultiblockController)
                && !(level.getBlockEntity(pos) instanceof RopeEnd);
    }

    @Nullable
    private static BlockPos otherHalf(BlockPos pos, BlockState state) {
        if (state.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF)) {
            return state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos.above();
        }
        if (state.getBlock() instanceof BedBlock) {
            return pos.relative(BedBlock.getConnectedDirection(state));
        }
        return state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE ? pos.relative(ChestBlock.getConnectedDirection(state)) : null;
    }

    private static boolean givesWay(BlockState state) {
        return state.isAir() || !state.hasBlockEntity() && (state.canBeReplaced() || state.getPistonPushReaction() == PushReaction.DESTROY);
    }

    /** The motor holds on to a rail beside it that goes its way, and needs a piece more of the same rail for a step. */
    @Nullable
    private static Obstacle lookForRail(ServerLevel level, BlockPos motor, Direction way) {
        boolean here = false;
        for (Direction side : Direction.values()) {
            BlockPos rail = motor.relative(side);
            if (side.getAxis() == way.getAxis() || !CarrierRailBlock.isAlong(level.getBlockState(rail), way)) {
                continue;
            }
            here = true;
            if (level.isLoaded(rail.relative(way)) && CarrierRailBlock.isAlong(level.getBlockState(rail.relative(way)), way)) {
                return null;
            }
        }
        return new Obstacle(here ? Problem.END_OF_RAIL : Problem.NO_RAIL, null);
    }

    @Nullable
    private Obstacle lookAhead(ServerLevel level) {
        for (BlockPos pos : this.blocks) {
            BlockPos to = pos.relative(this.way);
            if (this.blocks.contains(to)) {
                continue;
            }
            if (!level.shouldTickBlocksAt(to)) {
                return new Obstacle(Problem.NOT_LOADED, null);
            }
            if (level.isOutsideBuildHeight(to) || !level.getWorldBorder().isWithinBounds(to) || !givesWay(level.getBlockState(to))) {
                return new Obstacle(Problem.IN_THE_WAY, to);
            }
        }
        return null;
    }

    /** Whether nobody has protected the places where it goes. */
    boolean isAllowed(ServerLevel level) {
        for (BlockPos pos : this.blocks) {
            BlockPos to = pos.relative(this.way);
            if (!this.blocks.contains(to) && !Digging.isAllowed(level, to, level.getBlockState(to))) {
                return false;
            }
        }
        return true;
    }

    /** Only when there is no obstacle. */
    void move(ServerLevel level) {
        List<Entity> riders = riders(level);
        Map<BlockPos, BlockState> states = new LinkedHashMap<>();
        Map<BlockPos, CompoundTag> contents = new HashMap<>();
        for (BlockPos pos : this.blocks) {
            BlockPos to = pos.relative(this.way);
            states.put(to, level.getBlockState(pos));
            BlockEntity inside = level.getBlockEntity(pos);
            if (inside != null) {
                contents.put(to, inside.saveWithoutMetadata(level.registryAccess()));
            }
        }
        Map<BlockPos, Map<Direction, Block>> covers = new HashMap<>();
        this.blocks.forEach(pos -> covers.put(pos.relative(this.way), PipeCovers.take(level, pos)));
        List<ScheduledTick<Block>> ticks = takeTicks(level);
        for (BlockPos to : states.keySet()) {
            if (!this.blocks.contains(to) && !level.getBlockState(to).isAir()) {
                level.destroyBlock(to, true); // a plant
            }
        }
        this.blocks.forEach(level::removeBlockEntity); // first, or they would drop what they have
        List<BlockPos> order = new ArrayList<>(this.blocks); // dust before the block that it lies on
        order.sort(Comparator.comparing(pos -> level.getBlockState(pos).isCollisionShapeFullBlock(level, pos)));
        order.forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), QUIET));
        covers.values().removeIf(Map::isEmpty);
        covers.forEach((to, there) -> PipeCovers.put(level, to, there));
        place(level, states);
        contents.forEach((to, tag) -> {
            BlockEntity inside = level.getBlockEntity(to);
            if (inside != null) {
                inside.loadWithComponents(tag, level.registryAccess());
                inside.setChanged();
            }
        });
        ticks.forEach(tick -> level.getBlockTicks().schedule(new ScheduledTick<>(tick.type(), tick.pos().relative(this.way), tick.triggerTick(), tick.priority(), tick.subTickOrder())));
        states.forEach((to, state) -> {
            level.markAndNotifyBlock(to, level.getChunkAt(to), Blocks.AIR.defaultBlockState(), state, QUIET, Block.UPDATE_LIMIT);
            if (level.getBlockState(to) == state) {
                state.onPlace(level, to, Blocks.AIR.defaultBlockState(), true);
            }
        });
        SlidePayload.send(level, this.blocks.iterator().next(), this.way, this.blocks);
        tellNeighbours(level, states);
        riders.forEach(this::carry);
    }

    /** A block may tell its neighbours that it is there, and dust without its frame would fall off. So none of them speaks here, before all are placed and have their contents. */
    private static void place(ServerLevel level, Map<BlockPos, BlockState> states) {
        boolean before = level.captureBlockSnapshots;
        level.captureBlockSnapshots = true;
        int captured = level.capturedBlockSnapshots.size();
        try {
            states.forEach((to, state) -> level.setBlock(to, state, QUIET));
        } finally {
            level.captureBlockSnapshots = before;
            level.capturedBlockSnapshots.subList(captured, level.capturedBlockSnapshots.size()).clear();
        }
    }

    /** Sends the real blocks to everybody, when they have arrived on the screens. */
    void show(ServerLevel level) {
        for (BlockPos pos : this.blocks) {
            level.getChunkSource().blockChanged(pos);
            level.getChunkSource().blockChanged(pos.relative(this.way));
        }
    }

    /** What the blocks have planned, like a button that is going to jump out. */
    private List<ScheduledTick<Block>> takeTicks(ServerLevel level) {
        Set<LevelChunk> chunks = new HashSet<>();
        this.blocks.forEach(pos -> chunks.add(level.getChunkAt(pos)));
        List<ScheduledTick<Block>> ticks = new ArrayList<>();
        for (LevelChunk chunk : chunks) {
            if (chunk.getBlockTicks() instanceof LevelChunkTicks<Block> there) {
                there.getAll().filter(tick -> this.blocks.contains(tick.pos())).forEach(ticks::add);
            }
        }
        ticks.forEach(tick -> level.getBlockTicks().clearArea(new BoundingBox(tick.pos())));
        return ticks;
    }

    /** Only at the outside, where something has changed: cables let go of what they had and find what is here now. */
    private void tellNeighbours(ServerLevel level, Map<BlockPos, BlockState> states) {
        for (BlockPos pos : this.blocks) {
            if (!states.containsKey(pos)) {
                level.getBlockState(pos).updateNeighbourShapes(level, pos, Block.UPDATE_CLIENTS);
                level.updateNeighborsAt(pos, states.get(pos.relative(this.way)).getBlock());
                level.updateNeighbourForOutputSignal(pos, states.get(pos.relative(this.way)).getBlock());
            }
        }
        for (Map.Entry<BlockPos, BlockState> entry : states.entrySet()) {
            BlockPos to = entry.getKey();
            if (Stream.of(Direction.values()).allMatch(side -> states.containsKey(to.relative(side)))) {
                continue;
            }
            BlockState now = level.getBlockState(to);
            Block.updateOrDestroy(now, Block.updateFromNeighbourShapes(now, level, to), level, to, Block.UPDATE_ALL);
            now = level.getBlockState(to);
            now.updateNeighbourShapes(level, to, Block.UPDATE_CLIENTS);
            level.updateNeighborsAt(to, now.getBlock());
            level.neighborChanged(to, now.getBlock(), to);
            level.updateNeighbourForOutputSignal(to, now.getBlock());
        }
    }

    /** Who stands on it, hangs on it, or is in its way. Players are carried by their own client. */
    private List<Entity> riders(ServerLevel level) {
        Set<BlockPos> ahead = new HashSet<>();
        this.blocks.forEach(pos -> ahead.add(pos.relative(this.way)));
        ahead.removeAll(this.blocks);
        BoundingBox box = BoundingBox.encapsulatingPositions(this.blocks).orElseThrow();
        return level.getEntities((Entity) null, AABB.of(box).inflate(1.5), entity -> !entity.isPassenger() && !(entity instanceof Player) && (entity instanceof HangingEntity picture
                ? this.blocks.contains(picture.getPos().relative(picture.getDirection().getOpposite()))
                : entity.onGround() && this.blocks.contains(entity.getOnPos()) || BlockPos.betweenClosedStream(entity.getBoundingBox().deflate(1e-3)).anyMatch(ahead::contains)));
    }

    private void carry(Entity entity) {
        entity.setPos(entity.position().add(Vec3.atLowerCornerOf(this.way.getNormal())));
    }
}
