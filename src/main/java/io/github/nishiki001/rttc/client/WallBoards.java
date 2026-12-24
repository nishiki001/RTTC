package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.machine.HangingBlock;
import io.github.nishiki001.rttc.machine.WallBoardBlock;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

/** What all renderers of a {@link WallBoardBlock} do. */
final class WallBoards {
    static final float EDGE = 0.06F;
    /** From the middle of the block to just in front of the board. */
    private static final float FRONT = -0.374F;

    private WallBoards() {}

    /** To the corner at the bottom left of the front. */
    static void toCorner(BlockState state, PoseStack pose) {
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-state.getValue(HangingBlock.FACING).toYRot()));
        pose.translate(-0.5, -0.5, FRONT);
    }

    static void frame(VertexConsumer quads, Matrix4f pose, float wide, float high, int colour, int light) {
        quad(quads, pose, 0, 0, wide, EDGE, 0, colour, light);
        quad(quads, pose, 0, high - EDGE, wide, high, 0, colour, light);
        quad(quads, pose, 0, EDGE, EDGE, high - EDGE, 0, colour, light);
        quad(quads, pose, wide - EDGE, EDGE, wide, high - EDGE, 0, colour, light);
    }

    /** For {@link net.minecraft.client.renderer.RenderType#textBackground()}. */
    static void quad(VertexConsumer quads, Matrix4f pose, float left, float bottom, float right, float top, float layer, int colour, int light) {
        quads.addVertex(pose, left, bottom, layer).setColor(colour).setLight(light);
        quads.addVertex(pose, right, bottom, layer).setColor(colour).setLight(light);
        quads.addVertex(pose, right, top, layer).setColor(colour).setLight(light);
        quads.addVertex(pose, left, top, layer).setColor(colour).setLight(light);
    }

    static AABB bounds(BlockEntity board, @Nullable WallBoardBlock.Size size) {
        AABB one = new AABB(board.getBlockPos());
        return size == null ? one : one.minmax(new AABB(board.getBlockPos().relative(WallBoardBlock.right(board.getBlockState()), size.wide() - 1).above(size.high() - 1)));
    }
}
