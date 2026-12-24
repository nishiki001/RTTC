package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.arcade.ClawMachineBlock;
import io.github.nishiki001.rttc.content.arcade.ClawMachineBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** The prizes, and the claw on its rope. */
final class ClawMachineRenderer extends MovingPartRenderer<ClawMachineBlockEntity> {
    static final ModelResourceLocation CLAW = ModelResourceLocation.standalone(RTTC.id("block/claw_machine_claw")), FINGER = ModelResourceLocation.standalone(RTTC.id("block/claw_machine_finger")),
            ROPE = ModelResourceLocation.standalone(RTTC.id("block/claw_machine_rope")), RAIL = ModelResourceLocation.standalone(RTTC.id("block/claw_machine_rail"));
    /** From the middle of the lower block: the prizes, the roof, and the claw when it is up and down. */
    private static final float PRIZES = 0.56F, ROOF = 1.3F, HIGH = 1.16F, LOW = 0.82F;
    private static final float SIZE = 0.34F, OPEN = 38, SHUT = 8;
    private static final int FINGERS = 4, DISTANCE = 32;

    private final ItemRenderer items;

    ClawMachineRenderer(BlockEntityRendererProvider.Context context) {
        this.items = context.getItemRenderer();
    }

    @Override
    protected Direction facing(BlockState state) {
        return state.getValue(ClawMachineBlock.FACING);
    }

    @Override
    public void render(ClawMachineBlockEntity machine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        int inside = LevelRenderer.getLightColor(machine.getLevel(), machine.getBlockPos().above());
        pose.pushPose();
        toFront(facing(machine.getBlockState()), pose);
        for (int slot = 0; slot < ClawMachineBlockEntity.SLOTS; slot++) {
            item(machine, machine.prizes.getStackInSlot(slot), ClawMachineBlockEntity.place(slot % ClawMachineBlockEntity.ROW), PRIZES, ClawMachineBlockEntity.place(slot / ClawMachineBlockEntity.ROW), 40 * slot, pose, buffers, inside);
        }
        float x = machine.x(partialTick), z = machine.z(partialTick), y = HIGH, shut = 0;
        if (machine.phase() == ClawMachineBlockEntity.Phase.GRABS) {
            float time = machine.time(partialTick);
            float home = part(time, ClawMachineBlockEntity.UP, ClawMachineBlockEntity.HOME);
            y = Mth.lerp(part(time, 0, ClawMachineBlockEntity.DOWN) - part(time, ClawMachineBlockEntity.CLOSED, ClawMachineBlockEntity.UP), HIGH, LOW);
            shut = part(time, ClawMachineBlockEntity.DOWN, ClawMachineBlockEntity.CLOSED) - part(time, ClawMachineBlockEntity.HOME, ClawMachineBlockEntity.HOME + 4);
            float fallen = part(time, ClawMachineBlockEntity.HOME, ClawMachineBlockEntity.DONE);
            x = Mth.lerp(home, x, -ClawMachineBlockEntity.REACH);
            z = Mth.lerp(home, z, -ClawMachineBlockEntity.REACH);
            item(machine, machine.caught(), x, y - (LOW - PRIZES) - fallen * fallen * (HIGH - LOW), z, 0, pose, buffers, inside);
        }
        pose.pushPose();
        pose.translate(0, ROOF, z);
        draw(RAIL, pose, buffers, inside, overlay);
        pose.popPose();
        pose.translate(x, y, z);
        draw(CLAW, pose, buffers, inside, overlay);
        for (int finger = 0; finger < FINGERS; finger++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(45 + 360F * finger / FINGERS));
            pose.translate(0, 0, 0.04F);
            pose.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(shut, OPEN, SHUT)));
            draw(FINGER, pose, buffers, inside, overlay);
            pose.popPose();
        }
        pose.translate(0, (ROOF - y) / 2, 0);
        pose.scale(1, ROOF - y, 1);
        draw(ROPE, pose, buffers, inside, overlay);
        pose.popPose();
    }

    /** How much of the time from one moment to the other has gone by, from 0 to 1. */
    private static float part(float time, int from, int to) {
        return Mth.clamp((time - from) / (to - from), 0, 1);
    }

    private void item(ClawMachineBlockEntity machine, ItemStack stack, float x, float y, float z, float turned, PoseStack pose, MultiBufferSource buffers, int light) {
        if (!stack.isEmpty()) {
            pose.pushPose();
            pose.translate(x, y, z);
            pose.mulPose(Axis.YP.rotationDegrees(180 + turned % 60 - 30));
            pose.scale(SIZE, SIZE, SIZE);
            this.items.renderStatic(stack, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, pose, buffers, machine.getLevel(), 0);
            pose.popPose();
        }
    }

    @Override
    public AABB getRenderBoundingBox(ClawMachineBlockEntity machine) {
        return new AABB(machine.getBlockPos()).expandTowards(0, 1, 0);
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }
}
