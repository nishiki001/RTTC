package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.client.dev.DevShots;
import io.github.nishiki001.rttc.world.classic.ClassicWorldPayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent;

/** Client-only entry point. Never referenced from common code. */
@Mod(value = RTTC.MODID, dist = Dist.CLIENT)
public final class RTTCClient {
    public RTTCClient(IEventBus modBus, ModContainer container) {
        modBus.addListener(ForcedProgrammerArt::onAddPackFinders);
        modBus.addListener(RegisterSpriteSourceTypesEvent.class, e -> e.register(RTTC.id("brighten"), BrightenedTextures.TYPE));
        modBus.addListener(ClassicLook::wrapModels);
        modBus.addListener(ClassicLook::blockColors);
        modBus.addListener(ClassicLook::itemColors);
        ClassicWorldPayload.clientHandler = ClassicLook::setActive;
        DevShots.registerIfRequested(); // dev only, inactive without -Drttc.devshots
    }
}
