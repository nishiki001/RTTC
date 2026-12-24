package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.hologram.StarProjectorBlock;
import io.github.nishiki001.rttc.content.hologram.StarProjectorBlockEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Matrix4f;

/**
 * Stars where their light falls onto a wall. The sky turns slowly, so it is looked up in advance where each star will be half a second later, and in
 * between it moves in a straight line. Only while somebody sees it.
 */
final class StarProjectorRenderer implements BlockEntityRenderer<StarProjectorBlockEntity> {
    private static final int DISTANCE = 48, AHEAD = 10, TURN = 6000;
    private static final int STARS = 420, CLOUD = 260, PARTS = 6;
    /** Around what the sky turns. */
    private static final Vec3 POLE = new Vec3(0.35, 1, 0.2).normalize();
    /** So far from the lamp the light leaves the projector itself, and so far from the wall it is drawn. */
    private static final double OUTSIDE = 0.8, OFF = 0.012;
    /** Further apart than this, two places are on different walls. */
    private static final double JUMP = 1;
    private static final int LINE = 0x7078A8FF, SHOT = 0xC0FFFFFF;
    private static final int SHOT_EVERY = 240, SHOT_LASTS = 14;

    /** Its size is that on a wall one block away. */
    private record Star(Vec3 way, float size, int colour, float phase) {}

    /** Pairs of numbers of stars. */
    private record Line(int from, int to) {}

    private record Spot(Vec3 at, Direction side) {}

    private static final List<Star> SKY = new ArrayList<>();
    private static final List<Line> LINES = new ArrayList<>();

    static {
        RandomSource random = RandomSource.create(20);
        int[] colours = {0xFFFFFF, 0xFFFFFF, 0xD0E0FF, 0xFFF0C8, 0xFFD0B0};
        // where it is and how it is turned in degrees, how large, its stars, and which of them are connected
        figure(20, 35, 0, 7, new int[][] {{-2, 2}, {2, 2}, {2, -2}, {-2, -2}, {-1, 1}, {1, 1}, {0, 0}, {-1, -1}, {1, -1}}, new int[][] {{0, 1}, {1, 2}, {2, 3}, {3, 0}, {4, 6}, {5, 6}, {6, 7}, {6, 8}}); // creeper
        figure(110, 30, 20, 7, new int[][] {{-2, 1}, {-1, 2}, {0, 2}, {1, 2}, {2, 1}, {0, 0}, {0, -2}}, new int[][] {{0, 1}, {1, 2}, {2, 3}, {3, 4}, {2, 5}, {5, 6}}); // pickaxe
        figure(200, 40, -25, 6, new int[][] {{0, 3}, {-1, 1}, {1, 1}, {-1, -1}, {1, -1}, {-2, -2}, {2, -2}}, new int[][] {{0, 1}, {0, 2}, {1, 3}, {2, 4}, {3, 4}, {3, 5}, {4, 6}}); // rocket
        figure(290, 30, 10, 6, new int[][] {{0, 2}, {2, 1}, {2, -1}, {0, -2}, {-2, -1}, {-2, 1}, {0, 0}}, new int[][] {{0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 5}, {5, 0}, {0, 6}, {6, 2}, {6, 4}}); // gear
        for (int i = 0; i < STARS; i++) {
            SKY.add(new Star(anywhere(random), 0.003F + 0.005F * random.nextFloat() * random.nextFloat(), colours[random.nextInt(colours.length)], random.nextFloat() * Mth.TWO_PI));
        }
        Vec3 across = new Vec3(0.6, 0.5, -0.6).normalize(); // a band all around, like the Milky Way
        for (int i = 0; i < CLOUD;) {
            Vec3 way = anywhere(random);
            if (Math.abs(way.dot(across)) < 0.16 * random.nextDouble()) {
                SKY.add(new Star(way, 0.0022F + 0.0015F * random.nextFloat(), 0xB8C8FF, random.nextFloat() * Mth.TWO_PI));
                i++;
            }
        }
        SKY.add(new Star(way(65, 50), 0.0105F, 0xFF7040, 0)); // Mars
        SKY.add(new Star(way(160, 25), 0.013F, 0xFFD890, 0));
        SKY.add(new Star(way(245, 55), 0.0095F, 0x90E0FF, 0));
    }

    private static Vec3 way(double yaw, double height) {
        return Vec3.directionFromRotation((float) -height, (float) yaw);
    }

    private static Vec3 anywhere(RandomSource random) {
        double y = random.nextDouble() * 2 - 1, around = random.nextDouble() * Math.TAU, flat = Math.sqrt(1 - y * y);
        return new Vec3(Math.cos(around) * flat, y, Math.sin(around) * flat);
    }

    private static void figure(double yaw, double height, double turned, double scale, int[][] stars, int[][] lines) {
        int first = SKY.size();
        double cos = Math.cos(Math.toRadians(turned)), sin = Math.sin(Math.toRadians(turned));
        for (int[] star : stars) {
            double right = (star[0] * cos - star[1] * sin) * scale, up = (star[0] * sin + star[1] * cos) * scale;
            SKY.add(new Star(way(yaw + right / Math.cos(Math.toRadians(height)), height + up), 0.0085F, 0xFFFFFF, first + star[0]));
        }
        for (int[] line : lines) {
            Vec3 from = SKY.get(first + line[0]).way, to = SKY.get(first + line[1]).way;
            int last = first + line[0];
            for (int part = 1; part < PARTS; part++) { // so that it goes around corners
                SKY.add(new Star(from.lerp(to, (double) part / PARTS).normalize(), 0, 0, 0));
                LINES.add(new Line(last, SKY.size() - 1));
                last = SKY.size() - 1;
            }
            LINES.add(new Line(last, first + line[1]));
        }
    }

