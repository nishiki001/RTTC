package io.github.nishiki001.rttc.content.race;

import io.github.nishiki001.rttc.content.race.RacePostBlock.Lamp;
import io.github.nishiki001.rttc.content.road.FinishLineBlock;
import io.github.nishiki001.rttc.content.road.FinishLineBlockEntity;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/** A gate of two posts: three red lights, a green one, and then so many rounds for everybody who stood there. One of the posts keeps the times. */
public class RacePostBlockEntity extends FinishLineBlockEntity implements Described {
    static final int WIDEST = 32, MOST_ROUNDS = 9;
    /** So far around the gate somebody takes part. Nearer than what counts as away, or passing the start would be a round. */
    static final int WAITING = AWAY - 1;
    private static final int COUNT = 3, SECOND = 20;
    /** From the bed of a river to somebody who jumps. */
    private static final int DOWN = 3, UP = 5;

    /** Other post, if it is known. */
    @Nullable
    private BlockPos partner;
    private int rounds = 1;
    /** A finish line that is painted between the posts, and whether this gate has looked for one. Then both have the same list of times. */
    @Nullable
    private FinishLineBlockEntity painted;
    private boolean looked;
    private boolean powered;
    private int countdown;
    private long begun;
    private int home;
    /** How many rounds each of them has done. */
    private final Map<UUID, Integer> racers = new HashMap<>();

