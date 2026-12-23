package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.machine.Panel;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.core.component.DataComponents;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.kinetic.Output;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/** Goes through the space between its landmarks once, place by place. Blocks come from the inventories around it, and what it digs goes out at its front. */
public class FillerBlockEntity extends AreaMachineBlockEntity {
    /** height is what it does without a fourth landmark. */
    public enum Mode {
        FLATTEN(16), CLEAR(16), FILL(1), WALLS(4);

        final int height;

        Mode(int height) {
            this.height = height;
        }

        Component title() {
            return Component.translatable("message.rttc.filler." + name().toLowerCase(Locale.ROOT));
        }
    }

    /** When it flattens, it fills holes that are up to so deep. */
    public static final int DEPTH = 8;
    private static final ItemStack TOOL = new ItemStack(Items.DIAMOND_PICKAXE);

    final Output output = new Output(this);
    private Mode mode = Mode.FLATTEN;
    /** What the landmarks say, null without them. */
    @Nullable
    private BoundingBox marked;
    public FillerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FILLER.get(), pos, state);
    }

    @Nullable
    @Override
    public BoundingBox area() {
        if (this.marked == null) {
            return null;
        }
        int bottom = this.marked.minY(), top = this.marked.getYSpan() > 1 ? this.marked.maxY() : bottom + this.mode.height - 1;
        return new BoundingBox(this.marked.minX(), this.mode == Mode.FLATTEN ? bottom - DEPTH : bottom, this.marked.minZ(), this.marked.maxX(), top, this.marked.maxZ());
    }

    /** It digs from the top down, and then places from the bottom up, so that sand has something to lie on. Null after the last one. */
    @Nullable
    private BlockPos place(BoundingBox area, int number) {
        int width = area.getXSpan(), layer = number / (width * area.getZSpan()), inLayer = number % (width * area.getZSpan());
        if (layer >= area.getYSpan()) {
            return null;
        }
        int above = this.mode == Mode.CLEAR ? area.getYSpan() : this.mode == Mode.FLATTEN ? area.getYSpan() - DEPTH : 0;
        int y = layer < above ? area.maxY() - layer : area.minY() + layer - above;
        return new BlockPos(area.minX() + inLayer % width, y, area.minZ() + inLayer / width);
    }

    private boolean digs(BlockPos pos) {
        return this.mode == Mode.CLEAR || this.mode == Mode.FLATTEN && pos.getY() >= this.marked.minY();
    }

    @Override
    protected boolean isBlocked() {
        return !this.output.isEmpty();
    }

    @Override
    public void serverTick() {
        if (isBlocked()) {
            this.output.tick((ServerLevel) this.level, getBlockState().getValue(FillerBlock.FACING));
        }
        super.serverTick();
    }

    @Override
    protected long steps(BoundingBox area) {
        return (long) area.getXSpan() * area.getZSpan() * area.getYSpan();
    }

    @Override
    protected Step step(ServerLevel level, BoundingBox area, int number) {
        BlockPos pos = place(area, number);
        if (pos == null) {
            return Step.DONE;
        }
        LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
        if (chunk == null) {
            return Step.WAIT;
        }
        BlockState state = chunk.getBlockState(pos);
        boolean acted = !level.isOutsideBuildHeight(pos) && !pos.equals(this.worldPosition) && (digs(pos) ? dig(level, pos, state) : fills(level, area, pos, state) && fill(level, pos));
        return acted ? Step.ACTED : this.waits == Wait.NOTHING ? Step.NEXT : Step.WAIT;
    }

    private boolean dig(ServerLevel level, BlockPos pos, BlockState state) {
        List<ItemStack> drops = Digging.isDiggable(level, pos, state) ? Digging.take(level, pos, state, TOOL) : null;
        if (drops == null) {
            return false;
        }
        this.output.put(level, getBlockState().getValue(FillerBlock.FACING), drops);
        return true;
    }

    /** Whether a block belongs here. */
    private boolean fills(ServerLevel level, BoundingBox area, BlockPos pos, BlockState state) {
        if (!state.canBeReplaced()) {
            return false;
        }
        if (this.mode == Mode.WALLS) {
            return pos.getX() == area.minX() || pos.getX() == area.maxX() || pos.getZ() == area.minZ() || pos.getZ() == area.maxZ();
        }
        if (this.mode == Mode.FLATTEN) { // not the caves below
            for (BlockPos above = pos.above(); above.getY() < this.marked.minY(); above = above.above()) {
                if (!level.getBlockState(above).canBeReplaced()) {
                    return false;
                }
            }
        }
        return true;
    }

    /** With the first block that it finds. */
    private boolean fill(ServerLevel level, BlockPos pos) {
        for (Direction side : Direction.values()) {
            IItemHandler inventory = this.inventories.at(level, side);
            for (int slot = 0; inventory != null && slot < inventory.getSlots(); slot++) {
                BlockState block = block(inventory.getStackInSlot(slot));
                if (block == null || inventory.extractItem(slot, 1, true).isEmpty()) {
                    continue;
                }
                if (!isFree(level, pos, block) || !Digging.place(level, pos, block)) {
                    return false; // the second: not allowed here
                }
                inventory.extractItem(slot, 1, false);
                return true;
            }
        }
        this.waits = Wait.BLOCKS;
        return false;
    }

    /** Only whole blocks that need nothing else, not machines or torches. */
    @Nullable
    private static BlockState block(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem item) || item.getBlock() instanceof EntityBlock) {
            return null;
        }
        BlockState state = stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY).apply(item.getBlock().defaultBlockState());
        if (state.hasProperty(LeavesBlock.PERSISTENT)) {
            state = state.setValue(LeavesBlock.PERSISTENT, true); // as if a player had put them there
        }
        return state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) ? state : null;
    }

    @Override
    protected void lookForWork(ServerLevel level) {
        BoundingBox found = Landmarks.find(level, this.worldPosition, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST);
        if (found != null && !found.equals(this.marked)) {
            this.marked = found;
            restart();
        }
    }

    Component nextMode() {
        this.mode = Mode.values()[(this.mode.ordinal() + 1) % Mode.values().length];
        restart();
        return this.mode.title();
    }

    /** Looks for new landmarks before it begins and after it has finished. */
    void lookAgain(ServerLevel level) {
        if (this.changed == 0 || this.done) {
            lookForWork(level);
        }
    }

    @Override
    public Component describe() {
        if (this.marked == null) {
            return Component.translatable("message.rttc.filler.no_landmarks", this.mode.title());
        }
        BoundingBox area = area();
        return Component.translatable("message.rttc.filler.status", this.mode.title(), area.getXSpan(), area.getZSpan(), doing(area));
    }

    @Override
    protected void saveArea(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveArea(tag, registries);
        if (this.marked != null) {
            tag.putIntArray("area", new int[] {this.marked.minX(), this.marked.minY(), this.marked.minZ(), this.marked.maxX(), this.marked.maxY(), this.marked.maxZ()});
        }
        tag.putInt("mode", this.mode.ordinal());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        this.output.save(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        int[] a = tag.getIntArray("area");
        this.marked = a.length == 6 ? new BoundingBox(a[0], a[1], a[2], a[3], a[4], a[5]) : null;
        this.mode = Mode.values()[Math.floorMod(tag.getInt("mode"), Mode.values().length)];
        this.output.load(tag, registries);
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.button(() -> this.mode.title(), player -> nextMode());
    }
}
