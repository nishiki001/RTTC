package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.content.bank.TerminalMachineBlockEntity;
import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Air under the open sky, as far as the dome reaches. It keeps a minute in reserve, so that nobody dies because a cable broke. */
public class AtmosphereSpireBlockEntity extends TerminalMachineBlockEntity {
    /** In blocks, around the middle of its base. */
    public static final int RADIUS = 48;
    /** In W: what holding it takes. As long as the reserve grows it takes twice that. */
    public static final int HOLDS = 200_000;
    /** In mB, for every second of air. */
    public static final int OXYGEN = 100;
    /** In seconds: the most it keeps, and what it needs before the dome goes up. */
    static final int RESERVE = 60, START = 10;
    /** What the size of the dome comes nearer to its goal in each tick, on the client. */
    private static final float GROWS = 0.03F;

    final SavedTank tank = new SavedTank(this, 16 * FluidType.BUCKET_VOLUME, fluid -> fluid.is(ModFluids.OXYGEN)) {
        @Override
        protected void onContentsChanged() {
            super.onContentsChanged();
            contentsChanged();
        }
    };
    private final IFluidHandler inlet = TankAccess.fillOnly(this.tank);
    private int reserve;
    /** Whether the dome is there. */
    private boolean up;
    private boolean stopped;
    /** On the client. */
    private float size, lastSize;

    public AtmosphereSpireBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ATMOSPHERE_SPIRE.get(), pos, state, AtmosphereSpireBlock.PATTERN, 2 * HOLDS, 0, 0);
    }

    private BlockPos middle() {
        return this.worldPosition.relative(facing().getOpposite(), AtmosphereSpireBlock.TO_MIDDLE);
    }

    int reserve() {
        return this.reserve;
    }

    public boolean isUp() {
        return this.up;
    }

    @Override
    protected boolean lookInside(ServerLevel level) {
        return !this.stopped && this.reserve < RESERVE && this.tank.getFluidAmount() >= OXYGEN;
    }

    @Override
    protected double round() {
        return HOLDS;
    }

    @Override
    protected void finish(ServerLevel level) {
        this.tank.drain(OXYGEN, IFluidHandler.FluidAction.EXECUTE);
        this.reserve++;
        contentsChanged();
    }

    @Override
    protected void always(ServerLevel level, long time) {
        if (time % SECOND == 0) {
            second(level);
        }
    }

    void second(ServerLevel level) {
        boolean stops = level.hasNeighborSignal(this.worldPosition);
        if (stops != this.stopped) {
            this.stopped = stops;
            contentsChanged();
        }
        boolean stays = isWhole() && !this.stopped && this.reserve >= (this.up ? 1 : START);
        if (stays) {
            this.reserve--;
            contentsChanged();
            setChanged();
            AirSupplies.of(level).supply(middle(), RADIUS, level.getGameTime());
        }
        if (stays != this.up) {
            this.up = stays;
            if (!stays) {
                AirSupplies.of(level).remove(middle());
            }
            level.playSound(null, middle(), stays ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 4, 0.6F);
            setChanged();
            show();
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (this.level instanceof ServerLevel server) {
            AirSupplies.of(server).remove(middle());
        }
    }

    public void clientTick() {
        this.lastSize = this.size;
        this.size = Mth.approach(this.size, this.up ? 1 : 0, GROWS);
    }

    /** From 0 to 1. */
    public float size(float partialTick) {
        return Mth.lerp(partialTick, this.lastSize, this.size);
    }

    @Override
    public Component describe() {
        String key = "message.rttc.atmosphere_spire";
        if (this.up) {
            return Component.translatable(key + ".up", RADIUS, this.reserve);
        }
        return this.stopped ? Component.translatable("message.rttc.kinetic.signal") : this.tank.getFluidAmount() < OXYGEN ? Component.translatable(key + ".no_oxygen") : describeWork(key);
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.tank(this.tank).gauge(Panel.Look.ENERGY, () -> (double) this.reserve / RESERVE, () -> Component.translatable("gui.rttc.atmosphere_spire.reserve", this.reserve, RESERVE));
    }

    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return isWall(hatch) ? this.inlet : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tank", this.tank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("reserve", this.reserve);
        tag.putBoolean("up", this.up);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.up = tag.getBoolean("up");
        if (tag.contains("tank")) { // not what is sent to a client
            this.tank.readFromNBT(registries, tag.getCompound("tank"));
            this.reserve = tag.getInt("reserve");
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putBoolean("up", this.up);
        return tag;
    }
}
