package io.github.nishiki001.rttc.content.storage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.ItemStack;

/** One kind of item and how many. A locked crate stays with its kind when nothing is left. The stack is never changed. */
public record CrateContent(ItemStack kind, int count, boolean locked) {
    public static final CrateContent EMPTY = new CrateContent(ItemStack.EMPTY, 0, false);
    public static final Codec<CrateContent> CODEC = RecordCodecBuilder.create(i -> i.group(
            ItemStack.SINGLE_ITEM_CODEC.fieldOf("kind").forGetter(CrateContent::kind),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("count").forGetter(CrateContent::count),
            Codec.BOOL.optionalFieldOf("locked", false).forGetter(CrateContent::locked)).apply(i, CrateContent::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, CrateContent> STREAM_CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC, CrateContent::kind, ByteBufCodecs.VAR_INT, CrateContent::count, ByteBufCodecs.BOOL, CrateContent::locked, CrateContent::new);

    public boolean isEmpty() {
        return this.kind.isEmpty();
    }

    boolean takes(ItemStack stack) {
        return !stack.isEmpty() && (isEmpty() ? stack.canFitInsideContainerItems() : ItemStack.isSameItemSameComponents(this.kind, stack));
    }

    CrateContent with(ItemStack kind, int count) {
        return count == 0 && !this.locked ? EMPTY : new CrateContent(this.kind.isEmpty() ? kind.copyWithCount(1) : this.kind, count, this.locked);
    }

    CrateContent withLock(boolean locked) {
        return this.count == 0 && !locked ? EMPTY : new CrateContent(this.kind, this.count, locked);
    }

    /** Stacks don't compare what they are by themselves. */
    @Override
    public boolean equals(Object other) {
        return other instanceof CrateContent content && this.count == content.count && this.locked == content.locked && ItemStack.matches(this.kind, content.kind);
    }

    @Override
    public int hashCode() {
        return 31 * ItemStack.hashItemAndComponents(this.kind) + this.count;
    }
}
