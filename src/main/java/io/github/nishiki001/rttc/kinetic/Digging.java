package io.github.nishiki001.rttc.kinetic;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.jetbrains.annotations.Nullable;

/** Breaking and placing blocks without a player, for every machine that does. */
public final class Digging {
    private Digging() {}

    /** Whether everybody lets this player break this. */
    private static boolean isAllowed(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer player) {
        return level.mayInteract(player, pos) && !NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player)).isCanceled();
    }

    /** The same for a machine. For what is picked and stays; the others ask by themselves. */
    public static boolean isAllowed(ServerLevel level, BlockPos pos, BlockState state) {
        return isAllowed(level, pos, state, FakePlayerFactory.getMinecraft(level));
    }

    /** Not for air, liquids, what has something inside, and what can't be broken. */
    public static boolean isDiggable(ServerLevel level, BlockPos pos, BlockState state) {
        return !state.isAir() && !(state.getBlock() instanceof LiquidBlock) && !state.hasBlockEntity() && state.getDestroySpeed(level, pos) >= 0;
    }

    /** Whether one gets something for breaking it with this tool. */
    public static boolean givesDrops(BlockState state, ItemStack tool) {
        return !state.requiresCorrectToolForDrops() || tool.isCorrectToolForDrops(state);
    }

    /** Breaks it with this tool. Returns what it dropped, or null if that wasn't allowed. */
    @Nullable
    public static List<ItemStack> take(ServerLevel level, BlockPos pos, BlockState state, ItemStack tool) {
        return take(level, pos, state, tool, FakePlayerFactory.getMinecraft(level));
    }

    /** The same for a player, who may be allowed to do more, or less. */
    @Nullable
    public static List<ItemStack> take(ServerLevel level, BlockPos pos, BlockState state, ItemStack tool, ServerPlayer player) {
        if (!isAllowed(level, pos, state, player)) {
            return null;
        }
        List<ItemStack> drops = new ArrayList<>(Block.getDrops(state, level, pos, null, null, tool));
        level.destroyBlock(pos, false);
        return drops;
    }

    /** Takes a liquid away. Returns whether that was allowed. */
    public static boolean drain(ServerLevel level, BlockPos pos, BlockState state) {
        return isAllowed(level, pos, state, FakePlayerFactory.getMinecraft(level)) && level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
    }

    /** Puts a block here. Returns whether that was allowed. */
    public static boolean place(ServerLevel level, BlockPos pos, BlockState state) {
        return place(level, pos, state, FakePlayerFactory.getMinecraft(level));
    }

    /** The same for a player. */
    public static boolean place(ServerLevel level, BlockPos pos, BlockState state, ServerPlayer player) {
        BlockSnapshot before = BlockSnapshot.create(level.dimension(), level, pos);
        if (!level.mayInteract(player, pos) || !level.setBlock(pos, state, Block.UPDATE_ALL)) {
            return false;
        }
        if (EventHooks.onBlockPlace(player, before, Direction.UP)) {
            before.restore(Block.UPDATE_ALL);
            return false;
        }
        return true;
    }

    /** The same for one whose other half comes with it, like a door's. Both places have to be allowed. */
    public static boolean placePair(ServerLevel level, BlockPos pos, BlockState state, BlockPos second) {
        FakePlayer player = FakePlayerFactory.getMinecraft(level);
        BlockSnapshot before = BlockSnapshot.create(level.dimension(), level, pos), beforeSecond = BlockSnapshot.create(level.dimension(), level, second);
        if (!level.mayInteract(player, second) || !place(level, pos, state)) {
            return false;
        }
        state.getBlock().setPlacedBy(level, pos, state, null, new ItemStack(state.getBlock()));
        if (EventHooks.onBlockPlace(player, beforeSecond, Direction.UP)) {
            int quiet = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE; // or one half would drop when it misses the other
            beforeSecond.restore(quiet);
            before.restore(quiet);
            return false;
        }
        return true;
    }

    /** Puts the block of an item here, as a dispenser would from the opposite side. The stack stays as it is. Returns whether that worked and was allowed. */
    public static boolean place(ServerLevel level, BlockPos pos, Direction facing, ItemStack stack) {
        FakePlayer player = FakePlayerFactory.getMinecraft(level);
        BlockSnapshot before = BlockSnapshot.create(level.dimension(), level, pos);
        if (!level.mayInteract(player, pos) || !(stack.getItem() instanceof BlockItem item)
                || !item.place(new DirectionalPlaceContext(level, pos, facing, stack.copyWithCount(1), facing.getOpposite())).consumesAction()) {
            return false;
        }
        if (EventHooks.onBlockPlace(player, before, facing.getOpposite())) {
            before.restore(Block.UPDATE_ALL);
            return false;
        }
        return true;
    }
}
