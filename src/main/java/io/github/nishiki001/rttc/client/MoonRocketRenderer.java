package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.moon.MissionControlBlock;
import io.github.nishiki001.rttc.content.moon.MissionControlBlockEntity;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;

/** The rocket: as much of it as has been built, and as high as it has flown. */
final class MoonRocketRenderer extends MovingPartRenderer<MissionControlBlockEntity> {
    /** From the bottom up, each a block high. */
    static final List<ModelResourceLocation> STAGES = Stream.of("engine", "hull", "window", "hull", "nose").map(name -> ModelResourceLocation.standalone(RTTC.id("block/moon_rocket_" + name))).toList();
    private static final int VIEW = 256;

    MoonRocketRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(MissionControlBlockEntity control, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        double height = control.height(partialTick);
        int stages = (int) (control.built() * STAGES.size());
        if (height < 0 || stages == 0) {
            return;
        }
        Direction facing = control.getBlockState().getValue(MissionControlBlock.FACING);
        BlockPos stand = control.getBlockPos().relative(facing.getOpposite(), 2).above();
        int outside = LevelRenderer.getLightColor(control.getLevel(), stand.above((int) Math.min(height, VIEW)));
        pose.pushPose();
        toFront(facing, pose);
        pose.translate(0, 1 + height, 2);
        for (int i = 0; i < stages; i++) {
            draw(STAGES.get(i), pose, buffers, outside, overlay);
            pose.translate(0, 1, 0);
        }
        pose.popPose();
    }

    @Override
    public int getViewDistance() {
        return VIEW;
    }

    @Override
    public boolean shouldRenderOffScreen(MissionControlBlockEntity control) {
        return true; // high above its block
    }

    @Override
    public AABB getRenderBoundingBox(MissionControlBlockEntity control) {
        return new AABB(control.getBlockPos()).inflate(4, 0, 4).expandTowards(0, 2 * VIEW, 0);
    }
}
