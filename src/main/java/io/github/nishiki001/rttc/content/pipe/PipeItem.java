package io.github.nishiki001.rttc.content.pipe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** A stack on its way through one pipe: from a side to the middle, and from there to another side. */
public final class PipeItem {
    /** A multiple of every {@link PipeMaterial#speed}. */
    public static final int MIDDLE = 10, END = 20;

    ItemStack stack;
    /** The side it came in at. */
    Direction from;
    /** Where it goes, or null if there is no way: then it waits in the middle. */
    @Nullable
    Direction to;
    int progress;
    /** How often it had to turn round, in all pipes together. Each time it waits longer. */
    int turns;
    /** The {@link StationPipeBlock} that it is meant for, or null if it goes wherever there is room. */
    @Nullable
    BlockPos goal;
    /** The inventory at {@link #from} had no room for it, so it may try that one again. */
    boolean refused;

    PipeItem(ItemStack stack, Direction from, int turns) {
        this.stack = stack;
        this.from = from;
        this.turns = turns;
    }

    public ItemStack stack() {
        return this.stack;
    }

    private int stop() {
        return this.to == null || this.progress < MIDDLE ? MIDDLE : END;
    }

    /** One tick; always stops in the middle, where it may get another way. */
    void advance(int speed) {
        this.progress = Math.min(stop(), this.progress + speed);
    }

    /** The side it is closer to, for the renderer. */
    public Direction side() {
        return this.to == null || this.progress < MIDDLE ? this.from : this.to;
    }

    /** How far it is from the middle, from 0 to 1, for the renderer. */
    public float distance(int speed, float partialTick) {
        float at = Math.min(stop(), this.progress + speed * partialTick);
        return Math.abs(at - MIDDLE) / MIDDLE;
    }

    CompoundTag save(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put("stack", this.stack.save(registries));
        tag.putByte("from", (byte) this.from.get3DDataValue());
        tag.putByte("to", (byte) (this.to == null ? -1 : this.to.get3DDataValue()));
        tag.putByte("progress", (byte) this.progress);
        tag.putInt("turns", this.turns);
        tag.putBoolean("refused", this.refused);
        if (this.goal != null) {
            tag.putLong("goal", this.goal.asLong());
        }
        return tag;
    }

    static PipeItem load(ItemStack stack, CompoundTag tag) {
        PipeItem item = new PipeItem(stack, Direction.from3DDataValue(tag.getByte("from")), tag.getInt("turns"));
        item.to = tag.getByte("to") < 0 ? null : Direction.from3DDataValue(tag.getByte("to"));
        item.progress = tag.getByte("progress");
        item.refused = tag.getBoolean("refused");
        item.goal = tag.contains("goal") ? BlockPos.of(tag.getLong("goal")) : null;
        return item;
    }
}
