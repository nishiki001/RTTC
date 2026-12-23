package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.cultivator.CultivatorBlock;
import io.github.nishiki001.rttc.content.cultivator.CultivatorBlockEntity;
import io.github.nishiki001.rttc.content.cultivator.Field;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor;
import net.minecraft.world.phys.AABB;

/** Shows the four quarters of the field while one holds a wrench. */
final class CultivatorRenderer implements BlockEntityRenderer<CultivatorBlockEntity> {
    private static final int WIDEST = Field.width(3) / 2 + 3; // from the controller

    CultivatorRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(CultivatorBlockEntity machine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!Minecraft.getInstance().player.getMainHandItem().is(ModItems.WRENCH)) {
            return;
        }
        BlockPos at = machine.getBlockPos();
        Direction facing = machine.getBlockState().getValue(CultivatorBlock.FACING);
        Field field = Field.of(at, facing, Math.max(1, CultivatorBlock.sizeAt(machine.getLevel(), at, facing, 0)));
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        for (int i = 0; i < Field.QUARTERS; i++) {
            AABB quarter = AABB.encapsulatingFullBlocks(field.place(i, 0), field.place(i, field.places() - 1)).move(-at.getX(), -at.getY(), -at.getZ()).setMaxY(0.5).deflate(0.08);
            int colour = CultivatorScreen.COLOURS[i];
            LevelRenderer.renderLineBox(pose, lines, quarter, FastColor.ARGB32.red(colour) / 255F, FastColor.ARGB32.green(colour) / 255F, FastColor.ARGB32.blue(colour) / 255F, 1);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(CultivatorBlockEntity machine) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(CultivatorBlockEntity machine) {
        return new AABB(machine.getBlockPos()).inflate(WIDEST, 1, WIDEST);
    }
}
