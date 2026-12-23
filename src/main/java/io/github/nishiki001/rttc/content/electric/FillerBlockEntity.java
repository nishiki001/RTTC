package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.kinetic.Output;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import java.util.Locale;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

/** Goes through the space between its landmarks once, place by place. Blocks come from the inventories around it, and what it digs goes out at its front. */
public class FillerBlockEntity extends ElectricBlockEntity implements Described {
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

    /** What it waits for. */
    private enum Wait { NOTHING, BLOCKS, SPACE }

    /** For 8 blocks in a second. */
    public static final int WATTS = 4000;
    /** In J, to dig or place one. */
    public static final int BLOCK = 500;
    /** When it flattens, it fills holes that are up to so deep. */
    public static final int DEPTH = 8;
    private static final int LOOK = 64, REST = 20;
    private static final ItemStack TOOL = new ItemStack(Items.DIAMOND_PICKAXE);

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    final Output output = new Output(this);
    private final Neighbours<IItemHandler> inventories = new Neighbours<>(this, Capabilities.ItemHandler.BLOCK);
    private Mode mode = Mode.FLATTEN;
    /** What the landmarks say, null without them. */
    @Nullable
    private BoundingBox marked;
    private int next, changed;
    private boolean done;
    private Wait waits = Wait.NOTHING;
    private int rest;

    public FillerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FILLER.get(), pos, state, new EnergyStore(BLOCK * 4, WATTS / 20.0));
    }

    /** All it goes through; null without landmarks. */
    @Nullable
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
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (!this.output.isEmpty()) {
            this.output.tick(level, getBlockState().getValue(FillerBlock.FACING));
        }
        boolean works = this.marked != null && !this.done && !getBlockState().getValue(FillerBlock.POWERED) && this.output.isEmpty();
        this.energy.setOpen(works);
        if (works && this.energy.energy() >= BLOCK && --this.rest <= 0) {
            work(level);
        } else if (this.marked == null && --this.rest <= 0) {
            this.rest = REST;
            measure(level);
        }
    }

    /** The next place where there is something to do, if it is within reach. */
    private void work(ServerLevel level) {
        BoundingBox area = area();
        this.waits = Wait.NOTHING;
        level.blockEntityChanged(this.worldPosition);
        for (int i = 0; i < LOOK; i++) {
            BlockPos pos = place(area, this.next);
            if (pos == null) {
                this.done = true;
                show();
                return;
            }
            LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
            if (chunk == null) {
                this.rest = REST;
                return;
            }
            BlockState state = chunk.getBlockState(pos);
            boolean acted = !level.isOutsideBuildHeight(pos) && !pos.equals(this.worldPosition) && (digs(pos) ? dig(level, pos, state) : fills(level, area, pos, state) && fill(level, pos));
            if (this.waits != Wait.NOTHING) {
                this.rest = REST;
                return;
            }
            this.next++;
            if (acted) {
                this.energy.use(BLOCK);
                this.changed++;
                return;
            }
        }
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
                if (!level.isUnobstructed(block, pos, CollisionContext.empty())) {
                    this.waits = Wait.SPACE;
                    return false;
                }
                if (!Digging.place(level, pos, block)) {
                    return false; // not allowed here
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
        BlockState state = item.getBlock().defaultBlockState();
        if (state.hasProperty(LeavesBlock.PERSISTENT)) {
            state = state.setValue(LeavesBlock.PERSISTENT, true); // as if a player had put them there
        }
        return state.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO) ? state : null;
    }

    private void measure(ServerLevel level) {
        BoundingBox found = Landmarks.find(level, this.worldPosition, Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST);
        if (found != null && !found.equals(this.marked)) {
            this.marked = found;
            restart();
        }
    }

    private void restart() {
        this.next = 0;
        this.changed = 0;
        this.done = false;
        this.waits = Wait.NOTHING;
        show();
    }

    Component nextMode() {
        this.mode = Mode.values()[(this.mode.ordinal() + 1) % Mode.values().length];
        restart();
        return this.mode.title();
    }

    /** Looks for new landmarks before it begins and after it has finished. */
    void lookAgain(ServerLevel level) {
        if (this.changed == 0 || this.done) {
            measure(level);
        }
    }

    @Override
    public Component describe() {
        if (this.marked == null) {
            return Component.translatable("message.rttc.filler.no_landmarks", this.mode.title());
        }
        BoundingBox area = area();
        Component state = this.done ? Component.translatable("message.rttc.filler.done", this.changed)
                : getBlockState().getValue(FillerBlock.POWERED) ? Component.translatable("message.rttc.filler.stopped")
                : !this.output.isEmpty() ? Component.translatable("message.rttc.kinetic.blocked")
                : this.waits == Wait.BLOCKS ? Component.translatable("message.rttc.filler.no_blocks")
                : this.waits == Wait.SPACE ? Component.translatable("message.rttc.filler.no_space")
                : this.port.received() > 0 ? Component.translatable("message.rttc.filler.working", 100L * this.next / ((long) area.getXSpan() * area.getZSpan() * area.getYSpan()))
                : Component.translatable("message.rttc.filler.no_power");
        return Component.translatable("message.rttc.filler.status", this.mode.title(), area.getXSpan(), area.getZSpan(), state);
    }

    public boolean isDone() {
        return this.done;
    }

    private void show() {
        setChanged();
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    private void saveArea(CompoundTag tag) {
        if (this.marked != null) {
            tag.putIntArray("area", new int[] {this.marked.minX(), this.marked.minY(), this.marked.minZ(), this.marked.maxX(), this.marked.maxY(), this.marked.maxZ()});
        }
        tag.putInt("mode", this.mode.ordinal());
        tag.putBoolean("done", this.done);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveArea(tag);
        tag.putInt("next", this.next);
        tag.putInt("blocks", this.changed);
        this.output.save(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        int[] a = tag.getIntArray("area");
        this.marked = a.length == 6 ? new BoundingBox(a[0], a[1], a[2], a[3], a[4], a[5]) : null;
        this.mode = Mode.values()[Math.floorMod(tag.getInt("mode"), Mode.values().length)];
        this.done = tag.getBoolean("done");
        this.next = Math.max(0, tag.getInt("next"));
        this.changed = tag.getInt("blocks");
        this.output.load(tag, registries);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveArea(tag);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
