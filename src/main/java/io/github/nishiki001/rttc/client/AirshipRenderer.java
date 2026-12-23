package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.balloon.Airship;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** The gondola, the hull out of two equal halves with fins on the back one, and the propellers. */
final class AirshipRenderer extends EntityRenderer<Airship> {
    static final ModelResourceLocation GONDOLA = ModelResourceLocation.standalone(RTTC.id("block/airship_gondola")), HULL = ModelResourceLocation.standalone(RTTC.id("block/airship_hull")),
            FINS = ModelResourceLocation.standalone(RTTC.id("block/airship_fins")), PROPELLER = ModelResourceLocation.standalone(RTTC.id("block/airship_propeller"));
    private static final float SCALE = 1.3F;
    /** Of the middle of the hull, and how far the middle of each half's block is from there. */
    private static final double HULL_HEIGHT = 3.8, HALF = 24 / 16.0 * SCALE;
    private static final double PROPELLER_SIDE = 1.31, PROPELLER_HEIGHT = 0.75, PROPELLER_BACK = 1.6;

    AirshipRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 1.6F;
    }

    /** Down is the key for sprinting, which nobody needs up there. */
    static void onTick(ClientTickEvent.Pre event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.player.getVehicle() instanceof Airship ship) {
            ship.setSinking(minecraft.options.keySprint.isDown());
        }
    }

    @Override
    public void render(Airship ship, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        int colour = ship.colour().getTextureDiffuseColor();
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        float hurt = ship.getHurtTime() - partialTick;
        if (hurt > 0) {
            pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurt) * hurt * Math.max(0, ship.getDamage() - partialTick) / 40 * ship.getHurtDir()));
        }
        pose.pushPose();
        pose.translate(0, 0.5, 0);
        MovingPartRenderer.draw(GONDOLA, pose, buffers, light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(side * PROPELLER_SIDE, PROPELLER_HEIGHT, PROPELLER_BACK);
            pose.mulPose(Axis.ZP.rotation(side * ship.propellers(partialTick)));
            MovingPartRenderer.draw(PROPELLER, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        pose.translate(0, HULL_HEIGHT, 0);
        for (int half = 0; half < 2; half++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(half * 180));
            pose.translate(0, 0, -HALF);
            pose.scale(SCALE, SCALE, SCALE);
            MovingPartRenderer.draw(HULL, colour, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            if (half == 1) {
                MovingPartRenderer.draw(FINS, colour, pose, buffers, light, OverlayTexture.NO_OVERLAY);
            }
            pose.popPose();
        }
        pose.popPose();
        super.render(ship, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(Airship ship) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
