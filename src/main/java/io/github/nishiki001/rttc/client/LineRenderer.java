package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import io.github.nishiki001.rttc.network.LinePayload;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** What the line tester lights up: the line itself and the machines on it, seen through everything. */
final class LineRenderer {
    private static final int TICKS = 200, FADE = 20;
    private static final float LINE = 0.05F, EDGE = 0.02F;

    /** From one place to another, close to the first line's origin, so that floats are enough far out. */
    private record Beam(Vector3f from, Vector3f to) {}

    private record Lit(ClientLevel level, BlockPos origin, List<Beam> line, List<Beam> machines, long until) {}

    @Nullable
    private static Lit lit;

    /** Only to reach the parts of a render type. */
    private abstract static class Type extends RenderStateShard {
        static final RenderType THROUGH_WALLS = RenderType.create("rttc_line", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536,
                RenderType.CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setDepthTestState(NO_DEPTH_TEST)
                        .setWriteMaskState(COLOR_WRITE).createCompositeState(false));

        private Type() {
            super("", () -> {}, () -> {});
        }
    }

    private LineRenderer() {}

    static void show(LinePayload payload) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || payload.parts().isEmpty()) {
            return;
        }
        BlockPos origin = payload.parts().getFirst();
        Set<BlockPos> parts = new HashSet<>(payload.parts());
        List<Beam> line = new ArrayList<>(), machines = new ArrayList<>();
        for (BlockPos part : payload.parts()) {
            Vector3f middle = middle(part, origin);
            line.add(new Beam(new Vector3f(middle).sub(0, 0.1F, 0), new Vector3f(middle).add(0, 0.1F, 0))); // also seen if it is alone
            for (Direction side : new Direction[] {Direction.EAST, Direction.UP, Direction.SOUTH}) {
                if (parts.contains(part.relative(side))) {
                    line.add(new Beam(middle, middle(part.relative(side), origin)));
                }
            }
        }
        for (BlockPos machine : payload.machines()) {
            edges(machines, middle(machine, origin));
        }
        lit = new Lit(level, origin, line, machines, level.getGameTime() + TICKS);
    }

    private static Vector3f middle(BlockPos pos, BlockPos origin) {
        return Vec3.atCenterOf(pos.subtract(origin)).toVector3f();
    }

    /** The twelve of a block. */
    private static void edges(List<Beam> beams, Vector3f middle) {
        for (int axis = 0; axis < 3; axis++) {
            for (int corner = 0; corner < 4; corner++) {
                float a = (corner & 1) - 0.5F, b = (corner >> 1) - 0.5F;
                Vector3f from = new Vector3f().setComponent(axis, -0.5F).setComponent((axis + 1) % 3, a).setComponent((axis + 2) % 3, b);
                beams.add(new Beam(from.add(middle, new Vector3f()), new Vector3f(from).setComponent(axis, 0.5F).add(middle)));
            }
        }
    }

    static void render(RenderLevelStageEvent event) {
        if (lit == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        long left = lit.until - lit.level.getGameTime();
        if (lit.level != Minecraft.getInstance().level || left <= 0 || left > TICKS) {
            lit = null;
            return;
        }
        float strength = Math.min(1, (float) left / FADE);
        Vec3 at = Vec3.atLowerCornerOf(lit.origin).subtract(event.getCamera().getPosition());
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(at.x, at.y, at.z);
        MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer buffer = buffers.getBuffer(Type.THROUGH_WALLS);
        Matrix4f matrix = pose.last().pose();
        for (Beam beam : lit.line) {
            FlashRenderer.beam(buffer, matrix, beam.from, beam.to, LINE, 0.3F, 1, 0.9F, 0.8F * strength);
        }
        for (Beam beam : lit.machines) {
            FlashRenderer.beam(buffer, matrix, beam.from, beam.to, EDGE, 1, 0.65F, 0.1F, strength);
        }
        RenderSystem.disableDepthTest(); // the type itself only leaves it as it is
        buffers.endBatch(Type.THROUGH_WALLS);
        RenderSystem.enableDepthTest();
        pose.popPose();
    }
}
