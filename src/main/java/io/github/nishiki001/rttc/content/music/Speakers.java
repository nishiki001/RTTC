package io.github.nishiki001.rttc.content.music;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;

/** The speakers that play what a phonograph or a sequencer plays. It remembers how far away they are, so that a copy of the whole room has its own. */
final class Speakers {
    /** Something that speakers can be put on. */
    interface Player {
        Speakers speakers();

        /** A new one is there. */
        default void joined(ServerLevel level) {}
    }

    static final int MAX = 16, RANGE = 128;

    private final BlockPos source;
    private final LongArrayList offsets = new LongArrayList();

    Speakers(BlockPos source) {
        this.source = source;
    }

    /** False if it is too far away, or there are enough. */
    boolean add(ServerLevel level, SpeakerBlockEntity speaker) {
        forEach(level, pos -> {}); // forgets those that are gone
        BlockPos pos = speaker.getBlockPos();
        if (this.offsets.size() >= MAX || !pos.closerThan(this.source, RANGE)) {
            return false;
        }
        speaker.listenTo(this.source);
        long offset = pos.subtract(this.source).asLong();
        return this.offsets.contains(offset) || this.offsets.add(offset);
    }

    /** Also those that aren't loaded: whoever is near enough to hear them has them loaded. */
    void forEach(ServerLevel level, Consumer<BlockPos> action) {
        for (int i = this.offsets.size() - 1; i >= 0; i--) {
            BlockPos pos = this.source.offset(BlockPos.of(this.offsets.getLong(i)));
            if (level.isLoaded(pos) && !(level.getBlockEntity(pos) instanceof SpeakerBlockEntity speaker && speaker.listensTo(this.source))) {
                this.offsets.removeLong(i);
            } else {
                action.accept(pos);
            }
        }
    }

    int size() {
        return this.offsets.size();
    }

    void save(CompoundTag tag) {
        tag.putLongArray("speakers", this.offsets.toLongArray());
    }

    void load(CompoundTag tag) {
        this.offsets.clear();
        for (long offset : tag.getLongArray("speakers")) {
            if (this.offsets.size() < MAX) {
                this.offsets.add(offset);
            }
        }
    }
}
