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
        Paint paint = Paint.of(fluid, density, buffers, light);
        for (Direction side : Direction.values()) {
            if (faces.test(side)) {
                paint.face(pose.last(), side, box);
            }
        }
    }

    /** How a fluid looks: looked up once for all the faces of a block. */
    record Paint(VertexConsumer buffer, TextureAtlasSprite sprite, int color, int light) {
        static Paint of(FluidStack fluid, float density, MultiBufferSource buffers, int light) {
            IClientFluidTypeExtensions look = IClientFluidTypeExtensions.of(fluid.getFluid());
            TextureAtlasSprite sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(look.getStillTexture(fluid));
            int color = look.getTintColor(fluid);
            if (fluid.getFluidType().isLighterThanAir()) {
                color = FastColor.ARGB32.color((int) (FastColor.ARGB32.alpha(color) * (0.25F + 0.75F * density)), color);
            }
            int glow = Math.max(fluid.getFluidType().getLightLevel(fluid), light >> 4 & 15) << 4 | light & 0xF00000;
            return new Paint(buffers.getBuffer(RenderType.entityTranslucentCull(InventoryMenu.BLOCK_ATLAS)), sprite, color, glow);
        }

        void face(PoseStack.Pose pose, Direction side, AABB box) {
            float x1 = (float) box.minX, y1 = (float) box.minY, z1 = (float) box.minZ, x2 = (float) box.maxX, y2 = (float) box.maxY, z2 = (float) box.maxZ;
            switch (side) {
                case DOWN -> face(pose, side, x1, y1, z2, x1, y1, z1, x2, y1, z1, x2, y1, z2);
                case UP -> face(pose, side, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1);
                case NORTH -> face(pose, side, x2, y2, z1, x2, y1, z1, x1, y1, z1, x1, y2, z1);
                case SOUTH -> face(pose, side, x1, y2, z2, x1, y1, z2, x2, y1, z2, x2, y2, z2);
                case WEST -> face(pose, side, x1, y2, z1, x1, y1, z1, x1, y1, z2, x1, y2, z2);
                case EAST -> face(pose, side, x2, y2, z2, x2, y1, z2, x2, y1, z1, x2, y2, z1);
            }
        }

        private void face(PoseStack.Pose pose, Direction side, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz) {
            corner(pose, side, ax, ay, az);
            corner(pose, side, bx, by, bz);
            corner(pose, side, cx, cy, cz);
            corner(pose, side, dx, dy, dz);
        }

        private void corner(PoseStack.Pose pose, Direction side, float x, float y, float z) {
            float u = side.getAxis() == Direction.Axis.X ? z : x, v = side.getAxis() == Direction.Axis.Y ? z : 1 - y;
            this.buffer.addVertex(pose, x, y, z).setColor(this.color).setUv(this.sprite.getU(u), this.sprite.getV(v)).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(this.light).setNormal(pose, side.getStepX(), side.getStepY(), side.getStepZ());
        }
    }
}
