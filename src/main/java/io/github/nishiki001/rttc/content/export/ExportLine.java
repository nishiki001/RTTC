package io.github.nishiki001.rttc.content.export;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidType;

/** One of the goods in an order. Either an item or a fluid; the other one is null. */
public final class ExportLine {
    /** So many different goods are in an order at most. */
    public static final int MOST = 4;
    @Nullable
    public final Item item;
    @Nullable
    public final Fluid fluid;
    /** In pieces or mB. */
    final int count;
    private final int emeralds;
    private int delivered;

    ExportLine(@Nullable Item item, @Nullable Fluid fluid, int count, int emeralds) {
        this.item = item;
        this.fluid = fluid;
        this.count = count;
        this.emeralds = emeralds;
    }

    /** Different ones, at least one that is new at this rank, and no more than one fluid. */
    static List<ExportLine> order(RandomSource random, int rank) {
        List<Choice> all = new ArrayList<>();
        BuiltInRegistries.ITEM.getDataMap(ExportGoods.ITEMS).forEach((key, goods) -> all.add(new Choice(key.location(), goods, new ExportLine(BuiltInRegistries.ITEM.get(key), null, goods.count(), goods.emeralds()))));
        BuiltInRegistries.FLUID.getDataMap(ExportGoods.FLUIDS).forEach((key, goods) -> all.add(new Choice(key.location(), goods,
                new ExportLine(null, BuiltInRegistries.FLUID.get(key), goods.count() * FluidType.BUCKET_VOLUME, goods.emeralds()))));
        all.removeIf(choice -> choice.goods.rank() > rank);
        all.sort(Comparator.comparing(Choice::id));
        List<ExportLine> order = new ArrayList<>();
        add(order, all, random, choice -> choice.goods.rank() == rank);
        for (int i = 1; i < lines(rank); i++) {
            add(order, all, random, choice -> choice.line.fluid == null || order.stream().allMatch(line -> line.fluid == null));
        }
        return order;
    }

    private record Choice(ResourceLocation id, ExportGoods goods, ExportLine line) {}

    private static void add(List<ExportLine> order, List<Choice> all, RandomSource random, Predicate<Choice> fits) {
        List<Choice> choices = all.stream().filter(fits).toList();
        if (!choices.isEmpty()) {
            Choice choice = choices.get(random.nextInt(choices.size()));
            all.remove(choice);
            order.add(choice.line);
        }
    }

    static int lines(int rank) {
        return Math.min(MOST, 2 + rank / 2);
    }

    int missing() {
        return this.count - this.delivered;
    }

    /** Pieces, or buckets that aren't full yet. */
    public int shownMissing() {
        return this.item != null ? missing() : (missing() + FluidType.BUCKET_VOLUME - 1) / FluidType.BUCKET_VOLUME;
    }

    boolean wants(ItemStack stack) {
        return this.item != null && missing() > 0 && ItemStack.isSameItemSameComponents(stack, this.item.getDefaultInstance());
    }

    boolean wants(Fluid fluid) {
        return this.fluid == fluid && missing() > 0;
    }

    void deliver(int amount) {
        this.delivered += amount;
    }

    double part() {
        return (double) this.delivered / this.count;
    }

    /** For what is there. */
    int pay() {
        return (int) (this.emeralds * part());
    }

    /** To show it: a bucket for a fluid. */
    public ItemStack icon() {
        return new ItemStack(this.item != null ? this.item : this.fluid.getBucket());
    }

    Component describe() {
        return this.item != null ? Component.translatable("message.rttc.export_depot.items", this.item.getDescription(), this.delivered, this.count)
                : Component.translatable("message.rttc.export_depot.buckets", this.fluid.getFluidType().getDescription(), this.delivered / FluidType.BUCKET_VOLUME, this.count / FluidType.BUCKET_VOLUME);
    }

    CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        if (this.item != null) {
            tag.putString("item", BuiltInRegistries.ITEM.getKey(this.item).toString());
        } else {
            tag.putString("fluid", BuiltInRegistries.FLUID.getKey(this.fluid).toString());
        }
        tag.putInt("count", this.count);
        tag.putInt("emeralds", this.emeralds);
        tag.putInt("delivered", this.delivered);
        return tag;
    }

    /** Null if the mod that had it is gone. */
    @Nullable
    static ExportLine load(CompoundTag tag) {
        Item item = tag.contains("item") ? BuiltInRegistries.ITEM.getOptional(ResourceLocation.tryParse(tag.getString("item"))).orElse(null) : null;
        Fluid fluid = tag.contains("fluid") ? BuiltInRegistries.FLUID.getOptional(ResourceLocation.tryParse(tag.getString("fluid"))).orElse(null) : null;
        if (item == null && (fluid == null || fluid == Fluids.EMPTY) || tag.getInt("count") <= 0) {
            return null;
        }
        ExportLine line = new ExportLine(item, fluid, tag.getInt("count"), tag.getInt("emeralds"));
        line.delivered = tag.getInt("delivered");
        return line;
    }
}