    public RacePostBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RACE_POST.get(), pos, state);
    }

    private boolean fits(BlockPos pos) {
        return this.level.isLoaded(pos) && this.level.getBlockState(pos) instanceof BlockState other && other.is(getBlockState().getBlock())
                && other.getValue(RacePostBlock.FACING).getAxis() == getBlockState().getValue(RacePostBlock.FACING).getAxis();
    }

    /** The post on the other side: the nearest one that has none yet. */
    @Nullable
    RacePostBlockEntity partner() {
        if (this.partner != null) {
            return fits(this.partner) && this.level.getBlockEntity(this.partner) instanceof RacePostBlockEntity other ? other : null;
        }
        Direction along = getBlockState().getValue(RacePostBlock.FACING).getClockWise();
        for (int i = 2; i <= WIDEST + 1; i++) {
            for (Direction way : new Direction[] {along, along.getOpposite()}) {
                BlockPos pos = this.worldPosition.relative(way, i);
                if (fits(pos) && this.level.getBlockEntity(pos) instanceof RacePostBlockEntity other && other.partner == null) {
                    this.partner = pos;
                    other.partner = this.worldPosition;
                    setChanged();
                    other.setChanged();
                    return other;
                }
            }
        }
        return null;
    }

    @Nullable
    @Override
    protected RacePostBlockEntity keeper() {
        RacePostBlockEntity other = partner();
        return other == null ? null : this.worldPosition.compareTo(other.worldPosition) < 0 ? this : other;
    }

    @Override
    protected FinishLineBlockEntity book() {
        if (this.painted == null || this.painted.isRemoved()) {
            this.painted = null;
            for (BlockPos pos : BlockPos.betweenClosed(this.worldPosition.below(), last().above())) {
                if (this.level.isLoaded(pos) && this.level.getBlockState(pos).getBlock() instanceof FinishLineBlock line) {
                    this.painted = line.first(this.level, pos, this.level.getBlockState(pos));
                    break;
                }
            }
        }
        return this.painted == null ? this : this.painted;
    }

    @Override
    protected BlockPos last() {
        return this.partner == null ? this.worldPosition : this.partner;
    }

    @Override
    protected AABB line() {
        return AABB.encapsulatingFullBlocks(this.worldPosition, last()).expandTowards(0, UP, 0).expandTowards(0, -DOWN, 0);
    }

    private boolean isRunning() {
        return this.countdown > 0 || isAnybodyOnLap();
    }

    Component moreRounds() {
        RacePostBlockEntity keeper = keeper();
        if (keeper == null) {
            return Component.translatable("message.rttc.race.alone");
        }
        if (keeper.isRunning()) {
            return Component.translatable("message.rttc.race.running");
        }
        keeper.rounds = keeper.rounds % MOST_ROUNDS + 1;
        keeper.setChanged();
        return Component.translatable("message.rttc.race.rounds", keeper.rounds);
    }

    Component begin() {
        RacePostBlockEntity keeper = keeper();
        if (keeper == null) {
            return Component.translatable("message.rttc.race.alone");
        }
        if (keeper.isRunning()) {
            return Component.translatable("message.rttc.race.running");
        }
        keeper.looked = false;
        keeper.countdown = COUNT + 1;
        keeper.tick((ServerLevel) this.level);
        return Component.translatable("message.rttc.race.rounds", keeper.rounds);
    }

    void power(boolean power) {
        if (power != this.powered) {
            this.powered = power;
            setChanged();
            if (power) {
                begin();
            }
        }
    }

    private List<ServerPlayer> waiting() {
        AABB line = line();
        return ((ServerLevel) this.level).getPlayers(player -> !player.isSpectator() && line.distanceToSqr(player.position()) < WAITING * WAITING);
    }

    private void lamp(Lamp lamp) {
        for (BlockPos post : List.of(this.worldPosition, last())) {
            if (fits(post)) {
                this.level.setBlockAndUpdate(post, this.level.getBlockState(post).setValue(RacePostBlock.LAMP, lamp));
            }
        }
    }

    /** Runs only while a race does. */
    void tick(ServerLevel level) {
        if (!this.looked) { // at the start, or after loading in the middle of a race
            this.looked = true;
            book().joins(this);
        }
        if (this.countdown == 0) {
            watch(level);
            this.racers.keySet().removeIf(player -> !isOnLap(player));
            if (!isAnybodyOnLap()) {
                lamp(Lamp.OFF);
            }
            return;
        }
        boolean go = --this.countdown == 0;
        lamp(go ? Lamp.GREEN : Lamp.RED);
        level.playSound(null, this.worldPosition, SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.BLOCKS, 3, go ? 2 : 1);
        Component text = go ? Component.translatable("message.rttc.race.go").withStyle(ChatFormatting.GREEN) : Component.literal(Integer.toString(this.countdown)).withStyle(ChatFormatting.RED);
        List<ServerPlayer> players = waiting();
        for (ServerPlayer player : players) {
            player.connection.send(new ClientboundSetTitlesAnimationPacket(0, SECOND, SECOND / 4));
            player.connection.send(new ClientboundSetTitleTextPacket(text));
        }
        if (go) {
            this.begun = level.getGameTime();
            this.home = 0;
            this.racers.clear();
            players.forEach(player -> {
                this.racers.put(player.getUUID(), 0);
                start(player);
            });
        }
        if (!go || players.isEmpty()) {
            level.scheduleTick(this.worldPosition, getBlockState().getBlock(), SECOND);
        }
        setChanged();
    }

    /** After a round: another one, or home. */
    @Override
    protected void next(ServerPlayer player) {
        int done = this.racers.merge(player.getUUID(), 1, Integer::sum);
        if (done < this.rounds) {
            start(player);
            return;
        }
        Component place = Component.translatable("message.rttc.race.home", ++this.home, player.getDisplayName(), time((int) (this.level.getGameTime() - this.begun))).withStyle(this.home == 1 ? ChatFormatting.GOLD : ChatFormatting.WHITE);
        for (UUID racer : this.racers.keySet()) {
            if (this.level.getPlayerByUUID(racer) instanceof ServerPlayer other) {
                other.sendSystemMessage(place);
            }
        }
        setChanged();
    }

    /** The other post keeps the times, until there is a new one. */
    void leave() {
        BlockPos other = this.partner;
        this.partner = null;
        if (other != null && this.level.isLoaded(other) && this.level.getBlockEntity(other) instanceof RacePostBlockEntity post) {
            stopRace();
            post.stopRace();
            post.partner = null;
            post.takeFrom(this);
            post.rounds = Math.max(post.rounds, this.rounds);
            BlockState state = post.getBlockState();
            this.level.setBlockAndUpdate(other, state.setValue(RacePostBlock.LAMP, Lamp.OFF));
        }
    }

    private void stopRace() {
        this.countdown = 0;
        this.racers.clear();
        stopLaps();
    }

    @Override
    public Component describe() {
        RacePostBlockEntity keeper = keeper();
        return keeper == null ? Component.translatable("message.rttc.race.alone") : Component.translatable("message.rttc.race.rounds", keeper.rounds);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.partner != null) {
            tag.put("partner", NbtUtils.writeBlockPos(this.partner));
        }
        tag.putInt("rounds", this.rounds);
        tag.putBoolean("powered", this.powered);
        tag.putInt("countdown", this.countdown);
        tag.putLong("begun", this.begun);
        tag.putInt("home", this.home);
        CompoundTag done = new CompoundTag();
        this.racers.forEach((player, laps) -> done.putInt(player.toString(), laps));
        tag.put("racers", done);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.partner = NbtUtils.readBlockPos(tag, "partner").orElse(null);
        this.rounds = Math.clamp(tag.getInt("rounds"), 1, MOST_ROUNDS);
        this.powered = tag.getBoolean("powered");
        this.countdown = tag.getInt("countdown");
        this.begun = tag.getLong("begun");
        this.home = tag.getInt("home");
        this.racers.clear();
        CompoundTag done = tag.getCompound("racers");
        done.getAllKeys().forEach(player -> this.racers.put(UUID.fromString(player), done.getInt(player)));
    }
}
