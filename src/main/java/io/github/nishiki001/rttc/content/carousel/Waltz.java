package io.github.nishiki001.rttc.content.carousel;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.phys.Vec3;

/** What a carousel plays: our own little tune in G, 16 bars of six quavers. Notes are those of a note block. */
final class Waltz {
    /** Ticks for a quaver. */
    static final int STEP = 4;
    private static final int REST = -1, BAR = 6;
    private static final int[] TUNE = {
        17, REST, 20, REST, 17, REST, 13, REST, 15, REST, 17, REST, 18, REST, 22, REST, 18, REST, 15, REST, 17, REST, 18, REST,
        15, REST, 12, REST, 15, REST, 18, REST, 17, REST, 15, REST, 17, REST, 13, REST, 8, REST, 13, REST, REST, REST, REST, REST,
        20, REST, 20, 22, 20, 17, 17, REST, REST, REST, 13, REST, 22, REST, 22, 20, 18, 15, 18, REST, REST, REST, REST, REST,
        20, REST, 18, REST, 15, REST, 12, REST, 15, REST, 18, REST, 17, REST, 15, REST, 12, REST, 13, REST, REST, REST, REST, REST};
    static final int LENGTH = TUNE.length;
    private static final int[] G = {1, 5, 8}, C = {6, 10, 13}, D = {8, 12, 15};
    /** One chord a bar. */
    private static final int[][] CHORDS = {G, G, C, D, D, D, G, G, G, G, C, C, D, D, D, G};

    private Waltz() {}

    static void play(ServerLevel level, Vec3 at, int step) {
        if (TUNE[step] != REST) {
            note(level, at, SoundEvents.NOTE_BLOCK_FLUTE, TUNE[step], 0.8F);
        }
        int[] chord = CHORDS[step / BAR];
        if (step % BAR == 0) {
            note(level, at, SoundEvents.NOTE_BLOCK_BASS, chord[0], 0.7F);
        } else if (step % 2 == 0) {
            note(level, at, SoundEvents.NOTE_BLOCK_HARP, chord[1], 0.35F);
            note(level, at, SoundEvents.NOTE_BLOCK_HARP, chord[2], 0.35F);
        }
    }

    private static void note(ServerLevel level, Vec3 at, Holder<SoundEvent> instrument, int note, float volume) {
        level.playSeededSound(null, at.x, at.y, at.z, instrument, SoundSource.RECORDS, volume, NoteBlock.getPitchFromNote(note), 0);
    }
}
