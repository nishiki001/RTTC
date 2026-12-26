package io.github.nishiki001.rttc.content.pipe;

import io.github.nishiki001.rttc.content.fluid.SavedTank;
import io.github.nishiki001.rttc.content.fluid.TankAccess;
import io.github.nishiki001.rttc.content.potion.PotionFluid;
import io.github.nishiki001.rttc.electric.ElectricBlock;
import io.github.nishiki001.rttc.kinetic.Neighbours;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.InputSlot;
import io.github.nishiki001.rttc.machine.Panel;
import io.github.nishiki001.rttc.machine.Panelled;
import io.github.nishiki001.rttc.registry.ModBlockEntities;
import io.github.nishiki001.rttc.registry.ModFluids;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * Between pipes for fluids and pipes for items: fills whatever holds a fluid, pours it over things that become something else, or empties. It sleeps until somebody
 * changes what is in it.
 */
public class FluidSpoutBlockEntity extends BlockEntity implements ElectricBlock.Ticking, Panelled, Described {
    static final int CAPACITY = 4 * FluidType.BUCKET_VOLUME, OUTPUTS = 3;
    private static final int INTERVAL = 10, ALL = Integer.MAX_VALUE;

    public final SavedTank tank = new SavedTank(this, CAPACITY, fluid -> true) {
        @Override
        protected void onContentsChanged() {
            super.onContentsChanged();
            FluidSpoutBlockEntity.this.asleep = false;
        }
    };
    public final InputSlot input = new InputSlot(this, this::isWork);
    final ItemStackHandler out = new ItemStackHandler(OUTPUTS) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    /** For pipes and hoppers. */
    public final IItemHandler items = new CombinedInvWrapper(this.input, this.out);
    private final IFluidHandler inlet = TankAccess.fillOnly(this.tank), outlet = TankAccess.drainOnly(this.tank);
    private final Neighbours<IFluidHandler> tanks = new Neighbours<>(this, Capabilities.FluidHandler.BLOCK);
    private boolean empties;
    private boolean asleep;

