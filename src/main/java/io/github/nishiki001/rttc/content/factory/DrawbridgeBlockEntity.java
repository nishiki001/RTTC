package io.github.nishiki001.rttc.content.factory;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** At the axle, only there for the deck that swings. */
public class DrawbridgeBlockEntity extends BlockEntity {
    /** From where it began to swing, and when; 1 is up. */
    private float from;
    private long since = Long.MIN_VALUE;

    public DrawbridgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DRAWBRIDGE.get(), pos, state);
    }

    @SuppressWarnings("deprecation") // the only place that hears of a new state on both sides
    @Override
    public void setBlockState(BlockState state) {
        if (this.level != null && state.getValue(GateBlock.OPEN) != getBlockState().getValue(GateBlock.OPEN)) {
            this.from = up(0);
            this.since = this.level.getGameTime();
        }
        super.setBlockState(state);
    }

    /** 0 is down, 1 is up. */
    public float up(float partialTick) {
        float goal = getBlockState().getValue(GateBlock.OPEN) ? 1 : 0;
        if (this.since == Long.MIN_VALUE) {
            return goal;
        }
        float done = Mth.clamp((this.level.getGameTime() - this.since + partialTick) / DrawbridgeBlock.TIME, 0, 1);
        return Mth.lerp(done * done * (3 - 2 * done), this.from, goal);
    }
}
