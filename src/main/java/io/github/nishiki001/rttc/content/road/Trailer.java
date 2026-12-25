package io.github.nishiki001.rttc.content.road;

import io.github.nishiki001.rttc.machine.CargoHold;
import io.github.nishiki001.rttc.machine.DrivenVehicle;
import io.github.nishiki001.rttc.machine.Flyer;
import io.github.nishiki001.rttc.registry.ModItems;
import java.util.Comparator;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A hold on two wheels that follows the {@link Hitch} of a car or of another trailer. Both sides work out where it is, so that it never lags behind the car one drives. */
public class Trailer extends DrivenVehicle implements Hitch.Owner {
    public static final float WIDTH = 1.4F, HEIGHT = 1;
    private static final EntityDataAccessor<Integer> TOWER = SynchedEntityData.defineId(Trailer.class, EntityDataSerializers.INT);
    /** So many eighths of its slots are in use. */
    private static final EntityDataAccessor<Integer> LOAD = SynchedEntityData.defineId(Trailer.class, EntityDataSerializers.INT);
    private static final int SLOTS = 54, NONE = -1;
    private static final double BAR = 1.5, BACK = 1;
    /** From how far away it can be hitched, and how much further than its bar is long the hook may be. */
    private static final double REACH = 2.5, LOST = 2.5;
    /** Degrees that it folds at most, so that one can drive backwards. */
    private static final float FOLD = 70;
    private static final double GRAVITY = 0.08, AIR = 0.98, ROLL = 0.8, RADIUS = 0.3;

    public final CargoHold cargo = new CargoHold(this, SLOTS);
    private final Hitch hitch;
    private final double bar;
    /** Kept while the car isn't loaded. Only on the server. */
    @Nullable
    private UUID towerId;
    /** It has been ticked before the car, and waits for that. */
    private boolean waiting;
    private float wheels, oldWheels;

    public Trailer(EntityType<? extends Trailer> type, Level level) {
        this(type, level, BAR, BACK);
    }

