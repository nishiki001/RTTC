package io.github.nishiki001.rttc.content.steam;

import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.content.pipe.FluidPipeBlock;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import it.unimi.dsi.fastutil.HashCommon;
import java.util.Locale;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/**
 * Keeps steam under pressure. The fire only burns while there is room for more, so a boiler whose steam nobody uses costs nothing.
 * It makes enough for two users at once; more of them drain it. A {@link LargeBoilerBlockEntity} is as much as several of them.
 */
public class BoilerBlockEntity extends BlockEntity implements Panelled, Reading.Source, Described {
    /** For a boiler of size 1. Steam is counted in ticks of one user. */
    public static final int FULL = 2000, READY = FULL / 2, STEAM_PER_TICK = 2;
    /** One tick of one user as a fluid, in mB. */
    public static final int MB = 5;
    /** Every so many ticks it pushes at most so much steam out of its top. */
    private static final int PUSH_INTERVAL = 10, PUSH = 200;
    /** The fire goes out when it is full and starts again when this much is missing. */
    private static final int REKINDLE = 400;
    public static final int BUCKETS = 4;
    /** So much water for so much steam: a bucket lasts 2.5 minutes of fire. */
    private static final int STEAM_PER_WATER = 60, WATER = 10;

    private static final int COOLING = 4;

    private final int size, coal, warmUp;

    private int steam, burning, boiled;
    /** From 0 to warmUp. A full boiler stays hot without a fire. */
    private int heat;
    /** What a chimney does for it, until when, and percents of a tick that have been saved. */
    private int draught, saved;
    private long drawnUntil;
    private boolean heating = true;
    private boolean pressure; // from READY until it is empty, for all users alike

    public final FluidTank tank;
    /** For pipes. */
    public final IFluidHandler water;
    @Nullable
    private BlockCapabilityCache<IFluidHandler, Direction> above;

    public final CoalBunker fuel = new CoalBunker(this::setChanged);

