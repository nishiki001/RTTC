package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.bees.CentrifugeBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.ItemStack;

/** The frames that turn behind the glass, with the combs in them: whatever item it is, cut out of the middle of its picture. */
final class CentrifugeRenderer extends MovingPartRenderer<CentrifugeBlockEntity> {
    static final ModelResourceLocation FRAME = ModelResourceLocation.standalone(RTTC.id("block/centrifuge_frame"));
    /** The opening of the frame in the model, from the middle of the block. */
    private static final float INNER = 1.5F / 16, OUTER = 4.75F / 16, BOTTOM = -3 / 16F, TOP = 5 / 16F, THICK = 0.25F / 16;
    private static final float U0 = 5 / 16F, U1 = 8.25F / 16, V0 = 4 / 16F, V1 = 12 / 16F;

    CentrifugeRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(CentrifugeBlockEntity centrifuge, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ItemStack combs = centrifuge.shown();
        TextureAtlasSprite comb = combs.isEmpty() ? null : Minecraft.getInstance().getItemRenderer().getModel(combs, centrifuge.getLevel(), null, 0).getParticleIcon();
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-centrifuge.angle(partialTick)));
        for (int i = 0; i < CentrifugeBlockEntity.FRAMES; i++) {
            draw(FRAME, pose, buffers, light, overlay);
            if (i < combs.getCount()) {
                VertexConsumer buffer = buffers.getBuffer(Sheets.cutoutBlockSheet());
                comb(pose, buffer, comb, THICK, light, overlay);
                comb(pose, buffer, comb, -THICK, light, overlay);
            }
            pose.mulPose(Axis.YP.rotationDegrees(360F / CentrifugeBlockEntity.FRAMES));
        }
        pose.popPose();
    }

    /** One side of it; the sign of z is where it looks. */
    private static void comb(PoseStack pose, VertexConsumer buffer, TextureAtlasSprite sprite, float z, int light, int overlay) {
        float[][] corners = {{INNER, BOTTOM, U0, V1}, {OUTER, BOTTOM, U1, V1}, {OUTER, TOP, U1, V0}, {INNER, TOP, U0, V0}};
        for (int i = 0; i < corners.length; i++) {
            float[] c = corners[z > 0 ? i : corners.length - 1 - i];
            buffer.addVertex(pose.last(), c[0], c[1], z).setColor(0xFFFFFFFF).setUv(sprite.getU(c[2]), sprite.getV(c[3])).setOverlay(overlay).setLight(light)
                    .setNormal(pose.last(), 0, 0, Math.signum(z));
        }
    }
}
