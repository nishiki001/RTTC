package io.github.nishiki001.rttc.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.pipe.ItemPipeBlockEntity;
import io.github.nishiki001.rttc.content.pipe.OneWayPipeBlock;
import io.github.nishiki001.rttc.content.pipe.PipeItem;
import io.github.nishiki001.rttc.content.pipe.PipeMaterial;
import io.github.nishiki001.rttc.content.pipe.RedstonePipeBlock;
import io.github.nishiki001.rttc.content.pipe.SortingPipeBlock;
import io.github.nishiki001.rttc.registry.ModBlocks;
import java.util.stream.Stream;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.AbstractChestBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** The items on their way through a pipe, and the last bit of its arm to a chest, which is smaller than a block. */
public final class ItemPipeRenderer implements BlockEntityRenderer<ItemPipeBlockEntity> {
    private static final float SCALE = 0.5F;
    /** From further away nobody sees what is in a pipe. */
    private static final int NEAR = 32;
    private final ItemRenderer items;
    private final BlockEntityRenderDispatcher dispatcher;

    /** In the look of the arm at that side: some pipes have different ones. */
    private static ModelResourceLocation sleeve(BlockState pipe, Direction side) {
        Block block = pipe.getBlock();
        String name = BuiltInRegistries.BLOCK.getKey(block == ModBlocks.GLASS_ITEM_PIPE.get() ? ModBlocks.ITEM_PIPES.get(PipeMaterial.BRONZE).get() : block).getPath();
        String arm = block instanceof SortingPipeBlock ? "_" + side.getSerializedName() : block instanceof OneWayPipeBlock && pipe.getValue(OneWayPipeBlock.OUT) == side ? "_out"
                : block instanceof RedstonePipeBlock && pipe.getValue(RedstonePipeBlock.POWERED) ? "_on" : "";
        return ModelResourceLocation.standalone(RTTC.id("block/" + name + arm + "_sleeve"));
    }

    static Stream<ModelResourceLocation> sleeves() {
        return ModBlocks.ITEM_PIPES.values().stream().flatMap(pipe -> pipe.get().getStateDefinition().getPossibleStates().stream())
                .flatMap(state -> Direction.stream().map(side -> sleeve(state, side))).distinct();
    }

    /** Two pixels, already inside of the block that the chest is in. */
    private static void sleeve(BlockState pipe, Direction side, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        pose.pushPose();
        pose.translate(0.5F + side.getStepX(), 0.5F + side.getStepY(), 0.5F + side.getStepZ());
        pose.mulPose(side.getRotation()); // up to where it goes
        pose.mulPose(Axis.XP.rotationDegrees(90)); // north to up
        MovingPartRenderer.draw(sleeve(pipe, side), pose, buffers, light, overlay);
        pose.popPose();
    }

    public ItemPipeRenderer(BlockEntityRendererProvider.Context context) {
        this.items = context.getItemRenderer();
        this.dispatcher = context.getBlockEntityRenderDispatcher();
    }

    @Override
    public void render(ItemPipeBlockEntity pipe, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BlockState state = pipe.getBlockState();
        for (Direction side : Direction.values()) {
            if (state.getValue(PipeBlock.PROPERTY_BY_DIRECTION.get(side)) && pipe.getLevel().getBlockState(pipe.getBlockPos().relative(side)).getBlock() instanceof AbstractChestBlock) {
                sleeve(state, side, pose, buffers, light, overlay);
            }
        }
        if (pipe.items().isEmpty() || !Vec3.atCenterOf(pipe.getBlockPos()).closerThan(this.dispatcher.camera.getPosition(), NEAR)) {
            return;
        }
        int speed = pipe.speed();
        for (PipeItem item : pipe.items()) {
            Direction side = item.side();
            float distance = 0.5F * item.distance(speed, partialTick);
            pose.pushPose();
            pose.translate(0.5F + side.getStepX() * distance, 0.5F + side.getStepY() * distance, 0.5F + side.getStepZ() * distance);
            pose.scale(SCALE, SCALE, SCALE);
            this.items.renderStatic(item.stack(), ItemDisplayContext.FIXED, light, overlay, pose, buffers, pipe.getLevel(), 0);
            pose.popPose();
        }
    }
}
