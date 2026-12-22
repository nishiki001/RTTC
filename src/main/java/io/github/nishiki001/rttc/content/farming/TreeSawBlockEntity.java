package io.github.nishiki001.rttc.content.farming;

import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.GathererBlockEntity;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.Nullable;

/**
 * Looks now and then whether a trunk stands in front of it. If leaves grow on that, it takes the whole tree down from the top and plants
 * a sapling that fell from it. Without a tree it needs no power.
 */
public class TreeSawBlockEntity extends GathererBlockEntity {
    public static final int POWER = 500;
    /** In ticks at 1 rad/s. */
    private static final int LOG_WORK = 40, LEAF_WORK = 4;
    private static final int LOOK_INTERVAL = 20, LOOK_INTERVAL_WALL = 200;
    private static final int MAX_LOGS = 256, REACH = 8;
    private static final ItemStack TOOL = new ItemStack(Items.IRON_AXE);

    /** What is left of the tree: from the trunk up, then the leaves. Taken from the end. */
    private final LongArrayList tree = new LongArrayList();
    private ItemStack sapling = ItemStack.EMPTY;
    private int progress;
    private long nextLook;

    public TreeSawBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TREE_SAW.get(), pos, state, POWER);
    }

    @Override
    protected boolean isReady() {
        return !this.tree.isEmpty();
    }

    @Override
    protected Direction outlet() {
        return getBlockState().getValue(FacingMachineBlock.FACING).getOpposite();
    }

    @Nullable
    @Override
    public Component details() {
        return this.tree.isEmpty() ? Component.translatable("message.rttc.tree_saw.waiting") : null;
    }

    @Override
    protected void work(ServerLevel level) {
        if (this.tree.isEmpty()) {
            if (level.getGameTime() >= this.nextLook) {
                this.nextLook = level.getGameTime() + LOOK_INTERVAL;
                look(level, this.worldPosition.relative(outlet().getOpposite()));
            }
            return;
        }
        KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
        int speed = network == null ? 0 : network.speed();
        if (speed == 0) {
            return;
        }
        this.progress += speed;
        BlockPos pos = BlockPos.of(this.tree.getLong(this.tree.size() - 1));
        LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
        BlockState state = chunk == null ? null : chunk.getBlockState(pos);
        boolean log = state != null && state.is(BlockTags.LOGS);
        if (this.progress < (log ? LOG_WORK : LEAF_WORK)) {
            return;
        }
        this.progress = 0;
        this.tree.removeLong(this.tree.size() - 1);
        setChanged();
        if (log || state != null && isGrown(state)) { // somebody else may have been here
            List<ItemStack> drops = take(level, pos, state, TOOL);
            if (drops != null) {
                drops.stream().filter(s -> this.sapling.isEmpty() && s.is(ItemTags.SAPLINGS)).findFirst().ifPresent(s -> this.sapling = s.split(1));
                put(level, drops);
            }
        }
    }

    private void look(ServerLevel level, BlockPos front) {
        LevelChunk chunk = KineticNetworks.loadedChunk(level, front);
        if (chunk == null) {
            return;
        }
        BlockState state = chunk.getBlockState(front);
        if (state.is(BlockTags.LOGS)) {
            find(level, front);
            if (this.tree.isEmpty()) { // the wall of a house
                this.nextLook = level.getGameTime() + LOOK_INTERVAL_WALL;
            }
        } else if (!this.sapling.isEmpty() && state.canBeReplaced() && state.getFluidState().isEmpty() && this.sapling.getItem() instanceof BlockItem item) {
            BlockState planted = item.getBlock().defaultBlockState();
            if (planted.canSurvive(level, front)) {
                level.setBlock(front, planted, Block.UPDATE_ALL);
                this.sapling = ItemStack.EMPTY;
                setChanged();
            }
        }
    }

    private static boolean isGrown(BlockState state) {
        return state.is(BlockTags.LEAVES) && state.hasProperty(LeavesBlock.PERSISTENT) && !state.getValue(LeavesBlock.PERSISTENT);
    }

    /** All logs that touch each other from here up, then the leaves whose way to a log, which vanilla counts, ends at one of them. */
    private void find(ServerLevel level, BlockPos trunk) {
        LongSet seen = new LongOpenHashSet();
        seen.add(trunk.asLong());
        this.tree.add(trunk.asLong());
        for (int i = 0; i < this.tree.size() && this.tree.size() < MAX_LOGS; i++) {
            BlockPos log = BlockPos.of(this.tree.getLong(i));
            for (BlockPos near : BlockPos.betweenClosed(log.offset(-1, 0, -1), log.offset(1, 1, 1))) {
                if (Math.abs(near.getX() - trunk.getX()) <= REACH && Math.abs(near.getZ() - trunk.getZ()) <= REACH && seen.add(near.asLong())) {
                    LevelChunk chunk = KineticNetworks.loadedChunk(level, near);
                    if (chunk != null && chunk.getBlockState(near).is(BlockTags.LOGS)) {
                        this.tree.add(near.asLong());
                    }
                }
            }
        }
        this.tree.sort((a, b) -> Integer.compare(BlockPos.getY(a), BlockPos.getY(b)));
        int logs = this.tree.size();
        LongSet leaves = new LongOpenHashSet();
        for (int from = 0, distance = 1; distance < LeavesBlock.DECAY_DISTANCE; distance++) {
            int to = this.tree.size();
            for (int i = from; i < to; i++) {
                BlockPos part = BlockPos.of(this.tree.getLong(i));
                for (Direction side : Direction.values()) {
                    BlockPos near = part.relative(side);
                    LevelChunk chunk = KineticNetworks.loadedChunk(level, near);
                    if (chunk != null) {
                        BlockState state = chunk.getBlockState(near);
                        if (isGrown(state) && state.hasProperty(LeavesBlock.DISTANCE) && state.getValue(LeavesBlock.DISTANCE) == distance && leaves.add(near.asLong())) {
                            this.tree.add(near.asLong());
                        }
                    }
                }
            }
            from = to;
        }
        if (this.tree.size() == logs) {
            this.tree.clear();
        }
        setChanged();
    }

    @Override
    public void dropContents() {
        super.dropContents();
        Block.popResource(this.level, this.worldPosition, this.sapling);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLongArray("tree", this.tree.toLongArray());
        tag.put("sapling", this.sapling.saveOptional(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tree.clear();
        this.tree.addAll(LongArrayList.wrap(tag.getLongArray("tree")));
        this.sapling = ItemStack.parseOptional(registries, tag.getCompound("sapling"));
    }
}
