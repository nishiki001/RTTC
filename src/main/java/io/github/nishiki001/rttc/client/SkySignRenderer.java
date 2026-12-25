package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.factory.SkySignBlock;
import io.github.nishiki001.rttc.content.factory.SkySignBlockEntity;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** A small airship out of two equal halves with fins on the back one, and glowing letters on both sides. It sways a little in the wind. */
final class SkySignRenderer extends MovingPartRenderer<SkySignBlockEntity> {
    static final ModelResourceLocation ROPE = ModelResourceLocation.standalone(RTTC.id("block/sky_sign_rope")), HULL = ModelResourceLocation.standalone(RTTC.id("block/sky_sign_hull")),
            FINS = ModelResourceLocation.standalone(RTTC.id("block/sky_sign_fins"));
    private static final int DISTANCE = 256, LETTER_HEIGHT = 8;
    /** Of the hull, whose halves are 3 blocks long and have a radius of 22 pixels without it. */
    private static final float SCALE = 2.6F, HALF = 1.5F * SCALE, RADIUS = 22 / 16F * SCALE;
    /** In blocks: a pixel of a letter, and the longest line. */
    private static final float LETTER = 0.28F, WIDEST = 13;
    private static final float DRUM = 7 / 16F;
    private final Font font;

    SkySignRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    protected Direction facing(BlockState state) {
        return state.getValue(SkySignBlock.FACING);
    }

    @Override
    public void render(SkySignBlockEntity sign, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float height = sign.height(partialTick), time = Math.floorMod(sign.getLevel().getGameTime() + sign.getBlockPos().hashCode(), 24000) + partialTick;
        int bright = LevelRenderer.getLightColor(sign.getLevel(), BlockPos.containing(sign.getBlockPos().getCenter().add(0, height + RADIUS, 0)));
        pose.pushPose();
        pose.pushPose();
        pose.translate(0.5, DRUM, 0.5);
        pose.scale(1, height, 1);
        pose.translate(0, 0.5, 0);
        draw(ROPE, pose, buffers, bright, overlay);
        pose.popPose();

        toFront(facing(sign.getBlockState()), pose);
        pose.translate(0, DRUM - 0.5 + height + RADIUS * 0.95F, 0);
        pose.mulPose(Axis.YP.rotationDegrees(90 + 7 * Mth.sin(time * Mth.TWO_PI / 600)));
        pose.mulPose(Axis.XP.rotationDegrees(2 * Mth.sin(time * Mth.TWO_PI / 400)));
        for (int half = 0; half < 2; half++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(half * 180));
            pose.translate(0, 0, -HALF);
            pose.scale(SCALE, SCALE, SCALE);
            draw(HULL, sign.colour().getTextureDiffuseColor(), pose, buffers, bright, overlay);
            if (half == 1) {
                draw(FINS, sign.colour().getTextureDiffuseColor(), pose, buffers, bright, overlay);
            }
            pose.popPose();
        }
        FormattedCharSequence text = Component.literal(sign.text()).getVisualOrderText();
        int width = this.font.width(text);
        float letter = Math.min(LETTER, WIDEST / Math.max(1, width));
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(side * 90));
            pose.translate(0, 0, RADIUS + 0.05);
            pose.scale(letter, -letter, letter);
            this.font.drawInBatch8xOutline(text, (1 - width) / 2F, -LETTER_HEIGHT / 2F, 0xFFFFFFFF, 0xFF202024, pose.last().pose(), buffers, LightTexture.FULL_BRIGHT);
            pose.popPose();
        }
        pose.popPose();
    }

    /** It is far above its block. */
    @Override
    public boolean shouldRenderOffScreen(SkySignBlockEntity sign) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(SkySignBlockEntity sign) {
        return new AABB(sign.getBlockPos()).inflate(2 * HALF, 0, 2 * HALF).expandTowards(0, sign.height(1) + 2 * RADIUS + 1, 0);
    }
}
