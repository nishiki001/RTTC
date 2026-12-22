package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.model.data.ModelData;

/** The moving part of a steam machine, on top of its ordinary block model. */
public abstract class SteamRenderers<T extends BlockEntity> implements BlockEntityRenderer<T> {
    static final ModelResourceLocation FLYWHEEL = ModelResourceLocation.standalone(RTTC.id("block/steam_engine_flywheel"));
    static final ModelResourceLocation HAMMER_HEAD = ModelResourceLocation.standalone(RTTC.id("block/trip_hammer_head"));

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
        pose.mulPose(Axis.YP.rotationDegrees(180 - machine.getBlockState().getValue(FacingMachineBlock.FACING).toYRot()));
        move(machine, partialTick, pose);
        pose.translate(-0.5, -0.5, -0.5);
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), null,
                minecraft.getModelManager().getModel(this.part), 1, 1, 1, light, overlay, ModelData.EMPTY, RenderType.cutout());
        pose.popPose();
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
        private static final float STROKE = 2.9F / 16F;

        TripHammer(BlockEntityRendererProvider.Context context) {
            super(HAMMER_HEAD);
        }

        @Override
        protected void move(TripHammerBlockEntity hammer, float partialTick, PoseStack pose) {
            pose.translate(0, STROKE * hammer.lift(partialTick), 0);
        }
    }
}
