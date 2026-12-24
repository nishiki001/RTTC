package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.windpower.WindTurbineBlock;
import io.github.nishiki001.rttc.content.windpower.WindTurbineBlockEntity;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Three blades in front of the top of the mast. Only a whole one has them. */
final class WindTurbineRenderer extends MovingPartRenderer<WindTurbineBlockEntity> {
    static final ModelResourceLocation HUB = model("hub");
    /** From the hub outwards, each 2 blocks long. */
    static final List<ModelResourceLocation> BLADE = Stream.of("root", "middle", "tip").map(WindTurbineRenderer::model).toList();
    private static final float FROM_HUB = 0.8F;
    private static final int DISTANCE = 256;

    private static ModelResourceLocation model(String name) {
        return ModelResourceLocation.standalone(RTTC.id("block/wind_turbine_" + name));
    }

    @Override
    protected Direction facing(BlockState state) {
        return state.getValue(WindTurbineBlock.FACING);
    }

    @Override
    public void render(WindTurbineBlockEntity turbine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!turbine.isWhole()) {
            return;
        }
        BlockPos hub = WindTurbineBlock.hub(turbine.getBlockPos(), turbine.size());
        int bright = LevelRenderer.getLightColor(turbine.getLevel(), hub);
        pose.pushPose();
        pose.translate(0, hub.getY() - turbine.getBlockPos().getY(), 0);
        toFront(facing(turbine.getBlockState()), pose);
        pose.mulPose(Axis.ZP.rotationDegrees(turbine.spin.angle(partialTick)));
        draw(HUB, pose, buffers, bright, overlay);
        for (int blade = 0; blade < 3; blade++) {
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees(120 * blade));
            pose.translate(0, FROM_HUB, 0);
            for (ModelResourceLocation part : BLADE) {
                draw(part, pose, buffers, bright, overlay);
                pose.translate(0, 2, 0);
            }
            pose.popPose();
        }
        pose.popPose();
    }

    /** Or the blades would vanish when only the foot is out of sight. */
    @Override
    public boolean shouldRenderOffScreen(WindTurbineBlockEntity turbine) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(WindTurbineBlockEntity turbine) {
        return new AABB(WindTurbineBlock.hub(turbine.getBlockPos(), turbine.size())).inflate(8);
    }
}
