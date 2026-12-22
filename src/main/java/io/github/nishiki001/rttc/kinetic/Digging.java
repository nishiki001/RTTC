package io.github.nishiki001.rttc.kinetic;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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

    /** Whether everybody lets a machine break this. */
    private static boolean isAllowed(ServerLevel level, BlockPos pos, BlockState state) {
        FakePlayer player = FakePlayerFactory.getMinecraft(level);
        return level.mayInteract(player, pos) && !NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, pos, state, player)).isCanceled();
    }

    /** Breaks it with this tool. Returns what it dropped, or null if that wasn't allowed. */
    @Nullable
    public static List<ItemStack> take(ServerLevel level, BlockPos pos, BlockState state, ItemStack tool) {
        if (!isAllowed(level, pos, state)) {
            return null;
        }
        List<ItemStack> drops = new ArrayList<>(Block.getDrops(state, level, pos, null, null, tool));
        level.destroyBlock(pos, false);
        return drops;
    }

    /** Takes a liquid away. Returns whether that was allowed. */
    public static boolean drain(ServerLevel level, BlockPos pos, BlockState state) {
        return isAllowed(level, pos, state) && level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
    }

    /** Puts a block here. Returns whether that was allowed. */
    public static boolean place(ServerLevel level, BlockPos pos, BlockState state) {
        FakePlayer player = FakePlayerFactory.getMinecraft(level);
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
}
