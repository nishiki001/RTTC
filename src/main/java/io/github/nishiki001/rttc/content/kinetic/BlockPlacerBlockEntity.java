package io.github.nishiki001.rttc.content.kinetic;

import io.github.nishiki001.rttc.kinetic.Digging;
import io.github.nishiki001.rttc.kinetic.KineticMachine;
import io.github.nishiki001.rttc.kinetic.KineticNetwork;
import io.github.nishiki001.rttc.kinetic.KineticNetworks;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.SolidBucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/** Holds one stack of blocks. A redstone signal stops it. */
public class BlockPlacerBlockEntity extends BlockEntity implements Panelled, KineticMachine {
    public static final int POWER = 200;
    /** In ticks at 1 rad/s, and after it couldn't. */
    private static final int WORK = 20, REST = 40, CHECK = 4;

    private int progress, rest;
    private boolean room, stopped;
    private long lastTick;

    public final ItemStackHandler items = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getItem() instanceof BlockItem && !(stack.getItem() instanceof SolidBucketItem);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    public BlockPlacerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BLOCK_PLACER.get(), pos, state);
    }

    private boolean isReady() {
        return this.room && !this.stopped && this.rest == 0 && !this.items.getStackInSlot(0).isEmpty();
    }

    @Override
    public int demand() {
        return isReady() && this.level != null && this.level.getGameTime() - this.lastTick <= 1 ? POWER : 0; // loaded, but may not tick
    }

    @Nullable
    @Override
    public Component details() {
        ItemStack stack = this.items.getStackInSlot(0);
        return stack.isEmpty() ? null : Component.translatable("message.rttc.block_placer.holds", stack.getCount(), stack.getHoverName());
    }

    @Nullable
    @Override
    public Component problem() {
        return this.stopped ? Component.translatable("message.rttc.kinetic.signal") : this.items.getStackInSlot(0).isEmpty() ? Component.translatable("message.rttc.block_placer.empty") : null;
    }

    public void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        this.lastTick = level.getGameTime();
        this.rest = Math.max(0, this.rest - 1);
        if (this.items.getStackInSlot(0).isEmpty()) {
            return;
        }
        if ((level.getGameTime() + this.worldPosition.asLong()) % CHECK == 0) {
            this.stopped = level.hasNeighborSignal(this.worldPosition);
        }
        Direction facing = getBlockState().getValue(ArmBlock.FACING);
        BlockPos front = this.worldPosition.relative(facing);
        LevelChunk chunk = KineticNetworks.loadedChunk(level, front);
        this.room = chunk != null && chunk.getBlockState(front).canBeReplaced();
        KineticNetwork network = isReady() ? KineticNetworks.at(level, this.worldPosition) : null;
        if (network == null) {
            this.progress = 0;
            return;
        }
        this.progress += network.speed();
        if (this.progress >= WORK) {
            this.progress = 0;
            ItemStack stack = this.items.extractItem(0, 1, true);
            if (Digging.place(level, front, facing, stack)) {
                this.items.extractItem(0, 1, false);
            } else {
                this.rest = REST; // something stands there, or it can't be there
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", this.items.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items.deserializeNBT(registries, tag.getCompound("items"));
    }

    @Override
    public void panel(Panel panel) {
        panel.shaft(this).in(this.items, 0);
    }

    @Override
    public Panel.Skin skin() {
        return Panel.Skin.STONE;
    }
}
