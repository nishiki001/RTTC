package io.github.nishiki001.rttc.content.carrier;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** Takes one step a second. It travels along, so what it needs to know is saved before each step. */
public class CarrierMotorBlockEntity extends ElectricBlockEntity implements Described {
    static final int INTERVAL = 20, JOULES = 10; // for each block and step
    /** Between two looks for a signal. */
    private static final int LOOK_INTERVAL = 4;
    private static final int WATTS = 6000, CAPACITY = 20_000;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    private int wait;
    /** Whether it goes back to where it came from without a signal, instead of standing still. */
    private boolean returns;
    /** What the players only see sliding so far. */
    @Nullable
    private Carried sliding;
    /** For the screen, which asks every tick. */
    @Nullable
    private Component description;
    private long describedAt;

    public CarrierMotorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CARRIER_MOTOR.get(), pos, state, new EnergyStore(CAPACITY, WATTS / 20.0));
    }

    @Override
    public void serverTick() {
        if (this.sliding != null && this.wait < INTERVAL - SlidePayload.TICKS) {
            show();
        }
        if (this.wait > 0) {
            this.wait--;
            return;
        }
        Direction way = heading();
        this.wait = way == null ? LOOK_INTERVAL : INTERVAL - 1;
        if (way != null) {
            step((ServerLevel) this.level, way);
        }
    }

    /** Where it wants to go now, or null to stand still. */
    @Nullable
    Direction heading() {
        Direction facing = getBlockState().getValue(CarrierMotorBlock.FACING);
        return this.level.hasNeighborSignal(this.worldPosition) ? facing : this.returns ? facing.getOpposite() : null;
    }

    private Direction nextWay() {
        Direction way = heading();
        return way == null ? getBlockState().getValue(CarrierMotorBlock.FACING) : way;
    }

    /** Returns whether everything has moved. Then this block entity is gone, and another one is at the new place. */
    boolean step(ServerLevel level, Direction way) {
        Carried carried = Carried.find(level, this.worldPosition, way);
        double needs = carried.blocks().size() * JOULES;
        if (carried.obstacle() != null) {
            if (carried.obstacle().at() != null) {
                Vec3 at = Vec3.atCenterOf(carried.obstacle().at());
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 12, 0.4, 0.4, 0.4, 0.05);
            }
            return false;
        }
        if (this.energy.energy() < needs || !carried.isAllowed(level)) {
            return false;
        }
        this.energy.use(needs);
        carried.move(level);
        if (level.getBlockEntity(this.worldPosition.relative(way)) instanceof CarrierMotorBlockEntity moved) {
            moved.sliding = carried;
        }
        level.playSound(null, this.worldPosition.relative(way), SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.7F, 0.5F);
        return true;
    }

    private void show() {
        if (this.sliding != null && this.level instanceof ServerLevel server) {
            this.sliding.show(server);
        }
        this.sliding = null;
    }

    /** Also when another motor moves it on already. */
    @Override
    public void setRemoved() {
        super.setRemoved();
        show();
    }

    @Override
    public Component describe() {
        if (!(this.level instanceof ServerLevel server)) {
            return Component.empty();
        }
        if (this.description == null || server.getGameTime() - this.describedAt >= INTERVAL) {
            this.describedAt = server.getGameTime();
            this.description = look(server);
        }
        return this.description;
    }

    private Component look(ServerLevel level) {
        Carried carried = Carried.find(level, this.worldPosition, nextWay());
        int blocks = carried.blocks().size();
        if (carried.obstacle() != null) {
            return carried.obstacle().text(level);
        }
        return Component.translatable("message.rttc.carrier_motor." + (this.energy.energy() < blocks * JOULES ? "no_power" : "ready"), blocks, blocks * JOULES);
    }

    void comeBack(boolean returns) {
        this.returns = returns;
        this.description = null;
        setChanged();
    }

    void turnAround() {
        this.description = null;
        this.level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(CarrierMotorBlock.FACING, getBlockState().getValue(CarrierMotorBlock.FACING).getOpposite()));
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.button(() -> Component.translatable("message.rttc.carrier_motor.turn"), player -> turnAround());
        panel.button(() -> Component.translatable("message.rttc.carrier_motor." + (this.returns ? "returns" : "stays")), player -> comeBack(!this.returns));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("wait", this.wait);
        tag.putBoolean("returns", this.returns);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.wait = tag.getInt("wait");
        this.returns = tag.getBoolean("returns");
    }
}
