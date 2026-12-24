package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.electric.FlashPayload;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Lightning in a zigzag and straight lasers and bullets, drawn like vanilla's lightning. */
final class FlashRenderer {
    private static final int TICKS = 5;
    private static final float JAG = 0.7F, CORE = 0.03F, GLOW = 0.09F;

    /** until is the level's time. */
    private record Bolt(Vector3f[] points, FlashPayload.Look look, long until) {}

    private static final List<Bolt> BOLTS = new ArrayList<>();

    private FlashRenderer() {}

    static void add(FlashPayload flash) {
        if (flash.look() == FlashPayload.Look.CONFETTI) {
            ConfettiParticle.burst(flash);
            return;
        }
        RandomSource random = RandomSource.create();
        int bends = flash.look() != FlashPayload.Look.LIGHTNING ? 1 : Math.max(3, Math.round(flash.from().distance(flash.to()) * 1.5F));
        Vector3f[] points = new Vector3f[bends + 1];
        for (int i = 0; i <= bends; i++) {
            points[i] = new Vector3f(flash.from()).lerp(flash.to(), (float) i / bends);
            if (i > 0 && i < bends) {
                points[i].add((random.nextFloat() - 0.5F) * JAG, (random.nextFloat() - 0.5F) * JAG, (random.nextFloat() - 0.5F) * JAG);
            }
        }
        BOLTS.add(new Bolt(points, flash.look(), Minecraft.getInstance().level.getGameTime() + TICKS));
    }

    static void render(RenderLevelStageEvent event) {
        if (BOLTS.isEmpty() || event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        long now = Minecraft.getInstance().level.getGameTime();
        BOLTS.removeIf(bolt -> now >= bolt.until || bolt.until > now + 10 * TICKS); // the latter is from another level
        Vec3 camera = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-camera.x, -camera.y, -camera.z);
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer buffer = buffers.getBuffer(RenderType.lightning());
        Matrix4f matrix = pose.last().pose();
        for (Bolt bolt : BOLTS) {
            float strength = (bolt.until - now) / (float) TICKS;
            for (int i = 1; i < bolt.points.length; i++) {
                Vector3f a = bolt.points[i - 1], b = bolt.points[i];
                switch (bolt.look) {
                    case LIGHTNING -> {
                        beam(buffer, matrix, a, b, GLOW, 0.35F, 0.55F, 1, 0.4F * strength);
                        beam(buffer, matrix, a, b, CORE, 0.9F, 0.95F, 1, strength);
                    }
                    case LASER -> {
                        beam(buffer, matrix, a, b, GLOW, 1, 0.1F, 0.05F, 0.4F * strength);
                        beam(buffer, matrix, a, b, CORE, 1, 0.7F, 0.6F, strength);
                    }
                    case BULLET -> beam(buffer, matrix, a, b, CORE, 1, 0.85F, 0.4F, 0.7F * strength * strength);
                }
            }
        }
        buffers.endBatch(RenderType.lightning());
        pose.popPose();
    }

    /** Two flat strips across each other, seen from both sides. */
    static void beam(VertexConsumer buffer, Matrix4f matrix, Vector3f a, Vector3f b, float radius, float red, float green, float blue, float alpha) {
        Vector3f along = new Vector3f(b).sub(a);
        Vector3f side = (Math.abs(along.y) > Math.abs(along.x) + Math.abs(along.z) ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0)).cross(along).normalize(radius);
        for (int i = 0; i < 2; i++) {
            for (int face = 1; face >= -1; face -= 2) {
                buffer.addVertex(matrix, a.x - face * side.x, a.y - face * side.y, a.z - face * side.z).setColor(red, green, blue, alpha);
                buffer.addVertex(matrix, a.x + face * side.x, a.y + face * side.y, a.z + face * side.z).setColor(red, green, blue, alpha);
                buffer.addVertex(matrix, b.x + face * side.x, b.y + face * side.y, b.z + face * side.z).setColor(red, green, blue, alpha);
                buffer.addVertex(matrix, b.x - face * side.x, b.y - face * side.y, b.z - face * side.z).setColor(red, green, blue, alpha);
            }
            side = new Vector3f(side).cross(along).normalize(radius);
        }
    }
}
