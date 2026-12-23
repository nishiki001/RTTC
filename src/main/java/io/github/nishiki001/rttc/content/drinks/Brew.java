package io.github.nishiki001.rttc.content.drinks;

import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;
import io.github.nishiki001.rttc.registry.ModItems;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** What a keg makes, out of what, and what that does. */
public enum Brew implements StringRepresentable {
    CIDER(() -> Items.APPLE, 0xD99A2B, 4, new MobEffectInstance(MobEffects.REGENERATION, 300)),
    ALE(() -> Items.WHEAT, 0xB86A1C, 8),
    MEAD(() -> Items.HONEY_BOTTLE, 0xF0B43C, 3, new MobEffectInstance(MobEffects.DAMAGE_BOOST, 2400)),
    MANGO_PUNCH(() -> ModItems.MANGO.get(), 0xFF8A2A, 4, new MobEffectInstance(MobEffects.JUMP, 2400, 1)),
    /** Also comes out again as fire, see {@link BrewItem}. */
    FIREWATER(() -> ModItems.FIRE_PEPPER.get(), 0xD83A14, 1, new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 1200)),
    MOONSHINE(() -> ModItems.MOONBELL.get(), 0xC8D4FF, 1, new MobEffectInstance(MobEffects.JUMP, 1200, 3), new MobEffectInstance(MobEffects.SLOW_FALLING, 1200), new MobEffectInstance(MobEffects.NIGHT_VISION, 1200));

    public static final Codec<Brew> CODEC = StringRepresentable.fromEnum(Brew::values);
    public static final StreamCodec<ByteBuf, Brew> STREAM_CODEC = ByteBufCodecs.idMapper(ByIdMap.continuous(Brew::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO), Brew::ordinal);

    /** Asked for later: the items need this class before they are all there. */
    private final Supplier<? extends Item> ingredient;
    public final int colour, nutrition;
    final List<MobEffectInstance> effects;

    Brew(Supplier<? extends Item> ingredient, int colour, int nutrition, MobEffectInstance... effects) {
        this.ingredient = ingredient;
        this.colour = colour;
        this.nutrition = nutrition;
        this.effects = List.of(effects);
    }

    public Item ingredient() {
        return this.ingredient.get();
    }

    public Component title() {
        return Component.translatable("item.rttc." + getSerializedName());
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
