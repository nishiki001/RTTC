package io.github.nishiki001.rttc.content.builder;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/** Goes over a wall or floor from the clicked block outwards: all like it that touch each other in one plane. */
public final class WallWork {
    /** It gives up after this many blocks, when nothing can be done with them. */
    private static final int SEARCHED = 256;

    /** What came of one place: DONE counts, NOTHING goes on beyond it, EDGE doesn't, and STOP ends it all. */
    public enum Step { DONE, NOTHING, EDGE, STOP }

    private WallWork() {}

    /** Returns how many were done, at most so many. */
    public static int walk(Level level, BlockPos clicked, Direction face, int most, Function<BlockPos, Step> work) {
        Block block = level.getBlockState(clicked).getBlock();
        Deque<BlockPos> open = new ArrayDeque<>(List.of(clicked));
        Set<BlockPos> seen = new HashSet<>(open);
        int done = 0;
        while (!open.isEmpty() && done < most && seen.size() < SEARCHED) {
            BlockPos pos = open.poll();
            Step step = work.apply(pos);
            if (step == Step.STOP) {
                break;
            }
            if (step == Step.EDGE) {
                continue;
            }
            done += step == Step.DONE ? 1 : 0;
            for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                if (side.getAxis() != face.getAxis() && level.isLoaded(next) && level.getBlockState(next).is(block) && seen.add(next)) {
                    open.add(next);
                }
            }
        }
        return done;
    }

    /** The first stack of it that the player has, or nothing. */
    static ItemStack find(Inventory inventory, Item item) {
        for (ItemStack stack : inventory.items) {
            if (stack.is(item)) {
                return stack;
            }
        }
        return inventory.offhand.getFirst().is(item) ? inventory.offhand.getFirst() : ItemStack.EMPTY;
    }

    /** Whoever places a block hears nothing from the server, because usually their own game plays it. */
    static void playSound(ServerPlayer player, BlockState state, BlockPos pos) {
        SoundType sound = state.getSoundType(player.level(), pos, player);
        player.playNotifySound(sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1) / 2, sound.getPitch() * 0.8F);
    }
}
