package io.github.nishiki001.rttc.content.moon;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Runs only while somebody is near. What it does lasts until the next second. */
public abstract class AuraBlockEntity extends ElectricBlockEntity implements Described {
    /** In blocks. */
    public static final int RADIUS = 8;
    /** Seconds for which it stores power. */
    private static final int STORE = 60;
    private static final int INTERVAL = 20;

    private final int watts, reach;
    public final StorePort port = new StorePort(this, ElectricPort.Role.MACHINE, Voltage.LOW, this.energy, true);

    protected AuraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int watts) {
        this(type, pos, state, watts, RADIUS);
    }

    /** reach is how far around it works. */
    protected AuraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int watts, int reach) {
        super(type, pos, state, new EnergyStore(watts * STORE, watts / 10.0)); // twice what it uses
        this.watts = watts;
        this.reach = reach;
    }

    /** Once a second, while it has power. */
    protected abstract void work(ServerLevel level);

    /** What it does, for so many blocks and so many seconds. */
    protected abstract String running();

    @Override
    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        if (Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            BlockPos pos = this.worldPosition;
            second(level, level.hasNearbyAlivePlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, RADIUS + 4));
        }
    }

    protected void second(ServerLevel level, boolean needed) {
        boolean works = needed && this.energy.energy() >= this.watts;
        if (works) {
            this.energy.use(this.watts);
            work(level);
        }
        if (getBlockState().getValue(AuraBlock.LIT) != works) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(AuraBlock.LIT, works));
        }
    }

    @Override
    public Component describe() {
        return this.energy.energy() < this.watts ? Component.translatable("message.rttc.aura.no_power") : Component.translatable(running(), this.reach, (int) this.energy.energy() / this.watts);
    }
}
