package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.kinetic.HorseMillBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The beam, which always points at the animal, wherever that is on the screen. */
final class HorseMillRenderer extends MovingPartRenderer<HorseMillBlockEntity> {
    static final ModelResourceLocation BEAM = ModelResourceLocation.standalone(RTTC.id("block/horse_mill_beam"));

    HorseMillRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(HorseMillBlockEntity mill, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Animal animal = mill.shownAnimal();
        if (animal != null) {
            Vec3 away = animal.getPosition(partialTick).subtract(Vec3.atBottomCenterOf(mill.getBlockPos()));
            mill.beam = (float) -Math.toDegrees(Mth.atan2(away.z, away.x));
        }
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(mill.beam));
        pose.translate(0.5, 0, 0); // the model goes one block further out than a model may from its middle
        draw(BEAM, pose, buffers, light, overlay);
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(HorseMillBlockEntity mill) {
        return new AABB(mill.getBlockPos()).inflate(HorseMillBlockEntity.RADIUS, 0, HorseMillBlockEntity.RADIUS);
    }
}
