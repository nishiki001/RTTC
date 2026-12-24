package io.github.nishiki001.rttc.content.gauge;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Calls at dawn, at noon, and at dusk when one can go to bed. At midnight it lets people sleep. */
public class CuckooClockBlockEntity extends BlockEntity {
    /** Ticks between two looks at the time, and at most half a call: the bird is out for one and in for one. */
    static final int STEP = 8;
    static final int CALLS = 3;
    /** Of the day. Vanilla lets people sleep from the last one on. */
    private static final int NOON = 6000, DUSK = 12542, MIDNIGHT = 18000, SILENT = 3;
    /** Of a note block: a third down, as the real bird has it. */
    private static final int HIGH = 21, LOW = 17;
    private static final float VOLUME = 0.7F;

    private int part = -1, calls;

    public CuckooClockBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CUCKOO_CLOCK.get(), pos, state);
    }

    void call(int times) {
        this.calls = Math.max(this.calls, times);
    }

    void serverTick() {
        if (this.level.getGameTime() % STEP == 0) {
            look(this.level.getDayTime());
        }
    }

    /** Every so many ticks. */
    void look(long dayTime) {
        int time = (int) Math.floorMod(dayTime, (long) Level.TICKS_PER_DAY);
        int part = time < NOON ? 0 : time < DUSK ? 1 : time < MIDNIGHT ? 2 : SILENT;
        if (part != this.part) {
            if (this.part >= 0 && part != SILENT) { // not when it has only just begun to look
                call(CALLS);
            }
            this.part = part;
        }
        if (getBlockState().getValue(CuckooClockBlock.OPEN)) {
            note(LOW);
            show(false);
        } else if (this.calls > 0) {
            this.calls--;
            show(true);
            note(HIGH);
        }
    }

    private void show(boolean out) {
        CuckooClockBlock.show(this.level, this.worldPosition, getBlockState().setValue(CuckooClockBlock.OPEN, out));
    }

    private void note(int note) {
        this.level.playSound(null, this.worldPosition, SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.BLOCKS, VOLUME, NoteBlock.getPitchFromNote(note));
    }
}
