package io.github.nishiki001.rttc.content.logic;

import io.github.nishiki001.rttc.content.pipe.SortingCardItem;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import java.util.Collections;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/** Knows a block, or items in a chest, or a liquid, by a picture. Without one it sees every block. */
public class WatcherBlockEntity extends BlockEntity implements Panelled, Described {
    /** Of items, or buckets of a liquid. */
    static final int[] AMOUNTS = {1, 8, 16, 32, 64, 128, 256, 512, 1024, 4096};

    final ItemStackHandler wanted = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private int amount;
    private boolean ripe, inverted;

    public WatcherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WATCHER.get(), pos, state);
    }

    /** Whether it gives a signal. side is the one of the block that it sees. */
    boolean look(ServerLevel level, BlockPos pos, Direction side) {
        return sees(level, pos, side) != this.inverted;
    }

    private boolean sees(ServerLevel level, BlockPos pos, Direction side) {
        BlockState state = level.getBlockState(pos);
        ItemStack picture = this.wanted.getStackInSlot(0);
        if (picture.isEmpty()) {
            return !state.isAir() && (!this.ripe || isRipe(state));
        }
        IItemHandler items = level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
        if (items != null && this.amount > 0) {
            return holds(items, picture); // so many barrels in a barrel
        }
        if (!state.isAir() && SortingCardItem.stands(picture, state.getCloneItemStack(new BlockHitResult(Vec3.atCenterOf(pos), side, pos, false), level, pos, FakePlayerFactory.getMinecraft(level)))) {
            return !this.ripe || isRipe(state);
        }
        FluidStack liquid = FluidUtil.getFluidContained(picture).orElse(FluidStack.EMPTY);
        if (!liquid.isEmpty()) {
            return level.getFluidState(pos).isSourceOfType(liquid.getFluid()) || holds(level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side), liquid);
        }
        return holds(items, picture);
    }

    private boolean holds(@Nullable IFluidHandler tanks, FluidStack liquid) {
        long there = 0;
        for (int tank = 0; tanks != null && tank < tanks.getTanks(); tank++) {
            there += FluidStack.isSameFluid(tanks.getFluidInTank(tank), liquid) ? tanks.getFluidInTank(tank).getAmount() : 0;
        }
        return there >= (long) AMOUNTS[this.amount] * FluidType.BUCKET_VOLUME;
    }

    private boolean holds(@Nullable IItemHandler items, ItemStack picture) {
        long there = 0;
        for (int slot = 0; items != null && slot < items.getSlots(); slot++) {
            there += SortingCardItem.stands(picture, items.getStackInSlot(slot)) ? items.getStackInSlot(slot).getCount() : 0;
        }
        return there >= AMOUNTS[this.amount];
    }

    /** All plants count their age up to when they are ripe. What has none is always ripe. */
    private static boolean isRipe(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            if (property instanceof IntegerProperty age && age.getName().equals("age")) {
                return state.getValue(age).equals(Collections.max(age.getPossibleValues()));
            }
        }
        return true;
    }

    void more() {
        this.amount = (this.amount + 1) % AMOUNTS.length;
        setChanged();
    }

    void ripe() {
        this.ripe = !this.ripe;
        setChanged();
    }

    void invert() {
        this.inverted = !this.inverted;
        setChanged();
    }

    @Override
    public Component describe() {
        return Component.translatable("message.rttc.watcher." + (getBlockState().getValue(WatcherBlock.POWERED) ? "signal" : "no_signal"));
    }

    @Override
    public void panel(Panel panel) {
        panel.pictures(this.wanted, Component.translatable("gui.rttc.watcher.wanted"));
        panel.button(() -> Component.translatable("gui.rttc.watcher.amount", AMOUNTS[this.amount]), player -> more());
        panel.button(() -> Component.translatable("gui.rttc.watcher." + (this.ripe ? "ripe" : "any_age")), player -> ripe());
        panel.button(() -> Component.translatable("gui.rttc.watcher." + (this.inverted ? "missing" : "there")), player -> invert());
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("wanted", this.wanted.serializeNBT(registries));
        tag.putInt("amount", this.amount);
        tag.putBoolean("ripe", this.ripe);
        tag.putBoolean("inverted", this.inverted);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.wanted.deserializeNBT(registries, tag.getCompound("wanted"));
        this.amount = Math.clamp(tag.getInt("amount"), 0, AMOUNTS.length - 1);
        this.ripe = tag.getBoolean("ripe");
        this.inverted = tag.getBoolean("inverted");
    }
}
