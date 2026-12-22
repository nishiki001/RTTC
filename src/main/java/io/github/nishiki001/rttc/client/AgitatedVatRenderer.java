package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.leather.AgitatedVatBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.model.data.ModelData;

/** What is in an open vat: the propeller, the water, and the hides or leather floating on it. The lid hides all of it, but has a crank that turns. */
public final class AgitatedVatRenderer implements BlockEntityRenderer<AgitatedVatBlockEntity> {
    static final ModelResourceLocation PROPELLER = ModelResourceLocation.standalone(RTTC.id("block/agitated_vat_propeller"));
    /** The same axle, where it comes out of the lid. */
    static final ModelResourceLocation CRANK = ModelResourceLocation.standalone(RTTC.id("block/agitated_vat_crank"));
    private static final ResourceLocation WATER = ResourceLocation.withDefaultNamespace("block/water_still");
    private static final float WALL = 2 / 16F, BOTTOM = 2 / 16F, DEPTH = 12 / 16F;
    private static final int TANNED = 0xFF6B4423;

    private final BlockRenderDispatcher blocks;
    private final ItemRenderer items;

    public AgitatedVatRenderer(BlockEntityRendererProvider.Context context) {
        this.blocks = context.getBlockRenderDispatcher();
        this.items = context.getItemRenderer();
    }

    @Override
    public void render(AgitatedVatBlockEntity vat, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-vat.angle(partialTick)));
        pose.translate(-0.5, 0, -0.5);
        this.blocks.getModelRenderer().renderModel(pose.last(), buffers.getBuffer(Sheets.cutoutBlockSheet()), null,
                Minecraft.getInstance().getModelManager().getModel(vat.isSealed() ? CRANK : PROPELLER), 1, 1, 1, light, overlay, ModelData.EMPTY, RenderType.cutout());
        pose.popPose();
        if (vat.isSealed()) {
            return;
        }

        float surface = BOTTOM + DEPTH * vat.tank.getFluidAmount() / vat.tank.getCapacity();
        ItemStack floating = vat.items.getStackInSlot(vat.items.getStackInSlot(AgitatedVatBlockEntity.RESULT).isEmpty()
                ? AgitatedVatBlockEntity.HIDES : AgitatedVatBlockEntity.RESULT);
        if (!floating.isEmpty()) {
            int seen = Math.min(4, (floating.getCount() + 3) / 4);
            for (int i = 0; i < seen; i++) {
                pose.pushPose();
                pose.translate(i % 2 == 0 ? 0.36 : 0.64, surface + 0.02 + i * 0.004, i / 2 % 2 == 0 ? 0.38 : 0.62);
                pose.mulPose(Axis.YP.rotationDegrees(i * 70 + 20));
                pose.mulPose(Axis.XP.rotationDegrees(90));
                pose.scale(0.4F, 0.4F, 0.4F);
                this.items.renderStatic(floating, ItemDisplayContext.FIXED, light, overlay, pose, buffers, vat.getLevel(), i);
                pose.popPose();
            }
        }
        if (!vat.tank.isEmpty()) {
            int water = BiomeColors.getAverageWaterColor(vat.getLevel(), vat.getBlockPos());
            boolean tanning = !vat.items.getStackInSlot(AgitatedVatBlockEntity.AGENT).isEmpty();
            water(pose, buffers.getBuffer(RenderType.translucentMovingBlock()), surface, FastColor.ARGB32.color(tanning ? 230 : 200, tanning ? TANNED : water), light);
        }
    }

    private static void water(PoseStack pose, VertexConsumer buffer, float y, int color, int light) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(WATER);
        float near = WALL, far = 1 - WALL;
        float[][] corners = {{near, near}, {near, far}, {far, far}, {far, near}};
        for (float[] corner : corners) {
            buffer.addVertex(pose.last(), corner[0], y, corner[1]).setColor(color).setUv(sprite.getU(corner[0]), sprite.getV(corner[1])).setLight(light)
                    .setNormal(pose.last(), 0, 1, 0);
        }
    }
}
