package io.github.nishiki001.rttc.content.arcade;

import io.github.nishiki001.rttc.RTTC;
import java.util.List;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** What an arcade machine's screen and the server tell each other. Both mean the menu that the player has open. */
public final class ArcadePayloads {
    /** Of the ticks in one message. */
    public static final int MOST_KEYS = 40;

    private ArcadePayloads() {}

    /** To the server: the keys that were down in each tick since the last message, see {@link ArcadeGame}. */
    public record Keys(byte[] keys) implements CustomPacketPayload {
        public static final Type<Keys> TYPE = new Type<>(RTTC.id("arcade_keys"));
        static final StreamCodec<RegistryFriendlyByteBuf, Keys> CODEC = StreamCodec.composite(ByteBufCodecs.byteArray(MOST_KEYS), Keys::keys, Keys::new);

        @Override
        public Type<Keys> type() {
            return TYPE;
        }
    }

    /** To the client: begin this game now. */
    public record Start(int containerId, ArcadeGame.Title title, long seed) implements CustomPacketPayload {
        public static final Type<Start> TYPE = new Type<>(RTTC.id("arcade_start"));
        static final StreamCodec<RegistryFriendlyByteBuf, Start> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Start::containerId,
                ByteBufCodecs.idMapper(i -> ArcadeGame.Title.values()[i], ArcadeGame.Title::ordinal), Start::title, ByteBufCodecs.VAR_LONG, Start::seed, Start::new);

        @Override
        public Type<Start> type() {
            return TYPE;
        }
    }

    /** To the client: the lists of the best, one for each title. */
    public record Best(int containerId, List<List<ArcadeScores.Entry>> best) implements CustomPacketPayload {
        public static final Type<Best> TYPE = new Type<>(RTTC.id("arcade_best"));
        private static final StreamCodec<RegistryFriendlyByteBuf, ArcadeScores.Entry> ENTRY = StreamCodec.composite(UUIDUtil.STREAM_CODEC, ArcadeScores.Entry::player,
                ByteBufCodecs.STRING_UTF8, ArcadeScores.Entry::name, ByteBufCodecs.VAR_INT, ArcadeScores.Entry::score, ArcadeScores.Entry::new);
        static final StreamCodec<RegistryFriendlyByteBuf, Best> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Best::containerId, ENTRY.apply(ByteBufCodecs.list()).apply(ByteBufCodecs.list()), Best::best, Best::new);

        @Override
        public Type<Best> type() {
            return TYPE;
        }
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(Keys.TYPE, Keys.CODEC, (keys, context) -> {
            if (context.player().containerMenu instanceof ArcadeMenu menu) {
                menu.play(keys.keys());
            }
        }).playToClient(Start.TYPE, Start.CODEC, (start, context) -> {
            if (context.player().containerMenu instanceof ArcadeMenu menu && menu.containerId == start.containerId) {
                menu.start(start.title, start.seed);
            }
        }).playToClient(Best.TYPE, Best.CODEC, (best, context) -> {
            if (context.player().containerMenu instanceof ArcadeMenu menu && menu.containerId == best.containerId) {
                menu.setBest(best.best);
            }
        });
    }
}
