package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.livestock.ShearerBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;

/** The roller with the blades in its front. */
final class ShearerRenderer extends SteamRenderers<ShearerBlockEntity> {
    static final ModelResourceLocation ROLLER = ModelResourceLocation.standalone(RTTC.id("block/shearer_roller"));

    ShearerRenderer(BlockEntityRendererProvider.Context context) {
        super(ROLLER);
    }

    @Override
    protected void move(ShearerBlockEntity shearer, float partialTick, PoseStack pose) {
        pose.translate(0, 0, -3 / 16F);
        pose.mulPose(Axis.XP.rotationDegrees(shearer.angle(partialTick)));
    }
}
