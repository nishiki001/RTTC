package io.github.nishiki001.rttc.world.classic;

import io.github.nishiki001.rttc.RTTC;
import io.netty.buffer.ByteBuf;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.network.ConfigurationTask;
import net.neoforged.neoforge.network.configuration.ICustomConfigurationTask;
import net.neoforged.neoforge.network.event.RegisterConfigurationTasksEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Sent while a player joins: tells the client whether this is a Classic world, which it can't see itself. The player enters
 * the world once the client has answered with {@link Ready}, so the Classic textures are loaded by then.
 */
public record ClassicWorldPayload(boolean classic) implements CustomPacketPayload {
    public static final Type<ClassicWorldPayload> TYPE = new Type<>(RTTC.id("classic_world"));
    private static final StreamCodec<ByteBuf, ClassicWorldPayload> CODEC =
            ByteBufCodecs.BOOL.map(ClassicWorldPayload::new, ClassicWorldPayload::classic);
    /** Set by the client entry point; runs on the client's main thread and completes when the look is ready. */
    public static Function<Boolean, CompletableFuture<Void>> clientHandler = classic -> CompletableFuture.completedFuture(null);

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("2")
                .configurationToClient(TYPE, CODEC, (payload, context) -> clientHandler.apply(payload.classic())
                        .whenComplete((done, error) -> context.reply(new Ready())))
                .configurationToServer(Ready.TYPE, Ready.CODEC, (payload, context) -> context.finishCurrentTask(Task.TYPE));
    }

    public static void addTask(RegisterConfigurationTasksEvent event) {
        event.register(new Task());
    }

    @Override
    public Type<ClassicWorldPayload> type() {
        return TYPE;
    }

    record Ready() implements CustomPacketPayload {
        static final Type<Ready> TYPE = new Type<>(RTTC.id("classic_world_ready"));
        static final StreamCodec<ByteBuf, Ready> CODEC = StreamCodec.unit(new Ready());

        @Override
        public Type<Ready> type() {
            return TYPE;
        }
    }

    private record Task() implements ICustomConfigurationTask {
        static final ConfigurationTask.Type TYPE = new ConfigurationTask.Type(RTTC.id("classic_world"));

        @Override
        public void run(Consumer<CustomPacketPayload> sender) {
            sender.accept(new ClassicWorldPayload(ClassicWorld.isClassic(ServerLifecycleHooks.getCurrentServer())));
        }

        @Override
        public ConfigurationTask.Type type() {
            return TYPE;
        }
    }
}
