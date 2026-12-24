package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.Bulldozer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

final class BulldozerRenderer extends EntityRenderer<Bulldozer> {
    static final ModelResourceLocation BODY = ModelResourceLocation.standalone(RTTC.id("block/bulldozer_body")), BLADE = ModelResourceLocation.standalone(RTTC.id("block/bulldozer_blade"));
    private static final double SIDE = 0.86, HEIGHT = 0.36, LIFT = 0.45;
    private static final double[] WHEELS = {-0.8, 0, 0.8};

    BulldozerRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.2F;
    }

    @Override
    public void render(Bulldozer dozer, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        MovingPartRenderer.wobble(dozer, partialTick, 10, pose);
        pose.pushPose();
        pose.translate(0, 0.5, 0);
        int colour = dozer.colour().getTextureDiffuseColor();
        MovingPartRenderer.draw(BODY, colour, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.translate(0, LIFT * (1 - dozer.blade(partialTick)), -1); // its model begins there
        MovingPartRenderer.draw(BLADE, colour, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        for (int side = -1; side <= 1; side += 2) {
            for (double at : WHEELS) {
                pose.pushPose();
                pose.translate(side * SIDE, HEIGHT, at);
                pose.mulPose(Axis.XP.rotation(-dozer.wheels(partialTick)));
                MovingPartRenderer.draw(RoadCarRenderer.WHEEL, pose, buffers, light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
        }
        pose.popPose();
        super.render(dozer, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Bulldozer dozer) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
