package io.github.nishiki001.rttc.content.parcel;

import io.github.nishiki001.rttc.content.gauge.Reading;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/** One order at a time. Whoever delivers often is paid better. */
public class ParcelOfficeBlockEntity extends BlockEntity implements Panelled, Described, Reading.Source {
    /** Ticks until the next order. */
    public static final int WAIT = 1200;
    /** After so many parcels the pay has doubled, and stays there. */
    public static final int REGULAR = 20;

    @Nullable
    private Item wanted;
    @Nullable
    private Item last;
    private int count, emeralds, delivered, parcels, pay;

    /** Only what is wanted goes in, as new, and no more of it; only emeralds come out. */
    public final IItemHandler items = new IItemHandler() {
        @Override
        public int getSlots() {
            return 2;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == 0 ? ItemStack.EMPTY : takePay(Integer.MAX_VALUE, true);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            int taken = isItemValid(slot, stack) ? Math.min(stack.getCount(), count - delivered) : 0;
            if (taken > 0 && !simulate) {
                deliver(taken);
            }
            return taken <= 0 ? stack : stack.copyWithCount(stack.getCount() - taken);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 0 ? ItemStack.EMPTY : takePay(amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return Item.ABSOLUTE_MAX_STACK_SIZE;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && wanted != null && ItemStack.isSameItemSameComponents(stack, wanted.getDefaultInstance());
        }
    };

    public ParcelOfficeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PARCEL_OFFICE.get(), pos, state);
    }

    @Nullable
    public Item wanted() {
        return this.wanted;
    }

    public int missing() {
        return this.count - this.delivered;
    }

    void nextOrder(RandomSource random) {
        if (this.wanted != null) {
            return;
        }
        Item item = ParcelOrder.pick(random, this.last);
        if (item != null) {
            order(item, ParcelOrder.of(item));
        }
    }

    void order(Item item, ParcelOrder order) {
        this.wanted = item;
        this.last = item;
        this.count = order.count();
        this.emeralds = order.emeralds() + order.emeralds() * Math.min(this.parcels, REGULAR) / REGULAR;
        this.delivered = 0;
        changed();
    }

    private void deliver(int items) {
        this.delivered += items;
        if (this.delivered >= this.count) {
            this.pay += this.emeralds;
            this.parcels++;
            this.level.playSound(null, this.worldPosition, SoundEvents.VILLAGER_CELEBRATE, SoundSource.BLOCKS, 0.8F, 1);
            close();
        }
        changed();
    }

    private void close() {
        this.wanted = null;
        this.count = this.delivered = this.emeralds = 0;
        this.level.scheduleTick(this.worldPosition, getBlockState().getBlock(), WAIT);
    }

    /** What was already there comes back. */
    void refuse() {
        if (this.wanted != null) {
            giveBack();
            close();
            changed();
        }
    }

    private void giveBack() {
        for (int left = this.wanted == null ? 0 : this.delivered; left > 0; left -= this.wanted.getDefaultMaxStackSize()) {
            Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY() + 1, this.worldPosition.getZ(), new ItemStack(this.wanted, Math.min(left, this.wanted.getDefaultMaxStackSize())));
        }
    }

    ItemStack takePay(int most, boolean simulate) {
        int taken = Math.min(Math.min(most, this.pay), Items.EMERALD.getDefaultMaxStackSize());
        if (taken > 0 && !simulate) {
            this.pay -= taken;
            setChanged();
        }
        return taken <= 0 ? ItemStack.EMPTY : new ItemStack(Items.EMERALD, taken);
    }

    void dropContents() {
        giveBack();
        while (this.pay > 0) {
            Containers.dropItemStack(this.level, this.worldPosition.getX(), this.worldPosition.getY(), this.worldPosition.getZ(), takePay(Integer.MAX_VALUE, false));
        }
    }

    private void changed() {
        setChanged();
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public Component describe() {
        if (this.wanted == null && !this.level.getBlockTicks().hasScheduledTick(this.worldPosition, getBlockState().getBlock())) {
            this.level.scheduleTick(this.worldPosition, getBlockState().getBlock(), WAIT); // the mod that had it is gone
        }
        return this.wanted == null ? Component.translatable("message.rttc.parcel_office.waiting", this.parcels)
                : Component.translatable("message.rttc.parcel_office.wanted", this.delivered, this.count, this.wanted.getDescription(), this.emeralds);
    }

    @Override
    public Reading reading() {
        return Reading.of("parcel", this.delivered, this.count);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (this.wanted != null) {
            tag.putString("wanted", BuiltInRegistries.ITEM.getKey(this.wanted).toString());
        }
        tag.putInt("count", this.count);
        tag.putInt("emeralds", this.emeralds);
        tag.putInt("delivered", this.delivered);
        tag.putInt("parcels", this.parcels);
        tag.putInt("pay", this.pay);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("wanted"));
        this.wanted = id == null ? null : BuiltInRegistries.ITEM.getOptional(id).orElse(null);
        this.last = this.wanted;
        this.count = this.wanted == null ? 0 : tag.getInt("count");
        this.emeralds = tag.getInt("emeralds");
        this.delivered = this.wanted == null ? 0 : tag.getInt("delivered");
        this.parcels = tag.getInt("parcels");
        this.pay = tag.getInt("pay");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void panel(Panel panel) {
        panel.gauge(Panel.Look.ENERGY, () -> this.count == 0 ? 0 : (double) this.delivered / this.count, this::describe);
        panel.button("gui.rttc.panel.pay", player -> player.getInventory().placeItemBackInInventory(takePay(Integer.MAX_VALUE, false))).button("gui.rttc.panel.refuse", player -> refuse());
    }

    @Override
    public Panel.Skin skin() {
        return Panel.Skin.WOOD;
    }
}
