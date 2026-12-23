package io.github.nishiki001.rttc.content.builder;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;

/** What a blueprint knows by itself. The blocks are in a {@link Plan} with this id, which only the server has. */
public record Blueprint(String id, int width, int height, int depth, List<Need> needs, int more) {
    /** So many kinds of blocks are on the list. */
    static final int LISTED = 12;

    public record Need(Item item, int count) {
        static final Codec<Need> CODEC = RecordCodecBuilder.create(i -> i.group(BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(Need::item),
                Codec.INT.fieldOf("count").forGetter(Need::count)).apply(i, Need::new));
        static final StreamCodec<RegistryFriendlyByteBuf, Need> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.registry(Registries.ITEM), Need::item, ByteBufCodecs.VAR_INT, Need::count, Need::new);
    }

    public static final Codec<Blueprint> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.validate(id -> isId(id) ? DataResult.success(id) : DataResult.error(() -> "Not a blueprint: " + id))
                    .fieldOf("id").forGetter(Blueprint::id),
            Codec.INT.fieldOf("width").forGetter(Blueprint::width), Codec.INT.fieldOf("height").forGetter(Blueprint::height), Codec.INT.fieldOf("depth").forGetter(Blueprint::depth),
            Need.CODEC.listOf().fieldOf("needs").forGetter(Blueprint::needs), Codec.INT.fieldOf("more").forGetter(Blueprint::more)).apply(i, Blueprint::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, Blueprint> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Blueprint::id, ByteBufCodecs.VAR_INT, Blueprint::width,
            ByteBufCodecs.VAR_INT, Blueprint::height, ByteBufCodecs.VAR_INT, Blueprint::depth, Need.STREAM_CODEC.apply(ByteBufCodecs.list()), Blueprint::needs, ByteBufCodecs.VAR_INT, Blueprint::more,
            Blueprint::new);

    /** Only letters that are safe in the name of a file. */
    static boolean isId(String id) {
        return id.matches("[0-9a-f-]{1,40}");
    }
}
