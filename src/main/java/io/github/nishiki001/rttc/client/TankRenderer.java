package io.github.nishiki001.rttc.client;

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
        if (fluid.isEmpty()) {
            return;
        }
        IClientFluidTypeExtensions look = IClientFluidTypeExtensions.of(fluid.getFluid());
        TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(look.getStillTexture(fluid));
        boolean gas = fluid.getFluidType().isLighterThanAir();
        int color = look.getTintColor(fluid);
        if (gas) {
            color = FastColor.ARGB32.color((int) (FastColor.ARGB32.alpha(color) * (0.25F + 0.75F * level)), color);
        }
        int glow = Math.max(fluid.getFluidType().getLightLevel(fluid), light >> 4 & 15) << 4 | light & 0xF00000;
        float top = gas ? 1 - EDGE : EDGE + (1 - 2 * EDGE) * level;
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS));
        for (Direction side : Direction.values()) {
            face(pose.last(), buffer, sprite, side, top, color, glow);
        }
    }

    private static void face(PoseStack.Pose pose, VertexConsumer buffer, TextureAtlasSprite sprite, Direction side, float top, int color, int light) {
        float a = EDGE, b = 1 - EDGE;
        float[][] corners = switch (side) {
            case DOWN -> new float[][] {{a, a, b}, {a, a, a}, {b, a, a}, {b, a, b}};
            case UP -> new float[][] {{a, top, a}, {a, top, b}, {b, top, b}, {b, top, a}};
            case NORTH -> new float[][] {{b, top, a}, {b, a, a}, {a, a, a}, {a, top, a}};
            case SOUTH -> new float[][] {{a, top, b}, {a, a, b}, {b, a, b}, {b, top, b}};
            case WEST -> new float[][] {{a, top, a}, {a, a, a}, {a, a, b}, {a, top, b}};
            case EAST -> new float[][] {{b, top, b}, {b, a, b}, {b, a, a}, {b, top, a}};
        };
        for (float[] c : corners) {
            float u = side.getAxis() == Direction.Axis.X ? c[2] : c[0], v = side.getAxis() == Direction.Axis.Y ? c[2] : 1 - c[1];
            buffer.addVertex(pose, c[0], c[1], c[2]).setColor(color).setUv(sprite.getU(u), sprite.getV(v)).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light).setNormal(pose, side.getStepX(), side.getStepY(), side.getStepZ());
        }
    }
}
