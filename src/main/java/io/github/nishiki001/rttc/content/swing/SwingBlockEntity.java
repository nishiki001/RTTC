package io.github.nishiki001.rttc.content.swing;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only for its renderer, which draws the seat and the ropes. */
public class SwingBlockEntity extends BlockEntity {
    private static final int LOOK = 20;
    private double ropes;
    private long looked = -LOOK;
    @Nullable
    private SwingSeat seat;

    public SwingBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SWING.get(), pos, state);
    }

    /** How long its ropes are, looked at once a second. */
    public double ropes() {
        long now = this.level.getGameTime();
        if (now - this.looked >= LOOK || now < this.looked) {
            this.looked = now;
            this.ropes = SwingBlock.ropes(this.level, this.worldPosition);
        }
        return this.ropes;
    }

    void moves(SwingSeat seat) {
        this.seat = seat;
    }

    /** What moves it, or null while it hangs still. */
    @Nullable
    public SwingSeat seat() {
        if (this.seat != null && this.seat.isRemoved()) {
            this.seat = null;
        }
        return this.seat;
    }
}
