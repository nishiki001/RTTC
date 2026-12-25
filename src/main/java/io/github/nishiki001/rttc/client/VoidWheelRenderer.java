package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.voidwheel.VoidWheelBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/** The wheel, and the buckets on their chain: over the wheel, far down, and back. */
final class VoidWheelRenderer extends MovingPartRenderer<VoidWheelBlockEntity> {
    static final ModelResourceLocation RIM = part("rim"), SPOKE = part("spoke"), LINK = part("link"), BUCKET = part("bucket"), LOAD = part("load");
    private static final ModelResourceLocation AXLE = WaterTurbineRenderer.WHEEL.get(2);
    private static final int SPOKES = 8, DISTANCE = 192;
    /** From the axle to the middle of these parts. The chain runs around the rim. */
    private static final float RIM_OUT = 4.5F, SPOKE_OUT = 2.45F, LONGER = 1.3F, CHAIN = 5;
    /** Buckets on a full circle, and their distance along the chain. */
    private static final int AROUND = 16;
    private static final float PITCH = 2 * Mth.PI * CHAIN / AROUND;
    /** Buckets on each side, so that the chain goes down as far as the wheel's block entity says. */
    private static final int DOWN = Math.round((VoidWheelBlockEntity.DEEP - CHAIN) / PITCH);
    private static final float STRAIGHT = DOWN * PITCH, HALF = Mth.PI * CHAIN;

    private static ModelResourceLocation part(String name) {
        return ModelResourceLocation.standalone(RTTC.id("block/void_wheel_" + name));
    }

    @Override
    public void render(VoidWheelBlockEntity wheel, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!wheel.isWhole()) {
            return;
        }
        int bright = LevelRenderer.getLightColor(wheel.getLevel(), wheel.hub());
        float angle = wheel.spin.angle(partialTick);
        pose.pushPose();
        toFront(facing(wheel.getBlockState()), pose);
        pose.translate(0, 0, 3);
        for (int i = 0; i < AROUND; i++) {
            turned(RIM, angle + 360F * i / AROUND, RIM_OUT, 1, i % 2 == 0 ? 1 : 0.997F, pose, buffers, bright, overlay);
        }
        for (int i = 0; i < SPOKES; i++) {
            turned(SPOKE, angle + 360F * i / SPOKES, SPOKE_OUT, LONGER, i % 2 == 0 ? 0.99F : 0.985F, pose, buffers, bright, overlay);
        }
        turned(AXLE, angle, 0, 1, 1, pose, buffers, bright, overlay);
        turned(AXLE, angle + 45, 0, 1, 0.999F, pose, buffers, bright, overlay);
        float moved = angle * Mth.DEG_TO_RAD * CHAIN % PITCH;
        for (int i = 0; i < AROUND + 2 * DOWN; i++) {
            hang(i * PITCH + moved, i % 2 == 0 ? 1 : 0.997F, wheel.isLoaded(), pose, buffers, bright, overlay);
        }
        pose.popPose();
    }

    /** At this place along the chain, from the bottom of the side that comes up. */
    private static void hang(float at, float wide, boolean loaded, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        float turn;
        if (at < STRAIGHT) {
            pose.translate(0, at - STRAIGHT, 0);
            turn = 0;
        } else if (at < STRAIGHT + HALF) {
            turn = (at - STRAIGHT) / CHAIN;
        } else if (at < 2 * STRAIGHT + HALF) {
            pose.translate(0, STRAIGHT + HALF - at, 0);
            turn = Mth.PI;
        } else {
            pose.translate(0, -STRAIGHT, 0);
            turn = Mth.PI + (at - 2 * STRAIGHT - HALF) / CHAIN;
        }
        pose.mulPose(Axis.ZP.rotation(turn));
        pose.translate(CHAIN, 0, 0);
        pose.scale(1, 1, wide);
        draw(LINK, pose, buffers, light, overlay);
        draw(BUCKET, pose, buffers, light, overlay);
        if (loaded && at > STRAIGHT + HALF * 0.75F && at < 2 * STRAIGHT + HALF * 1.15F) {
            draw(LOAD, pose, buffers, light, overlay);
        }
        pose.popPose();
    }

    /** wide is a little different for neighbours, or they would flicker where they overlap. */
    private static void turned(ModelResourceLocation model, float angle, float out, float longer, float wide, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(angle));
        pose.translate(out, 0, 0);
        pose.scale(longer, 1, wide);
        draw(model, pose, buffers, light, overlay);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(VoidWheelBlockEntity wheel) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(VoidWheelBlockEntity wheel) {
        return new AABB(wheel.hub()).inflate(6).expandTowards(0, -VoidWheelBlockEntity.DEEP, 0);
    }
}
