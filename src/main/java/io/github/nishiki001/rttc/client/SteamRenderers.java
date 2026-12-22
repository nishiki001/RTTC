package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.pipe.ActuatorBlock;
import io.github.nishiki001.rttc.content.pipe.ActuatorBlockEntity;
import io.github.nishiki001.rttc.content.steam.SteamEngineBlockEntity;
import io.github.nishiki001.rttc.content.steam.TripHammerBlockEntity;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

/** The moving part of a machine, on top of its ordinary block model. */
public abstract class SteamRenderers<T extends BlockEntity> implements BlockEntityRenderer<T> {
    static final ModelResourceLocation FLYWHEEL = ModelResourceLocation.standalone(RTTC.id("block/steam_engine_flywheel"));
    static final ModelResourceLocation HAMMER_HEAD = ModelResourceLocation.standalone(RTTC.id("block/trip_hammer_head"));

    static final ModelResourceLocation COLLAR = ModelResourceLocation.standalone(RTTC.id("block/mechanical_actuator_collar"));

    private final ModelResourceLocation part;

    protected SteamRenderers(ModelResourceLocation part) {
        this.part = part;
    }

    /** The model faces north, with its middle at 0. */
    protected abstract void move(T machine, float partialTick, PoseStack pose);

    @Override
    public void render(T machine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        turn(facing(machine.getBlockState()), pose);
        move(machine, partialTick, pose);
        pose.translate(-0.5, -0.5, -0.5);
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), null,
                minecraft.getModelManager().getModel(this.part), 1, 1, 1, light, overlay, ModelData.EMPTY, RenderType.cutout());
        pose.popPose();
    }

    protected Direction facing(BlockState state) {
        return state.getValue(FacingMachineBlock.FACING);
    }

    private static void turn(Direction facing, PoseStack pose) {
        if (facing.getAxis().isVertical()) {
            pose.mulPose(Axis.XP.rotationDegrees(facing == Direction.UP ? 90 : -90));
        } else {
            pose.mulPose(Axis.YP.rotationDegrees(180 - facing.toYRot()));
        }
    }

    static final class Engine extends SteamRenderers<SteamEngineBlockEntity> {
        Engine(BlockEntityRendererProvider.Context context) {
            super(FLYWHEEL);
        }

        @Override
        protected void move(SteamEngineBlockEntity engine, float partialTick, PoseStack pose) {
            pose.mulPose(Axis.ZP.rotationDegrees(engine.angle(partialTick)));
        }
    }

    static final class TripHammer extends SteamRenderers<TripHammerBlockEntity> {
        private static final float STROKE = 10 / 16F;

        TripHammer(BlockEntityRendererProvider.Context context) {
            super(HAMMER_HEAD);
        }

        @Override
        protected void move(TripHammerBlockEntity hammer, float partialTick, PoseStack pose) {
            pose.translate(0, STROKE * hammer.lift(partialTick), 0);
        }

        /** It moves in the block above. */
        @Override
        public AABB getRenderBoundingBox(TripHammerBlockEntity hammer) {
            return new AABB(hammer.getBlockPos()).expandTowards(0, 2, 0);
        }
    }

    static final class Actuator extends SteamRenderers<ActuatorBlockEntity> {
        private static final float STROKE = 3 / 16F;

        Actuator(BlockEntityRendererProvider.Context context) {
            super(COLLAR);
        }

        @Override
        protected Direction facing(BlockState state) {
            return state.getValue(ActuatorBlock.FACING);
        }

        @Override
        protected void move(ActuatorBlockEntity actuator, float partialTick, PoseStack pose) {
            pose.translate(0, 0, STROKE * actuator.stroke(partialTick));
        }
    }
}
