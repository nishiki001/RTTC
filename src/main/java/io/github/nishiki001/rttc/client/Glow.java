package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Shapes of plain light, for a buffer of {@link net.minecraft.client.renderer.RenderType#lightning}. Colours are ARGB. */
final class Glow {
    private Glow() {}

    /** The four sides of an upright column around the origin, width from there to each side. */
    static void column(float bottom, float top, float width, int color, PoseStack pose, VertexConsumer light) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            Vec3 out = Vec3.atLowerCornerOf(side.getNormal()).scale(width), along = Vec3.atLowerCornerOf(side.getClockWise().getNormal()).scale(width);
            strip(out.add(0, bottom, 0), out.add(0, top, 0), along, color, pose, light);
        }
    }

    /** Two flat strips across each other, so that one is seen from every side. */
    static void line(Vec3 from, Vec3 to, double width, int color, PoseStack pose, VertexConsumer light) {
        Vec3 along = to.subtract(from), side = along.cross(Math.abs(along.y) > Math.abs(along.x) ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize().scale(width);
        strip(from, to, side, color, pose, light);
        strip(from, to, side.cross(along.normalize()), color, pose, light);
    }

    /** From both sides, because such light has only one. */
    private static void strip(Vec3 from, Vec3 to, Vec3 side, int color, PoseStack pose, VertexConsumer light) {
        Matrix4f matrix = pose.last().pose();
        Vec3[] corners = {from.add(side), to.add(side), to.subtract(side), from.subtract(side)};
        for (int i = 0; i < 2 * corners.length; i++) {
            Vec3 corner = corners[i < corners.length ? i : 2 * corners.length - 1 - i];
            light.addVertex(matrix, (float) corner.x, (float) corner.y, (float) corner.z).setColor(color);
        }
    }
}
