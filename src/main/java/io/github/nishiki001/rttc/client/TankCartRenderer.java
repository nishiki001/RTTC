package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.rail.TankCart;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MinecartRenderer;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidType;

/** Vanilla's cart with a tank and what is in it. */
final class TankCartRenderer extends MinecartRenderer<TankCart> {
    TankCartRenderer(EntityRendererProvider.Context context) {
        super(context, ModelLayers.MINECART);
    }

    @Override
    protected void renderMinecartContents(TankCart cart, float partialTick, BlockState state, PoseStack pose, MultiBufferSource buffers, int light) {
        TankRenderer.draw(cart.shown(), cart.shown().getAmount() / (float) (TankCart.MATERIAL.buckets * FluidType.BUCKET_VOLUME), pose, buffers, light);
        super.renderMinecartContents(cart, partialTick, state, pose, buffers, light);
    }
}
