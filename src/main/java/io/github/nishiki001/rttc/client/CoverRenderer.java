package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.nishiki001.rttc.content.cover.CoverItem;
import io.github.nishiki001.rttc.content.cover.PipeCovers;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.FastColor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.AddSectionGeometryEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;

/** Covers are the block's own model, cut down to a plate. They become part of the chunk like any block, so they cost nothing while nothing changes. */
final class CoverRenderer {
    /** In a vertex of a quad, in ints. */
    private static final int STRIDE = 8, U = 4;
    private static final float THIN = PipeCovers.THICKNESS / 16F;

    /** covered has a bit for each side that has a cover, too. */
    private record Plate(BlockState state, Direction side, int covered, RenderType type) {}

    /** Asked by the threads that build the chunks. Empty again with every new set of models. */
    private static final Map<Plate, List<BakedQuad>> PLATES = new ConcurrentHashMap<>();

    private CoverRenderer() {}

    static void addToSection(AddSectionGeometryEvent event) {
        BlockPos origin = event.getSectionOrigin();
        Map<BlockPos, Map<Direction, Block>> here = new HashMap<>();
        PipeCovers.in(event.getLevel(), SectionPos.blockToSectionCoord(origin.getX()), SectionPos.blockToSectionCoord(origin.getZ())).all().forEach((pos, covers) -> {
            if (pos.getY() >= origin.getY() && pos.getY() < origin.getY() + 16 && PipeCovers.fitOn(event.getLevel().getBlockState(pos))) { // the block may still be on its way
                here.put(pos, covers);
            }
        });
        if (!here.isEmpty()) {
            event.addRenderer(context -> here.forEach((pos, covers) -> render(context, pos, covers)));
        }
    }

    private static void render(AddSectionGeometryEvent.SectionRenderingContext context, BlockPos pos, Map<Direction, Block> covers) {
        int covered = covers.keySet().stream().mapToInt(side -> 1 << side.ordinal()).sum();
        PoseStack pose = context.getPoseStack();
        pose.pushPose();
        pose.translate(SectionPos.sectionRelative(pos.getX()), SectionPos.sectionRelative(pos.getY()), SectionPos.sectionRelative(pos.getZ()));
        covers.forEach((side, cover) -> {
            BlockState state = cover.defaultBlockState();
            int light = LevelRenderer.getLightColor(context.getRegion(), state, pos.relative(side));
            for (RenderType type : model(state).getRenderTypes(state, RandomSource.create(0), ModelData.EMPTY)) {
                VertexConsumer buffer = context.getOrCreateChunkBuffer(type);
                for (BakedQuad quad : PLATES.computeIfAbsent(new Plate(state, side, covered, type), CoverRenderer::quads)) {
                    Direction faces = quad.getDirection();
                    BlockPos next = pos.relative(faces);
                    if (faces != side.getOpposite() && context.getRegion().getBlockState(next).isSolidRender(context.getRegion(), next)) {
                        continue;
                    }
                    int tint = quad.isTinted() ? Minecraft.getInstance().getBlockColors().getColor(state, context.getRegion(), pos, quad.getTintIndex()) : -1;
                    float shade = context.getRegion().getShade(faces, quad.isShade());
                    buffer.putBulkData(pose.last(), quad, shade * FastColor.ARGB32.red(tint) / 255, shade * FastColor.ARGB32.green(tint) / 255, shade * FastColor.ARGB32.blue(tint) / 255, 1, light,
                            OverlayTexture.NO_OVERLAY);
                }
            }
        });
        pose.popPose();
    }

    private static BakedModel model(BlockState state) {
        return Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
    }

    /** Where two plates meet, only one has the edge. */
    private static boolean yields(Direction side, Direction other, int covered) {
        return (covered >> other.ordinal() & 1) != 0 && other.getAxis().ordinal() < side.getAxis().ordinal();
    }

    private static List<BakedQuad> quads(Plate plate) {
        float[] low = {0, 0, 0}, high = {1, 1, 1};
        for (Direction side : Direction.values()) {
            int axis = side.getAxis().ordinal();
            boolean positive = side.getAxisDirection() == Direction.AxisDirection.POSITIVE;
            if (side == plate.side) {
                (positive ? low : high)[axis] = positive ? 1 - THIN : THIN;
            } else if (yields(plate.side, side, plate.covered)) {
                (positive ? high : low)[axis] = positive ? 1 - THIN : THIN;
            }
        }
        List<BakedQuad> quads = new ArrayList<>();
        for (Direction face : Direction.values()) {
            if (face == plate.side || !yields(plate.side, face, plate.covered)) {
                model(plate.state).getQuads(plate.state, face, RandomSource.create(0), ModelData.EMPTY, plate.type).forEach(quad -> quads.add(cut(quad, low, high, 0)));
            }
        }
        return List.copyOf(quads);
    }

