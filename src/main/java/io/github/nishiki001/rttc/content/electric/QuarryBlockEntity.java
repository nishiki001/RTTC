package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.kinetic.Output;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Takes block after block, layer after layer. Every block costs the same energy, so more power means faster digging. Like the drill it leaves alone what can't be
 * broken, what has an inventory, and what a protection mod forbids. Fluids stay, too.
 */
public class QuarryBlockEntity extends ElectricBlockEntity {
    /** For 8 blocks in a second. */
    public static final int WATTS = 16_000;
    /** In J. */
    public static final int BLOCK = 2000;
    /** Of the frame, above the quarry. The space inside it is cleared as well. */
    public static final int HEIGHT = 4;
    /** Without landmarks, inside the frame. */
    private static final int DEFAULT_SIZE = 9;
    /** From one landmark to the next. */
    public static final int MAX_DISTANCE = 34;
    /** So many places with nothing to dig it can pass in a tick. */
    private static final int LOOK = 64;
    private static final int SHOW_INTERVAL = 4;
    private static final double HEAD_SPEED = 0.6;
    private static final ItemStack TOOL = new ItemStack(Items.DIAMOND_PICKAXE);

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.HIGH, this.energy, true);
    final Output output = new Output(this);
    /** One layer of what it digs, the highest; null until it has looked for landmarks. */
    @Nullable
    private BoundingBox area;
    /** How many places it is done with, and how many blocks that gave. */
    private int next, dug, shown = -1;
    private boolean done;
    @Nullable
    private Vec3 head, lastHead; // on the client

    public QuarryBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.QUARRY.get(), pos, state, new EnergyStore(BLOCK * 4, WATTS / 20.0));
    }

    /** The place with this number: there and back again, so that the head doesn't have to jump. */
    private BlockPos place(int number) {
        int width = this.area.getXSpan(), length = this.area.getZSpan();
        int layer = number / (width * length), inLayer = number % (width * length);
        if (layer % 2 == 1) {
            inLayer = width * length - 1 - inLayer;
        }
        int row = inLayer / width, column = inLayer % width;
        return new BlockPos(row % 2 == 0 ? this.area.minX() + column : this.area.maxX() - column, this.area.minY() - layer, this.area.minZ() + row);
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (this.area == null) {
            measure(level);
        }
        if (!this.output.isEmpty()) {
            this.output.tick(level, getBlockState().getValue(QuarryBlock.FACING));
        }
        this.energy.setOpen(!this.done && this.output.isEmpty());
        if (!this.done && this.output.isEmpty() && this.energy.energy() >= BLOCK) {
            dig(level);
        }
        if (this.next != this.shown && level.getGameTime() % SHOW_INTERVAL == 0) {
            this.shown = this.next;
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    /** The next block, if there is one within reach. */
    private void dig(ServerLevel level) {
        level.blockEntityChanged(this.worldPosition);
        for (int i = 0; i < LOOK; i++) {
            BlockPos pos = place(this.next);
            if (pos.getY() < level.getMinBuildHeight()) {
                this.done = true;
                return;
            }
            LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
            if (chunk == null) {
                return; // it waits
            }
            this.next++;
            BlockState state = chunk.getBlockState(pos);
            if (state.isAir() || state.getBlock() instanceof LiquidBlock || state.hasBlockEntity() || state.getDestroySpeed(level, pos) < 0) {
                continue;
            }
            List<ItemStack> drops = Digging.take(level, pos, state, TOOL);
            if (drops != null) {
                this.energy.use(BLOCK);
                this.dug++;
                this.output.put(level, getBlockState().getValue(QuarryBlock.FACING), drops);
                return;
            }
        }
    }

    /** Between three landmarks in an L, of which the middle one is beside the quarry. Without them it stays as it is; at first that is right behind it. */
    private void measure(ServerLevel level) {
        Direction back = getBlockState().getValue(QuarryBlock.FACING).getOpposite();
        int y = this.worldPosition.getY() + HEIGHT - 1;
        BoundingBox found = null;
        for (Direction side : new Direction[] {back, back.getClockWise(), back.getCounterClockWise()}) {
            BlockPos corner = this.worldPosition.relative(side);
            if (isLandmark(level, corner)) {
                BlockPos x = findLandmark(level, corner, Direction.EAST), z = findLandmark(level, corner, Direction.SOUTH);
                if (x != null && z != null) {
                    found = new BoundingBox(Math.min(corner.getX(), x.getX()) + 1, y, Math.min(corner.getZ(), z.getZ()) + 1,
                            Math.max(corner.getX(), x.getX()) - 1, y, Math.max(corner.getZ(), z.getZ()) - 1);
                    break;
                }
            }
        }
        if (found == null && this.area != null) {
            return; // somebody has picked the landmarks up again
        }
        if (found == null) {
            BlockPos near = this.worldPosition.relative(back, 2).relative(back.getClockWise(), DEFAULT_SIZE / 2);
            BlockPos far = this.worldPosition.relative(back, 1 + DEFAULT_SIZE).relative(back.getCounterClockWise(), DEFAULT_SIZE / 2);
            found = BoundingBox.fromCorners(near.atY(y), far.atY(y));
        }
        if (!found.equals(this.area)) {
            this.next = 0;
        }
        this.area = found;
        this.shown = -1;
        setChanged();
    }

    private static boolean isLandmark(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = BlockNetworks.loadedChunk(level, pos);
        return chunk != null && chunk.getBlockState(pos).is(ModBlocks.LANDMARK);
    }

    /** This way or the opposite one. Not right beside it, or there would be nothing in between. */
    @Nullable
    private static BlockPos findLandmark(ServerLevel level, BlockPos from, Direction side) {
        for (int distance = 2; distance <= MAX_DISTANCE; distance++) {
            for (int way : new int[] {distance, -distance}) {
                if (isLandmark(level, from.relative(side, way))) {
                    return from.relative(side, way);
                }
            }
        }
        return null;
    }

    /** Also looks for landmarks again, as long as it hasn't begun. */
    Component describe(ServerLevel level) {
        if (this.dug == 0 && !this.done) {
            measure(level);
        }
        if (this.done) {
            return Component.translatable("message.rttc.quarry.done", this.dug);
        }
        if (!this.output.isEmpty()) {
            return Component.translatable("message.rttc.kinetic.blocked");
        }
        return Component.translatable(this.port.received() > 0 ? "message.rttc.quarry.digging" : "message.rttc.quarry.no_power", this.area.getXSpan(), this.area.getZSpan(),
                place(this.next).getY(), this.dug, this.port.received());
    }

    /** What it digs, for the renderer; null before the server has told. */
    @Nullable
    public BoundingBox area() {
        return this.area;
    }

    void clientTick() {
        if (this.area == null) {
            return;
        }
        Vec3 target = Vec3.atCenterOf(place(this.next));
        this.lastHead = this.head == null ? target : this.head;
        Vec3 way = target.subtract(this.lastHead);
        this.head = way.length() <= HEAD_SPEED || way.length() > MAX_DISTANCE ? target : this.lastHead.add(way.normalize().scale(HEAD_SPEED));
    }

    /** The middle of the drill's bit; null before the first tick. */
    @Nullable
    public Vec3 head(float partialTick) {
        return this.head == null ? null : this.lastHead.lerp(this.head, partialTick);
    }

    public boolean isDone() {
        return this.done;
    }

    private void saveArea(CompoundTag tag) {
        if (this.area != null) {
            tag.putIntArray("area", new int[] {this.area.minX(), this.area.minY(), this.area.minZ(), this.area.maxX(), this.area.maxY(), this.area.maxZ()});
        }
        tag.putInt("next", this.next);
        tag.putBoolean("done", this.done);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveArea(tag);
        tag.putInt("blocks", this.dug);
        this.output.save(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        int[] a = tag.getIntArray("area");
        this.area = a.length == 6 ? new BoundingBox(a[0], a[1], a[2], a[3], a[4], a[5]) : null;
        this.next = Math.max(0, tag.getInt("next"));
        this.done = tag.getBoolean("done");
        this.dug = tag.getInt("blocks");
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
