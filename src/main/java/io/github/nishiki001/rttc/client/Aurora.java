package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/** Northern lights, two nights out of three, where it snows and the sky is clear. Curtains of flat stripes in front of the stars. */
final class Aurora {
    private static final float FAR = 100;
    private static final int CURTAINS = 3, STRIPES = 40;
    /** Ticks between two looks at the ground, and how much of the way to its new brightness it goes each time. */
    private static final int LOOK_INTERVAL = 10;
    private static final float CHANGE = 0.04F;
    private static final int NIGHTS = 3;
    /** Degrees: how wide a curtain is, and how high it begins and is. */
    private static final float WIDE = 150, LOW = 14, HIGH = 26;
    private static final float GREEN_ALPHA = 0.5F;
    private static float strength;

    private Aurora() {}

    static void onTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || minecraft.player == null) {
            strength = 0;
        } else if (level.getGameTime() % LOOK_INTERVAL == 0 && !minecraft.isPaused()) {
            strength += (shines(level, minecraft.player.blockPosition()) ? 1 - strength : -strength) * CHANGE;
        }
    }

    private static boolean shines(ClientLevel level, BlockPos pos) {
        // from noon to noon, so that it doesn't change during a night
        return level.dimensionType().natural() && Math.floorMod((level.getDayTime() - 6000) / 24_000, NIGHTS) != 2 && level.getBiome(pos).value().coldEnoughToSnow(pos);
    }

    static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY || strength < 0.02F) {
            return;
        }
        ClientLevel level = Minecraft.getInstance().level;
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        float bright = strength * level.getStarBrightness(partialTick) * 2 * (1 - level.getRainLevel(partialTick)); // vanilla's goes up to a half
        if (bright < 0.02F) {
            return;
        }
        float time = (level.getGameTime() % 120_000 + partialTick) / 20;
        FogRenderer.setupNoFog();
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.getModelViewStack().pushMatrix().identity();
        RenderSystem.applyModelViewMatrix();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < CURTAINS; i++) {
            curtain(buffer, event.getModelViewMatrix(), i, time, bright);
        }
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.getModelViewStack().popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
    }

    /** Over the north, each one higher than the one before. */
    private static void curtain(BufferBuilder buffer, Matrix4f view, int number, float time, float bright) {
        float shift = number * 2.1F;
        for (int i = 0; i < STRIPES; i++) {
            float along = (i + 0.5F) / STRIPES, edge = Mth.sin(along * Mth.PI); // fades out at both ends
            float glow = 0.55F + 0.3F * Mth.sin(i * 0.9F + time * 0.5F + shift) + 0.15F * Mth.sin(i * 2.7F - time * 0.9F);
            float alpha = bright * edge * glow * GREEN_ALPHA;
            float tall = HIGH * (0.6F + 0.4F * Mth.sin(i * 0.45F - time * 0.2F + shift));
            for (int part = 0; part < 2; part++) { // green, and violet on top of it
                float from = part == 0 ? 0 : 0.45F, to = part == 0 ? 0.45F : 1;
                float below = part == 0 ? alpha : alpha * 0.6F, above = part == 0 ? alpha * 0.6F : 0;
                point(buffer, view, number, i, time, tall * from, part == 0 ? 0.15F : 0.3F, part == 0 ? 1 : 0.7F, part == 0 ? 0.45F : 0.65F, below);
                point(buffer, view, number, i + 1, time, tall * from, part == 0 ? 0.15F : 0.3F, part == 0 ? 1 : 0.7F, part == 0 ? 0.45F : 0.65F, below);
                point(buffer, view, number, i + 1, time, tall * to, part == 0 ? 0.3F : 0.6F, part == 0 ? 0.7F : 0.2F, part == 0 ? 0.65F : 0.9F, above);
                point(buffer, view, number, i, time, tall * to, part == 0 ? 0.3F : 0.6F, part == 0 ? 0.7F : 0.2F, part == 0 ? 0.65F : 0.9F, above);
            }
        }
    }

    private static void point(BufferBuilder buffer, Matrix4f view, int number, int stripe, float time, float up, float red, float green, float blue, float alpha) {
        float along = (float) stripe / STRIPES, shift = number * 2.1F;
        float side = ((along - 0.5F) * WIDE + 5 * Mth.sin(along * 9 + time * 0.12F + shift) + number * 14 - 14) * Mth.DEG_TO_RAD;
        float height = (LOW + number * 13 + 5 * Mth.sin(along * 7 + time * 0.09F + shift * 2) + up) * Mth.DEG_TO_RAD;
        buffer.addVertex(view, FAR * Mth.sin(side) * Mth.cos(height), FAR * Mth.sin(height), -FAR * Mth.cos(side) * Mth.cos(height)).setColor(red, green, blue, alpha);
    }
}
