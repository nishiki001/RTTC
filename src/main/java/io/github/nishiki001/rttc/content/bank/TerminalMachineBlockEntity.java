package io.github.nishiki001.rttc.content.bank;

import io.github.nishiki001.rttc.electric.EnergyHatchOwner;
import io.github.nishiki001.rttc.electric.EnergyHatchBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricBlockEntity;
import io.github.nishiki001.rttc.electric.ElectricPort;
import io.github.nishiki001.rttc.electric.EnergyStore;
import io.github.nishiki001.rttc.machine.Described;
import io.github.nishiki001.rttc.machine.TakeOnly;
import io.github.nishiki001.rttc.multiblock.HatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.HatchedMultiblock;
import io.github.nishiki001.rttc.multiblock.ItemHatchBlockEntity;
import io.github.nishiki001.rttc.multiblock.MultiblockPattern;
import io.github.nishiki001.rttc.multiblock.MultiblockWatch;
import it.unimi.dsi.fastutil.HashCommon;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;

/**
 * A large machine that works in rounds: each costs so many joules, so with less power they only take longer. Power comes in through
 * {@link EnergyHatchBlockEntity energyHatches} in its walls, items through hatches in the edge of its floor. It only takes power while it has something to do.
 */
public abstract class TerminalMachineBlockEntity extends ElectricBlockEntity implements HatchedMultiblock, EnergyHatchOwner, Described {
    protected static final int SECOND = 20;
    /** Every how many ticks an idle one looks at its shape. */
    private static final int LOOK = 100;
    /** What {@link #whileWorking} counts up to. */
    private static final int DAY = 80 * LOOK;
    /** How long it looks busy after it last was, and how many stacks go out through a hatch at once. */
    private static final int FADE = 40, STACKS = 4;

    private final MultiblockPattern pattern;
    private final MultiblockWatch watch;
    private final int watts;
    /** What goes in, then what comes out. */
    public final ItemStackHandler items;
    protected final IItemHandlerModifiable outputs, outlet;
    /** For pipes: in at the first slots, out at the others. */
    protected final IItemHandler hatch;
    /** Whether its slots and tanks have to be looked at again. */
    private boolean changed = true;
    private boolean whole, wants;
    private int energyHatches;
    /** In J, for the round that it is at, and how much of that came in the last tick. */
    protected double done, rate;
    private long lastWork = Long.MIN_VALUE / 2;
    /** On the client: when it last heard of it. */
    private long heard;

