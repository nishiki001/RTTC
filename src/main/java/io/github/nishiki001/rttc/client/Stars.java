package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.RandomSource;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The same ones over every planet. */
final class Stars {
    private static final int COUNT = 900;
    private static final float FAR = 100;
    private static VertexBuffer buffer; // made when they are first seen

    private Stars() {}

    /** Without fog. A brightness below 1 only looks right on black, or blended. */
    static void draw(Matrix4f view, Matrix4f projection, float brightness) {
        if (buffer == null) {
            buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
            buffer.bind();
            buffer.upload(squares().buildOrThrow());
            VertexBuffer.unbind();
        }
        RenderSystem.setShaderColor(brightness, brightness, brightness, brightness);
        buffer.bind();
        buffer.drawWithShader(view, projection, GameRenderer.getPositionShader());
        VertexBuffer.unbind();
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    /** Little squares all around, always the same ones. */
    private static BufferBuilder squares() {
        RandomSource random = RandomSource.create(1969);
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        for (int i = 0; i < COUNT; i++) {
            Vector3f to = new Vector3f((float) random.nextGaussian(), (float) random.nextGaussian(), (float) random.nextGaussian()).normalize(FAR);
            Quaternionf turn = new Quaternionf().rotateTo(new Vector3f(0, 0, -1), new Vector3f(to));
            float size = 0.12F + 0.14F * random.nextFloat();
            for (int corner = 0; corner < 4; corner++) {
                float x = corner == 0 || corner == 1 ? size : -size, y = corner == 1 || corner == 2 ? size : -size;
                buffer.addVertex(new Vector3f(x, y, 0).rotate(turn).add(to));
            }
        }
        return buffer;
    }
}