    /** What one projector's stars fall onto: at the last look, and at the next. */
    private static final class Room {
        private final Spot[] last = new Spot[SKY.size()], next = new Spot[SKY.size()];
        private long time = -AHEAD;
    }

    private final Map<StarProjectorBlockEntity, Room> rooms = new WeakHashMap<>();

    @Override
    public void render(StarProjectorBlockEntity projector, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!projector.getBlockState().getValue(StarProjectorBlock.LIT)) {
            return;
        }
        Level level = projector.getLevel();
        Vec3 corner = Vec3.atLowerCornerOf(projector.getBlockPos()), lamp = corner.add(0.5, StarProjectorBlock.LAMP, 0.5);
        long now = level.getGameTime();
        Room room = this.rooms.computeIfAbsent(projector, p -> new Room());
        look(level, lamp, room, now);
        double time = now + (double) partialTick;
        pose.pushPose();
        pose.translate(-corner.x, -corner.y, -corner.z);
        VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
        Spot[] seen = new Spot[SKY.size()];
        for (int i = 0; i < seen.length; i++) {
            seen[i] = spot(room, i, time);
            Star star = SKY.get(i);
            if (seen[i] != null && star.size > 0) {
                float twinkle = 0.75F + 0.25F * Mth.sin((float) (time * 0.12) + star.phase);
                star(seen[i], star.size * (float) seen[i].at.distanceTo(lamp), (int) (255 * twinkle) << 24 | star.colour, pose.last().pose(), glow);
            }
        }
        if (projector.getBlockState().getValue(StarProjectorBlock.LINES)) {
            for (Line line : LINES) {
                line(seen[line.from], seen[line.to], 0.012, LINE, pose, glow);
            }
        }
        shootingStar(level, lamp, time, pose, glow);
        pose.popPose();
    }

    /** A tenth of them every tick, or all if it hasn't been seen for a while. */
    private static void look(Level level, Vec3 lamp, Room room, long now) {
        if (now == room.time) {
            return;
        }
        boolean all = now < room.time || now - room.time >= AHEAD;
        for (long tick = all ? now : room.time + 1; tick <= now; tick++) {
            for (int i = 0; i < room.next.length; i++) {
                int late = (int) Math.floorMod(tick - i, (long) AHEAD);
                if (all) {
                    room.last[i] = fall(level, lamp, turned(SKY.get(i).way, tick - late));
                    room.next[i] = fall(level, lamp, turned(SKY.get(i).way, tick - late + AHEAD));
                } else if (late == 0) {
                    room.last[i] = room.next[i];
                    room.next[i] = fall(level, lamp, turned(SKY.get(i).way, tick + AHEAD));
                }
            }
        }
        room.time = now;
    }

    @Nullable
    private static Spot spot(Room room, int i, double time) {
        Spot last = room.last[i], next = room.next[i];
        double way = Mth.positiveModulo(time - i, AHEAD) / AHEAD;
        if (last == null || next == null || last.side != next.side || last.at.distanceToSqr(next.at) > JUMP * JUMP) {
            return way < 0.5 ? last : next;
        }
        return new Spot(last.at.lerp(next.at, way), last.side);
    }

    private static Vec3 turned(Vec3 way, double time) {
        double angle = time % TURN / TURN * Math.TAU, cos = Math.cos(angle);
        return way.scale(cos).add(POLE.cross(way).scale(Math.sin(angle))).add(POLE.scale(POLE.dot(way) * (1 - cos)));
    }

    @Nullable
    private static Spot fall(Level level, Vec3 lamp, Vec3 way) {
        BlockHitResult hit = level.clip(new ClipContext(lamp.add(way.scale(OUTSIDE)), lamp.add(way.scale(StarProjectorBlock.RANGE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS || hit.isInside() ? null : new Spot(hit.getLocation().add(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(OFF)), hit.getDirection());
    }

    /** A small square flat on the wall, to be seen from the room. */
    private static void star(Spot spot, float size, int colour, Matrix4f pose, VertexConsumer glow) {
        Vec3 out = Vec3.atLowerCornerOf(spot.side.getNormal()), right = (spot.side.getAxis() == Direction.Axis.Y ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).scale(size), up = out.cross(right);
        for (int i = 0; i < 4; i++) {
            Vec3 at = spot.at.add(right.scale(i == 0 || i == 3 ? 1 : -1)).add(up.scale(i < 2 ? 1 : -1));
            glow.addVertex(pose, (float) at.x, (float) at.y, (float) at.z).setColor(colour);
        }
    }

    /** Only along one wall. */
    private static void line(@Nullable Spot from, @Nullable Spot to, double width, int colour, PoseStack pose, VertexConsumer glow) {
        if (from != null && to != null && from.side == to.side && Math.abs(from.at.subtract(to.at).get(from.side.getAxis())) < OFF) {
            Glow.line(from.at, to.at, width, colour, pose, glow);
        }
    }

    private static void shootingStar(Level level, Vec3 lamp, double time, PoseStack pose, VertexConsumer glow) {
        double since = time % SHOT_EVERY;
        if (since < SHOT_LASTS) {
            RandomSource random = RandomSource.create((long) (time / SHOT_EVERY) * 7919);
            Vec3 start = way(random.nextDouble() * 360, 30 + random.nextDouble() * 40), across = anywhere(random).scale(0.6 / SHOT_LASTS);
            line(fall(level, lamp, start.add(across.scale(Math.max(0, since - 4))).normalize()), fall(level, lamp, start.add(across.scale(since)).normalize()), 0.02, SHOT, pose, glow);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(StarProjectorBlockEntity projector) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(StarProjectorBlockEntity projector) {
        return new AABB(projector.getBlockPos()).inflate(StarProjectorBlock.RANGE);
    }
}
