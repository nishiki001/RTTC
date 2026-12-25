package io.github.nishiki001.rttc.content.desk;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** What a {@link DeskMenu} shows and hands out, whatever it is kept in. Only for one tick. */
public interface Stock {
    /** As in vanilla, blocks further than one can click. */
    double REACH = 4;

    /** A block with such a screen. */
    interface Keeper {
        Stock stock(ServerLevel level, BlockPos pos);
    }

    /** Where a menu finds its stock, each time anew. Only on the server. */
    interface Source {
        /** Asked every tick. */
        boolean isOpenTo(Player player);

        /** Or null if there is nothing any more. */
        @Nullable
        Stock stock(ServerLevel level);

        /** A block, for whoever stands close to it. */
        static Source at(Level level, BlockPos pos) {
            return new Source() {
                @Override
                public boolean isOpenTo(Player player) {
                    return level.getBlockState(pos).getBlock() instanceof Keeper && player.canInteractWithBlock(pos, REACH);
                }

                @Nullable
                @Override
                public Stock stock(ServerLevel server) {
                    return server.getBlockState(pos).getBlock() instanceof Keeper keeper ? keeper.stock(server, pos) : null;
                }
            };
        }
    }

    /** Of each kind that there is. A kind has a count of 1. */
    Object2IntMap<ItemStack> counts();

    /** Up to a stack, or what is really there. */
    ItemStack take(ItemStack kind, int most);

    /** Returns what is left; the stack stays as it is. */
    ItemStack put(ItemStack stack);

    /** The kind there is most of, among those that fit, or nothing. */
    default ItemStack most(Predicate<ItemStack> fits) {
        ItemStack best = ItemStack.EMPTY;
        int most = 0;
        for (Object2IntMap.Entry<ItemStack> entry : counts().object2IntEntrySet()) {
            if (entry.getIntValue() > most && fits.test(entry.getKey())) {
                best = entry.getKey();
                most = entry.getIntValue();
            }
        }
        return best;
    }

    /** Kinds that it can have made, and how many of each it keeps by itself, or 0. */
    default Object2IntMap<ItemStack> orderable() {
        return Object2IntMaps.emptyMap();
    }

    /** From now on it orders by itself when there are less than so many. */
    default void keep(ItemStack kind, int amount) {}

    /** Has so many made, or says why it can't. */
    @Nullable
    default Component order(ItemStack kind, int amount) {
        return null;
    }

    default void cancelOrder() {}

    /** How the order is doing, or null if there is none. */
    @Nullable
    default Component order() {
        return null;
    }
}
