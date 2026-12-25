package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.nishiki001.rttc.content.carrier.SlidePayload;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.MovingPistonBlock;
import net.minecraft.world.level.block.piston.PistonMovingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * What a carrier motor moves slides over like what a piston pushes, until the server sends the real blocks. Vanilla's moving blocks push
 * the player and hold them, but this draws them: in the light of the place where they go, and with what is special about them, like a chest.
 */
final class CarrierSlide {
    /** The real blocks come after three ticks, but the game needs a while longer before it draws them. */
    private static final int LONGEST = 10, STEPS = 2;
    private static final int QUIET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_MOVE_BY_PISTON;
    private static final List<CarrierSlide> SLIDES = new ArrayList<>();

    private final ClientLevel level;
    private final Direction way;
    /** By where they go. */
    private final Map<BlockPos, BlockState> states = new HashMap<>();
    private final Map<BlockPos, BlockEntity> inside = new HashMap<>();
    private final Arrived arrived = new Arrived();
    private final boolean carriesPlayer;
    private int age;

    /** Its picture is up to us. */
    private static final class Unseen extends PistonMovingBlockEntity {
        Unseen(BlockPos pos, BlockState piston, BlockState state, Direction way) {
            super(pos, piston, state, way, true, false);
        }

        @Override
        public BlockState getMovedState() {
            return Blocks.AIR.defaultBlockState();
        }
    }

    private CarrierSlide(ClientLevel level, Direction way, boolean carriesPlayer) {
        this.level = level;
        this.way = way;
        this.carriesPlayer = carriesPlayer;
    }

    static void add(SlidePayload payload) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        LocalPlayer player = minecraft.player;
        if (level == null || player == null) {
            return;
        }
        SLIDES.forEach(CarrierSlide::finish);
        Set<BlockPos> blocks = Set.copyOf(payload.blocks());
        CarrierSlide slide = new CarrierSlide(level, payload.way(), player.onGround() && !player.isPassenger() && blocks.contains(player.getOnPos()));
        for (BlockPos pos : blocks) {
            BlockPos to = pos.relative(payload.way());
            if (level.isLoaded(pos) && level.isLoaded(to) && !level.getBlockState(pos).is(Blocks.MOVING_PISTON)) { // a real piston may still be busy here
                slide.states.put(to, level.getBlockState(pos));
                BlockEntity inside = level.getBlockEntity(pos);
                if (inside != null) {
                    slide.inside.put(to, inside);
                    level.removeBlockEntity(pos);
                }
            }
        }
        slide.states.keySet().forEach(to -> level.setBlock(to.relative(payload.way().getOpposite()), Blocks.AIR.defaultBlockState(), QUIET));
        slide.states.forEach((to, state) -> {
            BlockState moving = Blocks.MOVING_PISTON.defaultBlockState().setValue(MovingPistonBlock.FACING, payload.way());
            level.setBlock(to, moving, QUIET);
            level.setBlockEntity(new Unseen(to, moving, state, payload.way()));
        });
        SLIDES.add(slide);
    }

    /** When two motors move the same blocks one right after the other: they are where they go, before they go on. */
    private void finish() {
        this.states.forEach((to, state) -> {
            if (this.level.getBlockState(to).is(Blocks.MOVING_PISTON)) {
                this.level.removeBlockEntity(to);
                this.level.setBlock(to, state, QUIET);
            }
        });
        this.states.clear();
    }

    static void onTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!SLIDES.isEmpty() && !minecraft.isPaused()) {
            SLIDES.removeIf(slide -> slide.level != minecraft.level || slide.tick(minecraft.player));
        }
    }

    /** Whether it is over. */
    private boolean tick(LocalPlayer player) {
        this.age++;
        if (this.carriesPlayer && this.age <= STEPS && this.way != Direction.UP) { // the moving blocks push it up by themselves
            player.move(MoverType.SELF, Vec3.atLowerCornerOf(this.way.getNormal()).scale(1.0 / STEPS));
        }
        return this.age > LONGEST;
    }

    /** Like {@link ClientHooks#renderPistonMovedBlocks}, but as if all were there already: with their shadows, and without the sides that nobody sees. */
    private void draw(BlockRenderDispatcher renderer, BlockPos to, BlockState state, PoseStack pose, MultiBufferSource buffers) {
        BakedModel model = renderer.getBlockModel(state);
        long seed = state.getSeed(to);
        for (RenderType type : model.getRenderTypes(state, RandomSource.create(seed), ModelData.EMPTY)) {
            renderer.getModelRenderer().tesselateBlock(this.arrived, model, state, to, pose, buffers.getBuffer(RenderTypeHelper.getMovingBlockRenderType(type)), true, RandomSource.create(), seed,
                    OverlayTexture.NO_OVERLAY, ModelData.EMPTY, type);
        }
    }

    /** The level with everything where it goes. */
    private final class Arrived implements BlockAndTintGetter {
        @Override
        public BlockState getBlockState(BlockPos pos) {
            BlockState state = CarrierSlide.this.states.get(pos);
            return state == null ? CarrierSlide.this.level.getBlockState(pos) : state;
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            return getBlockState(pos).getFluidState();
        }

        @Nullable
        @Override
        public BlockEntity getBlockEntity(BlockPos pos) {
            return CarrierSlide.this.states.containsKey(pos) ? null : CarrierSlide.this.level.getBlockEntity(pos);
        }

        @Override
        public float getShade(Direction side, boolean shade) {
            return CarrierSlide.this.level.getShade(side, shade);
        }

        @Override
        public LevelLightEngine getLightEngine() {
            return CarrierSlide.this.level.getLightEngine();
        }

        @Override
        public int getBlockTint(BlockPos pos, ColorResolver color) {
            return CarrierSlide.this.level.getBlockTint(pos, color);
        }

        @Override
        public int getHeight() {
            return CarrierSlide.this.level.getHeight();
        }

        @Override
        public int getMinBuildHeight() {
            return CarrierSlide.this.level.getMinBuildHeight();
        }
    }

    static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES || SLIDES.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        float partialTick = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        Vec3 camera = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        for (CarrierSlide slide : SLIDES) {
            Vec3 back = Vec3.atLowerCornerOf(slide.way.getNormal()).scale(Mth.clamp((slide.age - 1 + partialTick) / STEPS, 0, 1) - 1).subtract(camera);
            slide.states.forEach((to, state) -> {
                BlockState there = slide.level.getBlockState(to);
                if (!there.is(Blocks.MOVING_PISTON) && !there.is(state.getBlock())) {
                    return; // it is gone already
                }
                pose.pushPose();
                pose.translate(to.getX() + back.x, to.getY() + back.y, to.getZ() + back.z);
                if (state.getRenderShape() == RenderShape.MODEL) {
                    slide.draw(minecraft.getBlockRenderer(), to, state, pose, buffers);
                }
                BlockEntity inside = slide.inside.get(to);
                if (inside != null) {
                    minecraft.getBlockEntityRenderDispatcher().render(inside, partialTick, pose, buffers);
                }
                pose.popPose();
            });
        }
        buffers.endBatch();
    }
}
