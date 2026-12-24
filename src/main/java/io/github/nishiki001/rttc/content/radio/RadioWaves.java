package io.github.nishiki001.rttc.content.radio;

import it.unimi.dsi.fastutil.ints.Int2LongMap;
import it.unimi.dsi.fastutil.ints.Int2LongOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.redstone.Redstone;
import net.minecraft.world.level.saveddata.SavedData;

/** What is on the air in one dimension. A transmitter that isn't loaded goes on sending what it sent last, so this is saved. */
final class RadioWaves extends SavedData {
    private static final String FILE = "rttc_radio";
    private static final Factory<RadioWaves> FACTORY = new Factory<>(RadioWaves::new, RadioWaves::load);

    private final Int2ObjectMap<Long2IntMap> sent = new Int2ObjectOpenHashMap<>(); // the strength of each transmitter, without those at 0
    private final Int2ObjectMap<Set<BlockPos>> receivers = new Int2ObjectOpenHashMap<>(); // only the loaded ones; not saved, they add themselves

    /** No pager beeps more often than this for the same colours, in ticks: somebody may put a clock on it. */
    private static final int PAGE_INTERVAL = 100;
    /** How long a remote control sends, in ticks. */
    static final int PULSE = 20;
    private final Int2LongMap pagedAt = new Int2LongOpenHashMap(), pulsedAt = new Int2LongOpenHashMap(); // not saved

    static RadioWaves of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, FILE);
    }

    /** The strongest signal, from 0 to 15, with that of a remote control. */
    int strength(int frequency, long time) {
        return pulseLeft(frequency, time) > 0 ? Redstone.SIGNAL_MAX : strength(frequency);
    }

    /** Ticks until the last pulse there is over; 0 if it is. */
    int pulseLeft(int frequency, long time) {
        return (int) Math.clamp(this.pulsedAt.getOrDefault(frequency, time - PULSE) + PULSE - time, 0, PULSE);
    }

    /** From a remote control. The receivers themselves look again when it is over. */
    void pulse(ServerLevel level, int frequency) {
        long time = level.getGameTime();
        if (strength(frequency, time) == 0 && mayPage(frequency, time)) {
            PagerItem.page(level, frequency, Redstone.SIGNAL_MAX);
        }
        this.pulsedAt.put(frequency, time);
        tellReceivers(level, frequency);
    }

    private void tellReceivers(ServerLevel level, int frequency) {
        for (BlockPos receiver : this.receivers.getOrDefault(frequency, Set.of())) {
            level.scheduleTick(receiver, level.getBlockState(receiver).getBlock(), 1);
        }
    }

    /** Of the transmitters, from 0 to 15. */
    private int strength(int frequency) {
        Long2IntMap senders = this.sent.get(frequency);
        return senders == null ? 0 : senders.values().intStream().max().orElse(0);
    }

    /** What the transmitter there sends from now on. Receivers follow a tick later, so that a loop can't run away with the server. */
    void send(ServerLevel level, BlockPos pos, int frequency, int strength) {
        int before = strength(frequency);
        Long2IntMap senders = this.sent.computeIfAbsent(frequency, f -> new Long2IntOpenHashMap());
        int old = strength == 0 ? senders.remove(pos.asLong()) : senders.put(pos.asLong(), strength);
        if (senders.isEmpty()) {
            this.sent.remove(frequency);
        }
        if (old != strength) {
            setDirty();
        }
        int now = strength(frequency);
        if (before == 0 && now > 0 && mayPage(frequency, level.getGameTime())) {
            PagerItem.page(level, frequency, now);
        }
        if (before != now) {
            tellReceivers(level, frequency);
        }
    }

    /** And if so, not again for a while. */
    boolean mayPage(int frequency, long time) {
        if (this.pagedAt.containsKey(frequency) && time - this.pagedAt.get(frequency) < PAGE_INTERVAL) {
            return false;
        }
        this.pagedAt.put(frequency, time);
        return true;
    }

    /** Off the air, whatever it was sending. */
    void remove(ServerLevel level, BlockPos pos) {
        for (int frequency : this.sent.keySet().toIntArray()) {
            if (this.sent.get(frequency).containsKey(pos.asLong())) {
                send(level, pos, frequency, 0);
            }
        }
    }

    void listen(BlockPos pos, int frequency) {
        this.receivers.computeIfAbsent(frequency, f -> new HashSet<>()).add(pos);
    }

    void forget(BlockPos pos, int frequency) {
        Set<BlockPos> there = this.receivers.get(frequency);
        if (there != null && there.remove(pos) && there.isEmpty()) {
            this.receivers.remove(frequency);
        }
    }

    static RadioWaves load(CompoundTag tag, HolderLookup.Provider registries) {
        RadioWaves waves = new RadioWaves();
        for (Tag entry : tag.getList("senders", Tag.TAG_COMPOUND)) {
            CompoundTag sender = (CompoundTag) entry;
            waves.sent.computeIfAbsent(sender.getInt("frequency"), f -> new Long2IntOpenHashMap()).put(sender.getLong("pos"), sender.getInt("strength"));
        }
        return waves;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        this.sent.forEach((frequency, senders) -> senders.forEach((pos, strength) -> {
            CompoundTag sender = new CompoundTag();
            sender.putInt("frequency", frequency);
            sender.putLong("pos", pos);
            sender.putInt("strength", strength);
            list.add(sender);
        }));
        tag.put("senders", list);
        return tag;
    }
}
