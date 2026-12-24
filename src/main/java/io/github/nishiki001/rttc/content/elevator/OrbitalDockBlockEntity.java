package io.github.nishiki001.rttc.content.elevator;

import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.content.teleport.Linkable;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.multiblock.ItemHatchBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Loads and unloads the lanes of its elevator while the tunnel is open, and with a terminal in its floor it asks for power, too. */
public class OrbitalDockBlockEntity extends SkyStationBlockEntity {
    private static final int BEAM = SpaceElevatorBlockEntity.BEAM;

    /** In W, what came in the last second. */
    private int arriving;

    public OrbitalDockBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ORBITAL_DOCK.get(), pos, state, new EnergyStore(4 * BEAM, BEAM / 20.0));
    }

    @Override
    public boolean fits(Linkable other) {
        return other instanceof SpaceElevatorBlockEntity && Planet.of(this.level) != null;
    }

    @Override
    protected boolean run(ServerLevel level) {
        this.arriving = 0;
        SkyLanes.Lane lane = !this.sky || target() == null ? null : SkyLanes.of(level.getServer()).existing(target());
        if (lane == null || !lane.isOpen(level.getGameTime())) {
            return false;
        }
        if (ItemHatchBlockEntity.move(lane.up, this.received, LOAD) + ItemHatchBlockEntity.move(this.sending, lane.down, LOAD) > 0) {
            flash(level);
        }
        double power = lane.takePower();
        if (power > 0) {
            this.energy.add(power);
            this.arriving = (int) power;
            setChanged();
        }
        lane.want(terminals() == 0 ? 0 : this.energy.capacity() - this.energy.energy());
        return true;
    }

    @Override
    public ElectricPort.Role terminalRole() {
        return ElectricPort.Role.SOURCE;
    }

    @Override
    public double mostThroughTerminals() {
        return BEAM / 20.0;
    }

    @Override
    public Component describe() {
        return Component.translatable("message.rttc.orbital_dock." + (target() == null ? Planet.of(this.level) == null ? "not_here" : "not_linked" : !this.whole ? "incomplete"
                : !this.sky ? "no_sky" : getBlockState().getValue(SkyStationBlock.LIT) ? this.arriving > 0 ? "power" : "open" : "closed"), this.arriving / 1000);
    }
}
