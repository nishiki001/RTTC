package io.github.nishiki001.rttc.content.oil;

import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.Spin;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.Nullable;

/** As strong as a beam engine, but it starts at once. Burns only as much diesel as the machines on its shaft need, and stops with redstone. */
public class DieselEngineBlockEntity extends BlockEntity implements Panelled, KineticMachine, HatchedMultiblock {
    public static final int POWER = 16_000, SPEED = 4;
    /** Diesel at full power, in mB a second. */
    public static final int BURNS = 48;
    /** It starts with so much, so that a trickle doesn't make it start and stop all the time. */
    static final int START = 100;

    public final FluidTank diesel = DieselTank.of(this, 8 * FluidType.BUCKET_VOLUME);
    private final IFluidHandler inlet = TankAccess.fillOnly(this.diesel);
    private final MultiblockWatch watch = new MultiblockWatch(DieselEngineBlock.PATTERN);
    /** On the client. */
    public final Spin spin = new Spin(36);
    private int untilSound;
    private boolean whole, stopped, fuelled;
    private double burnt; // less than a mB, not taken from the tank yet
    private long lastTick;

    public DieselEngineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DIESEL_ENGINE.get(), pos, state);
    }

    @Override
    public int supply() {
        return this.whole && this.fuelled && !this.stopped && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? POWER : 0;
    }

    @Override
    public int speed() {
        return SPEED;
    }

    void clientTick(boolean turning) {
        this.spin.tick(turning);
        this.untilSound = turning ? this.untilSound - 1 : 0;
        if (turning && this.untilSound <= 0) {
            this.untilSound = ModSounds.ENGINE_LASTS;
            Vec3 middle = Vec3.atCenterOf(this.worldPosition.relative(getBlockState().getValue(FacingMachineBlock.FACING).getOpposite(), DieselEngineBlock.LENGTH / 2));
            this.level.playLocalSound(middle.x, middle.y, middle.z, ModSounds.DIESEL_ENGINE.get(), SoundSource.BLOCKS, 1, 1, false);
        }
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        this.lastTick = level.getGameTime();
        this.fuelled = this.diesel.getFluidAmount() >= (this.fuelled ? 1 : START);
        if (!this.fuelled) {
            return;
        }
        this.whole = this.watch.whileRunning(level, this.worldPosition, getBlockState().getValue(FacingMachineBlock.FACING)) == MultiblockPattern.Status.FORMED;
        this.stopped = level.hasNeighborSignal(this.worldPosition);
        KineticNetwork network = supply() == 0 ? null : KineticNetworks.at(level, this.worldPosition);
        if (network != null && network.isTurning() && network.demand() > 0) {
            this.burnt += BURNS / 20.0 * network.demand() / network.supply(); // its part of the work
            int whole = (int) this.burnt;
            if (whole > 0) {
                this.burnt -= whole;
                this.diesel.drain(whole, IFluidHandler.FluidAction.EXECUTE);
            }
        }
    }

    @Nullable
    @Override
    public Component problem() {
        return !this.fuelled ? Component.translatable("message.rttc.diesel_engine.no_fuel") : this.stopped ? Component.translatable("message.rttc.kinetic.signal") : null;
    }

    @Nullable
    @Override
    public Component details() {
        KineticNetwork network = KineticNetworks.at((ServerLevel) this.level, this.worldPosition);
        return network == null || !network.isTurning() ? null : Component.translatable("message.rttc.diesel_engine.running", network.demand(), network.supply(),
                this.diesel.getFluidAmount());
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        BlockPos back = this.worldPosition.relative(getBlockState().getValue(FacingMachineBlock.FACING).getOpposite(), DieselEngineBlock.LENGTH);
        return hatch.equals(back.above()) ? this.inlet : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("diesel", this.diesel.writeToNBT(registries, new CompoundTag()));
        tag.putBoolean("fuelled", this.fuelled);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.diesel.readFromNBT(registries, tag.getCompound("diesel"));
        this.fuelled = tag.getBoolean("fuelled");
    }

    @Override
    public void panel(Panel panel) {
        panel.shaft(this).tank(this.diesel);
    }
}
