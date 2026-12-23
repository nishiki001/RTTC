package io.github.nishiki001.rttc.content.door;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Keeps the code. It is never sent to a client, not even to the one who has set it. */
public class KeypadBlockEntity extends BlockEntity implements MenuProvider {
    /** After a wrong code nobody can try another one for so long, or trying them all would be quick. */
    static final int LOCKED = 20;

    private String code = "";
    private long lockedUntil;

    public KeypadBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.KEYPAD.get(), pos, state);
    }

    boolean hasCode() {
        return !this.code.isEmpty();
    }

    /** Only the first one counts. For another one, break it. */
    void setCode(String code) {
        if (!hasCode()) {
            this.code = code;
            setChanged();
            this.level.playSound(null, this.worldPosition, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.5F, 1.5F);
        }
    }

    /** Opens it if this is the code. Returns whether it was. */
    boolean enter(String guess) {
        long now = this.level.getGameTime();
        if (now < this.lockedUntil || !hasCode()) {
            return false;
        }
        if (!this.code.equals(guess)) {
            this.lockedUntil = now + LOCKED;
            this.level.playSound(null, this.worldPosition, SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.BLOCKS, 0.5F, 0.5F);
            return false;
        }
        if (getBlockState().getBlock() instanceof KeypadBlock keypad) {
            keypad.open(getBlockState(), this.level, this.worldPosition);
        }
        return true;
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new KeypadMenu(id, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putString("code", this.code);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.code = tag.getString("code");
    }
}
