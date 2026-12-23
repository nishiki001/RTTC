package io.github.nishiki001.rttc.content.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.Locale;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;

/** One kind of item and how many. The stack is never changed. */
public record CrateContent(ItemStack kind, int count, Mode mode) {
    /** What a crate does with its kind. Sneaking players go through them one after the other. */
    public enum Mode implements StringRepresentable {
        /** Forgets it when nothing is left. */
        CONTENT,
        LOCKED,
        /** Locked, and burns what machines bring when it is full, so that they never stand still. */
        BURNS;

        static final Codec<Mode> CODEC = StringRepresentable.fromEnum(Mode::values);
        static final StreamCodec<ByteBuf, Mode> STREAM_CODEC = ByteBufCodecs.idMapper(ByIdMap.continuous(Mode::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO), Mode::ordinal);

        Mode next() {
            return values()[(ordinal() + 1) % values().length];
        }

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final CrateContent EMPTY = new CrateContent(ItemStack.EMPTY, 0, Mode.CONTENT);
    public static final Codec<CrateContent> CODEC = RecordCodecBuilder.create(i -> i.group(
            ItemStack.SINGLE_ITEM_CODEC.fieldOf("kind").forGetter(CrateContent::kind),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("count").forGetter(CrateContent::count),
            Mode.CODEC.optionalFieldOf("mode", Mode.CONTENT).forGetter(CrateContent::mode)).apply(i, CrateContent::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, CrateContent> STREAM_CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC, CrateContent::kind, ByteBufCodecs.VAR_INT, CrateContent::count, Mode.STREAM_CODEC, CrateContent::mode, CrateContent::new);

    public boolean isEmpty() {
        return this.kind.isEmpty();
    }

    boolean takes(ItemStack stack) {
        return !stack.isEmpty() && (isEmpty() ? stack.canFitInsideContainerItems() : ItemStack.isSameItemSameComponents(this.kind, stack));
    }

    CrateContent with(ItemStack kind, int count) {
        return count == 0 && this.mode == Mode.CONTENT ? EMPTY : new CrateContent(this.kind.isEmpty() ? kind.copyWithCount(1) : this.kind, count, this.mode);
    }

    CrateContent with(Mode mode) {
        return this.count == 0 && mode == Mode.CONTENT ? EMPTY : new CrateContent(this.kind, this.count, mode);
    }

    /** Stacks don't compare what they are by themselves. */
    @Override
    public boolean equals(Object other) {
        return other instanceof CrateContent content && this.count == content.count && this.mode == content.mode && ItemStack.matches(this.kind, content.kind);
    }

    @Override
    public int hashCode() {
        return 31 * ItemStack.hashItemAndComponents(this.kind) + this.count;
    }
}
