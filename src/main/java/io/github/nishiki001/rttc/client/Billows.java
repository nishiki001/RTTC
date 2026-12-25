package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** The ion cloud from inside: large soft patches of light all around, always the same ones. */
final class Billows {
    private static final int COUNT = 26, CORNERS = 14;
    private static final float FAR = 100;
    private static final int[] COLOURS = {0x7A2CC8, 0xA038B0, 0x4038C0, 0x8A48E8};
    private static VertexBuffer buffer; // made when they are first seen

    private Billows() {}

    /** Without fog, and added to what is there. */
    static void draw(Matrix4f view, Matrix4f projection, float brightness) {
        if (buffer == null) {
            buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
            buffer.bind();
            buffer.upload(patches().buildOrThrow());
            VertexBuffer.unbind();
        }
        RenderSystem.setShaderColor(1, 1, 1, brightness);
        buffer.bind();
        buffer.drawWithShader(view, projection, GameRenderer.getPositionColorShader());
        VertexBuffer.unbind();
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    /** Each is bright in the middle and fades to an uneven edge. */
    private static BufferBuilder patches() {
        RandomSource random = RandomSource.create(1859);
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < COUNT; i++) {
            Vector3f middle = new Vector3f((float) random.nextGaussian(), 0.6F * (float) random.nextGaussian(), (float) random.nextGaussian()).normalize(FAR);
            Quaternionf turn = new Quaternionf().rotateTo(new Vector3f(0, 0, -1), new Vector3f(middle));
            int colour = COLOURS[random.nextInt(COLOURS.length)], bright = Mth.nextInt(random, 0x38, 0x70) << 24 | colour;
            float size = Mth.nextFloat(random, 25, 60), flat = Mth.nextFloat(random, 0.4F, 0.9F);
            Vector3f[] edge = new Vector3f[CORNERS];
            for (int corner = 0; corner < CORNERS; corner++) {
                float angle = corner * Mth.TWO_PI / CORNERS, far = size * Mth.nextFloat(random, 0.7F, 1);
                edge[corner] = new Vector3f(far * Mth.cos(angle), far * flat * Mth.sin(angle), 0).rotate(turn).add(middle);
            }
            for (int corner = 0; corner < CORNERS; corner++) {
                buffer.addVertex(middle).setColor(bright);
                buffer.addVertex(edge[(corner + 1) % CORNERS]).setColor(colour);
                buffer.addVertex(edge[corner]).setColor(colour);
            }
        }
        return buffer;
    }
}