    /** A whole face made smaller, with the part of its texture that belongs there. back moves it to the north. */
    private static BakedQuad cut(BakedQuad quad, float[] low, float[] high, float back) {
        int[] from = quad.getVertices(), to = from.clone();
        for (int vertex = 0; vertex < 4; vertex++) {
            for (int axis = 0; axis < 3; axis++) {
                float at = Float.intBitsToFloat(from[vertex * STRIDE + axis]), now = Math.clamp(at, low[axis], high[axis]);
                if (now != at) {
                    to[vertex * STRIDE + axis] = Float.floatToRawIntBits(now);
                    for (int other = 0; other < 4; other++) {
                        if (isAlong(from, vertex, other, axis)) {
                            float part = (now - at) / (Float.intBitsToFloat(from[other * STRIDE + axis]) - at);
                            for (int i = U; i < U + 2; i++) {
                                float mine = Float.intBitsToFloat(from[vertex * STRIDE + i]), its = Float.intBitsToFloat(from[other * STRIDE + i]);
                                to[vertex * STRIDE + i] = Float.floatToRawIntBits(Float.intBitsToFloat(to[vertex * STRIDE + i]) + part * (its - mine));
                            }
                        }
                    }
                }
            }
            to[vertex * STRIDE + 2] = Float.floatToRawIntBits(Float.intBitsToFloat(to[vertex * STRIDE + 2]) - back);
        }
        return new BakedQuad(to, quad.getTintIndex(), quad.getDirection(), quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion());
    }

    /** Whether the edge between the two corners runs along the axis. */
    private static boolean isAlong(int[] vertices, int one, int other, int axis) {
        for (int i = 0; i < 3; i++) {
            boolean same = Math.abs(Float.intBitsToFloat(vertices[one * STRIDE + i]) - Float.intBitsToFloat(vertices[other * STRIDE + i])) < 1E-4;
            if (same == (i == axis)) {
                return false;
            }
        }
        return true;
    }

    static void wrapModels(ModelEvent.ModifyBakingResult event) {
        PLATES.clear();
        event.getModels().computeIfPresent(ModelResourceLocation.inventory(ModItems.COVER.getId()), (id, model) -> new InHand(model));
    }

    static int colour(ItemStack stack, int layer) {
        return Minecraft.getInstance().getBlockColors().getColor(CoverItem.block(stack).defaultBlockState(), null, null, layer);
    }

    /** As a plate in the middle, held like a block. */
    private static final class InHand extends BakedModelWrapper<BakedModel> {
        private final ItemOverrides overrides;

        InHand(BakedModel holding) {
            super(holding);
            Map<Block, BakedModel> known = new HashMap<>();
            this.overrides = new ItemOverrides() {
                @Override
                public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
                    return known.computeIfAbsent(CoverItem.block(stack), block -> new Shown(holding, block.defaultBlockState()));
                }
            };
        }

        @Override
        public ItemOverrides getOverrides() {
            return this.overrides;
        }
    }

    private static final class Shown extends BakedModelWrapper<BakedModel> {
        private final BakedModel block;
        private final List<BakedQuad> quads = new ArrayList<>();

        Shown(BakedModel holding, BlockState state) {
            super(holding);
            this.block = model(state);
            for (Direction face : Direction.values()) {
                this.block.getQuads(state, face, RandomSource.create(0), ModelData.EMPTY, null)
                        .forEach(quad -> this.quads.add(cut(quad, new float[] {0, 0, 1 - THIN}, new float[] {1, 1, 1}, (1 - THIN) / 2)));
            }
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState none, @Nullable Direction side, RandomSource random) {
            return side == null ? this.quads : List.of();
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState none, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType type) {
            return getQuads(none, side, random);
        }

        // the wrapper would hand items the plain model in these three
        @Override
        public BakedModel applyTransform(ItemDisplayContext context, PoseStack pose, boolean leftHand) {
            super.applyTransform(context, pose, leftHand);
            return this;
        }

        @Override
        public List<BakedModel> getRenderPasses(ItemStack stack, boolean fabulous) {
            return List.of(this);
        }

        @Override
        public List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous) {
            return this.block.getRenderTypes(new ItemStack(CoverItem.block(stack)), fabulous);
        }
    }
}
