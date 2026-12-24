package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.arm.RobotArmBlock;
import io.github.nishiki001.rttc.content.arm.RobotArmBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Two links of the same length between the shoulder and the claw, with the elbow above them. */
final class RobotArmRenderer extends MovingPartRenderer<RobotArmBlockEntity> {
    static final ModelResourceLocation LINK = ModelResourceLocation.standalone(RTTC.id("block/robot_arm_link")), CLAW = ModelResourceLocation.standalone(RTTC.id("block/robot_arm_claw"));
    /** In blocks, above the bottom of the block; the claw is higher on its way, to get over things. */
    private static final double SHOULDER = 0.85, CLAW_HEIGHT = 1.35, LIFT = 0.8;
    private static final double LENGTH = 1.65;
    private static final float ITEM = 0.5F, ITEM_BELOW = 0.42F;

    private final ItemRenderer items;

    RobotArmRenderer(BlockEntityRendererProvider.Context context) {
        this.items = context.getItemRenderer();
    }

    @Override
    public void render(RobotArmBlockEntity arm, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        double way = arm.way(partialTick), far = arm.reach(way), up = CLAW_HEIGHT - SHOULDER + LIFT * Math.sin(Math.PI * way);
        double straight = Math.min(2 * LENGTH - 0.01, Math.hypot(far, up)), angle = Math.atan2(up, far) + Math.acos(straight / (2 * LENGTH));
        Vec3 shoulder = new Vec3(0, SHOULDER, 0), elbow = new Vec3(0, SHOULDER + LENGTH * Math.sin(angle), -LENGTH * Math.cos(angle)), claw = new Vec3(0, SHOULDER + up, -far);
        Vec3 origin = Vec3.atBottomCenterOf(arm.getBlockPos());
        int above = LevelRenderer.getLightColor(arm.getLevel(), arm.getBlockPos().above());
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        // ahead is north now, and behind is half a turn away from it
        pose.mulPose(Axis.YP.rotationDegrees(180 - arm.getBlockState().getValue(RobotArmBlock.FACING).toYRot() + (float) (180 * (1 - way))));
        RopeRenderer.piece(LINK, arm.getLevel(), origin, shoulder, elbow.subtract(shoulder), pose, buffers);
        RopeRenderer.piece(LINK, arm.getLevel(), origin, elbow, claw.subtract(elbow), pose, buffers);
        pose.translate(claw.x, claw.y, claw.z);
        draw(CLAW, pose, buffers, above, overlay);
        if (!arm.held().isEmpty()) {
            pose.translate(0, -ITEM_BELOW, 0);
            pose.scale(ITEM, ITEM, ITEM);
            this.items.renderStatic(arm.held(), ItemDisplayContext.FIXED, above, OverlayTexture.NO_OVERLAY, pose, buffers, arm.getLevel(), 0);
        }
        pose.popPose();
    }

    @Override
    public AABB getRenderBoundingBox(RobotArmBlockEntity arm) {
        return new AABB(arm.getBlockPos()).inflate(RobotArmBlockEntity.REACH, 0, RobotArmBlockEntity.REACH).expandTowards(0, 2, 0);
    }
}
