package io.github.nishiki001.rttc.content.storage;

import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/** Never ticks. */
public class CrateBlockEntity extends BlockEntity implements Reading.Source {
    private static final int HELD = 2;
    private static final String CONTENT = "content";

    private CrateContent content = CrateContent.EMPTY;
    private int signal;
    private long clicked;

    /**
     * For pipes and hoppers. The first slot shows no more than one stack, because nobody expects more in a slot. The second is always empty, so that
     * nobody thinks the crate is full.
     */
    public final IItemHandler items = new IItemHandler() {
        @Override
        public int getSlots() {
            return 2;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot > 0 || content.count() == 0 ? ItemStack.EMPTY : content.kind().copyWithCount(Math.min(content.count(), content.kind().getMaxStackSize()));
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            int taken = insert(stack, simulate);
            if (content.mode() == CrateContent.Mode.BURNS && content.takes(stack)) {
                return ItemStack.EMPTY;
            }
            return taken == 0 ? stack : stack.copyWithCount(stack.getCount() - taken);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot > 0 ? ItemStack.EMPTY : extract(amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return content.takes(stack);
        }
    };

    public CrateBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CRATE.get(), pos, state);
    }

    public CrateContent content() {
        return this.content;
    }

    private int room(ItemStack kind) {
        return ((CrateBlock) getBlockState().getBlock()).material.stacks * kind.getMaxStackSize() - this.content.count();
    }

    /** Returns how many went in. The stack stays as it is. */
    public int insert(ItemStack stack, boolean simulate) {
        int taken = this.content.takes(stack) ? Math.min(stack.getCount(), room(stack)) : 0;
        if (taken > 0 && !simulate) {
            set(this.content.with(stack, this.content.count() + taken));
        }
        return Math.max(0, taken);
    }

    ItemStack extract(int most, boolean simulate) {
        int taken = Math.min(Math.min(most, this.content.kind().getMaxStackSize()), this.content.count());
        if (taken <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = this.content.kind().copyWithCount(taken);
        if (!simulate) {
            set(this.content.with(stack, this.content.count() - taken));
        }
        return stack;
    }

    void nextMode() {
        set(this.content.with(this.content.mode().next()));
    }

    private void set(CrateContent content) {
        this.content = content;
        this.level.blockEntityChanged(this.worldPosition);
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS); // sent at most once a tick
        if (this.signal != signal()) {
            this.signal = signal();
            this.level.updateNeighbourForOutputSignal(this.worldPosition, getBlockState().getBlock());
        }
    }

    /** Who holds the button down clicks every tick, but that is meant as one click. */
    boolean isNewClick() {
        long now = this.level.getGameTime(), before = this.clicked;
        this.clicked = now;
        return now - before > HELD || now < before;
    }

    int capacity() {
        return this.content.count() + room(this.content.kind());
    }

    int signal() {
        return this.content.count() == 0 ? 0 : Mth.positiveCeilDiv(this.content.count() * 15, capacity());
    }

    @Override
    public Reading reading() {
        return Reading.of("crate", this.content.count(), this.content.isEmpty() ? ((CrateBlock) getBlockState().getBlock()).material.stacks * Item.DEFAULT_MAX_STACK_SIZE : capacity());
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        if (!this.content.isEmpty()) { // or an emptied crate wouldn't stack with a new one
            components.set(ModDataComponents.CRATE.get(), this.content);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        this.content = components.getOrDefault(ModDataComponents.CRATE.get(), CrateContent.EMPTY);
        this.signal = signal();
    }

    @Override
    @SuppressWarnings("deprecation")
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove(CONTENT);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!this.content.isEmpty()) {
            tag.put(CONTENT, CrateContent.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), this.content).getOrThrow());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.content = tag.contains(CONTENT) ? CrateContent.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get(CONTENT)).result().orElse(CrateContent.EMPTY) : CrateContent.EMPTY;
        this.signal = signal();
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
