package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.network.BlockNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import it.unimi.dsi.fastutil.longs.LongSet;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Fills a closed room with air, on the moon and under water. */
public class OxygenVentBlockEntity extends ElectricBlockEntity implements Described {
    public static final int WATTS = 200;
    public static final int MAX_BLOCKS = 4096;
    /** How far away a player may be for it to run. */
    public static final int RANGE = 64;
    /** Seconds it keeps supplying the last room after a leak opens. */
    public static final int GRACE = 10;
    /** Blocks per mB of oxygen a second, rounded up. */
    public static final int BLOCKS_PER_MB = 100;
    private static final int INTERVAL = 20, STORE = 60, SCAN = 2;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    final SavedTank tank = new SavedTank(this, 4 * FluidType.BUCKET_VOLUME, f -> f.is(ModFluids.OXYGEN));
    public final IFluidHandler inlet = TankAccess.fillOnly(this.tank);

    @Nullable
    private LongSet room;
    @Nullable
    private BlockPos leak;
    /** With a room that is closed. */
    @Nullable
    private Component problem;
    private boolean leaking, blocked;
    private int grace, seconds;

    private final int watts;

    public OxygenVentBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.OXYGEN_VENT.get(), WATTS, pos, state);
    }

    protected OxygenVentBlockEntity(BlockEntityType<?> type, int watts, BlockPos pos, BlockState state) {
        super(type, pos, state, new EnergyStore(watts * STORE, watts / 10.0));
        this.watts = watts;
    }

    /** Of the largest room, in blocks. */
    protected int most() {
        return MAX_BLOCKS;
    }

    /** How often it looks at the room, in seconds. */
    protected int scanEvery() {
        return SCAN;
    }

    protected boolean needsOxygen() {
        return true;
    }

    /** What is wrong with a closed room, or null. */
    @Nullable
    protected Component inspect(ServerLevel level, LongSet room) {
        return null;
    }

    /** Once a second while it runs. */
    protected void work(ServerLevel level, LongSet room) {}

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (this.level instanceof ServerLevel server) {
            AirSupplies.of(server).remove(this.worldPosition);
        }
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            BlockPos pos = this.worldPosition;
            second(level, level.hasNearbyAlivePlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, RANGE));
        }
    }

    void second(ServerLevel level, boolean needed) {
        if (!needed || level.hasNeighborSignal(this.worldPosition) || this.energy.energy() < this.watts || needsOxygen() && this.tank.isEmpty()) {
            this.seconds = 0;
            AirSupplies.of(level).remove(this.worldPosition);
            setLit(level, false);
            return;
        }
        if (this.seconds++ % scanEvery() == 0) {
            scan(level);
        }
        if (this.leaking) {
            if (this.grace > 0) {
                this.grace--;
            } else {
                this.room = null;
                this.leaking = false;
            }
        }
        int cost = this.room == null || !needsOxygen() ? 0 : oxygenCost(this.room.size());
        boolean works = this.room != null && this.energy.energy() >= this.watts && this.tank.getFluidAmount() >= cost;
        if (works) {
            this.energy.use(this.watts);
            this.tank.drain(cost, IFluidHandler.FluidAction.EXECUTE);
            AirSupplies.of(level).supply(this.worldPosition, this.room, level.getGameTime());
            work(level, this.room);
        } else {
            AirSupplies.of(level).remove(this.worldPosition);
        }
        setLit(level, works);
    }

    private void scan(ServerLevel level) {
        BlockPos front = this.worldPosition.relative(getBlockState().getValue(OxygenVentBlock.FACING));
        LevelChunk chunk = BlockNetworks.loadedChunk(level, front);
        if (chunk == null) {
            return; // unknown: keep the room as it was
        }
        if (chunk.getBlockState(front).isCollisionShapeFullBlock(level, front)) {
            this.blocked = true;
            this.room = null;
            this.leaking = false;
            this.leak = null;
            this.grace = 0;
            return;
        }
        this.blocked = false;
        AirRoom.Result result = AirRoom.find(level, front, most());
        if (result.unknown()) {
            return;
        }
        this.problem = result.closed() ? inspect(level, result.blocks()) : null;
        if (result.closed()) {
            this.room = this.problem == null ? result.blocks() : null;
            this.leaking = false;
            this.leak = null;
            this.grace = 0;
        } else {
            this.leak = result.leak();
            if (this.room != null && !this.leaking) {
                this.leaking = true;
                this.grace = GRACE;
            }
        }
    }

    private void setLit(ServerLevel level, boolean lit) {
        if (getBlockState().getValue(OxygenVentBlock.LIT) != lit) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(OxygenVentBlock.LIT, lit));
        }
    }

    static int oxygenCost(int blocks) {
        return Mth.positiveCeilDiv(blocks, BLOCKS_PER_MB);
    }

    int drawOxygen(int wanted) {
        return this.tank.drain(wanted, IFluidHandler.FluidAction.EXECUTE).getAmount();
    }

    private Component leakText() {
        return this.leak != null
                ? Component.translatable("message.rttc.oxygen_vent.sky", this.leak.getX(), this.leak.getY(), this.leak.getZ())
                : Component.translatable("message.rttc.oxygen_vent.open", most());
    }

    protected Component running(int blocks) {
        return Component.translatable("message.rttc.oxygen_vent.running", blocks);
    }

    @Override
    public Component describe() {
        if (this.level.hasNeighborSignal(this.worldPosition)) {
            return Component.translatable("message.rttc.oxygen_vent.stopped");
        }
        if (this.energy.energy() < this.watts) {
            return Component.translatable("message.rttc.oxygen_vent.no_power", this.watts);
        }
        int cost = this.room == null ? 1 : oxygenCost(this.room.size());
        if (needsOxygen() && this.tank.getFluidAmount() < cost) {
            return Component.translatable("message.rttc.oxygen_vent.no_oxygen");
        }
        if (this.blocked) {
            return Component.translatable("message.rttc.oxygen_vent.blocked");
        }
        if (this.room != null) {
            return this.leaking ? Component.translatable("message.rttc.oxygen_vent.losing", leakText())
                    : running(this.room.size());
        }
        return this.problem != null ? this.problem : leakText();
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.tank);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tank", this.tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tank.readFromNBT(registries, tag.getCompound("tank"));
    }
}
