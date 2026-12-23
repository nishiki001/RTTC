package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.games.Dart;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

final class DartRenderer extends ArrowRenderer<Dart> {
    private static final ResourceLocation TEXTURE = RTTC.id("textures/entity/dart.png");

    DartRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(Dart dart) {
        return TEXTURE;
    }
}
