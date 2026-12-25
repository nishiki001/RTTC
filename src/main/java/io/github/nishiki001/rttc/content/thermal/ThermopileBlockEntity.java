package io.github.nishiki001.rttc.content.thermal;

import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.electric.Outlets;
import io.github.nishiki001.rttc.electric.StorePort;
import io.github.nishiki001.rttc.electric.Voltage;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import it.unimi.dsi.fastutil.HashCommon;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

/** Looks at its three pairs of opposite sides. It uses nothing up, so what is around it can serve other thermopiles as well. */
public class ThermopileBlockEntity extends ElectricBlockEntity implements Described {
    /** For a pair, times how hot the one is and how cold the other. */
    static final int WATTS = 8;
    private static final int MOST = 3 * WATTS * 4 * 4, INTERVAL = 100;

    public final StorePort port = new StorePort(this, ElectricPort.Role.SOURCE, Voltage.LOW, this.energy, true);
    private final Outlets outlets = new Outlets(this);
    private int watts;

    public ThermopileBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.THERMOPILE.get(), pos, state, new EnergyStore(2 * MOST, MOST / 20.0));
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (!this.level.isClientSide) {
            look();
        }
    }

    /** When something beside it changes, and now and then because a chunk next to it may only have loaded now. */
    void look() {
        this.watts = 0;
        for (Direction.Axis axis : Direction.Axis.values()) {
            int one = warmth(Direction.get(Direction.AxisDirection.POSITIVE, axis)), other = warmth(Direction.get(Direction.AxisDirection.NEGATIVE, axis));
            this.watts += Math.max(0, -one * other) * WATTS;
        }
    }

    private int warmth(Direction side) {
        BlockPos pos = this.worldPosition.relative(side);
        return this.level.isLoaded(pos) ? Warmth.of(this.level.getBlockState(pos)) : 0;
    }

    int watts() {
        return this.watts;
    }

    @Override
    public void serverTick() {
        if (Math.floorMod(this.level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), INTERVAL) == 0) {
            look();
        }
        if (this.watts > 0) {
            this.energy.add(this.watts / 20.0);
        }
        if (this.energy.energy() > 0) {
            this.outlets.run();
        }
    }

    @Override
    public Component describe() {
        return this.watts > 0 ? Component.translatable("message.rttc.thermopile.running", this.watts) : Component.translatable("message.rttc.thermopile.nothing");
    }
}
