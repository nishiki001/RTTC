package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Runs only while somebody is near. */
public class LifeSupportBlockEntity extends ElectricBlockEntity implements Described {
    public static final int WATTS = 300;
    /** Seconds for which it stores power. */
    private static final int STORE = 60;
    private static final int INTERVAL = 20;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);

    public LifeSupportBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LIFE_SUPPORT.get(), pos, state, new EnergyStore(WATTS * STORE, WATTS / 10.0));
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            BlockPos pos = this.worldPosition;
            second(level, level.hasNearbyAlivePlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, AirSupplies.RADIUS + 4));
        }
    }

    void second(ServerLevel level, boolean needed) {
        boolean works = needed && this.energy.energy() >= WATTS;
        if (works) {
            this.energy.use(WATTS);
            AirSupplies.of(level).supply(this.worldPosition, level.getGameTime());
        }
        if (getBlockState().getValue(LifeSupportBlock.LIT) != works) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(LifeSupportBlock.LIT, works));
        }
    }

    @Override
    public Component describe() {
        return this.energy.energy() < WATTS ? Component.translatable("message.rttc.life_support.no_power") : Component.translatable("message.rttc.life_support.running", AirSupplies.RADIUS, (int) this.energy.energy() / WATTS);
    }
}
