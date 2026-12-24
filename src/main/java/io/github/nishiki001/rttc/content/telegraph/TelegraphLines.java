package io.github.nishiki001.rttc.content.telegraph;

import io.github.nishiki001.rttc.network.BlockNetworks;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * All telegraph wires of one dimension, also where nothing is loaded, so that a line works over any distance. It is only gone through when a wire comes or goes
 * or a key goes up or down. Then every telegraph on it is told what it hears.
 */
final class TelegraphLines extends SavedData {
    private static final String FILE = "rttc_telegraph";
    private static final Factory<TelegraphLines> FACTORY = new Factory<>(TelegraphLines::new, TelegraphLines::load);

    /** A pole or a telegraph. A wire counts if both of its ends know it. */
    private static final class Node {
        private LongSet others = new LongOpenHashSet();
        private boolean telegraph, sends, hears;
    }

    private final Long2ObjectMap<Node> nodes = new Long2ObjectOpenHashMap<>();

    static TelegraphLines of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    /** What is there, and where its wires lead. Costs next to nothing if that is known. */
    void set(ServerLevel level, BlockPos pos, boolean telegraph, List<BlockPos> others) {
        LongSet now = new LongOpenHashSet();
        others.forEach(other -> now.add(other.asLong()));
        Node node = this.nodes.get(pos.asLong());
        if (node != null && node.telegraph == telegraph && node.others.equals(now)) {
            return;
        }
        if (node == null) {
            node = new Node();
            this.nodes.put(pos.asLong(), node);
        }
        LongList changed = new LongArrayList(node.others);
        changed.add(pos.asLong());
        node.others = now;
        node.telegraph = telegraph;
        update(level, changed);
    }

    void remove(ServerLevel level, BlockPos pos) {
        Node node = this.nodes.remove(pos.asLong());
        if (node != null) {
            update(level, new LongArrayList(node.others));
        }
    }

    /** Its key goes down or up. */
    void send(ServerLevel level, BlockPos pos, boolean sends) {
        Node node = this.nodes.get(pos.asLong());
        if (node != null && node.sends != sends) {
            node.sends = sends;
            update(level, LongList.of(pos.asLong()));
        }
    }

    /** Whether another key on its line is down. */
    boolean hears(BlockPos pos) {
        Node node = this.nodes.get(pos.asLong());
        return node != null && node.hears;
    }

    /** The telegraphs follow a tick later, so that a loop can't run away with the server. */
    private void update(ServerLevel level, LongList from) {
        setDirty();
        LongSet seen = new LongOpenHashSet();
        for (long start : from) {
            if (!this.nodes.containsKey(start) || !seen.add(start)) {
                continue;
            }
            LongList line = new LongArrayList(new long[] {start});
            List<Node> found = new ArrayList<>();
            int senders = 0;
            for (int i = 0; i < line.size(); i++) {
                Node node = this.nodes.get(line.getLong(i));
                found.add(node);
                senders += node.sends ? 1 : 0;
                for (long other : node.others) {
                    Node next = this.nodes.get(other);
                    if (next != null && next.others.contains(line.getLong(i)) && seen.add(other)) {
                        line.add(other);
                    }
                }
            }
            for (int i = 0; i < line.size(); i++) {
                Node node = found.get(i);
                boolean hears = node.telegraph && senders > (node.sends ? 1 : 0);
                if (node.hears != hears) {
                    node.hears = hears;
                    tell(level, BlockPos.of(line.getLong(i)));
                }
            }
        }
    }

    /** One that isn't loaded finds out when it is. */
    private static void tell(ServerLevel level, BlockPos pos) {
        if (BlockNetworks.loadedChunk(level, pos) != null) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof TelegraphBlock) {
                level.scheduleTick(pos, state.getBlock(), 1);
            }
        }
    }

    static TelegraphLines load(CompoundTag tag, HolderLookup.Provider registries) {
        TelegraphLines lines = new TelegraphLines();
        for (Tag entry : tag.getList("nodes", Tag.TAG_COMPOUND)) {
            CompoundTag one = (CompoundTag) entry;
            Node node = new Node();
            node.others = new LongOpenHashSet(one.getLongArray("others"));
            node.telegraph = one.getBoolean("telegraph");
            node.sends = one.getBoolean("sends");
            node.hears = one.getBoolean("hears");
            lines.nodes.put(one.getLong("pos"), node);
        }
        return lines;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        this.nodes.forEach((pos, node) -> {
            CompoundTag one = new CompoundTag();
            one.putLong("pos", pos);
            one.putLongArray("others", node.others.toLongArray());
            one.putBoolean("telegraph", node.telegraph);
            one.putBoolean("sends", node.sends);
            one.putBoolean("hears", node.hears);
            list.add(one);
        });
        tag.put("nodes", list);
        return tag;
    }
}