    /** From its middle to the hook that pulls it, and to its own. */
    protected Trailer(EntityType<? extends Trailer> type, Level level, double bar, double back) {
        super(type, level);
        this.bar = bar;
        this.hitch = new Hitch(this, back);
        this.cargo.addListener(c -> showLoad());
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TOWER, NONE).define(LOAD, 0);
    }

    @Override
    public Hitch hitch() {
        return this.hitch;
    }

    final double bar() {
        return this.bar;
    }

    /** What pulls it, or null; also if that isn't loaded. */
    @Nullable
    Hitch tower() {
        int id = this.entityData.get(TOWER);
        return id != NONE && level().getEntity(id) instanceof Hitch.Owner owner && !((Entity) owner).isRemoved() ? owner.hitch() : null;
    }

    private void setTower(@Nullable Hitch tower) {
        this.towerId = tower == null ? null : tower.vehicle.getUUID();
        this.entityData.set(TOWER, tower == null ? NONE : tower.vehicle.getId());
        if (tower != null) {
            tower.pull(this);
        }
    }

    /** After it was loaded, the car may come a little later. */
    private void findTower(ServerLevel level) {
        if (this.towerId != null && tower() == null) {
            Entity found = level.getEntity(this.towerId);
            if (found instanceof Hitch.Owner owner && owner.hitch().isFree()) {
                setTower(owner.hitch());
            } else {
                this.entityData.set(TOWER, NONE);
            }
        }
    }

    /** Hitched, the client moves it as well. */
    @Override
    public boolean isControlledByLocalInstance() {
        return tower() != null || super.isControlledByLocalInstance();
    }

    @Override
    public void tick() {
        if (level() instanceof ServerLevel server) {
            findTower(server);
        }
        super.tick();
        if (!this.waiting) {
            this.hitch.moved();
        }
        if (level().isClientSide) {
            this.oldWheels = this.wheels;
            this.wheels += (float) (position().subtract(this.xo, this.yo, this.zo).dot(heading()) / RADIUS);
        }
    }

    @Override
    protected void drive(@Nullable Player driver) {
        Hitch tower = tower();
        this.waiting = false;
        if (tower == null) {
            if (!isAtRest()) {
                Vec3 motion = getDeltaMovement();
                setDeltaMovement(motion.x * ROLL, (motion.y - GRAVITY) * AIR, motion.z * ROLL);
                move(MoverType.SELF, getDeltaMovement());
            }
        } else {
            tower.pull(this); // the client doesn't know yet
            if (tower.hasMoved()) {
                follow(tower);
            } else {
                this.waiting = true;
            }
        }
    }

    void towerMoved() {
        if (this.waiting) {
            this.waiting = false;
            follow(tower());
            this.hitch.moved();
        }
    }

    /** Its bar stays on the hook, and the rest comes after, as behind a real car. */
    private void follow(Hitch tower) {
        Vec3 hook = tower.place(), away = position().subtract(hook);
        if (away.length() > this.bar + LOST) { // it is stuck, or the car is somewhere else now
            if (level().isClientSide) {
                setPos(hook.subtract(heading().scale(this.bar))); // the server decides whether it is lost
            } else {
                setTower(null);
                playSound(SoundEvents.CHAIN_BREAK, 1, 0.8F);
            }
            return;
        }
        float ahead = away.horizontalDistanceSqr() < 1e-6 ? tower.vehicle.getYRot() : (float) (Mth.atan2(away.x, -away.z) * Mth.RAD_TO_DEG);
        float yaw = tower.vehicle.getYRot() + Mth.clamp(Mth.wrapDegrees(ahead - tower.vehicle.getYRot()), -FOLD, FOLD);
        Vec3 way = hook.subtract(Vec3.directionFromRotation(0, yaw).scale(this.bar)).subtract(position());
        setYRot(yaw);
        setDeltaMovement(way.x, (getDeltaMovement().y - GRAVITY) * AIR, way.z);
        move(MoverType.SELF, getDeltaMovement());
        setDeltaMovement(way.x, getDeltaMovement().y, way.z); // rolls on when it is unhitched
    }

    /** Sneaking hitches it to the nearest free hook, or unhitches it. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (paint(player, player.getItemInHand(hand))) {
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!level().isClientSide && hand == InteractionHand.MAIN_HAND) {
            if (player.isSecondaryUseActive()) {
                player.displayClientMessage(Component.translatable("message.rttc.trailer." + toggle()), true);
            } else {
                use((ServerPlayer) player);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** Somebody clicks it, on the server. */
    protected void use(ServerPlayer player) {
        player.openMenu(new SimpleMenuProvider((id, inventory, p) -> ChestMenu.sixRows(id, inventory, this.cargo), getDisplayName()));
    }

    /** What has happened, as the end of a message. */
    public String toggle() {
        if (tower() != null) {
            setTower(null);
            playSound(SoundEvents.CHAIN_BREAK, 1, 1);
            return "off";
        }
        Vec3 front = position().add(heading().scale(this.bar));
        Hitch nearest = level().getEntities(this, getBoundingBox().inflate(this.bar + REACH + 2), other -> !(other instanceof Hovercraft || other instanceof Flyer) && other instanceof Hitch.Owner).stream().map(other -> ((Hitch.Owner) other).hitch())
                .filter(other -> other.isFree() && !pulls(other) && other.place().closerThan(front, REACH)).min(Comparator.comparingDouble(other -> other.place().distanceToSqr(front))).orElse(null);
        if (nearest == null) {
            return "none";
        }
        setTower(nearest);
        playSound(SoundEvents.CHAIN_PLACE, 1, 1);
        return "on";
    }

    /** Whether that is behind this one, however many are between them. */
    private boolean pulls(Hitch other) {
        for (Hitch at = other; at != null; at = at.vehicle instanceof Trailer trailer ? trailer.tower() : null) {
            if (at == this.hitch) {
                return true;
            }
        }
        return false;
    }

    private void showLoad() {
        if (!level().isClientSide) {
            long used = this.cargo.getItems().stream().filter(stack -> !stack.isEmpty()).count();
            this.entityData.set(LOAD, Mth.positiveCeilDiv((int) used * 8, SLOTS));
        }
    }

    /** How full it looks, from 0 to 8. */
    public int load() {
        return this.entityData.get(LOAD);
    }

    public float wheels(float partialTick) {
        return Mth.lerp(partialTick, this.oldWheels, this.wheels);
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return false;
    }

    @Override
    public float maxUpStep() {
        return 1;
    }

    /** Hitched it would be in the way of its own car. */
    @Override
    public boolean canBeCollidedWith() {
        return tower() == null;
    }

    @Override
    public boolean canCollideWith(Entity other) {
        return tower() == null && super.canCollideWith(other);
    }

    @Override
    protected Item getDropItem() {
        return ModItems.TRAILER.get();
    }

    @Override
    public void remove(RemovalReason reason) {
        this.cargo.onRemove(reason);
        if (reason.shouldDestroy()) {
            this.towerId = null; // the item shouldn't remember
        }
        super.remove(reason);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        this.cargo.save(tag, registryAccess());
        if (this.towerId != null) {
            tag.putUUID("tower", this.towerId);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.cargo.load(tag, registryAccess());
        this.towerId = tag.hasUUID("tower") ? tag.getUUID("tower") : null;
        showLoad();
    }
}
