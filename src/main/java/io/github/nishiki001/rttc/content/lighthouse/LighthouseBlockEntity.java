package io.github.nishiki001.rttc.content.lighthouse;

import io.github.nishiki001.rttc.content.ward.SpawnWards;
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

/** Shines while it is dark outside and it has power. Looks at both once a second. */
public class LighthouseBlockEntity extends ElectricBlockEntity implements Described {
    public static final int WATTS = 200;
    /** Seconds for which it stores power, and ticks between two looks. */
    private static final int STORE = 60, INTERVAL = 20;

    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);

    public LighthouseBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LIGHTHOUSE.get(), pos, state, new EnergyStore(WATTS * STORE, WATTS / 10.0)); // twice what it uses
    }

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) != 0) {
            return;
        }
        boolean on = !level.isDay() && this.energy.energy() >= WATTS;
        if (on) {
            this.energy.use(WATTS);
            setChanged();
        }
        if (on != isLit()) {
            SpawnWards.LIGHT.set(level, this.worldPosition, on);
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(LighthouseBlock.LIT, on));
        }
    }

    public boolean isLit() {
        return getBlockState().getValue(LighthouseBlock.LIT);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level instanceof ServerLevel && isLit()) {
            SpawnWards.LIGHT.set(this.level, this.worldPosition, true);
        }
    }

    @Override
    public void setRemoved() { // also when the chunk unloads
        if (this.level instanceof ServerLevel) {
            SpawnWards.LIGHT.set(this.level, this.worldPosition, false);
        }
        super.setRemoved();
    }

    @Override
    public Component describe() {
        String is = isLit() ? "on" : this.energy.energy() < WATTS ? "no_power" : "day";
        return Component.translatable("message.rttc.lighthouse." + is, SpawnWards.LIGHT.radius);
    }
}
