package io.github.nishiki001.rttc.content.pipe;

import java.util.Locale;
import java.util.function.Predicate;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.common.Tags;

/** What a {@link SortingCardItem} stands for. The more special ones come first: where several fit, the first one counts. */
public enum Kind implements StringRepresentable {
    ENCHANTED(stack -> stack.isEnchanted() || !stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty()),
    WORN(ItemStack::isDamaged),
    GEAR(ItemStack::isDamageableItem),
    ORES(stack -> stack.is(Tags.Items.ORES) || stack.is(Tags.Items.RAW_MATERIALS)),
    METALS(stack -> stack.is(Tags.Items.INGOTS) || stack.is(Tags.Items.NUGGETS)),
    FOOD(stack -> stack.has(DataComponents.FOOD)),
    PLANTS(stack -> stack.is(Tags.Items.SEEDS) || stack.is(Tags.Items.CROPS) || stack.is(ItemTags.SAPLINGS) || stack.is(ItemTags.FLOWERS)),
    FUEL(stack -> stack.getBurnTime(null) > 0),
    BLOCKS(stack -> stack.getItem() instanceof BlockItem);

    public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);
    public static final StreamCodec<ByteBuf, Kind> STREAM_CODEC = ByteBufCodecs.idMapper(ByIdMap.continuous(Kind::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO), Kind::ordinal);

    private final Predicate<ItemStack> test;

    Kind(Predicate<ItemStack> test) {
        this.test = test;
    }

    public boolean has(ItemStack stack) {
        return !stack.isEmpty() && this.test.test(stack);
    }

    Kind next(int steps) {
        return values()[Math.floorMod(ordinal() + steps, values().length)];
    }

    public Component title() {
        return Component.translatable("kind.rttc." + getSerializedName());
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
