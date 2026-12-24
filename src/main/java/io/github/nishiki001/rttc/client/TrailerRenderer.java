package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.Trailer;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

/** The bed with its bar, two wheels, and more and more boxes the fuller it is. */
final class TrailerRenderer extends EntityRenderer<Trailer> {
    static final ModelResourceLocation BODY = ModelResourceLocation.standalone(RTTC.id("block/trailer_body"));
    static final List<ModelResourceLocation> LOADS = Stream.of("block/trailer_load_1", "block/trailer_load_2", "block/trailer_load_3").map(name -> ModelResourceLocation.standalone(RTTC.id(name))).toList();
    /** Eighths of its slots from which each of them shows. */
    private static final int[] FROM = {1, 3, 6};
    private static final double AXLE = 0.3, SIDE = 0.68, BACK = 0.1;

    TrailerRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.8F;
    }

    @Override
    public void render(Trailer trailer, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(trailer, partialTick, 10, pose);
        pose.pushPose();
        pose.translate(0, 0.5, 0);
        MovingPartRenderer.draw(BODY, trailer.colour().getTextureDiffuseColor(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        for (int i = 0; i < FROM.length && trailer.load() >= FROM[i]; i++) {
            MovingPartRenderer.draw(LOADS.get(i), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        }
        pose.popPose();
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(side * SIDE, AXLE, BACK);
            pose.mulPose(Axis.XP.rotation(-trailer.wheels(partialTick)));
            MovingPartRenderer.draw(RoadCarRenderer.WHEEL, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        pose.popPose();
        super.render(trailer, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Trailer trailer) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
