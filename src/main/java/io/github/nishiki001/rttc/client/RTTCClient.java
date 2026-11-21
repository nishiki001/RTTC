package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.client.dev.DevShots;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/** Client-only entry point. Never referenced from common code. */
@Mod(value = RTTC.MODID, dist = Dist.CLIENT)
public final class RTTCClient {
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.WORK_STUMP.get(), WorkStumpRenderer::new);
    }

    public RTTCClient(IEventBus modBus, ModContainer container) {
        modBus.addListener(ForcedProgrammerArt::onAddPackFinders);
        modBus.addListener(RTTCClient::registerRenderers);
        DevShots.registerIfRequested(); // dev only, inactive without -Drttc.devshots
    }
}
