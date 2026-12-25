package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.door.VaultDoorBlock;
import io.github.nishiki001.rttc.content.door.VaultDoorBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** The round leaf, with a wheel on both sides that turns before it swings out. */
final class VaultDoorRenderer extends MovingPartRenderer<VaultDoorBlockEntity> {
    static final ModelResourceLocation LEAF = ModelResourceLocation.standalone(RTTC.id("block/vault_door_leaf")), WHEEL = ModelResourceLocation.standalone(RTTC.id("block/vault_door_wheel"));
    private static final float SWING = 110, TURNS = 270;
    /** The hinge, from the middle of the door. */
    private static final float HINGE_X = -20 / 16F, HINGE_Z = -6 / 16F, FRONT = -7.5F / 16, BACK = 6.5F / 16;

    VaultDoorRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    protected Direction facing(BlockState state) {
        return state.getValue(VaultDoorBlock.FACING);
    }

    @Override
    public void render(VaultDoorBlockEntity door, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        float open = door.open(partialTick), turned = Mth.clamp(open * 3, 0, 1), swung = Mth.clamp((open * 3 - 1) / 2, 0, 1);
        pose.pushPose();
        toFront(facing(door.getBlockState()), pose);
        pose.translate(HINGE_X, 0, HINGE_Z);
        pose.mulPose(Axis.YP.rotationDegrees(SWING * swung * swung * (3 - 2 * swung)));
        pose.translate(-HINGE_X, 0, -HINGE_Z);
        draw(LEAF, pose, buffers, light, overlay);
        pose.mulPose(Axis.ZP.rotationDegrees(TURNS * turned));
        for (float z : new float[] {FRONT, BACK}) {
            pose.pushPose();
            pose.translate(0, 0, z);
            draw(WHEEL, pose, buffers, light, overlay);
            pose.popPose();
        }
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(VaultDoorBlockEntity door) {
        return new AABB(door.getBlockPos()).inflate(4);
    }
}