    public FluidSpoutBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.FLUID_SPOUT.get(), pos, state);
    }

    private boolean isWork(ItemStack stack) {
        return stack.is(Items.GLASS_BOTTLE) || holds(stack) != null || !(this.level instanceof ServerLevel server) || Pouring.of(server).takes(stack);
    }

    @Nullable
    private static IFluidHandlerItem holds(ItemStack stack) {
        return stack.copyWithCount(1).getCapability(Capabilities.FluidHandler.ITEM);
    }

    /** While it empties things, pipes must not bring it more. */
    public IFluidHandler tank() {
        return this.empties ? this.outlet : this.inlet;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        this.asleep = false;
    }

    @Override
    public void serverTick() {
        if (!this.asleep && Math.floorMod(this.level.getGameTime() + this.worldPosition.hashCode(), INTERVAL) == 0) {
            work((ServerLevel) this.level);
        }
    }

    /** One item, or 8 to pour something over. */
    void work(ServerLevel level) {
        if (this.empties) {
            this.tank.push(level, this.tanks);
        }
        boolean worked = !this.input.stack().isEmpty() && (this.empties ? empty() : fill(level));
        if (worked) {
            level.playSound(null, this.worldPosition, this.empties ? SoundEvents.BUCKET_EMPTY : SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.4F, 1.2F);
        }
        this.asleep = !worked && !(this.empties && !this.tank.isEmpty()); // the pipes around it may have room later
    }

    private boolean fill(ServerLevel level) {
        ItemStack stack = this.input.stack();
        FluidStack fluid = this.tank.getFluid();
        if (stack.is(Items.GLASS_BOTTLE)) {
            boolean water = fluid.is(FluidTags.WATER);
            return (water || fluid.is(ModFluids.POTION)) && fluid.getAmount() >= PotionFluid.BOTTLE
                    && finish(bottle(water ? new PotionContents(Potions.WATER) : PotionFluid.contents(fluid)), 1, PotionFluid.BOTTLE);
        }
        IFluidHandlerItem holder = holds(stack);
        if (holder == null) {
            ItemStack made = Pouring.of(level).result(stack, fluid.getFluid());
            return !made.isEmpty() && stack.getCount() >= Pouring.ITEMS && fluid.getAmount() >= FluidType.BUCKET_VOLUME && finish(made.copy(), Pouring.ITEMS, FluidType.BUCKET_VOLUME);
        }
        if (fluid.isEmpty()) {
            return false;
        }
        int taken = holder.fill(fluid.copy(), IFluidHandler.FluidAction.EXECUTE);
        boolean more = holder.fill(fluid.copyWithAmount(ALL), IFluidHandler.FluidAction.SIMULATE) > 0;
        return (taken > 0 || !more) && giveBack(holder.getContainer(), more, taken);
    }

    private static ItemStack bottle(PotionContents contents) {
        ItemStack bottle = new ItemStack(Items.POTION);
        bottle.set(DataComponents.POTION_CONTENTS, contents);
        return bottle;
    }

    private boolean empty() {
        IFluidHandlerItem holder = holds(this.input.stack());
        if (holder == null) {
            return false;
        }
        FluidStack there = holder.drain(ALL, IFluidHandler.FluidAction.SIMULATE);
        FluidStack drained = there.isEmpty() ? there : holder.drain(there.copyWithAmount(this.tank.fill(there, IFluidHandler.FluidAction.SIMULATE)), IFluidHandler.FluidAction.EXECUTE);
        boolean more = !holder.drain(ALL, IFluidHandler.FluidAction.SIMULATE).isEmpty();
        return (!drained.isEmpty() || !more) && giveBack(holder.getContainer(), more, -drained.getAmount(), drained);
    }

    private boolean giveBack(ItemStack holder, boolean more, int taken) {
        return giveBack(holder, more, taken, FluidStack.EMPTY);
    }

    /** One that isn't done yet stays where it is. All others leave, also those with which there was nothing to do. */
    private boolean giveBack(ItemStack holder, boolean more, int taken, FluidStack drained) {
        if (more && this.input.stack().getCount() == 1) {
            this.input.setStackInSlot(0, holder);
        } else if (put(holder)) {
            this.input.use(1);
        } else {
            return false;
        }
        if (taken > 0) {
            this.tank.drain(taken, IFluidHandler.FluidAction.EXECUTE);
        } else if (!drained.isEmpty()) {
            this.tank.fill(drained, IFluidHandler.FluidAction.EXECUTE);
        }
        return true;
    }

    private boolean finish(ItemStack made, int items, int fluid) {
        if (!put(made)) {
            return false;
        }
        this.input.use(items);
        this.tank.drain(fluid, IFluidHandler.FluidAction.EXECUTE);
        return true;
    }

    /** All of it or nothing. */
    private boolean put(ItemStack stack) {
        for (int slot = 0; slot < OUTPUTS; slot++) {
            ItemStack there = this.out.getStackInSlot(slot);
            if (there.isEmpty() || ItemStack.isSameItemSameComponents(there, stack) && there.getCount() + stack.getCount() <= there.getMaxStackSize()) {
                this.out.setStackInSlot(slot, stack.copyWithCount(there.getCount() + stack.getCount()));
                return true;
            }
        }
        return false;
    }

    void change() {
        this.empties = !this.empties;
        invalidateCapabilities();
        setChanged();
    }

    @Override
    public Component describe() {
        return Component.translatable("message.rttc.fluid_spout." + (this.empties ? "empties" : "fills"));
    }

    @Override
    public void panel(Panel panel) {
        panel.tank(this.tank).in(this.input, 0);
        for (int slot = 0; slot < OUTPUTS; slot++) {
            panel.out(this.out, slot);
        }
        panel.button(() -> Component.translatable("message.rttc.fluid_spout." + (this.empties ? "fill" : "empty")), player -> change());
    }

    /** What is inside, when the block breaks. */
    void drop() {
        for (int slot = 0; slot < this.items.getSlots(); slot++) {
            Block.popResource(this.level, this.worldPosition, this.items.getStackInSlot(slot));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("tank", this.tank.writeToNBT(registries, new CompoundTag()));
        tag.put("input", this.input.serializeNBT(registries));
        tag.put("out", this.out.serializeNBT(registries));
        tag.putBoolean("empties", this.empties);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.tank.readFromNBT(registries, tag.getCompound("tank"));
        this.input.deserializeNBT(registries, tag.getCompound("input"));
        this.out.deserializeNBT(registries, tag.getCompound("out"));
        this.empties = tag.getBoolean("empties");
    }

    @Override
    public Panel.Skin skin() {
        return Panel.Skin.BRONZE;
    }
}
