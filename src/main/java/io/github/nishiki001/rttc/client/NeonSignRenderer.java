package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.factory.NeonSignBlock;
import io.github.nishiki001.rttc.content.factory.NeonSignBlockEntity;
import io.github.nishiki001.rttc.machine.HangingBlock;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FastColor;
import net.minecraft.world.phys.AABB;

/** Letters as high as the block that may reach over its neighbours, with a dimmer edge like glass tubes. */
final class NeonSignRenderer implements BlockEntityRenderer<NeonSignBlockEntity> {
    /** From the middle of the block to just in front of the frame. */
    private static final float FRONT = -0.43F, LETTER = 0.11F, WIDEST = 8;
    private static final int DISTANCE = 128, OFF = 0xFF5A5A5E, OFF_EDGE = 0xFF2A2A2D;
    private static final int LETTER_HEIGHT = 8;
    private final Font font;

    NeonSignRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(NeonSignBlockEntity sign, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        boolean lit = sign.getBlockState().getValue(NeonSignBlock.LIT);
        int colour = 0xFF000000 | sign.colour().getTextColor();
        int width = this.font.width(sign.text());
        float scale = Math.min(LETTER, WIDEST / Math.max(1, width));
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-sign.getBlockState().getValue(HangingBlock.FACING).toYRot()));
        pose.translate(0, 0, FRONT);
        pose.scale(scale, -scale, scale);
        this.font.drawInBatch8xOutline(Component.literal(sign.text()).getVisualOrderText(), (1 - width) / 2F, -LETTER_HEIGHT / 2F, lit ? FastColor.ARGB32.lerp(0.35F, colour, 0xFFFFFFFF) : OFF,
                lit ? FastColor.ARGB32.lerp(0.35F, colour, 0xFF000000) : OFF_EDGE, pose.last().pose(), buffers, lit ? LightTexture.FULL_BRIGHT : light);
        pose.popPose();
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(NeonSignBlockEntity sign) {
        return new AABB(sign.getBlockPos()).inflate(WIDEST / 2, 0, WIDEST / 2);
    }
}
