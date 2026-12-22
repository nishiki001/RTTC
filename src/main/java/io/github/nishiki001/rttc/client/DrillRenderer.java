package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.steam.DrillBlock;
import io.github.nishiki001.rttc.content.steam.DrillBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The rods in the derrick and in the hole, and the bit at their end. */
public final class DrillRenderer extends MovingPartRenderer<DrillBlockEntity> {
    static final ModelResourceLocation ROD = ModelResourceLocation.standalone(RTTC.id("block/bronze_shaft"));
    static final ModelResourceLocation BIT = ModelResourceLocation.standalone(RTTC.id("block/drill_bit"));
    /** The derrick's open layers. */
    private static final int ABOVE = 2;
    private static final int SEEN = 48;

    public DrillRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(DrillBlockEntity drill, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockPos hole = DrillBlock.hole(drill.getBlockState(), BlockPos.ZERO);
        int eyes = Mth.floor(drill.getBlockPos().getY() - Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().y); // only the part of a deep hole one can see
        for (int layer = Math.max(-ABOVE, eyes - SEEN); layer <= Math.min(drill.depth(), eyes + SEEN); layer++) {
            boolean bit = layer == drill.depth();
            BlockPos pos = drill.getBlockPos().offset(hole).below(layer);
            pose.pushPose();
            pose.translate(hole.getX() + 0.5, -layer, hole.getZ() + 0.5);
            pose.mulPose(Axis.YP.rotationDegrees(drill.angle(partialTick)));
            pose.translate(0, 0.5, 0);
            draw(bit ? BIT : ROD, pose, buffers, LevelRenderer.getLightColor(drill.getLevel(), pos), overlay);
            pose.popPose();
        }
    }

    /** Or the rods would vanish when only the drill is out of sight. */
    @Override
    public boolean shouldRenderOffScreen(DrillBlockEntity drill) {
        return true;
    }

    /** Also from the bottom of a deep hole. */
    @Override
    public boolean shouldRender(DrillBlockEntity drill, Vec3 camera) {
        return Vec3.atCenterOf(drill.getBlockPos()).multiply(1, 0, 1).closerThan(camera.multiply(1, 0, 1), getViewDistance());
    }

    @Override
    public AABB getRenderBoundingBox(DrillBlockEntity drill) {
        return new AABB(drill.getBlockPos().offset(DrillBlock.hole(drill.getBlockState(), BlockPos.ZERO))).expandTowards(0, -drill.depth(), 0).expandTowards(0, ABOVE, 0);
    }
}
