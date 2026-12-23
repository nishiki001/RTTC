package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.road.RoadCar;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

final class RoadCarRenderer extends EntityRenderer<RoadCar> {
    static final ModelResourceLocation BODY = ModelResourceLocation.standalone(RTTC.id("block/road_car_body")), WHEEL = ModelResourceLocation.standalone(RTTC.id("block/road_car_wheel"));
    private static final double SIDE = 0.68, HEIGHT = 0.3, FRONT = -0.85, REAR = 0.85;

    RoadCarRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.9F;
    }

    @Override
    public void render(RoadCar car, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        float hurt = car.getHurtTime() - partialTick;
        if (hurt > 0) {
            pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurt) * hurt * Math.max(0, car.getDamage() - partialTick) / 10 * car.getHurtDir()));
        }
        pose.pushPose();
        pose.translate(0, 0.5, 0);
        MovingPartRenderer.draw(BODY, car.colour().getTextureDiffuseColor(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        for (int side = -1; side <= 1; side += 2) {
            for (double at : new double[] {FRONT, REAR}) {
                pose.pushPose();
                pose.translate(side * SIDE, HEIGHT, at);
                if (at == FRONT) {
                    pose.mulPose(Axis.YP.rotationDegrees(car.steer(partialTick)));
                }
                pose.mulPose(Axis.XP.rotation(-car.wheels(partialTick)));
                MovingPartRenderer.draw(WHEEL, pose, buffers, light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
        }
        pose.popPose();
        super.render(car, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(RoadCar car) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
