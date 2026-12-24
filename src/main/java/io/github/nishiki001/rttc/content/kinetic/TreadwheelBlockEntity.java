package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
import io.github.nishiki001.rttc.kinetic.RotorBlock;
import io.github.nishiki001.rttc.kinetic.RotorBlockEntity;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Catches a monster that walks through it. As with the {@link HorseMillBlockEntity} it is only put where it belongs every tick. It runs as long as it sees a player or a villager. */
public class TreadwheelBlockEntity extends RotorBlockEntity {
    public static final int POWER = 150;
    private static final int CHECK_INTERVAL = 20, CATCH_INTERVAL = 10, RADIUS = 2;
    /** Its feet, above the floor of the axle's block. */
    static final double FEET = -1.74;
    private static final float HIGHEST = 2, WIDEST = 1.4F;
    /** How far it sees somebody, and how long after it was let go the wheel catches nobody. */
    private static final double SIGHT = 10;
    private static final int PAUSE = 100;

    @Nullable
    private UUID runner;
    private boolean hunts, blocked;
    private long again;
    /** What clients know it as, or 0. */
    private int shown;

    public TreadwheelBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.TREADWHEEL.get(), pos, state, CHECK_INTERVAL, 90);
    }

    @Override
    public int supply() {
        return this.runner != null && this.hunts && !this.blocked ? POWER : 0;
    }

    @Nullable
    @Override
    public Component problem() {
        String problem = this.blocked ? "blocked" : this.runner == null ? "empty" : this.hunts ? null : "bored";
        return problem == null ? null : Component.translatable("message.rttc.treadwheel." + problem);
    }

    private Direction.Axis axis() {
        return getBlockState().getValue(RotorBlock.AXIS);
    }

    /** Where it runs. */
    Vec3 place() {
        return Vec3.atBottomCenterOf(this.worldPosition).add(0, FEET, 0);
    }

    @Nullable
    private Mob find(ServerLevel level) {
        return this.runner != null && level.getEntity(this.runner) instanceof Mob found && found.isAlive() ? found : null;
    }

    @Override
    public void serverTick() {
        super.serverTick();
        ServerLevel level = (ServerLevel) this.level;
        if (this.runner == null) {
            if (!this.blocked && Math.floorMod(level.getGameTime() + this.worldPosition.hashCode(), CATCH_INTERVAL) == 0 && level.getGameTime() >= this.again) {
                lookForOne(level);
            }
            return;
        }
        Mob found = find(level);
        if (found != null) {
            hold(found);
        }
    }

    private void lookForOne(ServerLevel level) {
        List<Mob> there = level.getEntitiesOfClass(Mob.class, new AABB(this.worldPosition.below(RADIUS)),
                mob -> mob instanceof Enemy && mob.isAlive() && mob.getBbHeight() <= HIGHEST && mob.getBbWidth() <= WIDEST && !mob.isPassenger() && !mob.isVehicle());
        if (!there.isEmpty()) {
            Mob found = there.getFirst();
            found.setPersistenceRequired(); // or it would vanish when everybody is far away
            this.runner = found.getUUID();
            this.hunts = hunts(level, found);
            show(found.getId());
            hold(found);
            setChanged();
            level.playSound(null, this.worldPosition, SoundEvents.WOODEN_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1, 0.7F);
        }
    }

    /** Always against the way in which the floor of the wheel moves. */
    private void hold(Mob found) {
        found.getNavigation().stop();
        found.setDeltaMovement(Vec3.ZERO);
        found.resetFallDistance();
        found.setPos(place());
        if (getBlockState().getValue(KineticPart.TURNING)) {
            float yaw = (axis() == Direction.Axis.X ? 0 : 90) + (getBlockState().getValue(KineticPart.REVERSED) ? 180 : 0);
            found.setYRot(yaw);
            found.setYBodyRot(yaw);
        }
    }

    /** Returns whether there was one. */
    boolean letGo() {
        if (this.runner == null) {
            return false;
        }
        this.again = this.level.getGameTime() + PAUSE;
        forget();
        this.level.playSound(null, this.worldPosition, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1, 0.7F);
        return true;
    }

    private void forget() {
        this.runner = null;
        show(0);
        setChanged();
    }

    @Override
    protected boolean check(ServerLevel level) {
        for (int x = -RADIUS; x <= RADIUS; x += 2 * RADIUS) {
            for (int z = -RADIUS; z <= RADIUS; z += 2 * RADIUS) {
                if (KineticNetworks.loadedChunk(level, this.worldPosition.offset(x, 0, z)) == null) {
                    return false;
                }
            }
        }
        this.blocked = !isFree(level);
        if (this.runner == null) {
            return true;
        }
        if (!level.areEntitiesLoaded(ChunkPos.asLong(this.worldPosition))) {
            return false;
        }
        Mob found = find(level);
        if (found == null || found.isPassenger() || found.distanceToSqr(place()) > SIGHT * SIGHT) { // dead, or somebody has taken it
            forget();
            return true;
        }
        this.hunts = hunts(level, found);
        if (this.shown != found.getId()) {
            show(found.getId());
        }
        return true;
    }

    private static boolean hunts(ServerLevel level, Mob mob) {
        Player player = level.getNearestPlayer(mob, SIGHT);
        return player != null && mob.hasLineOfSight(player)
                || !level.getEntitiesOfClass(AbstractVillager.class, mob.getBoundingBox().inflate(SIGHT, 2, SIGHT), villager -> villager.isAlive() && mob.hasLineOfSight(villager)).isEmpty();
    }

    /** All that the wheel turns through, and no other one in it. */
    private boolean isFree(ServerLevel level) {
        for (int up = -2 * RADIUS; up <= 2 * RADIUS; up++) {
            for (int along = -2 * RADIUS; along <= 2 * RADIUS; along++) {
                BlockPos pos = axis() == Direction.Axis.X ? this.worldPosition.offset(0, up, along) : this.worldPosition.offset(along, up, 0);
                if (pos.equals(this.worldPosition) || !level.isLoaded(pos)) {
                    continue;
                }
                BlockState state = level.getBlockState(pos);
                boolean inside = Math.abs(up) <= RADIUS && Math.abs(along) <= RADIUS;
                if (inside && !state.getCollisionShape(level, pos).isEmpty() || state.getBlock() instanceof TreadwheelBlock && state.getValue(RotorBlock.AXIS) == axis()) {
                    return false;
                }
            }
        }
        return true;
    }

    private void show(int id) {
        this.shown = id;
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    /** It never gets anywhere, so its legs wouldn't move by themselves. */
    @Override
    public void clientTick() {
        super.clientTick();
        if (this.shown != 0 && getBlockState().getValue(KineticPart.TURNING) && this.level.getEntity(this.shown) instanceof Mob found) {
            found.walkAnimation.setSpeed(1);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.runner != null) {
            tag.putUUID("runner", this.runner);
            tag.putBoolean("hunts", this.hunts); // so that shafts don't stop for a moment after loading
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("shown")) { // what is sent to a client
            this.shown = tag.getInt("shown");
            return;
        }
        this.runner = tag.hasUUID("runner") ? tag.getUUID("runner") : null;
        this.hunts = tag.getBoolean("hunts");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("shown", this.shown);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
