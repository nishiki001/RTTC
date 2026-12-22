package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.farming.HarvesterBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.phys.AABB;

/** The scythes, which reach over the whole field. */
final class HarvesterRenderer extends SteamRenderers<HarvesterBlockEntity> {
    static final ModelResourceLocation ARMS = ModelResourceLocation.standalone(RTTC.id("block/harvester_arms"));
    private static final float SIZE = 2.9F;

    HarvesterRenderer(BlockEntityRendererProvider.Context context) {
        super(ARMS);
    }

    @Override
    protected void move(HarvesterBlockEntity harvester, float partialTick, PoseStack pose) {
        pose.translate(0, -0.45, 0);
        pose.mulPose(Axis.YP.rotationDegrees(-harvester.angle(partialTick)));
        pose.scale(SIZE, SIZE, SIZE);
    }

    @Override
    public AABB getRenderBoundingBox(HarvesterBlockEntity harvester) {
        return new AABB(harvester.getBlockPos()).inflate(HarvesterBlockEntity.RADIUS, 1, HarvesterBlockEntity.RADIUS);
    }
}
