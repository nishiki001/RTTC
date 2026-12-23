package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.boat.Steamboat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The hull with everything on it, and a paddle wheel at each side. The models look north. */
public class SteamboatRenderer extends EntityRenderer<Steamboat> {
    static final ModelResourceLocation HULL = ModelResourceLocation.standalone(RTTC.id("block/steamboat_hull"));
    static final ModelResourceLocation WHEEL = ModelResourceLocation.standalone(RTTC.id("block/steamboat_wheel"));
    private static final double WHEEL_SIDE = 0.97, WHEEL_HEIGHT = 0.45;

    SteamboatRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1;
    }

    @Override
    public void render(Steamboat boat, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        float hurt = boat.getHurtTime() - partialTick;
        if (hurt > 0) {
            pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurt) * hurt * Math.max(0, boat.getDamage() - partialTick) / 10 * boat.getHurtDir()));
        }
        pose.pushPose();
        pose.translate(0, 0.5, 0);
        MovingPartRenderer.draw(HULL, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(side * WHEEL_SIDE, WHEEL_HEIGHT, 0);
            pose.mulPose(Axis.XP.rotation(-boat.wheels(partialTick)));
            MovingPartRenderer.draw(WHEEL, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        pose.popPose();
        super.render(boat, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Steamboat boat) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
