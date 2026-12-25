package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.weight.WeightDrumBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

/** The weight, built from the blocks that are in the drum, and the rope up to it. */
final class WeightDrumRenderer extends MovingPartRenderer<WeightDrumBlockEntity> {
    /** The places in a layer, the middle first, because the rope ends there. */
    private static final int[][] PLACES = {{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, -1}, {1, -1}, {-1, 1}};
    private static final int DEEP = 65, FAR = 128;

    WeightDrumRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(WeightDrumBlockEntity drum, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ItemStack weight = drum.hanging();
        if (!(weight.getItem() instanceof BlockItem item)) {
            return;
        }
        double sunk = drum.sunk(partialTick);
        pose.pushPose();
        pose.translate(0.5, -0.5, 0.5);
        for (double left = sunk; left > 0; left--) {
            if (left < 1) { // 0 is the middle of the piece
                pose.translate(0, (1 - left) / 2, 0);
                pose.scale(1, (float) left, 1);
            }
            draw(LiftCageRenderer.ROPE, pose, buffers, light, overlay);
            pose.translate(0, -1, 0);
        }
        pose.popPose();
        int layers = Mth.positiveCeilDiv(weight.getCount(), PLACES.length);
        int there = LevelRenderer.getLightColor(drum.getLevel(), drum.getBlockPos().below(Mth.floor(sunk) + 1));
        for (int i = 0; i < weight.getCount(); i++) {
            int[] place = PLACES[i % PLACES.length];
            pose.pushPose();
            pose.translate(place[0], -sunk - layers + i / PLACES.length, place[1]);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(item.getBlock().defaultBlockState(), pose, buffers, there, overlay, ModelData.EMPTY, null);
            pose.popPose();
        }
    }

    @Override
    public AABB getRenderBoundingBox(WeightDrumBlockEntity drum) {
        return new AABB(drum.getBlockPos()).inflate(1, 0, 1).expandTowards(0, -DEEP, 0);
    }

    @Override
    public int getViewDistance() {
        return FAR;
    }
}