    protected TerminalMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, MultiblockPattern pattern, int watts, int inputs, int outputs) {
        super(type, pos, state, new EnergyStore(watts / 10.0, watts / 20.0));
        this.pattern = pattern;
        this.watch = new MultiblockWatch(pattern, this::findHatches);
        this.watts = watts;
        int slots = inputs + outputs;
        this.items = new ItemStackHandler(slots) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return slot >= inputs || accepts(slot, stack);
            }

            @Override
            public int getSlotLimit(int slot) {
                return slot < inputs ? inputLimit() : super.getSlotLimit(slot);
            }

            @Override
            protected void onContentsChanged(int slot) {
                contentsChanged();
                setChanged();
            }
        };
        this.outputs = outputs == 0 ? (IItemHandlerModifiable) EmptyItemHandler.INSTANCE : new RangedWrapper(this.items, inputs, slots);
        this.outlet = outputs == 0 ? this.outputs : new TakeOnly(this.items, inputs, slots);
        this.hatch = inputs == 0 ? this.outlet : new CombinedInvWrapper(new RangedWrapper(this.items, 0, inputs) {
            @Override
            public ItemStack extractItem(int slot, int amount, boolean simulate) {
                return ItemStack.EMPTY;
            }
        }, this.outlet);
    }

    /** Whether its shape was complete when it last looked. */
    protected final boolean isWhole() {
        return this.whole;
    }

    /** Whether this can go in there, for one whose slots are for different things. */
    protected boolean accepts(int slot, ItemStack stack) {
        return accepts(stack);
    }

    /** Whether this can go in. */
    protected boolean accepts(ItemStack stack) {
        return true;
    }

    protected int inputLimit() {
        return Item.ABSOLUTE_MAX_STACK_SIZE;
    }

    /** Called once after its contents have changed. Returns whether there is something to do, and room for what it makes. */
    protected abstract boolean lookInside(ServerLevel level);

    /** What the round that it is at costs, in J. */
    protected abstract double round();

    protected abstract void finish(ServerLevel level);

    /** Whatever has to go out through other hatches than those for items. Once a second. */
    protected void push(ServerLevel level, BlockPos pos) {}

    /** Every tick, whether it works or not. */
    protected void always(ServerLevel level, long time) {}

    protected void whileWorking(ServerLevel level, long time) {}

    protected void startedOrStopped(ServerLevel level, boolean works) {}

    /** Tells everybody near it what {@link #getUpdateTag} says: for {@link #progress}, about once a second is enough. */
    protected final void show() {
        this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    /** How much of its round is done, from 0 to 1, also on the client if it calls {@link #show}. */
    public final float progress(float partialTick) {
        double since = this.level.isClientSide && isLit() ? Math.min(this.level.getGameTime() - this.heard + partialTick, 2 * SECOND) : 0;
        return (float) Math.clamp((this.done + since * this.rate) / round(), 0, 1);
    }

    protected final void contentsChanged() {
        this.changed = true;
    }

    protected final Direction facing() {
        return getBlockState().getValue(TerminalMachineBlock.FACING);
    }

    protected final boolean isLit() {
        return getBlockState().getValue(TerminalMachineBlock.LIT);
    }

    protected final boolean isWall(BlockPos pos) {
        return this.pattern.isWall(this.worldPosition, facing(), pos);
    }

    private void findHatches() {
        this.energyHatches = 0;
        ServerLevel level = (ServerLevel) this.level;
        this.pattern.forEach(this.worldPosition, facing(), (pos, part) -> {
            if (!part.optional()) {
                return;
            }
            if (level.getBlockEntity(pos) instanceof EnergyHatchBlockEntity terminal) {
                terminal.connect(this);
                this.energyHatches++;
            } else if (level.getBlockEntity(pos) instanceof HatchBlockEntity<?> hatch) {
                hatch.claim(level, this.worldPosition);
            }
        });
    }

    @Override
    public final void serverTick() {
        ServerLevel level = (ServerLevel) this.level;
        long time = Math.floorMod(level.getGameTime() + HashCommon.mix(this.worldPosition.asLong()), (long) DAY);
        boolean lit = isLit();
        if (this.changed) {
            this.changed = false;
            this.wants = lookInside(level);
        }
        this.energy.setOpen(this.wants);
        if (this.whole && time % SECOND == 0) {
            pushAll(level);
        }
        always(level, time);
        if (!lit && (!this.wants || this.energy.energy() == 0)) {
            if (time % LOOK == 0) {
                this.whole = this.watch.now(level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
            }
            return;
        }
        this.whole = this.watch.whileRunning(level, this.worldPosition, facing()) == MultiblockPattern.Status.FORMED;
        if (this.whole && this.wants) {
            work(level);
        }
        boolean works = this.whole && this.wants && level.getGameTime() - this.lastWork < FADE;
        if (works != lit) {
            level.setBlockAndUpdate(this.worldPosition, getBlockState().setValue(TerminalMachineBlock.LIT, works));
            startedOrStopped(level, works);
        }
        if (works) {
            whileWorking(level, time);
        }
    }

    private void work(ServerLevel level) {
        double joules = this.energy.use(Math.min(this.watts / 20.0, Math.max(0, round() - this.done)));
        if (joules > 0) {
            this.rate = joules;
            this.lastWork = level.getGameTime();
            this.done += joules;
            setChanged();
        }
        if (this.done >= round() - 0.5) {
            this.done = 0;
            finish(level);
        }
    }

    private void pushAll(ServerLevel level) {
        this.pattern.forEach(this.worldPosition, facing(), (pos, part) -> {
            if (!part.optional()) {
                return;
            }
            if (level.getBlockEntity(pos) instanceof ItemHatchBlockEntity hatch) {
                hatch.push(level, inventory -> ItemHatchBlockEntity.move(this.outputs, inventory, STACKS) > 0);
            } else {
                push(level, pos);
            }
        });
    }

    /** For {@link #describe}, once there is something to do: its own messages are at key. */
    protected final Component describeWork(String key) {
        if (!this.wants) {
            return Component.translatable("message.rttc.kinetic.blocked");
        }
        if (this.energyHatches == 0) {
            return Component.translatable("message.rttc.terminal_machine.no_terminal");
        }
        return isLit() ? Component.translatable(key + ".running", Math.round(this.rate * 20 / 1000)) : Component.translatable("message.rttc.terminal_machine.no_power");
    }

    @Nullable
    @Override
    public EnergyStore hatchStore() {
        return this.whole && !isRemoved() ? this.energy : null;
    }

    @Override
    public ElectricPort.Role hatchRole() {
        return ElectricPort.Role.MACHINE;
    }

    @Override
    public int energyHatches() {
        return this.energyHatches;
    }

    @Override
    public double mostThroughHatches() {
        return this.watts / 20.0;
    }

    @Nullable
    @Override
    public IFluidHandler tankBehind(BlockPos hatch) {
        return null;
    }

    @Nullable
    @Override
    public IItemHandler itemsBehind(BlockPos hatch) {
        return hatch.getY() == this.worldPosition.getY() && isWall(hatch) ? this.hatch : null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", this.items.serializeNBT(registries));
        tag.putDouble("done", this.done);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("items")) { // not what is sent to a client
            this.items.deserializeNBT(registries, tag.getCompound("items"));
            this.changed = true;
        } else {
            this.rate = tag.getDouble("rate");
            this.heard = this.level == null ? 0 : this.level.getGameTime();
        }
        this.done = tag.getDouble("done");
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putDouble("done", this.done);
        tag.putDouble("rate", this.rate);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
