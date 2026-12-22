package io.github.nishiki001.rttc.content.lift;

import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Makes the cage, moves it, and sends it to players who wait at the other end. The cage is an entity of its own, saved like any other;
 * it goes away when no winch says it is its own.
 */
public class WinchBlockEntity extends BlockEntity implements KineticMachine {
    /** In Nm, only while the cage moves. */
    public static final int POWER = 400;
    /** Blocks from the top stop down to the lowest one. */
    public static final int ROPE = 100;
    /** Blocks a tick at 1 rad/s: 2 a second. */
    private static final double SPEED_PER_RAD = 0.1;
    private static final int LOOK_INTERVAL = 20;
    /** How far from the cage's shaft players wait, and how far above or below a stop. */
    private static final double NEAR = 2.5, NEAR_STOP = 2;

    @Nullable
    private LiftCage cage;
    private boolean moving, down;
    private int alone; // ticks without a cage
    private boolean noRoom;

    public WinchBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WINCH.get(), pos, state);
    }

    @Override
    public int demand() {
        return this.moving && this.cage != null && !this.cage.isRemoved() ? POWER : 0;
    }

    @Nullable
    @Override
    public Component problem() {
        return this.noRoom ? Component.translatable("message.rttc.winch.no_room", LiftCage.HEIGHT) : null;
    }

    /** Where the cage's floor is when it is all the way up. */
    private int top() {
        return this.worldPosition.getY() - LiftCage.HEIGHT;
    }

    /** Every cage asks this every tick. */
    boolean claim(LiftCage other) {
        if (this.cage == null || this.cage.isRemoved()) {
            this.cage = other;
        }
        return this.cage == other;
    }

    /** The heights of the two stops, the one closer to the cage first. */
    int[] stops() {
        int top = top(), lowest = lowest(ROPE);
        return this.cage != null && this.cage.getY() * 2 < top + lowest ? new int[] {lowest, top} : new int[] {top, lowest};
    }

    /** Somebody got in: to the other end. In the middle it turns around. */
    void depart() {
        if (!this.moving && this.cage != null) {
            go(this.cage.getY() >= top() || this.cage.getY() > lowest(ROPE) && !this.down);
        }
    }

    private void go(boolean down) {
        this.down = down;
        this.moving = true;
        setChanged();
    }

    void serverTick() {
        boolean look = (this.level.getGameTime() + this.worldPosition.hashCode()) % LOOK_INTERVAL == 0;
        if (this.cage == null || this.cage.isRemoved()) {
            ServerLevel level = (ServerLevel) this.level;
            boolean entitiesTick = level.areEntitiesLoaded(ChunkPos.asLong(this.worldPosition)) && level.isPositionEntityTicking(this.worldPosition);
            this.alone = entitiesTick ? this.alone + 1 : 0;
            if (this.alone >= LOOK_INTERVAL) {
                this.alone = 0;
                hang(level);
            }
        } else if (this.moving) {
            KineticNetwork network = KineticNetworks.at((ServerLevel) this.level, this.worldPosition);
            if (network != null && network.isTurning()) {
                move(network.speed() * SPEED_PER_RAD);
            }
        } else if (look && !this.cage.isVehicle()) {
            fetch(this.level.players());
        } else if (look && isStuck()) {
            this.moving = true;
        }
    }

    /** With somebody in it between two stops, where something was in the way that is gone now. */
    private boolean isStuck() {
        double y = this.cage.getY();
        return this.down ? y > top() - ROPE && isOpen(BlockPos.containing(this.cage.getX(), y - 0.5, this.cage.getZ()))
                : y < top() && isOpen(BlockPos.containing(this.cage.getX(), y + LiftCage.HEIGHT + 0.5, this.cage.getZ()));
    }

    /** One interval after the last cage is gone, so that a saved one can say it is still there. */
    private void hang(ServerLevel level) {
        this.moving = false;
        this.noRoom = false;
        for (int i = 1; i <= LiftCage.HEIGHT; i++) {
            this.noRoom |= !isOpen(this.worldPosition.below(i));
        }
        if (!this.noRoom) {
            this.cage = new LiftCage(level, this.worldPosition);
            this.cage.setPos(this.worldPosition.getX() + 0.5, top(), this.worldPosition.getZ() + 0.5);
            level.addFreshEntity(this.cage);
        }
    }

    private void move(double distance) {
        double y = this.cage.getY(), to = this.down ? Math.max(y - distance, top() - ROPE) : Math.min(y + distance, top());
        int entered = this.down ? Mth.floor(to) : Mth.ceil(to) + LiftCage.HEIGHT - 1;
        int within = this.down ? Mth.floor(y) : Mth.ceil(y) + LiftCage.HEIGHT - 1;
        if (entered != within && !isOpen(this.worldPosition.atY(entered))) { // the ground, or something in the way
            to = this.down ? within : within + 1 - LiftCage.HEIGHT;
        }
        this.cage.setPos(this.cage.getX(), to, this.cage.getZ());
        if (Math.abs(to - y) < distance - 1.0E-6) {
            this.moving = false;
            setChanged();
            this.level.playSound(null, this.cage.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.6F, 0.7F);
        }
    }

    private boolean isOpen(BlockPos pos) {
        return !this.level.isOutsideBuildHeight(pos) && this.level.getBlockState(pos).getCollisionShape(this.level, pos).isEmpty()
                && this.level.getFluidState(pos).isEmpty();
    }

    /** The floor of the lowest stop, at most this far below the top. */
    private int lowest(int most) {
        BlockPos.MutableBlockPos pos = this.worldPosition.mutable().setY(top());
        for (int i = 0; i < most && isOpen(pos.move(0, -1, 0)); i++) {
            if (i == most - 1) {
                return pos.getY();
            }
        }
        return pos.getY() + 1;
    }

    /** Goes to who waits at the other end, unless somebody is at the cage. */
    void fetch(List<? extends Player> players) {
        double x = this.cage.getX(), z = this.cage.getZ(), y = this.cage.getY();
        Player waiting = null;
        for (Player player : players) {
            if (player.isSpectator() || player.isPassenger() || Math.abs(player.getX() - x) > NEAR || Math.abs(player.getZ() - z) > NEAR
                    || player.getY() > top() + NEAR_STOP || player.getY() < top() - ROPE - NEAR_STOP) {
                continue;
            }
            if (Math.abs(player.getY() - y) <= NEAR_STOP) {
                return;
            }
            waiting = player;
        }
        if (waiting != null) {
            boolean below = waiting.getY() < y;
            if (Math.abs(waiting.getY() - (below ? lowest(ROPE) : top())) <= NEAR_STOP) {
                go(below);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("moving", this.moving);
        tag.putBoolean("down", this.down);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.moving = tag.getBoolean("moving");
        this.down = tag.getBoolean("down");
    }
}
