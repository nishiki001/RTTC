package io.github.nishiki001.rttc.content.freezer;

import io.github.nishiki001.rttc.RTTC;
import javax.annotation.Nullable;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.datamaps.DataMapType;

/** What an item melts to in the {@link MelterBlockEntity}, and how long that takes. A data map, so that packs can add some. */
public record Melting(Fluid fluid, int amount, int seconds) {
    public static final Codec<Melting> CODEC = RecordCodecBuilder.create(i -> i.group(BuiltInRegistries.FLUID.byNameCodec().fieldOf("fluid").forGetter(Melting::fluid),
            ExtraCodecs.POSITIVE_INT.fieldOf("amount").forGetter(Melting::amount), ExtraCodecs.POSITIVE_INT.fieldOf("seconds").forGetter(Melting::seconds)).apply(i, Melting::new));
    public static final DataMapType<Item, Melting> MAP = DataMapType.builder(RTTC.id("melting"), Registries.ITEM, CODEC).build();

    @Nullable
    static Melting of(ItemStack stack) {
        return stack.getItemHolder().getData(MAP);
    }
}
