package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.content.party.BestList;
import io.github.nishiki001.rttc.content.party.ConfettiItem;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** The laps that are being driven and the best of those that were. Only the first block of a line has any. */
public class FinishLineBlockEntity extends BlockEntity implements Reading.Source {
    /** A lap must lead so many blocks away from the line. */
    protected static final int AWAY = 16;
    /** Ticks after which it isn't a lap any more. */
    static final int GIVE_UP = 20 * 60 * 15;
    /** It looks every tick while somebody is as near as this, or else twice a second. */
    private static final int NEAR = 64, SELDOM = 10;
    /** What moves further in a tick was teleported. */
    private static final double FASTEST = 10;
    private static final int HEARD = 64;
    private static final double HIGH = 2;

    private static final class Lap {
        private final long start;
        private boolean away;
        /** Where the player was a tick ago, for those that are too fast to touch the line. */
        private Vec3 last;

        private Lap(long start, boolean away, Vec3 last) {
            this.start = start;
            this.away = away;
            this.last = last;
        }
    }

    private final Map<UUID, Lap> laps = new HashMap<>();
    private final BestList best = BestList.fewest();
    /** Of a race gate around this line. Who races there isn't on a lap of their own as well. */
    @Nullable
    private FinishLineBlockEntity race;

    public FinishLineBlockEntity(BlockPos pos, BlockState state) {
        this(ModBlockEntities.FINISH_LINE.get(), pos, state);
    }

    protected FinishLineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static String time(int ticks) {
        return ticks / 1200 + ":" + String.format(Locale.ROOT, "%05.2f", ticks % 1200 / 20.0);
    }

    public final List<BestList.Entry> best() {
        return book().best.entries();
    }

    /** Where the times are written down. */
    protected FinishLineBlockEntity book() {
        return this;
    }

    public final void joins(FinishLineBlockEntity race) {
        this.race = race;
    }

    /** The clock starts when the player has left the line. */
    void touch(ServerPlayer player) {
        boolean raced = this.race != null && !this.race.isRemoved();
        if (raced && this.race.isOnLap(player.getUUID())) {
            this.laps.remove(player.getUUID());
            return;
        }
        Lap lap = this.laps.get(player.getUUID());
        if (lap != null && lap.away) {
            finish(player, lap);
        }
        if (lap == null && !raced) {
            player.displayClientMessage(Component.translatable("message.rttc.finish_line.go"), true);
        }
        start(player);
    }

    protected final void start(ServerPlayer player) {
        if (this.laps.isEmpty()) {
            this.level.scheduleTick(this.worldPosition, getBlockState().getBlock(), 1);
        }
        this.laps.put(player.getUUID(), new Lap(this.level.getGameTime(), false, player.position()));
        setChanged();
    }

    /** What comes after a lap. */
    protected void next(ServerPlayer player) {
        start(player);
    }

    private void finish(ServerPlayer player, Lap lap) {
        int ticks = (int) (this.level.getGameTime() - lap.start), place = book().best.add(player, ticks);
        book().setChanged();
        String name = player.getGameProfile().getName();
        BlockPos pos = player.blockPosition();
        player.displayClientMessage(Component.translatable("message.rttc.finish_line.lap", time(ticks), time(best().getFirst().score())), true);
        this.level.playSound(null, pos, SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, 1, place == 0 ? 2 : 1);
        if (place == 0) {
            for (Player other : this.level.players()) {
                if (other.blockPosition().closerThan(this.worldPosition, HEARD)) {
                    other.displayClientMessage(Component.translatable("message.rttc.finish_line.record", name, time(ticks)).withStyle(ChatFormatting.GOLD), false);
                }
            }
            for (BlockPos end : List.of(this.worldPosition, last())) {
                ConfettiItem.burst((ServerLevel) this.level, Vec3.atCenterOf(end), new Vec3(0, 0.9, 0), SoundSource.BLOCKS);
            }
        }
    }

