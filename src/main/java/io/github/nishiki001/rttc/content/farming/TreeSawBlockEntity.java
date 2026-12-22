package io.github.nishiki001.rttc.content.farming;

import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.GathererBlockEntity;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import it.unimi.dsi.fastutil.longs.LongArrayList;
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
    private static final ItemStack TOOL = new ItemStack(Items.IRON_AXE);

    /** What is left of the tree: from the trunk up, then the leaves. Taken from the end. */
    private final LongArrayList tree = new LongArrayList();
    private ItemStack sapling = ItemStack.EMPTY;
    private int progress;
    private long nextLook;
    private boolean begun; // something of the tree is cut
    private boolean stood; // without power since the last tick
    private boolean building;

    public TreeSawBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TREE_SAW.get(), pos, state, POWER);
    }

    @Override
    protected boolean isReady() {
        return !this.tree.isEmpty();
    }

    @Override
    public Direction outlet() {
        return getBlockState().getValue(FacingMachineBlock.FACING).getOpposite();
    }

    @Nullable
    @Override
    public Component details() {
        return this.tree.isEmpty() ? Component.translatable(this.building ? "message.rttc.tree_saw.building" : "message.rttc.tree_saw.waiting") : null;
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
            this.stood = true;
            return;
        }
        if (this.stood) { // who knows what has been built here since
            this.stood = false;
            if (!this.begun) {
                this.tree.clear();
                look(level, this.worldPosition.relative(outlet().getOpposite()));
                return;
            }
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
        this.begun = !this.tree.isEmpty();
        setChanged();
        if (log || state != null && Trees.isGrown(state)) { // somebody else may have been here
            List<ItemStack> drops = Digging.take(level, pos, state, TOOL);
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
        this.building = false;
        if (state.is(BlockTags.LOGS)) {
            this.tree.clear();
            this.tree.addAll(Trees.find(level, front));
            this.building = this.tree.isEmpty();
            setChanged();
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

    @Override
    public void dropContents() {
        super.dropContents();
        Block.popResource(this.level, this.worldPosition, this.sapling);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putLongArray("tree", this.tree.toLongArray());
        tag.putBoolean("begun", this.begun);
        tag.put("sapling", this.sapling.saveOptional(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tree.clear();
        this.tree.addAll(LongArrayList.wrap(tag.getLongArray("tree")));
        this.begun = tag.getBoolean("begun");
        this.sapling = ItemStack.parseOptional(registries, tag.getCompound("sapling"));
    }
}
