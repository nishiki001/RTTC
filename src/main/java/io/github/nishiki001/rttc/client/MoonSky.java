package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Black, with stars by day, and the earth hangs in it. No clouds. */
final class MoonSky extends DimensionSpecialEffects {
    private static final ResourceLocation EARTH = RTTC.id("textures/environment/earth.png");
    private static final int STARS = 900;
    private static final float FAR = 100, EARTH_SIZE = 14, STAR = 0.85F;
    private VertexBuffer stars; // made when it is first seen

    MoonSky() {
        super(Float.NaN, true, SkyType.NONE, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 colour, float brightness) {
        return Vec3.ZERO;
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick, Matrix4f view, Camera camera, Matrix4f projection, boolean isFoggy, Runnable setupFog) {
        if (this.stars == null) {
            this.stars = new VertexBuffer(VertexBuffer.Usage.STATIC);
            this.stars.bind();
            this.stars.upload(stars().buildOrThrow());
            VertexBuffer.unbind();
        }
        PoseStack pose = new PoseStack();
        pose.mulPose(view);
        FogRenderer.setupNoFog();
        RenderSystem.depthMask(false);
        RenderSystem.setShaderColor(STAR, STAR, STAR, 1);
        this.stars.bind();
        this.stars.drawWithShader(pose.last().pose(), projection, GameRenderer.getPositionShader());
        VertexBuffer.unbind();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        pose.mulPose(Axis.YP.rotationDegrees(-60));
        pose.mulPose(Axis.XP.rotationDegrees(55));
        Matrix4f at = pose.last().pose();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, EARTH);
        BufferBuilder quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        quad.addVertex(at, -EARTH_SIZE, FAR, -EARTH_SIZE).setUv(0, 0);
        quad.addVertex(at, EARTH_SIZE, FAR, -EARTH_SIZE).setUv(1, 0);
        quad.addVertex(at, EARTH_SIZE, FAR, EARTH_SIZE).setUv(1, 1);
        quad.addVertex(at, -EARTH_SIZE, FAR, EARTH_SIZE).setUv(0, 1);
        BufferUploader.drawWithShader(quad.buildOrThrow());
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        setupFog.run();
        return true;
    }

    /** Little squares all around, always the same ones. */
    private static BufferBuilder stars() {
        RandomSource random = RandomSource.create(1969);
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION);
        for (int i = 0; i < STARS; i++) {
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
