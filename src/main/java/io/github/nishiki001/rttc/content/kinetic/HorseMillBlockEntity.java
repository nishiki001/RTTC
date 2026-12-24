package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.kinetic.KineticPart;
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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Walks an animal around itself as long as the shafts turn. The animal itself is never changed, only put where it belongs every tick,
 * so nothing is left behind on it if the mill is gone one day. Its lead stays here meanwhile.
 */
public class HorseMillBlockEntity extends RotorBlockEntity {
    /** For horses and whatever is as wide, and for smaller animals. */
    public static final int STRONG = 200, WEAK = 100;
    /** Where the animal walks, from the middle of the mill. */
    public static final double RADIUS = 2.5;
    /** In radians a tick: what a shaft does at 1 rad/s. */
    private static final double STEP = Math.toRadians(3);
    private static final int CHECK_INTERVAL = 40, PLACES = 16;
    private static final float WIDE = 1.3F, NARROWEST = 0.9F;
    /** How far away the animals are that somebody leads, as with a fence. */
    private static final double REACH = 7;

    @Nullable
    private UUID animal;
    private int power;
    private boolean blocked;
    /** Where the animal is, in radians from the x axis towards z. */
    private double angle;
    /** What clients know it as, or 0. */
    private int shown;
    /** On the client: where the beam points, in degrees, while no animal is there to follow. */
    public float beam;

    public HorseMillBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.HORSE_MILL.get(), pos, state, CHECK_INTERVAL, 360);
    }

    @Override
    public int supply() {
        return this.animal == null || this.blocked ? 0 : this.power;
    }

    @Nullable
    @Override
    public Component problem() {
        return this.animal == null ? Component.translatable("message.rttc.horse_mill.no_animal") : this.blocked ? Component.translatable("message.rttc.horse_mill.blocked") : null;
    }

    private Vec3 middle() {
        return Vec3.atBottomCenterOf(this.worldPosition);
    }

    private Vec3 place(double angle) {
        return middle().add(Math.cos(angle) * RADIUS, 0, Math.sin(angle) * RADIUS);
    }

    @Nullable
    private Animal find(ServerLevel level) {
        return this.animal != null && level.getEntity(this.animal) instanceof Animal found && found.isAlive() ? found : null;
    }

    /** Takes over the first animal that this player leads. Returns whether there was one, even if it is of no use here. */
    boolean tie(Player player) {
        ServerLevel level = (ServerLevel) this.level;
        List<Animal> led = level.getEntitiesOfClass(Animal.class, new AABB(this.worldPosition).inflate(REACH), a -> a.getLeashHolder() == player);
        if (led.isEmpty()) {
            return false;
        }
        Animal found = led.getFirst();
        if (found.isBaby() || found.getBbWidth() < NARROWEST) {
            player.displayClientMessage(Component.translatable("message.rttc.horse_mill.too_small", found.getDisplayName()), true);
            return true;
        }
        letGo();
        found.dropLeash(true, false); // the lead stays here
        found.stopRiding();
        this.animal = found.getUUID();
        this.power = found instanceof AbstractHorse || found.getBbWidth() >= WIDE ? STRONG : WEAK;
        this.angle = Math.atan2(found.getZ() - middle().z, found.getX() - middle().x);
        check(level);
        walk(found, false);
        setChanged();
        level.playSound(null, this.worldPosition, SoundEvents.LEASH_KNOT_PLACE, SoundSource.BLOCKS, 1, 1);
        return true;
    }

    /** Gives the lead back. Returns whether there was an animal. */
    boolean letGo() {
        if (this.animal == null) {
            return false;
        }
        this.animal = null;
        setChanged();
        show(0);
        Block.popResource(this.level, this.worldPosition, new ItemStack(Items.LEAD));
        this.level.playSound(null, this.worldPosition, SoundEvents.LEASH_KNOT_BREAK, SoundSource.BLOCKS, 1, 1);
        return true;
    }

    @Override
    public void serverTick() {
        super.serverTick();
        Animal found = find((ServerLevel) this.level);
        if (found == null) {
            return;
        }
        if (found.isLeashed() || found.isPassenger() || found.isVehicle()) { // somebody has taken it
            letGo();
            return;
        }
        walk(found, !this.blocked && getBlockState().getValue(KineticPart.TURNING));
    }

    private void walk(Animal found, boolean on) {
        if (on) {
            this.angle = (this.angle + STEP) % Mth.TWO_PI;
        }
        Vec3 place = place(this.angle);
        found.getNavigation().stop();
        found.setDeltaMovement(Vec3.ZERO);
        found.resetFallDistance();
        found.setPos(place);
        if (on) {
            float yaw = (float) Mth.wrapDegrees(Math.toDegrees(this.angle)); // along the circle
            found.setYRot(yaw);
            found.setYBodyRot(yaw);
            found.setYHeadRot(yaw);
        }
    }

    @Override
    protected boolean check(ServerLevel level) {
        int far = Mth.ceil(RADIUS) + 1;
        for (int x = -far; x <= far; x += 2 * far) {
            for (int z = -far; z <= far; z += 2 * far) {
                BlockPos corner = this.worldPosition.offset(x, 0, z);
                if (KineticNetworks.loadedChunk(level, corner) == null || !level.areEntitiesLoaded(ChunkPos.asLong(corner))) {
                    return false;
                }
            }
        }
        if (this.animal == null) {
            return true;
        }
        Animal found = find(level);
        if (found == null) { // dead, or taken to another world
            letGo();
            return true;
        }
        this.blocked = !isFree(level, found);
        if (this.shown != found.getId()) {
            show(found.getId());
        }
        return true;
    }

    /** Whether it can walk all around, with firm ground below its feet. */
    private boolean isFree(ServerLevel level, Animal found) {
        for (int i = 0; i < PLACES; i++) {
            Vec3 place = place(i * Mth.TWO_PI / PLACES);
            BlockPos ground = BlockPos.containing(place).below();
            if (!level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP) || !level.noBlockCollision(found, found.getDimensions(found.getPose()).makeBoundingBox(place).deflate(1.0E-4))) {
                return false;
            }
        }
        return true;
    }

    private void show(int id) {
        this.shown = id;
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    /** On the client. */
    @Nullable
    public Animal shownAnimal() {
        return this.shown != 0 && this.level.getEntity(this.shown) instanceof Animal found ? found : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.animal != null) {
            tag.putUUID("animal", this.animal);
            tag.putInt("power", this.power);
            tag.putBoolean("blocked", this.blocked);
            tag.putDouble("angle", this.angle);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("shown")) { // what is sent to a client
            this.shown = tag.getInt("shown");
            return;
        }
        this.animal = tag.hasUUID("animal") ? tag.getUUID("animal") : null;
        this.power = tag.getInt("power");
        this.blocked = tag.getBoolean("blocked");
        this.angle = tag.getDouble("angle");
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
