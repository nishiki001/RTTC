package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.electric.QuarryBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The frame around the hole, the two beams that carry the head, and the rods down to the bit. */
final class QuarryRenderer extends MovingPartRenderer<QuarryBlockEntity> {
    static final ModelResourceLocation BEAM = ModelResourceLocation.standalone(RTTC.id("block/quarry_beam"));
    /** At the corners, where beams meet a post or another beam. */
    static final ModelResourceLocation BEAM_BEGIN = ModelResourceLocation.standalone(RTTC.id("block/quarry_beam_begin")), BEAM_END = ModelResourceLocation.standalone(RTTC.id("block/quarry_beam_end")),
            POST_TOP = ModelResourceLocation.standalone(RTTC.id("block/quarry_post_top"));
    static final ModelResourceLocation HEAD = ModelResourceLocation.standalone(RTTC.id("block/quarry_head"));
    private static final int SEEN = 48, DISTANCE = 128;

    QuarryRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(QuarryBlockEntity quarry, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BoundingBox area = quarry.area();
        if (area == null) {
            return;
        }
        BlockPos at = quarry.getBlockPos();
        int bottom = at.getY(), top = bottom + QuarryBlockEntity.HEIGHT;
        int minX = area.minX() - 1, maxX = area.maxX() + 1, minZ = area.minZ() - 1, maxZ = area.maxZ() + 1;
        for (int x : new int[] {minX, maxX}) {
            for (int z : new int[] {minZ, maxZ}) {
                for (int y = bottom; y < top; y++) {
                    beam(BEAM, quarry, Direction.Axis.Y, x + 0.5, y + 0.5, z + 0.5, pose, buffers, overlay);
                }
                beam(POST_TOP, quarry, Direction.Axis.Y, x + 0.5, top + 0.5, z + 0.5, pose, buffers, overlay);
            }
        }
        alongX(quarry, minX, maxX, top, minZ + 0.5, pose, buffers, overlay);
        alongX(quarry, minX, maxX, top, maxZ + 0.5, pose, buffers, overlay);
        alongZ(quarry, minX + 0.5, top, minZ, maxZ, pose, buffers, overlay);
        alongZ(quarry, maxX + 0.5, top, minZ, maxZ, pose, buffers, overlay);
        Vec3 head = quarry.head(partialTick);
        if (head == null || quarry.isDone()) {
            return;
        }
        alongX(quarry, minX, maxX, top, head.z, pose, buffers, overlay);
        alongZ(quarry, head.x, top, minZ, maxZ, pose, buffers, overlay);
        part(HEAD, quarry, head.x, top + 0.5, head.z, pose, buffers, overlay);
        double eyes = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().y; // only the part of a deep hole one can see
        double end = Math.max(head.y + 1, eyes - SEEN);
        for (double y = Math.min(top - 0.5, eyes + SEEN); y > end; y--) {
            part(DrillRenderer.ROD, quarry, head.x, y, head.z, pose, buffers, overlay);
        }
        part(DrillRenderer.BIT, quarry, head.x, head.y + 0.8, head.z, pose, buffers, overlay);
    }

    private static void alongX(QuarryBlockEntity quarry, int minX, int maxX, int top, double z, PoseStack pose, MultiBufferSource buffers, int overlay) {
        for (int x = minX; x <= maxX; x++) {
            beam(x == minX ? BEAM_BEGIN : x == maxX ? BEAM_END : BEAM, quarry, Direction.Axis.X, x + 0.5, top + 0.5, z, pose, buffers, overlay);
        }
    }

    private static void alongZ(QuarryBlockEntity quarry, double x, int top, int minZ, int maxZ, PoseStack pose, MultiBufferSource buffers, int overlay) {
        for (int z = minZ; z <= maxZ; z++) {
            beam(z == minZ ? BEAM_BEGIN : z == maxZ ? BEAM_END : BEAM, quarry, Direction.Axis.Z, x, top + 0.5, z + 0.5, pose, buffers, overlay);
        }
    }

    private static void beam(ModelResourceLocation model, QuarryBlockEntity quarry, Direction.Axis axis, double x, double y, double z, PoseStack pose, MultiBufferSource buffers, int overlay) {
        pose.pushPose();
        move(quarry, x, y, z, pose);
        if (axis != Direction.Axis.Z) {
            pose.mulPose((axis == Direction.Axis.X ? Axis.YP : Axis.XP).rotationDegrees(90));
        }
        draw(model, pose, buffers, light(quarry, x, y, z), overlay);
        pose.popPose();
    }

    private static void part(ModelResourceLocation model, QuarryBlockEntity quarry, double x, double y, double z, PoseStack pose, MultiBufferSource buffers, int overlay) {
        pose.pushPose();
        move(quarry, x, y, z, pose);
        draw(model, pose, buffers, light(quarry, x, y, z), overlay);
        pose.popPose();
    }

    private static void move(QuarryBlockEntity quarry, double x, double y, double z, PoseStack pose) {
        BlockPos at = quarry.getBlockPos();
        pose.translate(x - at.getX(), y - at.getY(), z - at.getZ());
    }

    private static int light(QuarryBlockEntity quarry, double x, double y, double z) {
        return LevelRenderer.getLightColor(quarry.getLevel(), BlockPos.containing(x, y, z));
    }

    @Override
    public boolean shouldRenderOffScreen(QuarryBlockEntity quarry) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    /** Also from the bottom of a deep hole. */
    @Override
    public boolean shouldRender(QuarryBlockEntity quarry, Vec3 camera) {
        return Vec3.atCenterOf(quarry.getBlockPos()).multiply(1, 0, 1).closerThan(camera.multiply(1, 0, 1), getViewDistance());
    }

    @Override
    public AABB getRenderBoundingBox(QuarryBlockEntity quarry) {
        BoundingBox area = quarry.area();
        Vec3 head = quarry.head(1);
        return area == null || head == null ? new AABB(quarry.getBlockPos())
                : new AABB(area.minX() - 1, Mth.floor(head.y), area.minZ() - 1, area.maxX() + 2, quarry.getBlockPos().getY() + QuarryBlockEntity.HEIGHT + 1, area.maxZ() + 2);
    }
}
