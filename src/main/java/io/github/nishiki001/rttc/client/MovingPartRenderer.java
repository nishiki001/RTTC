package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.kinetic.FacingMachineBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/** For machines with parts that move: draws block models where the machine wants them. */
abstract class MovingPartRenderer<T extends BlockEntity> implements BlockEntityRenderer<T> {
    protected Direction facing(BlockState state) {
        return state.getValue(FacingMachineBlock.FACING);
    }

    /** From here on, 0 is the middle of the block and the machine faces north. */
    protected static void toFront(Direction facing, PoseStack pose) {
        pose.translate(0.5, 0.5, 0.5);
        if (facing.getAxis().isVertical()) {
            pose.mulPose(Axis.XP.rotationDegrees(facing == Direction.UP ? 90 : -90));
        } else {
            pose.mulPose(Axis.YP.rotationDegrees(180 - facing.toYRot()));
        }
    }

    /** The model with its middle at 0. It must be registered in {@link RTTCClient}. */
    protected static void draw(ModelResourceLocation part, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        draw(part, 0xFFFFFF, pose, buffers, light, overlay);
    }

    /** The same with a colour on the faces that have a tint. */
    protected static void draw(ModelResourceLocation part, int color, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(-0.5, -0.5, -0.5);
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.getBlockRenderer().getModelRenderer().renderModel(pose.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), null,
                minecraft.getModelManager().getModel(part), FastColor.ARGB32.red(color) / 255F, FastColor.ARGB32.green(color) / 255F,
                FastColor.ARGB32.blue(color) / 255F, light, overlay, ModelData.EMPTY, RenderType.cutout());
        pose.popPose();
    }

    /** What has been hit rocks, the less the higher the divisor. */
    static void wobble(VehicleEntity vehicle, float partialTick, float divisor, PoseStack pose) {
        float hurt = vehicle.getHurtTime() - partialTick;
        if (hurt > 0) {
            pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(hurt) * hurt * Math.max(0, vehicle.getDamage() - partialTick) / divisor * vehicle.getHurtDir()));
        }
    }
}
