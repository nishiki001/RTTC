package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Black, full of stars, with a sun that is far away. In the ion cloud it is violet. */
final class BeltSky extends DimensionSpecialEffects {
    private static final float SUN_SIZE = 9, STAR = 1;
    /** How blue the sky of the ion cloud is. Elsewhere it is black. */
    private static final float CLOUD = 0x50 / 255F;

    BeltSky() {
        super(Float.NaN, true, SkyType.NONE, false, false);
    }

    @Override
    public Vec3 getBrightnessDependentFogColor(Vec3 colour, float brightness) {
        return colour; // black, but not in the ion cloud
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
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        float cloud = (float) level.getSkyColor(camera.getPosition(), partialTick).z / CLOUD;
        if (cloud > 0) {
            RenderSystem.disableCull();
            Billows.draw(pose.last().pose(), projection, Math.min(1, cloud));
            RenderSystem.enableCull();
        }
        pose.mulPose(Axis.YP.rotationDegrees(40));
        pose.mulPose(Axis.XP.rotationDegrees(50));
        MarsSky.sun(pose.last().pose(), SUN_SIZE);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(true);
        setupFog.run();
        return true;
    }
}
