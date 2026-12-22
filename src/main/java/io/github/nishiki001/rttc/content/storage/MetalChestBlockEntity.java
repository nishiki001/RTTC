package io.github.nishiki001.rttc.content.storage;

import io.github.nishiki001.rttc.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.ChestLidController;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.LidBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Items and lid. Vanilla's ChestBlockEntity can't be reused: it only counts players who look at a menu nine slots wide. */
public class MetalChestBlockEntity extends BaseContainerBlockEntity implements LidBlockEntity {
    private static final int OPENERS = 1; // block event, like vanilla's chests

    private final ChestMetal metal;
    private NonNullList<ItemStack> items;
    private final ChestLidController lid = new ChestLidController();
    private final ContainerOpenersCounter openers = new ContainerOpenersCounter() {
        @Override
        protected void onOpen(Level level, BlockPos pos, BlockState state) {
            playSound(level, pos, SoundEvents.CHEST_OPEN);
        }

        @Override
        protected void onClose(Level level, BlockPos pos, BlockState state) {
            playSound(level, pos, SoundEvents.CHEST_CLOSE);
        }

        @Override
        protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int before, int now) {
            level.blockEvent(pos, state.getBlock(), OPENERS, now);
        }

        @Override
        protected boolean isOwnContainer(Player player) {
            return player.containerMenu instanceof MetalChestMenu menu && menu.container() == MetalChestBlockEntity.this;
        }
    };

    public MetalChestBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.METAL_CHEST.get(), pos, state);
        this.metal = ((MetalChestBlock) state.getBlock()).metal;
        this.items = NonNullList.withSize(this.metal.size(), ItemStack.EMPTY);
    }

    public ChestMetal metal() {
        return this.metal;
    }

    private static void playSound(Level level, BlockPos pos, SoundEvent sound) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.5F, level.random.nextFloat() * 0.1F + 0.9F);
    }

    static void lidTick(Level level, BlockPos pos, BlockState state, MetalChestBlockEntity chest) {
        chest.lid.tickLid();
    }

    @Override
    public float getOpenNess(float partialTick) {
        return this.lid.getOpenness(partialTick);
    }

    @Override
    public boolean triggerEvent(int id, int value) {
        if (id == OPENERS) {
            this.lid.shouldBeOpen(value > 0);
            return true;
        }
        return super.triggerEvent(id, value);
    }

    @Override
    public void startOpen(Player player) {
        if (!this.remove && !player.isSpectator()) {
            this.openers.incrementOpeners(player, this.level, this.worldPosition, getBlockState());
        }
    }

    @Override
    public void stopOpen(Player player) {
        if (!this.remove && !player.isSpectator()) {
            this.openers.decrementOpeners(player, this.level, this.worldPosition, getBlockState());
        }
    }

    void recheckOpen() {
        if (!this.remove) {
            this.openers.recheckOpeners(this.level, this.worldPosition, getBlockState());
        }
    }

    @Override
    public int getContainerSize() {
        return this.metal.size();
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new MetalChestMenu(this.metal, containerId, inventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, this.items, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, this.items, registries);
    }
}
