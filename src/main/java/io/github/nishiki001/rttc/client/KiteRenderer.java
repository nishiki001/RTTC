package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.balloon.Kite;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Looks down at whoever holds it, with a tail that waves. Vanilla draws the string. */
final class KiteRenderer extends EntityRenderer<Kite> {
    static final ModelResourceLocation KITE = ModelResourceLocation.standalone(RTTC.id("block/kite")), BOW = ModelResourceLocation.standalone(RTTC.id("block/kite_bow"));
    private static final int BOWS = 5;

    KiteRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(Kite kite, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        Entity holder = kite.getLeashHolder();
        Vec3 way = holder == null ? Vec3.ZERO : holder.getPosition(partialTick).subtract(kite.getPosition(partialTick));
        float age = kite.tickCount + partialTick;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotation((float) Mth.atan2(way.x, way.z)));
        pose.pushPose();
        pose.mulPose(Axis.XP.rotationDegrees(35));
        pose.mulPose(Axis.ZP.rotationDegrees(8 * Mth.sin(age / 9)));
        pose.scale(1.25F, 1.25F, 1.25F);
        glow(pose);
        MovingPartRenderer.draw(KITE, kite.colour(), pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        for (int i = 1; i <= BOWS; i++) { // away from the holder, more and more
            pose.pushPose();
            pose.translate(0.05F * i * Mth.sin(age / 7 - i * 0.8F), -0.5F - 0.24F * i, -0.35F - 0.16F * i);
            pose.mulPose(Axis.ZP.rotationDegrees(25 * Mth.sin(age / 7 - i)));
            glow(pose);
            MovingPartRenderer.draw(BOW, i % 2 == 0 ? kite.colour() : 0xFFF0F0F0, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        pose.popPose();
        super.render(kite, yaw, partialTick, pose, buffers, light);
    }

    /** The sky shines through the cloth: the side that one sees from below is lit like one that looks up. */
    private static void glow(PoseStack pose) {
        pose.last().normal().rotationX(-Mth.HALF_PI);
    }

    @Override
    public ResourceLocation getTextureLocation(Kite kite) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
