package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.content.cannon.SupplyPodBlock;
import io.github.nishiki001.rttc.content.cannon.SupplyPodBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

/** The pod on its way down, glowing, with a trail of fire above it. */
final class SupplyPodRenderer implements BlockEntityRenderer<SupplyPodBlockEntity> {
    private static final int DISTANCE = 256, FIRE = 0xA0FFB040, HEAT = 0x60FF5020, SMOKE = 0x30FF9060;
    /** In blocks: where it begins to be seen, and how long its trail is. */
    private static final float HIGH = 160, TRAIL = 34;

    SupplyPodRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(SupplyPodBlockEntity pod, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float height = pod.height(partialTick);
        BlockState state = pod.getBlockState();
        if (state.getValue(SupplyPodBlock.LANDED) || height > 1) {
            return;
        }
        pose.pushPose();
        pose.translate(0.5, Math.max(0, height) * HIGH, 0.5);
        VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
        Glow.column(0.9F, TRAIL * 0.3F, 0.3F, FIRE, pose, glow);
        Glow.column(0.6F, TRAIL * 0.6F, 0.42F, HEAT, pose, glow);
        Glow.column(-0.1F, 1.4F, 0.62F, HEAT, pose, glow);
        Glow.column(0.6F, TRAIL, 0.25F, SMOKE, pose, glow);
        pose.mulPose(Axis.YP.rotation(height * 3 * Mth.TWO_PI));
        pose.translate(-0.5, 0, -0.5);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state.setValue(SupplyPodBlock.LANDED, true), pose, buffers, LightTexture.FULL_BRIGHT, overlay, ModelData.EMPTY, null);
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(SupplyPodBlockEntity pod) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(SupplyPodBlockEntity pod) {
        return AABB.INFINITE;
    }
}
