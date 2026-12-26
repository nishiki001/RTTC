package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.kinetic.DirectionalMachineBlock;
import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Like a steam engine it uses only as much as the machines on the shaft need. */
public class MotorBlockEntity extends ElectricBlockEntity implements KineticMachine {
    public static final int POWER = 1000, SPEED = 4;
    /** With all of its power in use: a fifth of it gets lost. */
    public static final int WATTS = POWER * SPEED * 5 / 4;

    private final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);
    private boolean running;
    private long lastTick = -100;

    public MotorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MOTOR.get(), pos, state, new EnergyStore(WATTS * 2, WATTS / 10.0));
    }

    @Nullable
    public ElectricPort port(@Nullable Direction side) {
        return side == getBlockState().getValue(DirectionalMachineBlock.FACING) ? null : this.port;
    }

    @Override
    public int supply() {
        return this.running && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? POWER : 0;
    }

    @Override
    public int speed() {
        return SPEED;
    }

    @Nullable
    @Override
    public Component problem() {
        return this.running ? null : Component.translatable("message.rttc.motor.empty");
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        this.lastTick = level.getGameTime();
        this.running = this.energy.energy() >= (this.running ? WATTS / 20.0 : this.energy.capacity() / 2); // or it would stutter
        KineticNetwork network = KineticNetworks.at(level, this.worldPosition);
        if (network != null && network.isTurning() && this.running && network.demand() > 0) { // asking it also stops the shafts
            this.energy.use(WATTS / 20.0 * network.demand() / network.supply()); // its part of the work
            level.blockEntityChanged(this.worldPosition);
        }
    }

    @Override
    public void panel(Panel panel) {
        super.panel(panel);
        panel.shaft(this);
    }
}
