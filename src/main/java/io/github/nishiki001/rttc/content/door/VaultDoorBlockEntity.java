package io.github.nishiki001.rttc.content.door;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;

/** Moves the door. On the client it only knows since when it has been swinging. */
public class VaultDoorBlockEntity extends BlockEntity {
    /** In ticks: how long it takes, and how long it stays open after the signal is gone. */
    static final int TIME = 60, STAY = 100;

    private boolean powered;
    /** Ticks since it began to move, and until it closes by itself, or 0. */
    private int moving, closes;
    /** From how far open it began to swing, and when. */
    private float from;
    private long since = Long.MIN_VALUE;

    public VaultDoorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VAULT_DOOR.get(), pos, state);
    }

    private BlockPos part(int part) {
        return VaultDoorBlock.part(this.worldPosition, getBlockState(), part);
    }

    private boolean is(boolean open) {
        return getBlockState().getValue(VaultDoorBlock.OPEN) == open;
    }

    /** At any of its parts. */
    void checkSignal() {
        boolean now = false;
        for (int i = 0; i < 9; i++) {
            now |= this.level.hasNeighborSignal(part(i));
        }
        if (now != this.powered) {
            this.powered = now;
            this.closes = now ? 0 : STAY;
            if (now && is(false)) {
                move(true);
            }
            setChanged();
        }
    }

    /** By hand. It stays like that until the next signal. */
    void turn() {
        this.closes = 0;
        move(is(false));
        setChanged();
    }

    void serverTick() {
        if (getBlockState().getValue(VaultDoorBlock.MOVING) && ++this.moving >= TIME && (is(true) || !isSomebodyInIt())) {
            set(is(true), false);
            this.level.playSound(null, this.worldPosition, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1, 0.5F);
        }
        if (this.closes > 0 && --this.closes == 0 && is(true)) {
            move(false);
        }
    }

    private boolean isSomebodyInIt() {
        AABB hole = AABB.encapsulatingFullBlocks(part(0), part(8));
        return !this.level.getEntities((Entity) null, hole, EntitySelector.NO_SPECTATORS.and(EntitySelector.ENTITY_STILL_ALIVE)).isEmpty();
    }

    private void move(boolean open) {
        this.moving = 0;
        set(open, true);
        this.level.playSound(null, this.worldPosition, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 1, 0.5F);
        this.level.playSound(null, this.worldPosition, open ? SoundEvents.IRON_DOOR_OPEN : SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1, 0.5F);
        this.level.gameEvent(null, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, this.worldPosition);
    }

    private void set(boolean open, boolean moving) {
        for (int i = 0; i < 9; i++) {
            BlockPos pos = part(i);
            BlockState state = this.level.getBlockState(pos);
            if (state.is(getBlockState().getBlock())) {
                this.level.setBlock(pos, state.setValue(VaultDoorBlock.OPEN, open).setValue(VaultDoorBlock.MOVING, moving), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    @SuppressWarnings("deprecation") // the only place that hears of a new state on both sides
    @Override
    public void setBlockState(BlockState state) {
        if (this.level != null && state.getValue(VaultDoorBlock.OPEN) != getBlockState().getValue(VaultDoorBlock.OPEN)) {
            this.from = open(0);
            this.since = this.level.getGameTime();
        }
        super.setBlockState(state);
    }

    /** 0 is closed and 1 is open; the first third of it is the wheel alone. */
    public float open(float partialTick) {
        float goal = is(true) ? 1 : 0;
        return this.since == Long.MIN_VALUE ? goal : Mth.approach(this.from, goal, (this.level.getGameTime() - this.since + partialTick) / TIME);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean("powered", this.powered);
        tag.putInt("moving", this.moving);
        tag.putInt("closes", this.closes);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.powered = tag.getBoolean("powered");
        this.moving = tag.getInt("moving");
        this.closes = tag.getInt("closes");
    }
}
