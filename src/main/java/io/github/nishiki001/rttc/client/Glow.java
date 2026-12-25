package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Shapes of plain light, for a buffer of {@link #CLEAR} or {@link RenderType#lightning}. Colours are ARGB. */
final class Glow extends RenderStateShard {
    /** Like lightning, but it doesn't hide what is drawn after it inside or behind it, and the haze in the distance doesn't swallow it. */
    static final RenderType CLEAR = RenderType.create("rttc_glow", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, RenderType.TRANSIENT_BUFFER_SIZE,
            RenderType.CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(LIGHTNING_TRANSPARENCY).setWriteMaskState(COLOR_WRITE).createCompositeState(false));

    private Glow() {
        super(null, null, null);
    }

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

    /** An electric arc with so many bends, each up to wild away from the straight line. */
    static void arc(Vec3 from, Vec3 to, int bends, double wild, int core, int around, RandomSource random, PoseStack pose, VertexConsumer light) {
        Vec3 at = from;
        for (int i = 1; i <= bends; i++) {
            Vec3 next = from.lerp(to, i / (double) bends);
            if (i < bends) {
                next = next.add(spread(random, wild), 0, spread(random, wild));
            }
            line(at, next, 0.025, core, pose, light);
            line(at, next, 0.08, around, pose, light);
            at = next;
        }
    }

    static double spread(RandomSource random, double most) {
        return (random.nextDouble() * 2 - 1) * most;
    }

    /** Four sides from the origin that get wider and paler. way is level and 1 long. Each side is seen from both. */
    static void cone(VertexConsumer light, Matrix4f at, Vector3f way, float length, float start, float end, float red, float green, float blue, float alpha, float endAlpha) {
        Vector3f side = new Vector3f(-way.z, 0, way.x), up = new Vector3f(0, 1, 0), far = new Vector3f(way).mul(length);
        Vector3f[] corners = {new Vector3f(side).add(up), new Vector3f(side).sub(up), new Vector3f(side).negate().sub(up), new Vector3f(side).negate().add(up)};
        for (int i = 0; i < 4; i++) {
            for (int face = 0; face < 2; face++) {
                Vector3f a = corners[(i + face) % 4], b = corners[(i + 1 - face) % 4];
                light.addVertex(at, a.x * start, a.y * start, a.z * start).setColor(red, green, blue, alpha);
                light.addVertex(at, b.x * start, b.y * start, b.z * start).setColor(red, green, blue, alpha);
                light.addVertex(at, far.x + b.x * end, b.y * end, far.z + b.z * end).setColor(red, green, blue, endAlpha);
                light.addVertex(at, far.x + a.x * end, a.y * end, far.z + a.z * end).setColor(red, green, blue, endAlpha);
            }
        }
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
