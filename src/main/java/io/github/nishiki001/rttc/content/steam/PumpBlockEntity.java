package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.content.pipe.FluidNetworks;
import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.jetbrains.annotations.Nullable;

/**
 * Lowers a hose through the air below it, and looks twice a second whether there is a liquid at its end and room for it. Water isn't used up, so one source
 * block is enough. Of everything else it takes block after block, the highest first, so that the hose can follow down to the last one.
 */
public class PumpBlockEntity extends BlockEntity implements Panelled, KineticMachine {
    public static final int POWER = 200;
    private static final int INTERVAL = 10;
    /** So many blocks that somebody, like spawn protection, doesn't let it take it skips in one go. */
    private static final int MOST_REFUSED = 16;
    /** How long it waits when it may take none at all. */
    private static final int REST = 200;
    /** In mB each time, at 1 rad/s. It waits until there is room for that much. */
    public static final int STROKE = 250;
    /** How deep the hose goes, how far to the sides it gets liquids, and how many blocks it looks at for that. */
    public static final int HOSE = 128, REACH = 32, MOST = 4096;

    /** How far to the sides water may go on that it drains, how many blocks it may be, and how many it takes each time at 1 rad/s. */
    static final int DRAIN_REACH = 32, MOST_DRAINED = 16384, DRAINED = 2;

    private final Neighbours<IFluidHandler> tanks = new Neighbours<>(this, Capabilities.FluidHandler.BLOCK);
    /** Blocks to take, the next one last. Found again when it is empty. */
    private final LongArrayList sources = new LongArrayList();
    /** Taken from the world, but not pushed out yet. */
    private FluidStack drawn = FluidStack.EMPTY;
    private int hose; // blocks of air below it; also on the client
    private boolean liquid, room, connected;
    private long lastTick, forbiddenUntil;
    private boolean allowed = true; // to take any of the sources it has listed
    private Fluid listed = Fluids.EMPTY; // what the sources are
    /** Whether it takes water away for good instead of only pumping some. */
    private boolean draining, open;
    private final Drainage drainage = new Drainage(DRAIN_REACH, MOST_DRAINED);

