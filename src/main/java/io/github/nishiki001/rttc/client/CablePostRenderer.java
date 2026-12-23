package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.cablecar.CableCarStationBlockEntity;
import io.github.nishiki001.rttc.content.cablecar.CablePostBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Two steel ropes, and the arm of a pylon across them or the wheel of a station. */
final class CablePostRenderer extends RopeRenderer<CablePostBlockEntity> {
    static final ModelResourceLocation ROPE = ModelResourceLocation.standalone(RTTC.id("block/steel_rope")), ARM = ModelResourceLocation.standalone(RTTC.id("block/cable_pylon_arm")),
            WHEEL = ModelResourceLocation.standalone(RTTC.id("block/cable_car_wheel"));

    CablePostRenderer() {
        super(ROPE);
    }

    @Override
    public void render(CablePostBlockEntity post, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        super.render(post, partialTick, pose, buffers, light, overlay);
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        if (post instanceof CableCarStationBlockEntity station) {
            pose.mulPose(Axis.YP.rotationDegrees(station.angle(partialTick)));
            MovingPartRenderer.draw(WHEEL, pose, buffers, light, overlay);
        } else {
            Vec3 across = post.across();
            pose.mulPose(Axis.YP.rotation((float) Math.atan2(-across.z, across.x)));
            MovingPartRenderer.draw(ARM, pose, buffers, light, overlay);
        }
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(CablePostBlockEntity post) {
        return super.getRenderBoundingBox(post).inflate(CablePostBlockEntity.ASIDE);
    }
}
