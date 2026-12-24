package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.kinetic.RotorBlock;
import io.github.nishiki001.rttc.kinetic.RotorBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Draws what turns around the axle of a {@link RotorBlock}; the axle is an ordinary block model. Everything is modelled around the X axis. */
public abstract class RotorRenderer implements BlockEntityRenderer<RotorBlockEntity> {
    private final BlockRenderDispatcher blocks;
    private final int radius, viewDistance;

    /** radius in blocks beyond the axle's own. */
    protected RotorRenderer(BlockEntityRendererProvider.Context context, int radius, int viewDistance) {
        this.blocks = context.getBlockRenderDispatcher();
        this.radius = radius;
        this.viewDistance = viewDistance;
    }

    /** With the axle in the middle of the model's block. */
    protected abstract void draw(Brush brush, PoseStack pose);

    protected interface Brush {
        void model(ModelResourceLocation model);
    }

    @Override
    public void render(RotorBlockEntity rotor, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        VertexConsumer buffer = buffers.getBuffer(Sheets.cutoutBlockSheet());
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        if (rotor.getBlockState().getValue(RotorBlock.AXIS) == Direction.Axis.Z) {
            pose.mulPose(Axis.YP.rotationDegrees(-90)); // X becomes Z
        }
        pose.mulPose(Axis.XP.rotationDegrees(rotor.angle(partialTick)));
        draw(model -> {
            pose.pushPose();
            pose.translate(-0.5, -0.5, -0.5);
            this.blocks.getModelRenderer().renderModel(pose.last(), buffer, null, Minecraft.getInstance().getModelManager().getModel(model), 1, 1, 1,
                    light, overlay, ModelData.EMPTY, RenderType.cutout());
            pose.popPose();
        }, pose);
        pose.popPose();
    }

    @Override
    public int getViewDistance() {
        return this.viewDistance;
    }

    @Override
    public AABB getRenderBoundingBox(RotorBlockEntity rotor) {
        return new AABB(rotor.getBlockPos()).inflate(this.radius);
    }

    static final class WaterWheel extends RotorRenderer {
        static final ModelResourceLocation WHEEL = ModelResourceLocation.standalone(RTTC.id("block/water_wheel_rotor"));

        WaterWheel(BlockEntityRendererProvider.Context context) {
            super(context, 1, 128);
        }

        @Override
        protected void draw(Brush brush, PoseStack pose) {
            brush.model(WHEEL);
        }
    }

    /** A model can't be 5 blocks big, so it is drawn larger than it is made. */
    static final class Treadwheel extends RotorRenderer {
        static final ModelResourceLocation WHEEL = ModelResourceLocation.standalone(RTTC.id("block/treadwheel_rotor"));
        private static final float LARGER = 5 / 3F;

        Treadwheel(BlockEntityRendererProvider.Context context) {
            super(context, 2, 128);
        }

        @Override
        protected void draw(Brush brush, PoseStack pose) {
            pose.pushPose();
            pose.scale(1, LARGER, LARGER);
            brush.model(WHEEL);
            pose.popPose();
        }
    }

    /** A model can't be 9 blocks big, so each sail is drawn by itself. */
    static final class Windmill extends RotorRenderer {
        static final ModelResourceLocation HUB = ModelResourceLocation.standalone(RTTC.id("block/windmill_hub"));
        static final ModelResourceLocation SAIL = ModelResourceLocation.standalone(RTTC.id("block/windmill_sail"));

        Windmill(BlockEntityRendererProvider.Context context) {
            super(context, 4, 256);
        }

        /** Or the sails would vanish when only the axle is out of sight. */
        @Override
        public boolean shouldRenderOffScreen(RotorBlockEntity rotor) {
            return true;
        }

        @Override
        protected void draw(Brush brush, PoseStack pose) {
            brush.model(HUB);
            for (int i = 0; i < 4; i++) {
                pose.pushPose();
                pose.mulPose(Axis.XP.rotationDegrees(90 * i));
                pose.translate(0, 3, 0); // beyond the hub's arms
                brush.model(SAIL);
                pose.popPose();
            }
        }
    }
}
