package io.github.nishiki001.rttc.content.gauge;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Strikes six at dawn and in the evening, and twelve at noon and at midnight. */
public class TowerBellBlockEntity extends BlockEntity {
    /** Ticks between two strokes, and between two looks at the time. */
    static final int STROKE = 24;
    private static final int QUARTER = 6, SWINGS = 90, RING = 1;
    /** Heard 160 blocks away. */
    private static final float VOLUME = 10, PITCH = 0.5F, WIDE = 24, FAST = 0.24F;

    private int quarter = -1, strokes, rung;
    /** On the client: when it was struck. */
    private long struck = Long.MIN_VALUE;

    public TowerBellBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TOWER_BELL.get(), pos, state);
    }

    void ring() {
        this.rung++;
        this.level.playSound(null, this.worldPosition, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, VOLUME, PITCH);
        this.level.blockEvent(this.worldPosition, getBlockState().getBlock(), RING, 0);
    }

    /** How often it has rung since it was loaded. */
    int rung() {
        return this.rung;
    }

    /** Somebody has told it to strike the hours, or not to. */
    void startOver() {
        this.quarter = -1;
        this.strokes = 0;
    }

    void serverTick() {
        if (this.level.getGameTime() % STROKE == 0) {
            look((int) StationClockBlock.hours(this.level.getDayTime()));
        }
    }

    /** Every so many ticks, with the hour from 0 to 23. */
    void look(int hour) {
        int quarter = hour / QUARTER;
        if (quarter != this.quarter) {
            this.strokes = this.quarter < 0 ? 0 : strokes(quarter); // it has only just begun to look
            this.quarter = quarter;
        }
        if (this.strokes > 0) {
            this.strokes--;
            ring();
        }
    }

    private static int strokes(int quarter) {
        return quarter % 2 == 0 ? 12 : 6;
    }

    @Override
    public boolean triggerEvent(int id, int value) {
        if (id != RING) {
            return super.triggerEvent(id, value);
        }
        this.struck = this.level.getGameTime();
        return true;
    }

    /** How far it swings, in degrees. */
    public float angle(float partialTick) {
        if (this.struck == Long.MIN_VALUE) {
            return 0;
        }
        float time = this.level.getGameTime() - this.struck + partialTick;
        return time < 0 || time > SWINGS ? 0 : WIDE * Mth.sin(time * FAST) * (1 - time / SWINGS);
    }
}