    public BoilerBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.BOILER.get(), pos, state, 1, 1, 0);
    }

    /** size is how many boilers it is worth, coal how many of them it burns the coal of, warmUp how many ticks of fire it takes until it makes all of its steam. */
    protected BoilerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int size, int coal, int warmUp) {
        super(type, pos, state);
        this.size = size;
        this.coal = coal;
        this.warmUp = warmUp;
        this.tank = new FluidTank(size * BUCKETS * FluidType.BUCKET_VOLUME, f -> f.is(FluidTags.WATER)) {
            @Override
            protected void onContentsChanged() {
                setChanged();
            }
        };
        this.water = TankAccess.fillOnly(this.tank);
    }

    /** Whether nothing is missing of it. Only asked when it has something to do. */
    protected boolean isWhole() {
        return true;
    }

    /** The place above the opening where its steam comes out. */
    protected BlockPos outlet() {
        return this.worldPosition.above();
    }

    /** The small boiler at this place, or null, also if it is so far away that it stands still; never loads anything. */
    @Nullable
    public static BoilerBlockEntity at(ServerLevel level, BlockPos pos) {
        LevelChunk chunk = KineticNetworks.loadedChunk(level, pos);
        return chunk != null && level.shouldTickBlocksAt(pos)
                && chunk.getBlockEntity(pos) instanceof BoilerBlockEntity boiler && boiler.size == 1 ? boiler : null;
    }

    /** Whether it has steam to give. Once empty, it first has to build up pressure again, or too many users would only make it stutter. */
    public boolean hasPressure() {
        return this.pressure;
    }

    /** One tick's worth for one user. */
    public boolean takeSteam() {
        if (!this.pressure) {
            return false;
        }
        this.pressure = --this.steam > 0;
        this.level.blockEntityChanged(this.worldPosition);
        return true;
    }

    /** Steam for a container, at most this many mB, all at once. */
    public int draw(int most) {
        int ticks = this.pressure ? Math.min(this.steam, most / MB) : 0;
        if (ticks > 0) {
            this.steam -= ticks;
            this.pressure = this.steam > 0;
            setChanged();
        }
        return ticks * MB;
    }

    void serverTick() {
        int full = FULL * this.size;
        if (this.steam >= full) {
            this.heating = false;
        } else if (this.steam <= full - REKINDLE * this.size) {
            this.heating = true;
        }
        boolean lit = this.heating && this.tank.getFluidAmount() >= WATER && (this.burning > 0 || hasFuel())
                && isWhole() && (this.burning > 0 || refuel());
        if (lit) {
            this.saved += this.level.getGameTime() < this.drawnUntil ? this.draught : 0;
            if (this.saved < 100) {
                this.burning -= this.coal;
            } else {
                this.saved -= 100;
            }
            this.heat = Math.min(this.warmUp, this.heat + 1);
            int made = STEAM_PER_TICK * this.size;
            if (this.heat < this.warmUp) {
                made = made * this.heat / this.warmUp;
            }
            this.steam = Math.min(full, this.steam + made);
            this.boiled += made;
            if (this.boiled >= STEAM_PER_WATER) {
                this.boiled -= STEAM_PER_WATER;
                this.tank.drain(WATER, IFluidHandler.FluidAction.EXECUTE);
            }
            this.level.blockEntityChanged(this.worldPosition); // saved, but nothing for comparators
        } else if (this.heat > 0 && this.heating && this.level.getGameTime() % COOLING == 0) {
            this.heat--;
            this.level.blockEntityChanged(this.worldPosition);
        }
        this.pressure |= this.steam >= READY * this.size;
        if (this.pressure && Math.floorMod(this.level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), PUSH_INTERVAL) == 0) {
            push((ServerLevel) this.level);
        }
        if (getBlockState().getValue(BoilerBlock.LIT) != lit) {
            this.level.setBlock(this.worldPosition, getBlockState().setValue(BoilerBlock.LIT, lit), Block.UPDATE_ALL);
        }
    }

    /** Into what is on top of it: a pipe or a tank. Tanks only get what is above READY, or they would leave nothing for the engines. */
    private void push(ServerLevel level) {
        BlockPos outlet = outlet();
        if (this.above == null || !this.above.pos().equals(outlet)) {
            this.above = BlockCapabilityCache.create(Capabilities.FluidHandler.BLOCK, level, outlet, Direction.DOWN, () -> !isRemoved(), () -> {});
        }
        IFluidHandler above = this.above.getCapability();
        int most = Math.min(this.steam, PUSH * this.size) * MB, spare = Math.min(most, (this.steam - READY * this.size) * MB);
        if (above == null || above.fill(new FluidStack(ModFluids.STEAM, most), IFluidHandler.FluidAction.SIMULATE) <= 0 || !isWhole()) {
            return;
        }
        int used = above instanceof FluidPipeBlock.Entrance pipe ? pipe.fill(new FluidStack(ModFluids.STEAM, most), IFluidHandler.FluidAction.EXECUTE, false) : 0;
        if (spare > used) {
            used += above.fill(new FluidStack(ModFluids.STEAM, spare - used), IFluidHandler.FluidAction.EXECUTE);
        }
        if (used > 0) {
            this.steam -= Mth.positiveCeilDiv(used, MB);
            this.pressure = this.steam > 0;
            level.blockEntityChanged(this.worldPosition);
        }
    }

    /** From a chimney, for so many ticks: it saves this many percent of its coal. With several only the best counts. */
    void draw(int percent, int ticks) {
        long now = this.level.getGameTime();
        if (now >= this.drawnUntil || percent >= this.draught) {
            this.draught = percent;
            this.drawnUntil = now + ticks;
        }
    }

    /** Whether there is something to burn after what burns now. */
    protected boolean hasFuel() {
        return this.fuel.count() > 0;
    }

    /** Takes some of it and returns for how many ticks a small boiler burns it. */
    protected int burnMore() {
        return this.fuel.burnOne();
    }

    private boolean refuel() {
        this.burning += burnMore();
        return this.burning > 0;
    }

    /** Its pressure. */
    @Override
    public Reading reading() {
        return new Reading(this.steam / (double) (FULL * this.size), describe());
    }

    @Override
    public Component describe() {
        Object[] numbers = {100 * this.steam / (FULL * this.size), String.format(Locale.ROOT, "%.1f", this.tank.getFluidAmount() / (float) FluidType.BUCKET_VOLUME), BUCKETS * this.size,
                this.fuel.count(), this.warmUp == 0 ? 100 : 100 * this.heat / this.warmUp};
        String key = this.tank.getFluidAmount() < WATER ? "no_water" : this.burning <= 0 && !hasFuel() ? "no_fuel" : this.heat < this.warmUp && getBlockState().getValue(BoilerBlock.LIT) ? "warming" : "status";
        return Component.translatable("message.rttc.boiler." + key, numbers);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("fuel", this.fuel.serializeNBT(registries));
        this.tank.writeToNBT(registries, tag);
        tag.putInt("steam", this.steam);
        tag.putInt("burning", this.burning);
        tag.putInt("boiled", this.boiled);
        tag.putInt("heat", this.heat);
        tag.putBoolean("heating", this.heating);
        tag.putBoolean("pressure", this.pressure);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.fuel.deserializeNBT(registries, tag.getCompound("fuel"));
        this.tank.readFromNBT(registries, tag);
        this.steam = tag.getInt("steam");
        this.burning = tag.getInt("burning");
        this.boiled = tag.getInt("boiled");
        this.heat = tag.getInt("heat");
        this.heating = !tag.contains("heating") || tag.getBoolean("heating");
        this.pressure = this.steam >= READY * this.size || this.steam > 0 && tag.getBoolean("pressure");
    }

    @Override
    public void panel(Panel panel) {
        panel.in(this.fuel, 0).tank(this.tank);
        if (this.warmUp > 0) {
            panel.gauge(Panel.Look.HEAT, () -> (double) this.heat / this.warmUp, () -> Component.translatable("gui.rttc.panel.heat", 100 * this.heat / this.warmUp));
        }
        panel.fluid(ModFluids.STEAM, () -> this.steam / (double) (FULL * this.size), () -> Component.translatable("gui.rttc.panel.steam", 100 * this.steam / (FULL * this.size)));
    }
}
