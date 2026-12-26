package io.github.nishiki001.rttc.content.gear;

import io.github.nishiki001.rttc.content.cover.CoverItem;
import io.github.nishiki001.rttc.registry.ModTags;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** Turns machines, and takes them down at once when sneaking. */
public class WrenchItem extends Item {
    public WrenchItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    /** Before the block opens its screen. Not from the other hand: what a block drops is up to the tool in the main one. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = context.getPlayer();
        if (player == null || context.getHand() != InteractionHand.MAIN_HAND || !player.mayUseItemAt(pos, context.getClickedFace(), stack)) {
            return InteractionResult.PASS;
        }
        if (!player.isSecondaryUseActive() && CoverItem.takeOff(context)) {
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (player.isSecondaryUseActive()) {
            if (!state.is(ModTags.WRENCH_TAKES_DOWN)) {
                return InteractionResult.PASS;
            }
            if (player instanceof ServerPlayer server) {
                server.gameMode.destroyBlock(pos); // as if it had been mined, with all that asks whether that is allowed
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!state.is(ModTags.WRENCH_TURNS)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && turn(level, pos, state)) {
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 1, 0.8F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** For blocks where it depends on what is around them. They return the same state if there is no other way. */
    public interface Turnable {
        BlockState turned(Level level, BlockPos pos, BlockState state);
    }

    static boolean turn(Level level, BlockPos pos, BlockState state) {
        BlockState turned = state.getBlock() instanceof Turnable block ? block.turned(level, pos, state) : turned(state);
        if (turned == null || turned == state) {
            return false;
        }
        turned = Block.updateFromNeighbourShapes(turned, level, pos);
        if (!turned.is(state.getBlock()) || !turned.canSurvive(level, pos)) {
            return false;
        }
        level.setBlockAndUpdate(pos, turned);
        level.invalidateCapabilities(pos); // its sides are others now
        if (state.isSignalSource()) { // it gets its signal from elsewhere, and gives it elsewhere, also through a block
            level.neighborChanged(pos, turned.getBlock(), pos);
            for (Direction side : Direction.values()) {
                level.updateNeighborsAt(pos.relative(side), turned.getBlock());
            }
        }
        return true;
    }

    /** The next way it can face, or null if it looks the same from all sides. */
    @Nullable
    public static BlockState turned(BlockState state) {
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            return state.setValue(BlockStateProperties.HORIZONTAL_FACING, state.getValue(BlockStateProperties.HORIZONTAL_FACING).getClockWise());
        }
        return state.hasProperty(BlockStateProperties.FACING) ? state.cycle(BlockStateProperties.FACING)
                : state.hasProperty(BlockStateProperties.AXIS) ? state.cycle(BlockStateProperties.AXIS)
                : state.hasProperty(BlockStateProperties.HORIZONTAL_AXIS) ? state.cycle(BlockStateProperties.HORIZONTAL_AXIS) : null;
    }

    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) {
        return state.is(ModTags.WRENCH_TAKES_DOWN) || super.isCorrectToolForDrops(stack, state);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable("tooltip.rttc.wrench").withStyle(ChatFormatting.GRAY));
    }
}
