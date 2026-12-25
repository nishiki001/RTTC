package io.github.nishiki001.rttc.client;

import io.github.nishiki001.rttc.content.asteroid.AsteroidCatcherBlock;
import io.github.nishiki001.rttc.content.asteroid.AsteroidCatcherBlockEntity;
import io.github.nishiki001.rttc.content.asteroid.Rock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.List;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.model.data.ModelData;

/** The rock comes down in a beam, turning, and gets smaller between two rollers. */
final class AsteroidCatcherRenderer extends MovingPartRenderer<AsteroidCatcherBlockEntity> {
    private static final int HIGH = 90, BEAM = 0x9FE8FF, WHITE = 0xFFFFFFFF;
    /** Above the controller's middle: where the rollers are, and where the rock touches them. */
    private static final double ROLLERS = 2.2, MOUTH = 4.6;
    private static final float RADIUS = 2.7F, TURN = 1.3F, ROLL = 9;
    /** Its blocks around the middle, the same for every rock. */
    private static final List<BlockPos> SHELL = BlockPos.betweenClosedStream(-3, -3, -3, 3, 3, 3).filter(pos -> {
        double far = Math.sqrt(pos.getX() * pos.getX() * 0.8 + pos.getY() * pos.getY() * 1.3 + pos.getZ() * pos.getZ()) + 0.35 * Math.sin(pos.getX() * 1.7 + pos.getY() * 2.3 + pos.getZ());
        return far <= RADIUS && far > RADIUS - 1.3;
    }).map(BlockPos::immutable).toList();

    AsteroidCatcherRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(AsteroidCatcherBlockEntity catcher, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!catcher.stands()) {
            return;
        }
        boolean works = catcher.getBlockState().getValue(AsteroidCatcherBlock.LIT);
        float time = catcher.getLevel().getGameTime() % 72_000 + partialTick, progress = catcher.progress(partialTick);
        Direction front = facing(catcher.getBlockState());
        int inside = LevelRenderer.getLightColor(catcher.getLevel(), catcher.getBlockPos().relative(front.getOpposite(), AsteroidCatcherBlock.TO_MIDDLE).above(AsteroidCatcherBlock.TOP));
        pose.pushPose();
        toFront(front, pose);
        pose.translate(0, 0, AsteroidCatcherBlock.TO_MIDDLE);
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(side * 1.6, ROLLERS, 0);
            pose.mulPose(Axis.ZP.rotationDegrees(works ? -side * time * ROLL : 0));
            Cuboids draw = new Cuboids(buffers, pose, inside);
            draw.box(Cuboids.vanilla("iron_block"), 0xFF9AA0AC, -0.9, -0.9, -3.4, 0.9, 0.9, 3.4);
            for (int tooth = -3; tooth <= 3; tooth++) {
                draw.box(Cuboids.vanilla("coal_block"), WHITE, -1.25, -0.25, tooth - 0.2, 1.25, 0.25, tooth + 0.2);
                draw.box(Cuboids.vanilla("coal_block"), WHITE, -0.25, -1.25, tooth - 0.2, 0.25, 1.25, tooth + 0.2);
            }
            pose.popPose();
        }
        if (works) {
            rock(catcher.rock(), progress, time, inside, pose, buffers, overlay);
            VertexConsumer glow = buffers.getBuffer(RenderType.lightning());
            float open = AsteroidCatcherBlock.TOP;
            Glow.column(open - 2, HIGH, 3.2F, 0x18 << 24 | BEAM, pose, glow);
            Glow.column(open - 2, HIGH, 2.2F + 0.2F * Mth.sin(time * 0.2F), 0x20 << 24 | BEAM, pose, glow);
        }
        pose.popPose();
    }

    private static void rock(Rock rock, float progress, float time, int light, PoseStack pose, MultiBufferSource buffers, int overlay) {
        float falling = Math.min(1, progress / AsteroidCatcherBlockEntity.ARRIVES), ground = Math.max(0, (progress - AsteroidCatcherBlockEntity.ARRIVES) / (1 - AsteroidCatcherBlockEntity.ARRIVES));
        float size = 1 - ground;
        if (size <= 0.02F) {
            return;
        }
        pose.pushPose();
        pose.translate(0, Mth.lerp(falling, HIGH, MOUTH + RADIUS / 2) - ground * RADIUS / 2, 0);
        pose.mulPose(Axis.YP.rotationDegrees(time * TURN));
        pose.mulPose(Axis.XP.rotationDegrees(falling * 200));
        pose.scale(size, size, size);
        for (BlockPos pos : SHELL) {
            pose.pushPose();
            pose.translate(pos.getX() - 0.5, pos.getY() - 0.5, pos.getZ() - 0.5);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(material(rock, pos), pose, buffers, light, overlay, ModelData.EMPTY, null);
            pose.popPose();
        }
        pose.popPose();
    }

    private static BlockState material(Rock rock, BlockPos pos) {
        int any = Math.floorMod(pos.getX() * 7 + pos.getY() * 13 + pos.getZ() * 5, 9);
        return switch (rock) {
            case METAL -> any < 2 ? Blocks.RAW_IRON_BLOCK.defaultBlockState() : any == 2 ? Blocks.RAW_COPPER_BLOCK.defaultBlockState() : ModBlocks.ASTEROID_STONE.get().defaultBlockState();
            case ICE -> (any < 3 ? Blocks.BLUE_ICE : Blocks.PACKED_ICE).defaultBlockState();
            case CRYSTAL -> (any < 2 ? ModBlocks.STAR_CRYSTAL_ORE : ModBlocks.ASTEROID_STONE).get().defaultBlockState();
        };
    }

    @Override
    public boolean shouldRenderOffScreen(AsteroidCatcherBlockEntity catcher) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 160;
    }

    @Override
    public AABB getRenderBoundingBox(AsteroidCatcherBlockEntity catcher) {
        return new AABB(catcher.getBlockPos()).inflate(10, 1, 10).expandTowards(0, HIGH, 0);
    }
}
