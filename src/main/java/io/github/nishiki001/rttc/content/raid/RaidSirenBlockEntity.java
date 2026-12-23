package io.github.nishiki001.rttc.content.raid;

import io.github.nishiki001.rttc.RTTC;
import io.github.nishiki001.rttc.content.field.ForceFields;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModSounds;
import io.github.nishiki001.rttc.registry.ModTriggers;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Calls monsters in waves, which want to silence it. Every raid that is held makes the next one harder and its spoils better. Only ticks during a raid. */
public class RaidSirenBlockEntity extends BlockEntity implements Panelled, Described {
    static final int HIGHEST = 10, STRENGTH = 100, SPOILS = 9;
    /** Ticks: before a wave, for a wave, and until the siren can be sounded again. */
    static final int BREAK = 200, LONGEST = 6000, REST = 12000, REST_AFTER_LOSS = 1200;
    /** Blocks: where the raiders come from, and where players belong to it. */
    private static final int NEAR = 24, FAR = 32, PLAYERS = 64;
    private static final int LOOK = 20, HOWL = 40;

    final ItemStackHandler spoils = new ItemStackHandler(SPOILS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    int near = NEAR, far = FAR;
    private int stage = 1;
    private long quietUntil;
    // during a raid
    private long raid;
    private int wave, left, strength;
    /** When the next wave comes, or the raiders of this one give up. */
    private long next;
    private Direction from = Direction.NORTH;
    @Nullable
    private ServerBossEvent bar;

    public RaidSirenBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.RAID_SIREN.get(), pos, state);
    }

    public static ResourceKey<LootTable> table(int tier) {
        return ResourceKey.create(Registries.LOOT_TABLE, RTTC.id("raid/" + tier));
    }

    /** From 1 to 3. */
    private static int tier(int level) {
        return level < 4 ? 1 : level < 8 ? 2 : 3;
    }

    int stage() {
        return this.stage;
    }

    void setStage(int stage) {
        this.stage = stage;
    }

    int left() {
        return this.left;
    }

    int strength() {
        return this.strength;
    }

    boolean isActive() {
        return getBlockState().getValue(RaidSirenBlock.LIT);
    }

    boolean isRaid(long raid) {
        return isActive() && this.raid == raid;
    }

    /** What speaks against a raid here and now, or null. */
    @Nullable
    private Component problem(ServerLevel level) {
        String key = isActive() ? "active" : level.getDifficulty() == Difficulty.PEACEFUL ? "peaceful" : !level.canSeeSky(this.worldPosition.above()) ? "sky"
                : ForceFields.covers(level, Vec3.atCenterOf(this.worldPosition)) ? "field" : null;
        if (key != null) {
            return Component.translatable("message.rttc.raid_siren." + key);
        }
        long rest = this.quietUntil - level.getGameTime();
        return rest > 0 ? Component.translatable("message.rttc.raid_siren.rest", Math.ceilDiv(rest, 1200L)) : null;
    }

    /** Returns whether it begins. */
    boolean sound() {
        ServerLevel level = (ServerLevel) this.level;
        if (problem(level) != null) {
            return false;
        }
        this.raid = level.getGameTime();
        this.wave = 0;
        this.left = 0;
        this.strength = STRENGTH;
        prepare(level);
        level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(RaidSirenBlock.LIT, true));
        return true;
    }

    /** Everybody can hear from where the next ones come. */
    private void prepare(ServerLevel level) {
        this.next = level.getGameTime() + BREAK;
        this.from = Direction.Plane.HORIZONTAL.getRandomDirection(level.random);
        setChanged();
    }

    void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long now = level.getGameTime();
        if (this.left == 0 && (this.next - now) % HOWL == 0) {
            level.playSound(null, this.worldPosition, ModSounds.ALARMS.getFirst().get(), SoundSource.BLOCKS, 1, 0.8F);
        }
        if (now % LOOK == 0) {
            List<ServerPlayer> players = players(level);
            if (players.isEmpty()) {
                lose("alone");
                return;
            }
            show(players);
        }
        if (now < this.next) {
            return;
        }
        if (this.left > 0) {
            lose("gave_up");
            return;
        }
        this.wave++;
        this.next = now + LONGEST;
        Raider raider = new Raider(this.worldPosition, this.raid);
        for (int i = 0; i < 4 && this.left == 0; i++) {
            this.left = Wave.spawn(level, raider, this.stage, Wave.size(this.stage, Math.max(1, players(level).size())), this.wave == Wave.waves(this.stage), this.from, this.near, this.far);
            this.from = this.left == 0 ? this.from.getClockWise() : this.from;
        }
        setChanged();
        if (this.left == 0) {
            lose("no_way");
        }
    }

    private List<ServerPlayer> players(ServerLevel level) {
        return level.getPlayers(player -> player.isAlive() && !player.isSpectator() && player.position().closerThan(Vec3.atCenterOf(this.worldPosition), PLAYERS));
    }

    private void show(List<ServerPlayer> players) {
        if (this.bar == null) {
            this.bar = new ServerBossEvent(Component.empty(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
        }
        this.bar.setName(describe());
        this.bar.setProgress((float) this.strength / STRENGTH);
        List.copyOf(this.bar.getPlayers()).stream().filter(player -> !players.contains(player)).forEach(this.bar::removePlayer);
        players.forEach(this.bar::addPlayer);
    }

    /** One of its raiders is dead or gone. */
    void raiderGone(long raid) {
        if (!isRaid(raid) || this.left == 0 || --this.left > 0) {
            setChanged();
            return;
        }
        if (this.wave < Wave.waves(this.stage)) {
            prepare((ServerLevel) this.level);
        } else {
            win();
        }
    }

    /** Somewhere else, for a raider that is stuck far away. Those who stand at a wall close by stay there. */
    boolean startAgain(Mob mob, double distance) {
        Vec3 place = distance < this.near * 0.6 ? null : Wave.place((ServerLevel) this.level, this.worldPosition, mob, this.from, this.near, this.far);
        if (place == null) {
            return false;
        }
        Raider.poof(mob);
        mob.teleportTo(place.x, place.y, place.z);
        Raider.poof(mob);
        return true;
    }

    /** By a raider. */
    void strike() {
        ServerLevel level = (ServerLevel) this.level;
        level.playSound(null, this.worldPosition, SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, SoundSource.HOSTILE, 0.6F, 1);
        this.strength--;
        setChanged();
        if (this.strength <= 0) {
            lose("silenced");
        }
    }

    private void win() {
        ServerLevel level = (ServerLevel) this.level;
        Vec3 middle = Vec3.atCenterOf(this.worldPosition);
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, middle).create(LootContextParamSets.CHEST);
        for (ItemStack stack : level.getServer().reloadableRegistries().getLootTable(table(tier(this.stage))).getRandomItems(params)) {
            Block.popResource(level, this.worldPosition.above(), ItemHandlerHelper.insertItemStacked(this.spoils, stack, false));
        }
        boolean highest = this.stage == HIGHEST;
        for (ServerPlayer player : players(level)) {
            player.displayClientMessage(Component.translatable("message.rttc.raid_siren.won", this.stage), false);
            ModTriggers.RAID.get().trigger(player);
            if (highest) {
                ModTriggers.LAST_RAID.get().trigger(player);
            }
        }
        this.stage = Math.min(HIGHEST, this.stage + 1);
        level.playSound(null, this.worldPosition, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 1, 1);
        level.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, middle.x, middle.y + 1, middle.z, 60, 0.4, 0.5, 0.4, 0.4);
        end(REST);
    }

    private void lose(String why) {
        for (ServerPlayer player : players((ServerLevel) this.level)) {
            player.displayClientMessage(Component.translatable("message.rttc.raid_siren.lost").append(" ").append(Component.translatable("message.rttc.raid_siren." + why)), false);
        }
        this.level.playSound(null, this.worldPosition, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1, 0.8F);
        end(REST_AFTER_LOSS);
    }

    /** The raiders that are left notice it themselves. */
    private void end(int rest) {
        this.left = 0;
        this.quietUntil = this.level.getGameTime() + rest;
        hideBar();
        this.level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(RaidSirenBlock.LIT, false));
        setChanged();
    }

    private void hideBar() {
        if (this.bar != null) {
            this.bar.removeAllPlayers();
            this.bar = null;
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        hideBar();
    }

    @Override
    public Component describe() {
        if (isActive()) {
            Component from = Component.translatable("message.rttc.raid_siren.from." + this.from.getName());
            return this.left > 0 ? Component.translatable("message.rttc.raid_siren.wave", this.stage, this.wave, Wave.waves(this.stage), this.left)
                    : Component.translatable("message.rttc.raid_siren.next", this.stage, this.wave + 1, Wave.waves(this.stage), from, Math.ceilDiv(Math.max(0, this.next - this.level.getGameTime()), 20L));
        }
        Component problem = problem((ServerLevel) this.level);
        return problem != null ? problem : Component.translatable("message.rttc.raid_siren.ready", this.stage, Wave.waves(this.stage));
    }

    @Override
    public void panel(Panel panel) {
        panel.gauge(Panel.Look.HEAT, () -> isActive() ? (double) this.strength / STRENGTH : 1, () -> Component.translatable("message.rttc.raid_siren.strength", isActive() ? this.strength : STRENGTH, STRENGTH));
        for (int slot = 0; slot < SPOILS; slot++) {
            panel.out(this.spoils, slot);
        }
        panel.button("gui.rttc.raid_siren.sound", player -> sound());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("spoils", this.spoils.serializeNBT(registries));
        tag.putInt("stage", this.stage);
        tag.putLong("quiet", this.quietUntil);
        tag.putLong("raid", this.raid);
        tag.putInt("wave", this.wave);
        tag.putInt("left", this.left);
        tag.putInt("strength", this.strength);
        tag.putLong("next", this.next);
        tag.putInt("from", this.from.get2DDataValue());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.spoils.deserializeNBT(registries, tag.getCompound("spoils"));
        this.stage = Math.clamp(tag.getInt("stage"), 1, HIGHEST);
        this.quietUntil = tag.getLong("quiet");
        this.raid = tag.getLong("raid");
        this.wave = tag.getInt("wave");
        this.left = tag.getInt("left");
        this.strength = tag.getInt("strength");
        this.next = tag.getLong("next");
        this.from = Direction.from2DDataValue(tag.getInt("from"));
    }
}
