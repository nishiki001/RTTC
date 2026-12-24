package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.toy.ToyLine;
import io.github.nishiki001.rttc.content.toy.ToyTrainBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A small engine with two wagons, wherever on its rails they are now. */
final class ToyTrainRenderer extends MovingPartRenderer<ToyTrainBlockEntity> {
    static final ModelResourceLocation ENGINE = ModelResourceLocation.standalone(RTTC.id("block/toy_engine")), WAGON = ModelResourceLocation.standalone(RTTC.id("block/toy_wagon"));
    /** Half the distance between the axles of a car. */
    private static final double AXLE = 0.12;
    private static final int NEAR = 48;

    ToyTrainRenderer(BlockEntityRendererProvider.Context context) {}

    /** What counts is where it is now, not where it was put down. */
    @Override
    public boolean shouldRender(ToyTrainBlockEntity train, Vec3 camera) {
        ToyLine line = train.line();
        return line != null && line.at(train.driven(0), 0, ToyTrainBlockEntity.LENGTH).closerThan(camera, NEAR);
    }

    /** It may be far from where it was put down. */
    @Override
    public boolean shouldRenderOffScreen(ToyTrainBlockEntity train) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(ToyTrainBlockEntity train) {
        return AABB.INFINITE;
    }

    @Override
    public void render(ToyTrainBlockEntity train, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ToyLine line = train.line();
        if (line == null) {
            return;
        }
        double driven = train.driven(partialTick);
        Vec3 here = Vec3.atLowerCornerOf(train.getBlockPos());
        for (int car = 0; car < ToyTrainBlockEntity.CARS; car++) {
            double behind = (car + 0.5) * ToyTrainBlockEntity.SPACING;
            Vec3 front = line.at(driven, behind - AXLE, ToyTrainBlockEntity.LENGTH), back = line.at(driven, behind + AXLE, ToyTrainBlockEntity.LENGTH);
            Vec3 middle = front.add(back).scale(0.5), at = middle.subtract(here), way = front.subtract(back);
            pose.pushPose();
            pose.translate(at.x, at.y, at.z);
            pose.mulPose(Axis.YP.rotation((float) Mth.atan2(way.x, way.z) + Mth.PI)); // the models look north
            pose.translate(0, 0.5, 0);
            draw(car == 0 ? ENGINE : WAGON, train.colour().getTextureDiffuseColor(), pose, buffers, LevelRenderer.getLightColor(train.getLevel(), BlockPos.containing(middle)), overlay);
            pose.popPose();
        }
    }
}
