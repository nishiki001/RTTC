package io.github.nishiki001.rttc.content.electric;

import io.github.nishiki001.rttc.network.BlockNetwork;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Solar and moon panels that touch each other. The panels do nothing by themselves: the inverters at the field ask what it makes. */
public final class SolarField extends BlockNetwork {
    static final int INTERVAL = 40;

    private final Set<BlockPos> inverters = new HashSet<>();
    private double watts;
    private long lookAt;

    SolarField(SolarFields owner, ServerLevel level) {
        super(owner, level);
    }

    /** Nothing connects through the glass on top. */
    static boolean connects(Direction side) {
        return side != Direction.UP;
    }

    @Override
    protected boolean connects(BlockState part, Direction side) {
        return connects(side);
    }

    @Override
    protected void foundEnd(BlockPos pos, BlockState part, Direction side) {
        BlockPos end = pos.relative(side);
        BlockState there = loadedState(end);
        if (there.is(ModBlocks.INVERTER) && InverterBlock.takes(there, side.getOpposite())) {
            this.inverters.add(end);
        }
    }

    public boolean hasInverter() {
        return !this.inverters.isEmpty();
    }

    /** What each of its inverters gets, in W. Looks at the sky now and then. */
    double share() {
        if (!isValid() || isTooLong() || this.inverters.isEmpty()) {
            return 0;
        }
        long now = this.level.getGameTime();
        if (now >= this.lookAt) {
            this.lookAt = now + INTERVAL;
            this.watts = 0;
            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            for (int i = 0; i < this.parts.size(); i++) {
                BlockState state = loadedState(pos.set(this.parts.getLong(i)));
                this.watts += state != null && state.getBlock() instanceof SolarPanelBlock panel ? panel.watts(this.level, pos) : 0;
            }
        }
        return this.watts / this.inverters.size();
    }
}
