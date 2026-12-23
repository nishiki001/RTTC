package io.github.nishiki001.rttc.client;

import java.util.function.Predicate;
import net.minecraft.world.phys.AABB;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.fluid.TankBlock;
import io.github.nishiki001.rttc.content.fluid.TankBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor;
import net.minecraft.world.inventory.InventoryMenu;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/** The fluid in a tank: as high as it is full. A gas fills all of it, but is thin when there is little. */
public final class TankRenderer implements BlockEntityRenderer<TankBlockEntity> {
    /** Just inside the glass, or they would flicker. */
    private static final float EDGE = 0.01F;

    public TankRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TankBlockEntity tank, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (tank.getBlockState().getBlock() instanceof TankBlock) {
            draw(tank.tank.getFluid(), tank.level(), pose, buffers, light);
        }
    }

    /** level is from 0 to 1. */
    static void draw(FluidStack fluid, float level, PoseStack pose, MultiBufferSource buffers, int light) {
        if (!fluid.isEmpty()) {
            float top = fluid.getFluidType().isLighterThanAir() ? 1 - EDGE : EDGE + (1 - 2 * EDGE) * level;
            draw(fluid, level, new AABB(EDGE, EDGE, EDGE, 1 - EDGE, top, 1 - EDGE), side -> true, pose, buffers, light);
        }
    }

    /** A box of fluid in the block with some of its faces. A gas is as thick as density says, from 0 to 1. */
    static void draw(FluidStack fluid, float density, AABB box, Predicate<Direction> faces, PoseStack pose, MultiBufferSource buffers, int light) {
        IClientFluidTypeExtensions look = IClientFluidTypeExtensions.of(fluid.getFluid());
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(look.getStillTexture(fluid));
        boolean gas = fluid.getFluidType().isLighterThanAir();
        int color = look.getTintColor(fluid);
        if (gas) {
            color = FastColor.ARGB32.color((int) (FastColor.ARGB32.alpha(color) * (0.25F + 0.75F * density)), color);
        }
        int glow = Math.max(fluid.getFluidType().getLightLevel(fluid), light >> 4 & 15) << 4 | light & 0xF00000;
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS));
        for (Direction side : Direction.values()) {
            if (faces.test(side)) {
                face(pose.last(), buffer, sprite, side, box, color, glow);
            }
        }
    }

    private static void face(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, Direction side, AABB box, int color, int light) {
        float x1 = (float) box.minX, y1 = (float) box.minY, z1 = (float) box.minZ, x2 = (float) box.maxX, y2 = (float) box.maxY, z2 = (float) box.maxZ;
        float[][] corners = switch (side) {
            case DOWN -> new float[][] {{x1, y1, z2}, {x1, y1, z1}, {x2, y1, z1}, {x2, y1, z2}};
            case UP -> new float[][] {{x1, y2, z1}, {x1, y2, z2}, {x2, y2, z2}, {x2, y2, z1}};
            case NORTH -> new float[][] {{x2, y2, z1}, {x2, y1, z1}, {x1, y1, z1}, {x1, y2, z1}};
            case SOUTH -> new float[][] {{x1, y2, z2}, {x1, y1, z2}, {x2, y1, z2}, {x2, y2, z2}};
            case WEST -> new float[][] {{x1, y2, z1}, {x1, y1, z1}, {x1, y1, z2}, {x1, y2, z2}};
            case EAST -> new float[][] {{x2, y2, z2}, {x2, y1, z2}, {x2, y1, z1}, {x2, y2, z1}};
        };
        for (float[] c : corners) {
            float u = side.getAxis() == Direction.Axis.X ? c[2] : c[0], v = side.getAxis() == Direction.Axis.Y ? c[2] : 1 - c[1];
            buffer.addVertex(pose, c[0], c[1], c[2]).setColor(color).setUv(sprite.getU(u), sprite.getV(v)).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light).setNormal(pose, side.getStepX(), side.getStepY(), side.getStepZ());
        }
    }
}
