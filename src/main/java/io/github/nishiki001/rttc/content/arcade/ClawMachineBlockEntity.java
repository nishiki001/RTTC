package io.github.nishiki001.rttc.content.arcade;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The prizes lie in three rows of three. The claw goes to and fro by itself: the first press starts it, the second one stops it sideways, the third one in depth, and
 * down it goes. Where it is follows from the time, so nothing is sent while it moves, and the server alone decides what it gets.
 */
public class ClawMachineBlockEntity extends BlockEntity {
    public static final int ROW = 3, SLOTS = ROW * ROW;
    /** Between two prizes, in blocks, how far the claw goes from the middle, and how close it must be to one. */
    public static final float APART = 0.25F, REACH = 0.3F;
    private static final float CLOSE = 0.07F;
    /** In ticks: from one side to the other, and until it stops by itself when the player has gone. */
    static final int SWEEP = 50;
    private static final int TIMEOUT = 300, CHECK = 5;
    /** Since it was let down: at the bottom, closed, up again, back at the chute, and done. */
    public static final int DOWN = 20, CLOSED = 26, UP = 46, HOME = 70, DONE = 80;
    private static final int HEARD = 8;

    public enum Phase { IDLE, SIDEWAYS, DEPTH, GRABS }

    public final ItemStackHandler prizes = new ItemStackHandler(SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            show();
        }
    };
    private Phase phase = Phase.IDLE;
    private long since;
    private float x, z;
    private ItemStack caught = ItemStack.EMPTY;

    public ClawMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CLAW_MACHINE.get(), pos, state);
    }

    public Phase phase() {
        return this.phase;
    }

    /** Since this phase began, in ticks. */
    public float time(float partialTick) {
        return Math.max(0, this.level.getGameTime() - this.since + partialTick);
    }

    public ItemStack caught() {
        return this.caught;
    }

    /** From the middle, to the right as the machine looks. */
    public float x(float partialTick) {
        return this.phase == Phase.IDLE ? -REACH : this.phase == Phase.SIDEWAYS ? sweep(time(partialTick)) : this.x;
    }

    /** From the middle to the back. */
    public float z(float partialTick) {
        return this.phase == Phase.DEPTH ? sweep(time(partialTick)) : this.phase == Phase.GRABS ? this.z : -REACH;
    }

    public static float place(int number) {
        return (number - (ROW - 1) / 2F) * APART;
    }

    /** To and fro, from -REACH. */
    private static float sweep(float time) {
        return REACH * (2 * Math.abs(Mth.positiveModulo(time / SWEEP + 1, 2F) - 1) - 1);
    }

    /** What to tell the player, or null. */
    String press(ServerLevel level) {
        switch (this.phase) {
            case IDLE -> {
                if (isEmpty()) {
                    return "empty";
                }
                begin(level, Phase.SIDEWAYS);
            }
            case SIDEWAYS -> {
                this.x = x(0);
                begin(level, Phase.DEPTH);
            }
            case DEPTH -> {
                this.z = z(0);
                int slot = under(this.x, this.z);
                this.caught = slot < 0 ? ItemStack.EMPTY : this.prizes.extractItem(slot, 1, false);
                begin(level, Phase.GRABS);
            }
            case GRABS -> {
                return null;
            }
        }
        play(level, SoundEvents.STONE_BUTTON_CLICK_ON, 1);
        return this.phase == Phase.SIDEWAYS ? "sideways" : this.phase == Phase.DEPTH ? "depth" : "grabs";
    }

    /** The slot of the prize that the claw is close enough to, or -1. */
    private static int under(float x, float z) {
        int column = Math.round(x / APART), row = Math.round(z / APART);
        return Math.abs(x - column * APART) <= CLOSE && Math.abs(z - row * APART) <= CLOSE ? (row + 1) * ROW + column + 1 : -1;
    }

    private boolean isEmpty() {
        for (int slot = 0; slot < SLOTS; slot++) {
            if (!this.prizes.getStackInSlot(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private void begin(ServerLevel level, Phase phase) {
        this.phase = phase;
        this.since = level.getGameTime();
        level.scheduleTick(this.worldPosition, getBlockState().getBlock(), CHECK);
        show();
    }

    /** Only while somebody plays. */
    void check(ServerLevel level) {
        if (this.phase == Phase.IDLE) {
            return;
        }
        if (this.phase == Phase.GRABS ? time(0) >= DONE : time(0) >= TIMEOUT) {
            if (this.phase == Phase.GRABS) {
                deliver(level);
            }
            this.phase = Phase.IDLE;
            show();
        } else {
            level.scheduleTick(this.worldPosition, getBlockState().getBlock(), CHECK);
        }
    }

    private void deliver(ServerLevel level) {
        boolean won = !this.caught.isEmpty();
        play(level, won ? SoundEvents.PLAYER_LEVELUP : SoundEvents.NOTE_BLOCK_BASS.value(), won ? 1.5F : 0.6F);
        Component text = won ? Component.translatable("message.rttc.claw_machine.won", this.caught.getHoverName()) : Component.translatable("message.rttc.claw_machine.missed");
        for (ServerPlayer player : level.players()) {
            if (player.blockPosition().closerThan(this.worldPosition, HEARD)) {
                player.displayClientMessage(text, true);
            }
        }
        Block.popResourceFromFace(level, this.worldPosition, getBlockState().getValue(ClawMachineBlock.FACING), this.caught);
        this.caught = ItemStack.EMPTY;
    }

    private void play(ServerLevel level, SoundEvent sound, float pitch) {
        level.playSound(null, this.worldPosition, sound, SoundSource.BLOCKS, 0.7F, pitch);
    }

    /** The last prize, for whoever looks after the machine. */
    ItemStack takeOut() {
        for (int slot = SLOTS - 1; slot >= 0; slot--) {
            ItemStack stack = this.prizes.extractItem(slot, Integer.MAX_VALUE, false);
            if (!stack.isEmpty()) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    void drop() {
        for (int slot = 0; slot < SLOTS; slot++) {
            Block.popResource(this.level, this.worldPosition, this.prizes.getStackInSlot(slot));
        }
        Block.popResource(this.level, this.worldPosition, this.caught);
    }

    private void show() {
        setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("prizes", this.prizes.serializeNBT(registries));
        tag.putInt("phase", this.phase.ordinal());
        tag.putLong("since", this.since);
        tag.putFloat("claw_x", this.x);
        tag.putFloat("claw_z", this.z);
        tag.put("caught", this.caught.saveOptional(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.prizes.deserializeNBT(registries, tag.getCompound("prizes"));
        this.phase = Phase.values()[Mth.clamp(tag.getInt("phase"), 0, Phase.values().length - 1)];
        this.since = tag.getLong("since");
        this.x = tag.getFloat("claw_x");
        this.z = tag.getFloat("claw_z");
        this.caught = ItemStack.parseOptional(registries, tag.getCompound("caught"));
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