    /** The other end. */
    protected BlockPos last() {
        return getBlockState().getBlock() instanceof FinishLineBlock line ? line.last(this.level, this.worldPosition, getBlockState()) : this.worldPosition;
    }

    /** What one has to go through. */
    protected AABB line() {
        return AABB.encapsulatingFullBlocks(this.worldPosition, last()).expandTowards(0, HIGH - 1, 0);
    }

    /** The one that has the times of the whole line. */
    @Nullable
    protected FinishLineBlockEntity keeper() {
        return getBlockState().getBlock() instanceof FinishLineBlock line ? line.first(this.level, this.worldPosition, getBlockState()) : null;
    }

    protected final boolean isOnLap(UUID player) {
        return this.laps.containsKey(player);
    }

    protected final boolean isAnybodyOnLap() {
        return !this.laps.isEmpty();
    }

    protected final void stopLaps() {
        this.laps.clear();
        setChanged();
    }

    /** Runs only while somebody is on a lap. */
    protected final void watch(ServerLevel level) {
        long now = level.getGameTime();
        AABB line = null;
        boolean near = false;
        for (UUID id : List.copyOf(this.laps.keySet())) {
            Lap lap = this.laps.get(id);
            if (!(level.getPlayerByUUID(id) instanceof ServerPlayer player) || now - lap.start > GIVE_UP) {
                this.laps.remove(id);
                setChanged();
                continue;
            }
            Vec3 at = player.position(), before = lap.last;
            lap.last = at;
            line = line == null ? line() : line;
            double away = line.distanceToSqr(at);
            near |= away < NEAR * NEAR;
            if (!lap.away && away > AWAY * AWAY) {
                lap.away = true;
                setChanged();
            } else if (lap.away && at.closerThan(before, FASTEST) && line.clip(before, at).isPresent()) {
                finish(player, lap);
                this.laps.remove(id);
                next(player);
            }
        }
        if (!this.laps.isEmpty()) {
            level.scheduleTick(this.worldPosition, getBlockState().getBlock(), near ? 1 : SELDOM);
        }
    }

    protected final void takeFrom(FinishLineBlockEntity other) {
        this.best.takeFrom(other.best);
        if (this.laps.isEmpty() && !other.laps.isEmpty()) {
            this.level.scheduleTick(this.worldPosition, getBlockState().getBlock(), 1);
        }
        other.laps.forEach(this.laps::putIfAbsent);
        other.laps.clear();
        setChanged();
        other.setChanged();
    }

    protected final void tell(Player player) {
        List<BestList.Entry> best = best();
        if (best.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.rttc.finish_line.nobody"), true);
            return;
        }
        this.best.tell(player, Component.translatable("message.rttc.finish_line.best"), FinishLineBlockEntity::time);
    }

    @Override
    public Reading reading() {
        FinishLineBlockEntity first = keeper();
        if (first == null || first.best().isEmpty()) {
            return new Reading(0, "--", Component.translatable("message.rttc.finish_line.nobody"));
        }
        BestList.Entry best = first.best().getFirst();
        return first.book().best.reading(Component.translatable("message.rttc.finish_line.fastest", best.name(), time(best.score())), FinishLineBlockEntity::time);
    }

    /** Laps too: on a long track the line isn't loaded all the time. */
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("best", this.best.save());
        ListTag laps = new ListTag();
        this.laps.forEach((player, lap) -> {
            CompoundTag one = new CompoundTag();
            one.putUUID("player", player);
            one.putLong("start", lap.start);
            one.putBoolean("away", lap.away);
            laps.add(one);
        });
        tag.put("laps", laps);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.best.load(tag, "best");
        this.laps.clear();
        for (Tag lap : tag.getList("laps", Tag.TAG_COMPOUND)) {
            CompoundTag one = (CompoundTag) lap;
            this.laps.put(one.getUUID("player"), new Lap(one.getLong("start"), one.getBoolean("away"), Vec3.atCenterOf(this.worldPosition)));
        }
    }
}
