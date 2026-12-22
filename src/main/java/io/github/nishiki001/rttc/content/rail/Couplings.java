package io.github.nishiki001.rttc.content.rail;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.nishiki001.rttc.registry.ModAttachments;
import io.netty.buffer.ByteBuf;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.vehicle.AbstractMinecart;

/** The carts that hang on the two ends of a cart. Any minecart can have them, also vanilla's and other mods'. */
public record Couplings(Optional<UUID> first, Optional<UUID> second) {
    public static final Couplings NONE = new Couplings(Optional.empty(), Optional.empty());
    public static final Codec<Couplings> CODEC = RecordCodecBuilder.create(i -> i.group(
            UUIDUtil.CODEC.optionalFieldOf("first").forGetter(Couplings::first),
            UUIDUtil.CODEC.optionalFieldOf("second").forGetter(Couplings::second)).apply(i, Couplings::new));
    public static final StreamCodec<ByteBuf, Couplings> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC), Couplings::first,
            ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC), Couplings::second, Couplings::new);

    public static Couplings of(AbstractMinecart cart) {
        return cart.getExistingData(ModAttachments.COUPLINGS).orElse(NONE);
    }

    void save(AbstractMinecart cart) {
        cart.setData(ModAttachments.COUPLINGS, this);
    }

    public boolean has(UUID cart) {
        return isAt(this.first, cart) || isAt(this.second, cart);
    }

    boolean isFull() {
        return this.first.isPresent() && this.second.isPresent();
    }

    public boolean isEmpty() {
        return this.first.isEmpty() && this.second.isEmpty();
    }

    Couplings with(UUID cart) {
        return this.first.isEmpty() ? new Couplings(Optional.of(cart), this.second) : new Couplings(this.first, Optional.of(cart));
    }

    Couplings without(UUID cart) {
        return new Couplings(this.first.filter(c -> !c.equals(cart)), this.second.filter(c -> !c.equals(cart)));
    }

    private static boolean isAt(Optional<UUID> end, UUID cart) {
        return end.isPresent() && end.get().equals(cart);
    }
}