    public PumpBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PUMP.get(), pos, state);
    }

    @Override
    public int demand() {
        return this.liquid && this.room && !isForbidden() && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? POWER : 0;
    }

    @Nullable
    @Override
    public Component problem() {
        return isForbidden() ? Component.translatable("message.rttc.pump." + (this.draining && this.open ? "open" : "forbidden")) : !this.liquid ? Component.translatable("message.rttc.pump." + (this.draining ? "dry" : "no_water")) : !this.room ? Component.translatable("message.rttc.pump." + (!this.connected ? "alone" : isFilling() ? "filling" : "no_room")) : null;
    }

    /** How much it pumps. */
    @Nullable
    @Override
    public Component details() {
        KineticNetwork network = KineticNetworks.at((ServerLevel) this.level, this.worldPosition);
        int speed = network == null ? 0 : network.speed();
        return speed == 0 ? null : this.draining ? Component.translatable("message.rttc.pump.draining", DRAINED * speed * 20 / INTERVAL, this.drainage.left())
                : Component.translatable("message.rttc.pump.running", STROKE * speed * 20 / INTERVAL, this.hose);
    }

    private boolean isFilling() {
        for (Direction side : Direction.values()) {
            if (FluidNetworks.isFilling((ServerLevel) this.level, this.worldPosition.relative(side))) {
                return true;
            }
        }
        return false;
    }

    private boolean isForbidden() {
        return this.lastTick < this.forbiddenUntil;
    }

    public int hose() {
        return this.hose;
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        this.lastTick = level.getGameTime();
        if ((this.lastTick + (this.worldPosition.hashCode() & 0xFF)) % INTERVAL != 0) {
            return;
        }
        BlockPos end = lower(level);
        if (this.draining) {
            drain(level, end);
            return;
        }
        Fluid below = end == null ? Fluids.EMPTY : level.getFluidState(end).getType();
        if (below != this.listed) { // or nothing is left
            this.listed = below;
            this.sources.clear();
            this.allowed = true;
        }
        if (below != Fluids.EMPTY && !this.drawn.is(below)) {
            this.drawn = FluidStack.EMPTY; // the rest of something else would block it for ever
        }
        Fluid fluid = this.drawn.isEmpty() ? below : this.drawn.getFluid();
        this.liquid = fluid != Fluids.EMPTY;
        IFluidHandler tank = this.liquid ? findRoom(level, fluid) : null;
        boolean asked = this.room; // else its need isn't in the network's sum yet
        this.room = tank != null;
        KineticNetwork network = asked && this.room ? KineticNetworks.at(level, this.worldPosition) : null;
        int speed = network == null ? 0 : network.speed();
        if (speed == 0 || isForbidden()) {
            return;
        }
        int stroke = STROKE * speed;
        if (fluid.is(FluidTags.WATER)) {
            tank.fill(new FluidStack(fluid, stroke), IFluidHandler.FluidAction.EXECUTE);
        } else {
            while (this.drawn.getAmount() < stroke && below == fluid && take(level, end, fluid)) {
                this.drawn = new FluidStack(fluid, this.drawn.getAmount() + FluidType.BUCKET_VOLUME);
            }
            this.drawn.shrink(tank.fill(this.drawn.copyWithAmount(Math.min(stroke, this.drawn.getAmount())), IFluidHandler.FluidAction.EXECUTE));
            level.blockEntityChanged(this.worldPosition);
        }
        level.playSound(null, this.worldPosition, SoundEvents.GENERIC_SWIM, SoundSource.BLOCKS, 0.1F, 0.7F);
    }

    /** The button. */
    void change() {
        this.draining = !this.draining;
        this.liquid = false;
        this.forbiddenUntil = 0;
        this.sources.clear();
        this.drainage.restart(null);
        setChanged();
    }

    /** What stands next to it gets the water. What has no room there is gone. */
    private void drain(ServerLevel level, @Nullable BlockPos end) {
        if (isForbidden()) {
            return;
        }
        boolean asked = this.liquid && this.room; // else its need isn't in the network's sum yet
        Drainage.Found found = this.drainage.look(level, end);
        this.liquid = found == Drainage.Found.WATER;
        this.room = true;
        this.open = found == Drainage.Found.OPEN;
        if (this.open) {
            this.forbiddenUntil = this.lastTick + REST;
        }
        KineticNetwork network = asked && this.liquid ? KineticNetworks.at(level, this.worldPosition) : null;
        int speed = network == null ? 0 : network.speed();
        if (speed == 0) {
            return;
        }
        int blocks = this.drainage.take(level, DRAINED * speed);
        if (blocks < 0) {
            this.forbiddenUntil = this.lastTick + REST;
            return;
        }
        IFluidHandler tank = findRoom(level, Fluids.WATER);
        if (tank != null && blocks > 0) {
            tank.fill(new FluidStack(Fluids.WATER, blocks * FluidType.BUCKET_VOLUME), IFluidHandler.FluidAction.EXECUTE);
        }
        level.blockEntityChanged(this.worldPosition);
        level.playSound(null, this.worldPosition, SoundEvents.GENERIC_SWIM, SoundSource.BLOCKS, 0.2F, 0.6F);
    }

    /** Returns the source at the end of the hose, or null if it ends on something else. */
    @Nullable
    private BlockPos lower(ServerLevel level) {
        LevelChunk chunk = KineticNetworks.loadedChunk(level, this.worldPosition);
        BlockPos.MutableBlockPos end = this.worldPosition.mutable();
        BlockPos source = null;
        int depth = 0;
        for (; chunk != null && depth < HOSE; depth++) {
            BlockState state = chunk.getBlockState(end.move(Direction.DOWN));
            FluidState fluid = state.getFluidState();
            if (fluid.isSource() && (fluid.is(FluidTags.WATER) || state.getBlock() instanceof LiquidBlock)) {
                source = end.immutable();
                break;
            }
            if (level.isOutsideBuildHeight(end) || !state.isAir() && fluid.isEmpty()) {
                break;
            }
        }
        int hose = source == null ? 0 : depth;
        if (hose != this.hose) {
            this.hose = hose;
            level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
        return source;
    }

    /** Whether it got one more block of it. */
    private boolean take(ServerLevel level, BlockPos end, Fluid fluid) {
        if (this.sources.isEmpty()) {
            if (!this.allowed) { // nothing in the whole list was
                this.allowed = true;
                this.forbiddenUntil = this.lastTick + REST;
                return false;
            }
            findSources(level, end, fluid);
            this.allowed = false;
        }
        int refused = 0;
        while (!this.sources.isEmpty()) {
            BlockPos pos = BlockPos.of(this.sources.removeLong(this.sources.size() - 1));
            LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
            if (chunk == null || !isSource(chunk.getBlockState(pos), fluid)) {
                continue;
            }
            if (Digging.drain(level, pos, chunk.getBlockState(pos))) {
                this.allowed = true;
                return true;
            }
            if (++refused >= MOST_REFUSED) {
                return false;
            }
        }
        return false;
    }

    private static boolean isSource(BlockState state, Fluid fluid) {
        return state.getBlock() instanceof LiquidBlock && state.getFluidState().isSourceOfType(fluid);
    }

    /** Everything that is connected, also through what flows. */
    private void findSources(ServerLevel level, BlockPos end, Fluid fluid) {
        LongSet seen = new LongOpenHashSet();
        LongArrayFIFOQueue queue = new LongArrayFIFOQueue();
        seen.add(end.asLong());
        queue.enqueue(end.asLong());
        while (!queue.isEmpty()) {
            BlockPos pos = BlockPos.of(queue.dequeueLong());
            LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
            BlockState state = chunk == null ? null : chunk.getBlockState(pos);
            if (state == null || !(state.getBlock() instanceof LiquidBlock) || !state.getFluidState().getType().isSame(fluid)) {
                continue;
            }
            if (state.getFluidState().isSource()) {
                this.sources.add(pos.asLong());
            }
            for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                if (seen.size() < MOST && Math.abs(next.getX() - end.getX()) <= REACH && Math.abs(next.getZ() - end.getZ()) <= REACH && seen.add(next.asLong())) {
                    queue.enqueue(next.asLong());
                }
            }
        }
        Comparator<BlockPos> order = Comparator.<BlockPos>comparingInt(BlockPos::getY).thenComparingDouble(pos -> pos.distSqr(end.atY(pos.getY())));
        this.sources.sort((a, b) -> order.compare(BlockPos.of(a), BlockPos.of(b)));
    }

    /** The first neighbour with room for a whole stroke. */
    @Nullable
    private IFluidHandler findRoom(ServerLevel level, Fluid fluid) {
        FluidStack stroke = new FluidStack(fluid, STROKE);
        this.connected = false;
        for (Direction side : Direction.values()) {
            IFluidHandler tank = side == Direction.DOWN ? null : this.tanks.at(level, side);
            this.connected |= tank != null;
            if (tank != null && tank.fill(stroke.copy(), IFluidHandler.FluidAction.SIMULATE) == STROKE) {
                return tank;
            }
        }
        return null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("drawn", this.drawn.saveOptional(registries));
        tag.putBoolean("draining", this.draining);
        if (this.drainage.deepest() != null) {
            tag.putLong("deepest", this.drainage.deepest().asLong());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.drawn = FluidStack.parseOptional(registries, tag.getCompound("drawn"));
        this.hose = tag.getInt("hose");
        this.draining = tag.getBoolean("draining");
        this.drainage.restart(tag.contains("deepest") ? BlockPos.of(tag.getLong("deepest")) : null);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("hose", this.hose);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void panel(Panel panel) {
        panel.shaft(this).button(() -> Component.translatable("gui.rttc.pump." + (this.draining ? "pump" : "drain")), player -> change());
    }

    @Override
    public Panel.Skin skin() {
        return Panel.Skin.BRONZE;
    }
}
