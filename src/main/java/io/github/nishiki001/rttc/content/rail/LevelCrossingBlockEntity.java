package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only there for the arm that moves. */
public class LevelCrossingBlockEntity extends BlockEntity {
    /** How far the arm comes down in a tick, 1 being all the way. */
    private static final float SPEED = 1 / 30F;
    private float before = -1, down = -1;

    public LevelCrossingBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LEVEL_CROSSING.get(), pos, state);
    }

    public boolean isClosed() {
        return getBlockState().getValue(LevelCrossingBlock.CLOSED) > 0;
    }

    void clientTick() {
        float goal = isClosed() ? 1 : 0;
        if (this.down < 0) {
            this.down = goal; // it has just come into view
        }
        this.before = this.down;
        this.down = Mth.approach(this.down, goal, SPEED);
    }

    /** 0 is up, 1 is down. */
    public float down(float partialTick) {
        return this.down < 0 ? isClosed() ? 1 : 0 : Mth.lerp(partialTick, this.before, this.down);
    }
}
