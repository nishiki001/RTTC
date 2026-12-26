package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.balloon.HotAirBalloon;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;

/** The basket, and above it the cloth, which glows from inside while the burner is on. */
public class HotAirBalloonRenderer extends EntityRenderer<HotAirBalloon> {
    static final ModelResourceLocation BASKET = ModelResourceLocation.standalone(RTTC.id("block/hot_air_balloon_basket"));
    static final ModelResourceLocation CLOTH = ModelResourceLocation.standalone(RTTC.id("block/hot_air_balloon_cloth"));
    static final ModelResourceLocation FLAME = ModelResourceLocation.standalone(RTTC.id("block/hot_air_balloon_flame"));
    static final ModelResourceLocation ROPES = ModelResourceLocation.standalone(RTTC.id("block/hot_air_balloon_ropes"));
    private static final double CLOTH_HEIGHT = 3.85; // of the middle of its block
    private static final float CLOTH_SIZE = 1.25F;
    private static final double FLAME_HEIGHT = 2;
    private static final int GLOW = 13;

    HotAirBalloonRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.2F;
    }

    @Override
    public void render(HotAirBalloon balloon, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        pose.pushPose();
        MovingPartRenderer.wobble(balloon, partialTick, 40, pose);
        pose.translate(0, 0.5, 0);
        MovingPartRenderer.draw(BASKET, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.pushPose();
        pose.translate(0, 2, 0); // models end two blocks up
        MovingPartRenderer.draw(ROPES, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        if (balloon.isBurning()) { // no particles: they would stay behind, in the pilot's face
            pose.pushPose();
            pose.translate(0, FLAME_HEIGHT - 0.5, 0);
            MovingPartRenderer.draw(FLAME, pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        pose.translate(0, CLOTH_HEIGHT - 0.5, 0);
        pose.scale(CLOTH_SIZE, CLOTH_SIZE, CLOTH_SIZE);
        int glow = balloon.isBurning() ? LightTexture.pack(Math.max(GLOW, LightTexture.block(light)), LightTexture.sky(light)) : light;
        MovingPartRenderer.draw(CLOTH, balloon.colour().getTextureDiffuseColor(), pose, buffers, glow, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(balloon, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(HotAirBalloon balloon) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
