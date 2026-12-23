package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.cultivator.CultivatorBlock;
import io.github.nishiki001.rttc.content.cultivator.CultivatorBlockEntity;
import io.github.nishiki001.rttc.content.cultivator.Field;
import io.github.nishiki001.rttc.content.cultivator.Roof;
import io.github.nishiki001.rttc.registry.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/** Shows the four quarters of the field while one holds a wrench or a boom in one's hand. */
final class CultivatorRenderer implements BlockEntityRenderer<CultivatorBlockEntity> {
    CultivatorRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(CultivatorBlockEntity machine, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ItemStack held = Minecraft.getInstance().player.getMainHandItem();
        if (!held.is(ModItems.WRENCH) && !held.is(ModItems.CULTIVATOR_BOOM)) {
            return;
        }
        BlockPos at = machine.getBlockPos();
        Direction facing = machine.getBlockState().getValue(CultivatorBlock.FACING);
        Field field = Field.of(at, facing, Roof.read(machine.getLevel(), at, facing).radius());
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        for (int i = 0; i < Field.QUARTERS; i++) {
            AABB quarter = AABB.encapsulatingFullBlocks(field.place(i, 0), field.place(i, field.places() - 1)).move(-at.getX(), -at.getY(), -at.getZ()).setMaxY(0.5).deflate(0.05);
            LevelRenderer.renderLineBox(pose, lines, quarter, 1, 0.8F, 0.1F, 1);
        }
    }

    @Override
    public boolean shouldRenderOffScreen(CultivatorBlockEntity machine) {
        return true;
    }

    @Override
    public AABB getRenderBoundingBox(CultivatorBlockEntity machine) {
        return new AABB(machine.getBlockPos()).inflate(Roof.WIDEST + 2, 1, Roof.WIDEST + 2);
    }
}
