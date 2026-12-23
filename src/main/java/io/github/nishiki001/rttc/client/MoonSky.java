package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Black, with stars by day, and the earth hangs in it. No clouds. */
final class MoonSky extends DimensionSpecialEffects {
    private static final ResourceLocation EARTH = RTTC.id("textures/environment/earth.png");
    private static final float FAR = 100, EARTH_SIZE = 14, STAR = 0.85F;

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
        PoseStack pose = new PoseStack();
        pose.mulPose(view);
        FogRenderer.setupNoFog();
        RenderSystem.depthMask(false);
        Stars.draw(pose.last().pose(), projection, STAR);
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
}
