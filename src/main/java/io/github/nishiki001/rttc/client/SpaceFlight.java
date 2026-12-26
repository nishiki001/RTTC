package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.moon.Planet;
import io.github.nishiki001.rttc.content.moon.RocketSeat;
import io.github.nishiki001.rttc.content.moon.RocketSite;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/** What somebody in a rocket sees outside: the sky goes black, the world below falls away and the other one comes closer. */
final class SpaceFlight {
    private static final ResourceLocation EARTH = RTTC.id("textures/environment/earth.png");
    private static final float FAR = 100;
    /** Half the size of a planet: when one is there, and from the other end of the flight. */
    private static final float NEAR_SIZE = 90, FAR_SIZE = 4;
    private static final float UP = 14;
    /** So far one still sees in space: the rocket, but not the ground. */
    private static final float SIGHT = 24;

    private SpaceFlight() {}

    @Nullable
    private static RocketSite site() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level != null && minecraft.player != null && minecraft.player.getVehicle() instanceof RocketSeat seat
                && minecraft.level.getBlockEntity(seat.control()) instanceof RocketSite site ? site : null;
    }

    /** From 0 on the ground to 1 in space. */
    private static float space(double partialTick) {
        RocketSite site = site();
        return site == null ? 0 : site.space((float) partialTick);
    }

    static void onFog(ViewportEvent.RenderFog event) {
        float space = event.getType() == FogType.NONE ? space(event.getPartialTick()) : 0;
        if (space > 0) {
            event.setFarPlaneDistance(Mth.lerp(space, event.getFarPlaneDistance(), SIGHT));
            event.setNearPlaneDistance(Mth.lerp(space, event.getNearPlaneDistance(), SIGHT / 2));
            event.setCanceled(true); // only then it counts
        }
    }

    static void onFogColour(ViewportEvent.ComputeFogColor event) {
        float light = 1 - space(event.getPartialTick());
        if (light < 1) {
            event.setRed(event.getRed() * light);
            event.setGreen(event.getGreen() * light);
            event.setBlue(event.getBlue() * light);
        }
    }

    /** Right after the sky. The ground is drawn later, but it has disappeared in black fog by then. */
    static void render(RenderLevelStageEvent event) {
        RocketSite site = event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY ? site() : null;
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false), space = site == null ? 0 : site.space(partialTick);
        if (space <= 0) {
            return;
        }
        PoseStack pose = new PoseStack();
        pose.mulPose(event.getModelViewMatrix());
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        black(pose.last().pose(), space);
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        FogRenderer.setupNoFog();
        Stars.draw(pose.last().pose(), event.getProjectionMatrix(), space);
        RenderSystem.defaultBlendFunc();
        if (site.phase() == RocketSite.Phase.AWAY) {
            float way = site.way(partialTick);
            Planet from = Planet.of(site.getLevel()), to = from == null ? site.planet() : null;
            pose.mulPose(Axis.YP.rotationDegrees(-site.facing().toYRot())); // they climbed in from its front, so they look at its back
            planet(pose, picture(from), 180, Mth.lerp((1 - way) * (1 - way), FAR_SIZE, NEAR_SIZE));
            planet(pose, picture(to), 0, Mth.lerp(way * way, FAR_SIZE, NEAR_SIZE)); // where the rocket is going
        }
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
    }

    private static ResourceLocation picture(@Nullable Planet planet) {
        return planet == null ? EARTH : RTTC.id("textures/environment/telescope_" + planet.getSerializedName() + ".png");
    }

    /** All around, also below. */
    private static void black(Matrix4f at, float alpha) {
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder box = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int side = 0; side < 6; side++) {
            Matrix4f turned = new Matrix4f(at);
            if (side < 4) {
                turned.rotateY(side * Mth.HALF_PI);
            } else {
                turned.rotateX(side == 4 ? Mth.HALF_PI : -Mth.HALF_PI);
            }
            box.addVertex(turned, -FAR, -FAR, -FAR).setColor(0, 0, 0, alpha);
            box.addVertex(turned, FAR, -FAR, -FAR).setColor(0, 0, 0, alpha);
            box.addVertex(turned, FAR, FAR, -FAR).setColor(0, 0, 0, alpha);
            box.addVertex(turned, -FAR, FAR, -FAR).setColor(0, 0, 0, alpha);
        }
        BufferUploader.drawWithShader(box.buildOrThrow());
    }

    /** A little above the horizon. */
    private static void planet(PoseStack pose, ResourceLocation picture, float around, float size) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(around));
        pose.mulPose(Axis.XP.rotationDegrees(UP));
        Matrix4f at = pose.last().pose();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, picture);
        BufferBuilder quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        quad.addVertex(at, -size, -size, -FAR).setUv(0, 1);
        quad.addVertex(at, size, -size, -FAR).setUv(1, 1);
        quad.addVertex(at, size, size, -FAR).setUv(1, 0);
        quad.addVertex(at, -size, size, -FAR).setUv(0, 0);
        BufferUploader.drawWithShader(quad.buildOrThrow());
        pose.popPose();
    }
}
