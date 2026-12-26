package io.github.nishiki001.rttc.client.multiblock;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.multiblock.HatchWall;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * A finished multiblock in 3D, for any screen. Can be turned, and cut off above a layer to look inside. Draws block models
 * only, no block entity renderers.
 */
public final class StructureView {
    private static final float DEGREES_PER_PIXEL = 1.5F;
    private final Map<BlockPos, BlockState> blocks = new HashMap<>();
    private final Scene scene = new Scene();
    private final float centerX, centerY, centerZ, radius;
    private final int bottom, layers;
    private int shownLayers;
    private float yaw = -30, pitch = 25;

    public StructureView(Block controller, MultiblockPattern pattern) {
        BlockState state = controller.defaultBlockState();
        if (state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            state = state.setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH); // towards the viewer
        }
        this.blocks.put(BlockPos.ZERO, state);
        pattern.forEach(BlockPos.ZERO, Direction.SOUTH, (pos, part) -> {
            if (part.block() != null) {
                this.blocks.put(pos, part.block().get().defaultBlockState());
            }
        });
        this.blocks.replaceAll((pos, there) -> there.hasProperty(HatchWall.WALL) ? HatchWall.fit(there, side -> this.blocks.get(pos.relative(side))) : there);
        BlockPos.MutableBlockPos min = new BlockPos.MutableBlockPos(), max = new BlockPos.MutableBlockPos();
        for (BlockPos pos : this.blocks.keySet()) {
            min.set(Math.min(min.getX(), pos.getX()), Math.min(min.getY(), pos.getY()), Math.min(min.getZ(), pos.getZ()));
            max.set(Math.max(max.getX(), pos.getX()), Math.max(max.getY(), pos.getY()), Math.max(max.getZ(), pos.getZ()));
        }
        int sizeX = max.getX() - min.getX() + 1, sizeZ = max.getZ() - min.getZ() + 1;
        this.bottom = min.getY();
        this.layers = this.shownLayers = max.getY() - min.getY() + 1;
        this.centerX = min.getX() + sizeX / 2F;
        this.centerY = min.getY() + this.layers / 2F;
        this.centerZ = min.getZ() + sizeZ / 2F;
        this.radius = Mth.sqrt(sizeX * sizeX + this.layers * this.layers + sizeZ * sizeZ) / 2;
    }

    public int layers() {
        return this.layers;
    }

    /** Shows only this many layers, from the bottom. */
    public void showLayers(int count) {
        this.shownLayers = count;
    }

    public void drag(double pixelsX, double pixelsY) {
        this.yaw = Mth.wrapDegrees(this.yaw + (float) pixelsX * DEGREES_PER_PIXEL);
        this.pitch = Mth.clamp(this.pitch + (float) pixelsY * DEGREES_PER_PIXEL, -90, 90);
    }

    /** Fits into the box however it is turned, so nothing needs to be clipped. */
    public void render(GuiGraphics g, int x, int y, int width, int height) {
        float scale = Math.min(width, height) / 2F / this.radius;
        PoseStack pose = g.pose();
        g.flush();
        Lighting.setupFor3DItems(); // drawn like blocks in the inventory, which works with shader mods too
        pose.pushPose();
        pose.translate(x + width / 2F, y + height / 2F, this.radius * scale); // in front of the background
        pose.scale(scale, -scale, scale);
        pose.mulPose(Axis.XP.rotationDegrees(this.pitch));
        pose.mulPose(Axis.YP.rotationDegrees(this.yaw));
        pose.translate(-this.centerX, -this.centerY, -this.centerZ);
        BlockRenderDispatcher renderer = Minecraft.getInstance().getBlockRenderer();
        RandomSource random = RandomSource.create();
        this.blocks.forEach((pos, state) -> {
            if (!isShown(pos)) {
                return;
            }
            pose.pushPose();
            pose.translate(pos.getX(), pos.getY(), pos.getZ());
            random.setSeed(state.getSeed(pos));
            for (RenderType type : renderer.getBlockModel(state).getRenderTypes(state, random, ModelData.EMPTY)) {
                renderer.renderBatched(state, pos, this.scene, pose, g.bufferSource().getBuffer(RenderTypeHelper.getEntityRenderType(type, true)), true, random, ModelData.EMPTY, type);
            }
            pose.popPose();
        });
        g.flush();
        pose.popPose();
    }

    private boolean isShown(BlockPos pos) {
        return pos.getY() - this.bottom < this.shownLayers;
    }

    /** Just these blocks in full light, so that hidden faces are left out like in the world. */
    private final class Scene implements BlockAndTintGetter {
        @Override
        public BlockState getBlockState(BlockPos pos) {
            return isShown(pos) ? blocks.getOrDefault(pos, Blocks.AIR.defaultBlockState()) : Blocks.AIR.defaultBlockState();
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }

        @Nullable
        @Override
        public BlockEntity getBlockEntity(BlockPos pos) {
            return null;
        }

        @Override
        public float getShade(Direction direction, boolean shade) {
            return 1; // the inventory lighting shades the faces
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return Minecraft.getInstance().level.getLightEngine(); // not asked: getBrightness answers below
        }

        @Override
        public int getBrightness(LightLayer layer, BlockPos pos) {
            return getMaxLightLevel();
        }

        @Override
        public int getRawBrightness(BlockPos pos, int darken) {
            return getMaxLightLevel();
        }

        @Override
        public int getBlockTint(BlockPos pos, ColorResolver colors) {
            Minecraft mc = Minecraft.getInstance();
            return colors.getColor(mc.level.getBiome(mc.player.blockPosition()).value(), 0, 0);
        }

        @Override
        public int getHeight() {
            return 512;
        }

        @Override
        public int getMinBuildHeight() {
            return -256;
        }
    }
}
