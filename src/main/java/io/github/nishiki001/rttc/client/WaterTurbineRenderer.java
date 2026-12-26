package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.dam.WaterTurbineBlock;
import io.github.nishiki001.rttc.content.dam.WaterTurbineBlockEntity;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

/** The wheel between its bearings, and the water that runs out of the grates, over it and down in front. */
final class WaterTurbineRenderer extends MovingPartRenderer<WaterTurbineBlockEntity> {
    /** A bucket with its piece of the rim, a pair of spokes, and the axle. */
    static final List<ModelResourceLocation> WHEEL = Stream.of("bucket", "spokes", "axle").map(name -> ModelResourceLocation.standalone(RTTC.id("block/water_turbine_" + name))).toList();
    private static final int BUCKETS = 16, SPOKES = 8, DISTANCE = 192;
    /** From the axle to the middle of these parts. */
    private static final float BUCKET = 3.4F, SPOKE = 1.6F;

    /** Seen from where the shaft comes out with the dam on the left, from the middle of the axle, one point every half block. */
    private static final List<Vec2> WATER = water();
    private static final float STEP = 0.5F, HALF = 1.38F;
    private static final int ACROSS = 3, OPAQUE = 0xD8;
    /** Where the water turns white, and how white. */
    private static final int FOAM_FROM = 12, FOAM = 0x70FFFFFF;

    private static List<Vec2> water() {
        List<Vec2> corners = new ArrayList<>(List.of(new Vec2(4.6F, 4.8F), new Vec2(2.6F, 4.75F), new Vec2(2, 4.55F)));
        for (int angle = -18; angle <= 96; angle += 6) {
            corners.add(new Vec2(-4.42F * Mth.sin(angle * Mth.DEG_TO_RAD), 4.42F * Mth.cos(angle * Mth.DEG_TO_RAD)));
        }
        corners.add(new Vec2(-4.45F, -5.45F));
        List<Vec2> points = new ArrayList<>(List.of(corners.getFirst()));
        float left = STEP;
        for (int i = 1; i < corners.size(); i++) {
            Vec2 from = corners.get(i - 1), way = corners.get(i).add(from.negated());
            float length = way.length(), at = left;
            for (; at <= length; at += STEP) {
                points.add(from.add(way.scale(at / length)));
            }
            left = at - length;
        }
        points.add(corners.getLast());
        return points;
    }

    @Override
    public void render(WaterTurbineBlockEntity turbine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!turbine.isWhole()) {
            return;
        }
        BlockPos hub = turbine.hub();
        int bright = LevelRenderer.getLightColor(turbine.getLevel(), hub);
        pose.pushPose();
        toFront(WaterTurbineBlock.toShaft(turbine.getBlockState(), turbine.size()), pose);
        pose.translate(0, 0, 2);
        if (turbine.size() == 1) { // the same from the other side
            pose.mulPose(Axis.YP.rotationDegrees(180));
        }
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(turbine.spin.angle(partialTick)));
        for (int i = 0; i < BUCKETS; i++) {
            part(WHEEL.getFirst(), 360F * i / BUCKETS, BUCKET, i % 2 == 0 ? 1 : 0.996F, pose, buffers, bright, overlay);
        }
        for (int i = 0; i < SPOKES; i++) {
            part(WHEEL.get(1), 360F * i / SPOKES, SPOKE, i % 2 == 0 ? 0.99F : 0.985F, pose, buffers, bright, overlay);
        }
        part(WHEEL.get(2), 0, 0, 1, pose, buffers, bright, overlay);
        part(WHEEL.get(2), 45, 0, 0.999F, pose, buffers, bright, overlay);
        pose.popPose();
        if (turbine.getBlockState().getValue(KineticPart.TURNING)) {
            pour(0, FastColor.ARGB32.color(OPAQUE, BiomeColors.getAverageWaterColor(turbine.getLevel(), hub)), pose, buffers, bright);
            pose.translate(-0.05F, 0.05F, 0);
            pour(FOAM_FROM, FOAM, pose, buffers, bright);
        }
        pose.popPose();
    }

    /** wide is a little different for neighbours, or they would flicker where they overlap. */
    private static void part(ModelResourceLocation model, float angle, float out, float wide, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.mulPose(Axis.ZP.rotationDegrees(angle));
        pose.translate(0, out, 0);
        pose.scale(1, 1, wide);
        draw(model, pose, buffers, light, overlay);
        pose.popPose();
    }

    private static void pour(int first, int color, PoseStack pose, MultiBufferSource buffers, int light) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(IClientFluidTypeExtensions.of(Fluids.WATER).getFlowingTexture());
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucent(InventoryMenu.BLOCK_ATLAS));
        for (int i = first; i + 1 < WATER.size(); i++) {
            Vec2 from = WATER.get(i), to = WATER.get(i + 1);
            float v = i % 4 / 4F;
            for (int column = 0; column < ACROSS; column++) {
                float z1 = Mth.lerp(column / (float) ACROSS, -HALF, HALF), z2 = Mth.lerp((column + 1F) / ACROSS, -HALF, HALF);
                corner(buffer, pose, from, z1, sprite.getU(0), sprite.getV(v), color, light);
                corner(buffer, pose, to, z1, sprite.getU(0), sprite.getV(v + 0.25F), color, light);
                corner(buffer, pose, to, z2, sprite.getU(0.5F), sprite.getV(v + 0.25F), color, light);
                corner(buffer, pose, from, z2, sprite.getU(0.5F), sprite.getV(v), color, light);
            }
        }
    }

    private static void corner(VertexConsumer buffer, PoseStack pose, Vec2 at, float z, float u, float v, int color, int light) {
        buffer.addVertex(pose.last(), at.x, at.y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose.last(), 0, 1, 0);
    }

    @Override
    public boolean shouldRenderOffScreen(WaterTurbineBlockEntity turbine) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return DISTANCE;
    }

    @Override
    public AABB getRenderBoundingBox(WaterTurbineBlockEntity turbine) {
        return new AABB(turbine.hub()).inflate(6);
    }
}
