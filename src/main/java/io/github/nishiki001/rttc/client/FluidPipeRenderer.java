package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.pipe.FluidPipeBlock;
import io.github.nishiki001.rttc.content.pipe.FluidPipeBlockEntity;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;

/** What flows through a pipe, behind the holes in its walls. */
public final class FluidPipeRenderer implements BlockEntityRenderer<FluidPipeBlockEntity> {
    private static final double FROM = 4.5 / 16, TO = 1 - FROM;
    private static final float DENSITY = 0.6F;
    private static final AABB MIDDLE = new AABB(FROM, FROM, FROM, TO, TO, TO);
    private static final Map<Direction, AABB> ARMS = new EnumMap<>(Direction.class);

    static {
        for (Direction side : Direction.values()) { // from the middle to the edge of the block
            AABB arm = MIDDLE.move(side.getStepX() * (TO - FROM), side.getStepY() * (TO - FROM), side.getStepZ() * (TO - FROM));
            ARMS.put(side, arm.intersect(new AABB(0, 0, 0, 1, 1, 1)));
        }
    }

    public FluidPipeRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(FluidPipeBlockEntity pipe, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        FluidStack fluid = pipe.shown();
        if (fluid.isEmpty()) {
            return;
        }
        BlockState state = pipe.getBlockState();
        TankRenderer.Paint paint = TankRenderer.Paint.of(fluid, DENSITY, buffers, light);
        for (Direction side : Direction.values()) {
            if (!FluidPipeBlock.isConnected(state, side)) {
                paint.face(pose.last(), side, MIDDLE);
                continue;
            }
            AABB arm = ARMS.get(side);
            for (Direction face : Direction.values()) {
                if (face.getAxis() != side.getAxis()) {
                    paint.face(pose.last(), face, arm);
                }
            }
        }
    }
}
