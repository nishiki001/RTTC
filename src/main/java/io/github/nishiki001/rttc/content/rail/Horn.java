package io.github.nishiki001.rttc.content.rail;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.machine.DrivenVehicle;
import io.github.nishiki001.rttc.registry.ModAttachments;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jetbrains.annotations.Nullable;

/** From the client: its player wants to sound the horn of what they ride. Anybody in a train may, not only the driver. */
public record Horn() implements CustomPacketPayload {
    public static final Type<Horn> TYPE = new Type<>(RTTC.id("horn"));
    private static final StreamCodec<ByteBuf, Horn> CODEC = StreamCodec.unit(new Horn());
    /** In ticks. */
    private static final int PAUSE = 30;

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, CODEC, (horn, context) -> sound(context.player()));
    }

    /** Whether there was one, and it was quiet for a while. */
    static boolean sound(Player player) {
        Entity vehicle = player.getVehicle();
        SoundEvent sound = vehicle == null ? null : of(vehicle);
        long now = player.level().getGameTime();
        if (sound == null || now < player.getData(ModAttachments.HORN_AGAIN)) {
            return false;
        }
        player.setData(ModAttachments.HORN_AGAIN, now + PAUSE);
        player.level().playSound(null, vehicle, sound, SoundSource.NEUTRAL, 2, 1);
        if (vehicle instanceof DrivenVehicle driven) {
            driven.onHorn();
        }
        return true;
    }

    @Nullable
    private static SoundEvent of(Entity vehicle) {
        if (vehicle instanceof DrivenVehicle driven) {
            return driven.horn();
        }
        if (vehicle instanceof Locomotive locomotive) {
            return locomotive.horn(); // also without a train
        }
        if (vehicle instanceof AbstractMinecart cart) {
            for (AbstractMinecart part : Trains.trainOf(cart)) {
                if (part instanceof Locomotive locomotive) {
                    return locomotive.horn();
                }
            }
        }
        return null;
    }

    @Override
    public Type<Horn> type() {
        return TYPE;
    }
}
