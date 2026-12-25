package io.github.nishiki001.rttc.client;

import net.minecraft.util.Mth;
import javax.annotation.Nullable;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Butterscotch by day under a small sun, blue around it when it rises and sets, and stars at night. No clouds. */
final class MarsSky extends DimensionSpecialEffects {
    private static final ResourceLocation SUN = ResourceLocation.withDefaultNamespace("textures/environment/sun.png");
    /** Two thirds as large as at home. */
    private static final float FAR = 100, SUN_SIZE = 20, DOME = 16, WIDE = 512, STAR = 0.8F;
    private static final int GLOW_PARTS = 16;
    private final float[] glow = new float[4];

    MarsSky() {
        super(Float.NaN, true, SkyType.NONE, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 colour, float brightness) {
        return colour.multiply(brightness * 0.98 + 0.02, brightness * 0.98 + 0.02, brightness * 0.97 + 0.03);
    }

    @Override
    public boolean isFoggyAt(int x, int z) {
        return false;
    }

    /** Vanilla asks for this one, too, for the fog in front of the sun. Fine dust lets blue light through and scatters the red. */
    @Nullable
    @Override
    public float[] getSunriseColor(float timeOfDay, float partialTick) {
        float height = Mth.cos(timeOfDay * Mth.TWO_PI);
        if (Math.abs(height) > 0.4F) {
            return null;
        }
        float near = 1 - Math.abs(height) / 0.4F;
        this.glow[0] = 0.42F;
        this.glow[1] = 0.62F;
        this.glow[2] = 0.86F;
        this.glow[3] = 0.85F * Mth.sin(near * Mth.HALF_PI);
        return this.glow;
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick, Matrix4f view, Camera camera, Matrix4f projection, boolean isFoggy, Runnable setupFog) {
        PoseStack pose = new PoseStack();
        pose.mulPose(view);
        float storm = DustStormView.strength(level);
        Vec3 sky = level.getSkyColor(camera.getPosition(), partialTick).lerp(DustStormView.colour(level, partialTick), storm);
        FogRenderer.levelFogColor();
        RenderSystem.depthMask(false);
        dome(pose.last().pose(), sky);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        float time = level.getTimeOfDay(partialTick);
        float[] glow = getSunriseColor(time, partialTick);
        if (glow != null && storm < 1) {
            glow[3] *= 1 - storm;
            pose.pushPose();
            pose.mulPose(Axis.XP.rotationDegrees(90));
            pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(level.getSunAngle(partialTick)) < 0 ? 180 : 0));
            pose.mulPose(Axis.ZP.rotationDegrees(90));
            glow(pose.last().pose(), glow);
            pose.popPose();
        }
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        pose.mulPose(Axis.YP.rotationDegrees(-90));
        pose.mulPose(Axis.XP.rotationDegrees(time * 360));
        RenderSystem.setShaderColor(1, 1, 1, 1 - storm * storm);
        sun(pose.last().pose(), SUN_SIZE);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        float stars = level.getStarBrightness(partialTick) * 2 * STAR * (1 - storm); // vanilla's goes up to a half
        if (stars > 0) {
            FogRenderer.setupNoFog();
            Stars.draw(pose.last().pose(), projection, stars);
            setupFog.run();
        }
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(true);
        return true;
    }

    /** A flat roof that disappears in the fog towards the horizon, like vanilla's. */
    private static void dome(Matrix4f at, Vec3 colour) {
        RenderSystem.setShader(GameRenderer::getPositionShader);
        RenderSystem.setShaderColor((float) colour.x, (float) colour.y, (float) colour.z, 1);
        BufferBuilder fan = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION);
        fan.addVertex(at, 0, DOME, 0);
        for (int degrees = -180; degrees <= 180; degrees += 45) {
            fan.addVertex(at, WIDE * Mth.cos(degrees * Mth.DEG_TO_RAD), DOME, WIDE * Mth.sin(degrees * Mth.DEG_TO_RAD));
        }
        BufferUploader.drawWithShader(fan.buildOrThrow());
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    private static void glow(Matrix4f at, float[] colour) {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder fan = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        fan.addVertex(at, 0, FAR, 0).setColor(colour[0], colour[1], colour[2], colour[3]);
        for (int i = 0; i <= GLOW_PARTS; i++) {
            float turn = i * Mth.TWO_PI / GLOW_PARTS, x = Mth.sin(turn), y = Mth.cos(turn);
            fan.addVertex(at, x * 120, y * 120, -y * 40 * colour[3]).setColor(colour[0], colour[1], colour[2], 0);
        }
        BufferUploader.drawWithShader(fan.buildOrThrow());
    }

    static void sun(Matrix4f at, float size) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, SUN);
        BufferBuilder quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        quad.addVertex(at, -size, FAR, -size).setUv(0, 0);
        quad.addVertex(at, size, FAR, -size).setUv(1, 0);
        quad.addVertex(at, size, FAR, size).setUv(1, 1);
        quad.addVertex(at, -size, FAR, size).setUv(0, 1);
        BufferUploader.drawWithShader(quad.buildOrThrow());
    }
}
