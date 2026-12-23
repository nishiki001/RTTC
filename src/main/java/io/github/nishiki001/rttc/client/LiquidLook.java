package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import io.github.nishiki001.rttc.RTTC;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import org.joml.Vector3f;

/** One of our liquids. Whoever has their head in it sees nothing but its colour. */
record LiquidLook(ResourceLocation still, ResourceLocation flow, int tint, int fog) implements IClientFluidTypeExtensions {
    private static final float SIGHT = 2;

    /** Water in another colour, as ARGB. */
    static LiquidLook tinted(int color) {
        return new LiquidLook(ResourceLocation.withDefaultNamespace("block/water_still"), ResourceLocation.withDefaultNamespace("block/water_flow"), color, color);
    }

    /** Steam in another colour. */
    static LiquidLook gas(int color) {
        return new LiquidLook(RTTC.id("block/steam"), RTTC.id("block/steam"), color, color);
    }

    @Override
    public ResourceLocation getStillTexture() {
        return this.still;
    }

    @Override
    public ResourceLocation getFlowingTexture() {
        return this.flow;
    }

    @Override
    public int getTintColor() {
        return this.tint;
    }

    @Override
    public Vector3f modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector3f color) {
        return new Vector3f(FastColor.ARGB32.red(this.fog), FastColor.ARGB32.green(this.fog), FastColor.ARGB32.blue(this.fog)).div(255 * 2);
    }

    @Override
    public void modifyFogRender(Camera camera, FogRenderer.FogMode mode, float renderDistance, float partialTick, float near, float far, FogShape shape) {
        RenderSystem.setShaderFogStart(0);
        RenderSystem.setShaderFogEnd(SIGHT);
    }
}
